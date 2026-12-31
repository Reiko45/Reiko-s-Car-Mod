package com.reiko.cars.key;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.BadgeItem;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.KeyCarsPayload;
import com.reiko.cars.network.KeyMakingPayload;
import com.reiko.cars.network.Tell;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wheels.WheelMenu;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * The Key Bench's menu. There's nothing to put in it: what's drawn up on the screen is made out of what the player's carrying, for one of their cars that's standing
 * near. While they're at it the materials are here; how it came out is worked out from what they did (see {@link Cutting}).
 */
public final class KeyMenu extends AbstractContainerMenu {
    /** How near a car has to be for a key to be cut for it, in blocks. */
    public static final int NEAR = 64;
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;
    /** What the last one that wouldn't turn counts as. */
    public static final int WASTED = 1000;

    private final BlockPos pos;
    private final Inventory inventory;
    @Nullable
    private final ServerPlayer viewer;
    private final String shopName;
    private final DataSlot rank = DataSlot.standalone();
    /** How the last one came out, plus one, and how many there've been: so the screen knows when there's another. */
    private final DataSlot result = DataSlot.standalone();
    private final DataSlot made = DataSlot.standalone();

    // What's being made, on the server.
    @Nullable
    private Job job;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();
    @Nullable
    private Badge badge;

    /**
     * One key to be cut.
     *
     * @param car    what it's for
     * @param teeth  what to cut into it
     * @param fresh  whether that's not what the car's locks have now, so they're changed for it
     * @param valet  what it's called and what it lets anybody do, for a valet key
     */
    public record Job(KeyDesign design, UUID car, int teeth, boolean fresh, boolean signed, Optional<Valet> valet) {
    }

