package com.reiko.cars.machining;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.registry.ModBlockEntities;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A {@link Machine}, the {@link Blank} that's on it (or up to four alike, cut together) and how far the step under way has got.
 * What a player does at its screen comes through {@link MachineMenu}; how it comes out is worked out here, by {@link Cutting}.
 */
public final class MachineBlockEntity extends BlockEntity {
    /** How many alike can be cut at once: a set of brakes, say. */
    public static final int MOST = 4;
    /** How much longer than the server's counted a cut can have been, in milliseconds: the start of it may have been slow to come. */
    private static final int SLACK = 400;
    /** How long to wait for a line that should be done, in milliseconds. */
    private static final int PATIENCE = 5000;

    /** What it's in the middle of. */
    public enum Doing {
        NOTHING, CUTTING, TRACING
    }

    private ItemStack work = ItemStack.EMPTY;
    /** What the step under way is made up from: how much there is to come off, or the line to follow. */
    private long seed;
    /** How much there's still to come off, in thou, and how many cuts have been taken at it. */
    private float left;
    private int cuts;
    /** How far off the last step that was finished came out, in thou: less than nothing for too much off. */
    private float off;
    private Doing doing = Doing.NOTHING;
    /** When it started doing that: on the server's clock in milliseconds, and in game time. */
    private long since;
    private long sinceTick;
    /** Whether it's switched on: somebody's at it, with something on it to cut. */
    private boolean on;
    @Nullable
    private UUID user;

