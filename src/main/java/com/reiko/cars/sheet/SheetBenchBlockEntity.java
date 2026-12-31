package com.reiko.cars.sheet;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A Sheet Metal Bench, with the panel that's on it. That's a hand-made part from the moment the sheets are clamped down, so it can come off at any
 * time and go on a car as it is. What a player does at the screen comes through {@link SheetBenchMenu}.
 */
public final class SheetBenchBlockEntity extends BlockEntity {
    private ItemStack work = ItemStack.EMPTY;
    /** The best that whoever's worked it last can do. */
    private Workmanship best = Workmanship.SOUND;
    @Nullable
    private UUID user;
    /** When something was last done to it, in game time. */
    private long since;

    public SheetBenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SHEET_BENCH.get(), pos, state);
    }

    /** Whether {@code stack} is something that's made here. (One that was molded from one isn't metal: nobody rolls carbon fiber.) */
    public static boolean isPanel(ItemStack stack) {
        return Panel.of(CustomPartItem.of(stack)) != null && !stack.has(ModDataComponents.COMPOSITE.get());
    }

    /** Takes as many panels off {@code held} as go on the bench together: a set of doors that are alike does. */
    static ItemStack offTheTop(ItemStack held) {
        Panel panel = Panel.of(CustomPartItem.of(held));
        return held.split(panel == null ? 1 : panel.most);
    }

    public ItemStack work() {
        return work;
    }

    /** What's on it as it would be on a car, or null if there's nothing. */
    @Nullable
    public Fitted panel() {
        return work.isEmpty() ? null : CustomPartItem.fitted(work, CustomPartItem.of(work).kind().bolts);
    }

    /** How many are clamped down on top of each other: what's done to one of them is done to them all. */
    public int count() {
        return work.getCount();
    }

    @Nullable
    public PanelShape shape() {
        Fitted panel = panel();
        return panel == null ? null : panel.shape();
    }

    /** How well it's made, as it is, by somebody who can do {@code best} and no better. */
    public static Workmanship level(PanelShape shape, Workmanship best) {
        if (shape.strokes.isEmpty()) {
            return Workmanship.SOUND; // (there's nothing to get wrong about a flat one)
        }
        Workmanship made = Workmanship.of(shape.evenness());
        return made.ordinal() > best.ordinal() ? best : made;
    }

    // ---- who's at it ----

    @Nullable
    private ServerPlayer user() {
        ServerPlayer player = user == null || level == null || level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(user);
        return player != null && player.containerMenu instanceof SheetBenchMenu menu && menu.isAt(this) ? player : null;
    }

    /** Why {@code player} has to wait, or null: somebody else is at it. */
    @Nullable
    public Component busy(Player player) {
        ServerPlayer other = user();
        return other == null || other == player ? null : Component.translatable("gui.reikocars.machine.busy", other.getDisplayName());
    }

    void arrive(ServerPlayer player) {
        user = player.getUUID();
        since = now();
    }

    void leave(ServerPlayer player) {
        if (player.getUUID().equals(user)) {
            user = null;
        }
    }

    private long now() {
        return level == null ? 0L : level.getGameTime();
    }

    // ---- putting work on and taking it off ----

    public void put(ItemStack stack) {
        if (work.isEmpty()) {
            work = stack;
            best = Workmanship.SOUND;
            since = now();
            sound(SoundEvents.CHAIN_PLACE, 0.9F, 0.8F);
            changed();
        }
    }

    /** Clamps fresh sheets of {@code metal} on, for {@code count} of a {@code panel} that come out alike, out of what {@code player}'s carrying. */
    boolean start(ServerPlayer player, Panel panel, SheetMetal metal, int count) {
        if (!work.isEmpty() || count < 1 || count > panel.most || !take(player, metal, panel.sheets * count)) {
            return false;
        }
        Fitted plain = Fitted.tight(CustomParts.get(panel.part)).withShape(PanelShape.of(panel, metal, List.of())).withColor(metal.bare);
        put(CustomPartItem.stack(plain).copyWithCount(count));
        return true;
    }

    /** Takes {@code count} sheets off {@code player}, if they have them (or don't need to). */
    private static boolean take(ServerPlayer player, SheetMetal metal, int count) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        if (player.getInventory().countItem(metal.item()) < count) {
            return false;
        }
        player.getInventory().clearOrCountMatchingItems(stack -> stack.is(metal.item()), count, player.inventoryMenu.getCraftSlots());
        return true;
    }

    /** Takes off what's on it, as well made as it's come out. */
    public ItemStack takeAway() {
        ItemStack stack = work;
        if (!stack.isEmpty()) {
            Craft craft = CustomPartItem.craft(stack);
            PanelShape shape = shape();
            if (!craft.isSigned() && shape != null && !shape.strokes.isEmpty() && craft.level() == Workmanship.SOUND) {
                stack = CustomPartItem.withCraft(stack, new Craft(level(shape, best), "", ""));
            }
            sound(SoundEvents.CHAIN_BREAK, 0.9F, 0.9F);
        }
        work = ItemStack.EMPTY;
        changed();
        return stack;
    }

    // ---- working it ----

    /** Changes the shape of what's on it: whatever paint and rust it had goes, and so does the name of whoever made it before. Windows cut in it stay. */
    private void become(PanelShape shape, ServerPlayer player) {
        Fitted panel = panel();
        if (panel == null) {
            return;
        }
        work = CustomPartItem.stack(new Fitted(panel.part(), panel.grade(), panel.bolts(), shape.metal.bare, Rust.CLEAN, panel.inside(), panel.setting(), Craft.NONE, null, com.reiko.cars.tune.EngineTune.NEW, shape).withGlazing(panel.glazing()))
                .copyWithCount(work.getCount());
        best = Machinists.get(player.server).rank(player.getUUID()).best;
        since = now();
        changed();
    }

    /** Does {@code stroke} to it. */
    boolean work(ServerPlayer player, Stroke stroke) {
        PanelShape shape = shape();
        if (shape == null || shape.isFull() || !Handwork.isEnough(shape.panel, stroke)) {
            return false;
        }
        if (stroke.tool().isWelded() && !take(player, shape.metal, work.getCount())) {
            return false;
        }
        Rank rank = Machinists.get(player.server).rank(player.getUUID());
        Stroke done = Handwork.checked(shape.panel, stroke, (now() - since) * 50L + 400L, rank);
        become(shape.with(done), player);
        // A long line's worth more practice than a short one.
        double long_ = Mth.clamp(Handwork.length(shape.panel, done) / 10.0F, 0.3F, 1.5F);
        Machinists.learned(player, done.even() / 25.0 * long_);
        noise(done.tool());
        return true;
    }

    /** Goes over stroke {@code index} with the hammer: that evens it out, up to a point. */
    boolean planish(ServerPlayer player, int index) {
        PanelShape shape = shape();
        if (shape == null || index < 0 || index >= shape.strokes.size() || now() - since < Handwork.HAMMER_TICKS && now() >= since) {
            return false;
        }
        Stroke stroke = shape.strokes.get(index);
        if (stroke.even() >= Handwork.PLANISHED) {
            return false;
        }
        become(shape.with(index, stroke.withEven(Math.min(Handwork.PLANISHED, stroke.even() + Handwork.PLANISH))), player);
        sound(ModSounds.BODY_HAMMER.get(), 0.7F, 1.15F + (level == null ? 0.0F : level.random.nextFloat() * 0.15F));
        return true;
    }

    /** Takes stroke {@code index} out again, or all of them if it's less than 0. What was welded on comes off as a sheet. */
    boolean remove(ServerPlayer player, int index) {
        PanelShape shape = shape();
        if (shape == null || index >= shape.strokes.size() || shape.strokes.isEmpty()) {
            return false;
        }
        long back = (index < 0 ? shape.strokes : List.of(shape.strokes.get(index))).stream().filter(stroke -> stroke.tool().isWelded()).count();
        if (back > 0 && !player.hasInfiniteMaterials()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(shape.metal.item(), (int) back * work.getCount()));
        }
        become(index < 0 ? PanelShape.of(shape.panel, shape.metal, List.of()) : shape.with(index, null), player);
        sound(ModSounds.BODY_HAMMER.get(), 0.6F, 0.85F);
        return true;
    }

    /** Takes it off with {@code player}'s name on it. */
    boolean sign(ServerPlayer player, String shop) {
        PanelShape shape = shape();
        if (shape == null || shape.strokes.isEmpty() || CustomPartItem.craft(work).isSigned()) {
            return false;
        }
        Machinists machinists = Machinists.get(player.server);
        machinists.setShop(player.getUUID(), shop);
        Workmanship level = level(shape, machinists.rank(player.getUUID()).best);
        int count = work.getCount(); // (there's none left of it once it's in a pocket)
        ItemStack part = CustomPartItem.withCraft(work, new Craft(level, player.getGameProfile().getName(), Craft.tidy(shop)));
        work = ItemStack.EMPTY;
        part.onCraftedBy(player.level(), player, part.getCount());
        player.getInventory().placeItemBackInInventory(part);
        CarAdvancements.award(player, "panel_shaped");
        String more = shape.feat();
        if (more != null) {
            CarAdvancements.award(player, more);
        }
        if (shape.panel == Panel.DOOR && count == shape.panel.most) {
            CarAdvancements.award(player, "four_doors");
        }
        if (level == Workmanship.MASTERPIECE) {
            CarAdvancements.award(player, "masterpiece");
        }
        sound(SoundEvents.SMITHING_TABLE_USE, 0.8F, 1.3F);
        changed();
        return true;
    }

    // ---- noise ----

    private void sound(SoundEvent sound, float volume, float pitch) {
        if (level != null) {
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
        }
    }

    /** What everybody else hears and sees of it. */
    private void noise(SheetTool tool) {
        switch (tool) {
            case SCOOP, FIN -> {
                sound(ModSounds.ARC.get(), 0.5F, 1.0F);
                if (level instanceof ServerLevel server) {
                    Vec3 at = Vec3.atBottomCenterOf(worldPosition).add(0.0, 0.95, 0.0);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 14, 0.15, 0.03, 0.15, 0.25);
                }
            }
            case SNIPS -> sound(ModSounds.SHEET_SNIP.get(), 0.8F, 1.0F);
            case BRAKE, LOUVERS -> sound(ModSounds.SHEET_PRESS.get(), 0.8F, tool == SheetTool.BRAKE ? 0.9F : 1.1F);
            case RIVETS -> sound(ModSounds.BODY_HAMMER.get(), 0.5F, 1.5F);
            default -> sound(ModSounds.SHEET_ROLL.get(), 0.6F, tool == SheetTool.BEAD ? 1.25F : 1.0F);
        }
    }

    // ---- as time goes by ----

    void serverTick() {
        if (user != null && user() == null) {
            user = null;
        }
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
            tag.putString("Best", best.getSerializedName());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        work = tag.contains("Work") ? ItemStack.parseOptional(registries, tag.getCompound("Work")) : ItemStack.EMPTY;
        best = Workmanship.SOUND;
        for (Workmanship each : Workmanship.values()) {
            best = each.getSerializedName().equals(tag.getString("Best")) ? each : best;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