    /** The client's copy. */
    public KeyMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), null, buf.readUtf());
    }

    private KeyMenu(int id, Inventory inventory, BlockPos pos, @Nullable ServerPlayer viewer, String shopName) {
        super(ModMenus.KEY_BENCH.get(), id);
        this.pos = pos;
        this.inventory = inventory;
        this.viewer = viewer;
        this.shopName = shopName;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
        addDataSlot(rank);
        addDataSlot(result);
        addDataSlot(made);
        refresh();
    }

    public static KeyMenu create(int id, ServerPlayer player, BlockPos pos) {
        return new KeyMenu(id, player.getInventory(), pos, player, Machinists.get(player.server).shop(player.getUUID()));
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos), Component.translatable("container.reikocars.key_bench")), buf -> {
            buf.writeBlockPos(pos);
            buf.writeUtf(Machinists.get(player.server).shop(player.getUUID()));
        });
        if (player.containerMenu instanceof KeyMenu menu) {
            menu.tellCars();
        }
    }

    private void refresh() {
        if (viewer != null) {
            rank.set(Machinists.get(viewer.server).rank(viewer.getUUID()).ordinal());
        }
    }

    public Rank rank() {
        return Rank.values()[Math.clamp(rank.get(), 0, Rank.values().length - 1)];
    }

    public String shopName() {
        return shopName;
    }

    public BlockPos pos() {
        return pos;
    }

    /** How many times something's come out since this was opened, and how the last did, out of 100: {@link #WASTED} for one that won't turn. */
    public int times() {
        return made.get();
    }

    public int result() {
        return Math.max(0, result.get() - 1);
    }

    // ---- which cars there are ----

    /** What there is near {@code pos} that's {@code player}'s, the nearest first. */
    public static List<Keyed> cars(ServerPlayer player, BlockPos pos) {
        List<Keyed> out = new ArrayList<>();
        for (Entity entity : player.level().getEntities((Entity) null, new AABB(pos).inflate(NEAR), entity -> entity instanceof Keyed keyed && player.getUUID().equals(keyed.owner()))) {
            if (((Keyed) entity).canManage(player)) {
                out.add((Keyed) entity);
            }
        }
        out.sort(Comparator.comparingDouble(keyed -> keyed.asEntity().distanceToSqr(pos.getCenter())));
        return out.size() > KeyCarsPayload.MOST ? out.subList(0, KeyCarsPayload.MOST) : out;
    }

    @Nullable
    private Keyed car(UUID id) {
        for (Keyed each : cars(viewer, pos)) {
            if (each.asEntity().getUUID().equals(id)) {
                return each;
            }
        }
        return null;
    }

    public void tellCars() {
        if (viewer != null) {
            Tell.player(viewer, KeyCarsPayload.of(cars(viewer, pos)));
        }
    }

    // ---- what it takes ----

    public boolean canMake(KeyDesign design) {
        return design.isWhole() && (!design.has(KeyThing.Kind.BADGE) || badge() != null) && (inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, design.materials(), 1, false));
    }

    /** The first badge the player's carrying with anything on it, or null. */
    @Nullable
    public Badge badge() {
        for (ItemStack stack : inventory.items) {
            Badge on = stack.is(ModItems.BADGE.get()) ? BadgeItem.of(stack) : null;
            if (on != null && !on.isBlank()) {
                return on;
            }
        }
        return null;
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Takes what {@code design} is made of out of the player's inventory, and says what that was. */
    private List<ItemStack> take(KeyDesign design) {
        List<ItemStack> before = inventory.items.stream().map(ItemStack::copy).toList();
        PartRecipe.use(inventory.items, design.materials(), 1, true);
        if (badge != null) {
            for (ItemStack stack : inventory.items) {
                if (stack.is(ModItems.BADGE.get()) && badge.equals(BadgeItem.of(stack))) {
                    stack.shrink(1);
                    break;
                }
            }
        }
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < before.size(); i++) {
            int gone = before.get(i).getCount() - inventory.items.get(i).getCount();
            if (gone > 0) {
                out.add(before.get(i).copyWithCount(gone));
            }
        }
        inventory.setChanged();
        return out;
    }

    // ---- making it ----

    /** Does what the player did at the screen. */
    public void act(ServerPlayer player, KeyMakingPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case KeyMakingPayload.ASK -> tellCars();
            case KeyMakingPayload.START -> {
                KeyDesign asked = KeyDesign.of(action.design());
                if (asked != null) {
                    start(asked, action.car(), action.teeth(), action.signed(), action.valet());
                }
            }
            case KeyMakingPayload.USED -> used |= job != null;
            case KeyMakingPayload.DONE -> done(action.trace());
            case KeyMakingPayload.STOP -> stop();
            default -> {
            }
        }
        broadcastChanges();
    }

    /** What's to be cut into a key for {@code vehicle}: its own teeth, or {@code asked}, if it's got none yet or they're to be changed. */
    public static int teeth(Keyed vehicle, int asked) {
        return asked >= 0 ? Teeth.of((long) asked) : vehicle.lockCode() != 0L ? Teeth.of(vehicle.lockCode()) : Teeth.random();
    }

    /** Starts on one: {@code teeth} are what to change the locks to, or less than nothing to leave them. Says whether it could. */
    public boolean start(KeyDesign design, UUID car, int teeth, boolean signed, Optional<Valet> valet) {
        Keyed vehicle = car(car);
        if (job != null || vehicle == null || !canMake(design)) {
            return false;
        }
        // (A valet key only goes with locks there are, and there's only so many of them.)
        if (valet.isPresent() && (!(vehicle instanceof CarEntity it) || it.lockCode() == 0L || it.valets().all().size() >= Valets.MOST)) {
            return false;
        }
        int cuts = teeth(vehicle, valet.isPresent() ? -1 : teeth);
        badge = design.has(KeyThing.Kind.BADGE) ? badge() : null;
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(design);
        job = new Job(design, car, cuts, vehicle.lockCode() == 0L || cuts != Teeth.of(vehicle.lockCode()), signed, valet);
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 1.4F);
        return true;
    }

    @Nullable
    public Job job() {
        return job;
    }

    /** Leaves off. If nothing's been done to it yet, what it's made of is given back. */
    private void stop() {
        if (job != null && !used) {
            materials.forEach(inventory::placeItemBackInInventory);
        }
        forget();
    }

    private void forget() {
        job = null;
        badge = null;
        materials = List.of();
        light(false);
    }

    /** It's finished: {@code trace} is how it was cut. Hands over the key, if it's any good. */
    public void done(byte[] trace) {
        if (job == null || viewer == null) {
            return;
        }
        // It can't have been at it for longer than there's been time for. (By the clock: a slow server isn't their doing.)
        int most = (int) Math.min(Cutting.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        Cutting cut = new Cutting(job.teeth()).after(trace, most);
        Keyed vehicle = car(job.car());
        Machinists machinists = Machinists.get(viewer.server);
        if (vehicle == null || !cut.turns()) {
            viewer.displayClientMessage(Component.translatable(vehicle == null ? "key.reikocars.bench.gone" : "key.reikocars.bench.wasted"), true);
            machinists.practice(viewer.getUUID(), 1.0); // (that's how it's learned)
            came(WASTED, 0.6F);
            return;
        }
        int score = cut.score();
        Workmanship level = WheelMenu.best(score, machinists.rank(viewer.getUUID()));
        Craft craft = job.signed() ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", "");
        ItemStack key = key(vehicle, job, craft, cut.profile(), badge);
        award(level);
        machinists.practice(viewer.getUUID(), score / 25.0);
        key.onCraftedBy(viewer.level(), viewer, 1);
        inventory.placeItemBackInInventory(key);
        refresh();
        came(score, score >= 60 ? 1.1F : 0.85F);
        tellCars();
    }

    private void came(int score, float pitch) {
        result.set(score + 1);
        made.set(made.get() + 1);
        level().playSound(null, pos, ModSounds.LOCK.get(), SoundSource.BLOCKS, 0.8F, pitch);
        forget();
    }

    private void award(Workmanship level) {
        CarAdvancements.award(viewer, "own_key");
        if (level.ordinal() >= Workmanship.PRECISION.ordinal()) {
            CarAdvancements.award(viewer, "locksmith");
        }
        if (job.valet().isPresent()) {
            CarAdvancements.award(viewer, "valet_key");
        } else if (job.fresh()) {
            CarAdvancements.award(viewer, "own_lock");
        }
        if (job.design().count(KeyThing.Kind.BUTTON) >= KeyThing.Kind.BUTTON.most) {
            CarAdvancements.award(viewer, "all_buttons");
        }
    }

    /** The key {@code job}'s for, once it's cut: {@code vehicle} knows about it. */
    public static ItemStack key(Keyed vehicle, Job job, Craft craft, String blade, @Nullable Badge badge) {
        if (job.fresh()) {
            vehicle.setLockCode(Teeth.lock(job.teeth()));
        }
        ItemStack key = CarKeys.keyFor(vehicle);
        if (job.valet().isPresent() && vehicle instanceof CarEntity car) {
            Valet valet = car.valets().add(job.valet().get().label(), job.valet().get().limits());
            if (valet != null) {
                key.update(ModDataComponents.CAR_KEY.get(), new CarKey(0L, "", 0, ""), was -> was.asValet(valet));
            }
        }
        key.set(ModDataComponents.KEY_WORK.get(), new KeyWork(job.design(), craft, blade, Optional.ofNullable(badge)));
        return key;
    }

    /** Has {@code ticks} more have gone by since it was started. (For game tests, which don't wait about.) */
    public void waited(int ticks) {
        since -= ticks * 50L;
    }

    // ---- the menu ----

    private Level level() {
        return inventory.player.level();
    }

    private void light(boolean lit) {
        if (level().getBlockState(pos).getBlock() instanceof KeyBenchBlock block) {
            block.light(level(), pos, lit);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (viewer != null && job != null) {
            stop();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return level().getBlockState(pos).getBlock() instanceof KeyBenchBlock block && stillValid(ContainerLevelAccess.create(level(), pos), player, block);
    }
}