    // On the client: how far round it's got, in degrees, how fast it's turning, and its noise.
    private float spin;
    private float spinBefore;
    private float speed;
    public boolean humming;

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MACHINE.get(), pos, state);
    }

    public Machine machine() {
        return getBlockState().getBlock() instanceof MachineBlock block ? block.machine : Machine.LATHE;
    }

    /** What's on it: blanks, or nothing. */
    public ItemStack work() {
        return work;
    }

    @Nullable
    public Blank blank() {
        return Blank.of(work);
    }

    /** What there is to do here next, or null if there's nothing, or it's for the other machine. */
    @Nullable
    public Operation step() {
        Blank blank = blank();
        Operation next = blank == null ? null : blank.next();
        return next == null || next.machine() != machine() ? null : next;
    }

    public long seed() {
        return seed;
    }

    public float left() {
        return left;
    }

    public int cuts() {
        return cuts;
    }

    public float off() {
        return off;
    }

    public Doing doing() {
        return doing;
    }

    public boolean isOn() {
        return on;
    }

    /** How many ticks it's been at what it's doing. */
    public float ticks(float partialTick) {
        return level == null || doing == Doing.NOTHING ? 0.0F : Math.max(0.0F, level.getGameTime() - sinceTick + partialTick);
    }

    // ---- who can do what ----

    /** Why {@code player} can't go on with {@code stack}, whichever machine it's for, or null if they can. */
    @Nullable
    public Component notYours(ItemStack stack, Player player) {
        Blank blank = Blank.of(stack);
        return blank == null || blank.isFor(player.getUUID()) ? null : Component.translatable("gui.reikocars.machine.not_yours", blank.name());
    }

    /** Why {@code player} can't put {@code stack} on it, or null if they can. */
    @Nullable
    public Component refusal(ItemStack stack, Player player) {
        Component why = notYours(stack, player);
        Blank blank = Blank.of(stack);
        if (why != null || blank == null || blank.next() == null || blank.next().machine() == machine()) {
            return why;
        }
        return Component.translatable("gui.reikocars.machine.elsewhere", blank.next().displayName(), blank.next().machine().displayName());
    }

    /** Who's at it, or null. */
    @Nullable
    private ServerPlayer user() {
        ServerPlayer player = user == null || level == null || level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(user);
        return player != null && player.containerMenu instanceof MachineMenu menu && menu.isAt(this) ? player : null;
    }

    /** Why {@code player} has to wait, or null: somebody else is at it. */
    @Nullable
    public Component busy(Player player) {
        ServerPlayer other = user();
        return other == null || other == player ? null : Component.translatable("gui.reikocars.machine.busy", other.getDisplayName());
    }

    // ---- putting work on and taking it off ----

    /** Puts what fits of {@code stack} on it. */
    public void put(ItemStack stack) {
        if (work.isEmpty() && level != null) {
            work = stack.split(MOST);
            fresh();
            level.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.9F, 0.8F);
            changed();
        }
    }

    /** Starts a step over: a new one, or the same for a new piece. */
    private void fresh() {
        seed = level == null ? 0L : level.random.nextLong();
        left = Cutting.oversize(seed);
        cuts = 0;
        doing = Doing.NOTHING;
    }

    /** Takes off what's on it. A step that's been started stays the way it is: there's no putting metal back. */
    public ItemStack takeAway() {
        settle(user());
        ItemStack stack = work;
        work = ItemStack.EMPTY;
        if (!stack.isEmpty() && level != null) {
            level.playSound(null, worldPosition, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.9F, 0.9F);
        }
        changed();
        return stack;
    }

    /** Ends the step under way as it stands, if there's one. */
    private void settle(@Nullable ServerPlayer player) {
        Blank blank = blank();
        if (blank == null || step() == null) {
            return;
        }
        if (doing == Doing.TRACING) {
            followed(player, new byte[0]);
        } else if (doing == Doing.CUTTING) {
            cut(player, elapsed());
        }
        if (cuts > 0) {
            scored(player, left, Cutting.sizeScore(left, blank.grade()));
        }
    }

    // ---- at the screen ----

    void arrive(ServerPlayer player) {
        user = player.getUUID();
        switchOn();
    }

    /** {@code player} has gone, whatever they were in the middle of. */
    void leave(ServerPlayer player) {
        if (!player.getUUID().equals(user)) {
            return;
        }
        if (doing == Doing.TRACING) {
            followed(player, new byte[0]);
        } else if (doing == Doing.CUTTING) {
            cut(player, elapsed());
        }
        user = null;
        switchOn();
    }

    private void switchOn() {
        boolean now = user != null && step() != null;
        if (now != on) {
            on = now;
            if (level != null) {
                level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, on ? 1.2F : 0.9F);
            }
            changed();
        }
    }

    /** How long it's been doing what it's doing, in milliseconds: by whichever clock's got further, if the game's running slow. */
    private int elapsed() {
        long ticks = level == null ? 0L : level.getGameTime() - sinceTick;
        return (int) Mth.clamp(Math.max(Util.getMillis() - since, ticks * 50L), 0L, 60_000L);
    }

    private float pace(@Nullable ServerPlayer player, Grade grade) {
        return Cutting.pace(grade, player == null ? Rank.APPRENTICE : Machinists.get(player.server).rank(player.getUUID()));
    }

    private boolean begin(ServerPlayer player, boolean traced, Doing what) {
        Operation step = step();
        Blank blank = blank();
        if (step == null || blank == null || step.look().traced != traced || doing != Doing.NOTHING || !blank.isFor(player.getUUID())) {
            return false;
        }
        blank.startedBy(player.getUUID(), player.getGameProfile().getName()).on(work);
        doing = what;
        since = Util.getMillis();
        sinceTick = level == null ? 0L : level.getGameTime();
        changed();
        return true;
    }

    /** Puts the feed on. */
    public boolean feed(ServerPlayer player) {
        return cuts < Cutting.CUTS && begin(player, false, Doing.CUTTING);
    }

    /** Takes the feed off again, after {@code millis}. The last cut, or one that's gone past size, ends the step. */
    public void cut(@Nullable ServerPlayer player, int millis) {
        Blank blank = blank();
        if (doing != Doing.CUTTING || blank == null) {
            return;
        }
        doing = Doing.NOTHING;
        cuts++;
        left -= Cutting.depth(Math.min(millis, elapsed() + SLACK), pace(player, blank.grade()));
        if (cuts >= Cutting.CUTS || left <= 0.0F) {
            scored(player, left, Cutting.sizeScore(left, blank.grade()));
        } else {
            changed();
        }
    }

    /** Leaves it at the size it is. */
    public void done(ServerPlayer player) {
        Blank blank = blank();
        if (blank != null && step() != null && doing == Doing.NOTHING && cuts > 0) {
            scored(player, left, Cutting.sizeScore(left, blank.grade()));
        }
    }

    /** Starts the table along the line. */
    public boolean follow(ServerPlayer player) {
        return begin(player, true, Doing.TRACING);
    }

    /** Ends the line, with where the cutter's been. */
    public void followed(@Nullable ServerPlayer player, byte[] trace) {
        Blank blank = blank();
        Operation step = step();
        if (doing != Doing.TRACING || blank == null || step == null) {
            return;
        }
        // It can't have been further along than there's been time for.
        float along = (elapsed() + SLACK) / 1000.0F / Cutting.travel(pace(player, blank.grade()));
        byte[] real = java.util.Arrays.copyOf(trace, Math.min(trace.length, Mth.ceil(along * Cutting.POINTS)));
        float[] line = Cutting.line(seed, step.look());
        scored(player, Cutting.strayed(line, real), Cutting.lineScore(line, real, blank.grade()));
    }

    /** The step's done, {@code how} thou off, and scores {@code score}. */
    private void scored(@Nullable ServerPlayer player, float how, int score) {
        Blank blank = blank();
        if (blank == null) {
            return;
        }
        blank.scored(score).on(work);
        off = how;
        fresh();
        if (player != null) {
            Machinists machinists = Machinists.get(player.server);
            Rank before = machinists.rank(player.getUUID());
            machinists.practice(player.getUUID(), score / 10.0 * switch (blank.grade()) {
                case SPORT -> 1.25;
                case RACE -> 1.5;
                default -> 1.0;
            });
            Rank rank = machinists.rank(player.getUUID());
            if (rank != before) {
                player.sendSystemMessage(Component.translatable("gui.reikocars.machine.promoted", rank.displayName(), rank.best.displayName())
                        .withStyle(net.minecraft.ChatFormatting.GOLD));
                player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.0F);
                CarAdvancements.reach(player, "machinist", rank.ordinal());
            }
        }
        on = user != null && step() != null;
        if (level != null) {
            level.playSound(null, worldPosition, score >= 85 ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS,
                    score >= 85 ? 0.7F : 0.25F, score >= 85 ? 1.5F : 1.6F);
        }
        changed();
    }

    /** How good the part that's on it has come out: as good as its steps, or as good as the one who made it can make one. */
    public static Workmanship level(Blank blank, Rank rank) {
        Workmanship made = Workmanship.of(blank.average());
        return made.ordinal() > rank.best.ordinal() ? rank.best : made;
    }

    /** Finishes a part all of whose steps are done, with its maker's name on it or without, and hands it over. */
    public boolean finish(ServerPlayer player, boolean sign, String shop) {
        Blank blank = blank();
        if (blank == null || blank.next() != null || !blank.isFor(player.getUUID())) {
            return false;
        }
        Machinists machinists = Machinists.get(player.server);
        Workmanship level = level(blank, machinists.rank(player.getUUID()));
        if (sign) {
            machinists.setShop(player.getUUID(), shop);
        }
        Craft craft = sign ? new Craft(level, player.getGameProfile().getName(), Craft.tidy(shop)) : new Craft(level, "", "");
        ItemStack part = CustomPartItem.withCraft(blank.finished(), craft).copyWithCount(work.getCount());
        work = ItemStack.EMPTY;
        part.onCraftedBy(player.level(), player, part.getCount());
        player.getInventory().placeItemBackInInventory(part);
        CarAdvancements.award(player, "machined");
        if (level == Workmanship.MASTERPIECE) {
            CarAdvancements.award(player, "masterpiece");
        }
        if (this.level != null) {
            this.level.playSound(null, worldPosition, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.3F);
        }
        changed();
        return true;
    }

    // ---- as time goes by ----

    void serverTick() {
        if (doing == Doing.CUTTING && elapsed() > Cutting.LONGEST + 1000) {
            cut(user(), Cutting.LONGEST);
        } else if (doing == Doing.TRACING && elapsed() > Cutting.travel(Rank.MASTER.pace) * 1000.0F + PATIENCE) {
            followed(user(), new byte[0]);
        }
        if (user != null && user() == null) {
            user = null;
            doing = Doing.NOTHING;
            switchOn();
        }
    }

    void clientTick() {
        spinBefore = spin;
        speed = Mth.approach(speed, on ? 38.0F : 0.0F, on ? 4.0F : 2.5F);
        spin += speed;
        if (spin >= 360.0F) {
            spin -= 360.0F;
            spinBefore -= 360.0F;
        }
        if (level == null || !on) {
            return;
        }
        if (!humming) {
            com.reiko.cars.client.machining.MachineSound.start(this);
        }
        if (doing != Doing.NOTHING) {
            Vec3 at = cutter();
            for (int i = 0; i < 2; i++) {
                level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.IRON_NUGGET)), at.x, at.y, at.z,
                        (level.random.nextDouble() - 0.5) * 0.12, 0.08 + level.random.nextDouble() * 0.08, (level.random.nextDouble() - 0.5) * 0.12);
            }
        }
    }

    /** Where the chips come off. */
    private Vec3 cutter() {
        net.minecraft.core.Direction facing = getBlockState().getValue(MachineBlock.FACING);
        Vec3 middle = Vec3.atBottomCenterOf(worldPosition);
        if (machine() == Machine.MILL) {
            return middle.add(0.0, 1.1, 0.0).add(Vec3.atLowerCornerOf(facing.getNormal()).scale(0.1));
        }
        return middle.add(Vec3.atLowerCornerOf(facing.getCounterClockWise().getNormal()).scale(0.69)).add(Vec3.atLowerCornerOf(facing.getNormal()).scale(0.15))
                .add(0.0, 0.85, 0.0);
    }

    /** How far round its spindle's got, in degrees. */
    public float spin(float partialTick) {
        return Mth.lerp(partialTick, spinBefore, spin);
    }

    // ---- saving, and telling clients ----

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!work.isEmpty()) {
            tag.put("Work", work.save(registries));
            tag.putLong("Seed", seed);
            tag.putFloat("Left", left);
            tag.putInt("Cuts", cuts);
        }
        tag.putFloat("Off", off);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        work = tag.contains("Work") ? ItemStack.parseOptional(registries, tag.getCompound("Work")) : ItemStack.EMPTY;
        seed = tag.getLong("Seed");
        left = tag.getFloat("Left");
        cuts = tag.getInt("Cuts");
        off = tag.getFloat("Off");
        // (These are only sent, not saved.)
        on = tag.getBoolean("On");
        doing = Doing.values()[Mth.clamp(tag.getInt("Doing"), 0, 2)];
        sinceTick = tag.getLong("Since");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putBoolean("On", on);
        tag.putInt("Doing", doing.ordinal());
        tag.putLong("Since", sinceTick);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
