package com.reiko.cars.cage;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.CageMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.wheels.WheelMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * The Cage Bench's menu. There's nothing to put in it: what's drawn up on the screen is made out of what the player's carrying. While they're at it the materials
 * are here; how it came out is worked out from what they did (see {@link CageWork}).
 */
public final class CageMenu extends AbstractContainerMenu {
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;
    /** What it takes, out of 100, for it to be said how good somebody is at this; how much of every sort of hit a cage has to keep off, for that to be; and how light one can be that does. */
    public static final int PERFECT = 95;
    public static final float STRONG = 0.75F;
    public static final float LIGHT = 32.0F;
    /** How near a car has to be for the bench to have been measured up for it. */
    private static final double NEAR = 12.0;

    private final BlockPos pos;
    private final Inventory inventory;
    @Nullable
    private final ServerPlayer viewer;
    /** The name on what's signed: the viewer's shop, as they last stamped it on a part. */
    private final String shopName;
    /** The car nearby that it's been measured for, by its number in the level, or -1; and which cabin that has. */
    private final int car;
    private final int cabin;
    private final DataSlot rank = DataSlot.standalone();
    /** How the last one came out, plus one, and how many there've been: so the screen knows when there's another. */
    private final DataSlot result = DataSlot.standalone();
    private final DataSlot made = DataSlot.standalone();

    // What's being made, on the server.
    @Nullable
    private CageDesign design;
    private boolean signed;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public CageMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), null, buf.readUtf(), buf.readVarInt() - 1, buf.readVarInt());
    }

    private CageMenu(int id, Inventory inventory, BlockPos pos, @Nullable ServerPlayer viewer, String shopName, int car, int cabin) {
        super(ModMenus.CAGE_BENCH.get(), id);
        this.pos = pos;
        this.inventory = inventory;
        this.viewer = viewer;
        this.shopName = shopName;
        this.car = car;
        this.cabin = cabin;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            addSlot(new Slot(inventory, slot, -10_000, -10_000));
        }
        addDataSlot(rank);
        addDataSlot(result);
        addDataSlot(made);
        refresh();
    }

    public static CageMenu create(int id, ServerPlayer player, BlockPos pos) {
        CustomCar near = near(player, pos);
        return new CageMenu(id, player.getInventory(), pos, player, Machinists.get(player.server).shop(player.getUUID()), near == null ? -1 : near.getId(), cabin(near));
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos), Component.translatable("container.reikocars.cage_bench")), buf -> {
            buf.writeBlockPos(pos);
            buf.writeUtf(Machinists.get(player.server).shop(player.getUUID()));
            CustomCar near = near(player, pos);
            buf.writeVarInt(near == null ? 0 : near.getId() + 1);
            buf.writeVarInt(cabin(near));
        });
    }

    /** The nearest car to the bench that a cage could go in. */
    @Nullable
    private static CustomCar near(ServerPlayer player, BlockPos pos) {
        return player.level().getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(pos).inflate(NEAR), car -> CageRoom.of(car.frame()) != null).stream()
                .min(java.util.Comparator.comparingDouble(car -> car.distanceToSqr(pos.getCenter()))).orElse(null);
    }

    private static int cabin(@Nullable CustomCar car) {
        CageRoom room = car == null ? null : CageRoom.of(car.frame());
        return room == null ? Pick.CABIN.usual : room.number;
    }

    /** The car nearby that whoever's here is most likely making one for, if there is one. */
    @Nullable
    public CustomCar car() {
        return car >= 0 && level().getEntity(car) instanceof CustomCar found ? found : null;
    }

    /** The cabin that has; or the one there's most often a cage in. */
    public CageRoom room() {
        return CageRoom.LIST.get(Math.clamp(cabin, 0, CageRoom.LIST.size() - 1));
    }

    private void refresh() {
        if (viewer != null) {
            rank.set(Machinists.get(viewer.server).rank(viewer.getUUID()).ordinal());
        }
    }

    /** How practiced whoever's at it is: as good as they can make a part, in the machine shop or here. */
    public Rank rank() {
        return Rank.values()[Math.clamp(rank.get(), 0, Rank.values().length - 1)];
    }

    public String shopName() {
        return shopName;
    }

    public BlockPos pos() {
        return pos;
    }

    /** How many times something's come out since this was opened, and how the last did, out of 100. */
    public int times() {
        return made.get();
    }

    public int result() {
        return Math.max(0, result.get() - 1);
    }

    // ---- what it takes ----

    /** What it takes to make {@code design}. */
    public List<SizedIngredient> materials(CageDesign design) {
        return design.materials();
    }

    /** Whether the player has what it takes to make {@code design}. */
    public boolean canMake(CageDesign design) {
        return design.test().isSound() && (inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, materials(design), 1, false));
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Takes what {@code design} is made of out of the player's inventory, and says what that was. */
    private List<ItemStack> take(CageDesign design) {
        List<ItemStack> before = inventory.items.stream().map(ItemStack::copy).toList();
        PartRecipe.use(inventory.items, materials(design), 1, true);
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
    public void act(ServerPlayer player, CageMakingPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case CageMakingPayload.START -> start(action.design(), action.signed());
            case CageMakingPayload.USED -> used |= design != null;
            case CageMakingPayload.DONE -> done(action.trace());
            case CageMakingPayload.STOP -> stop();
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on {@code design}. */
    public boolean start(CageDesign design, boolean signed) {
        if (this.design != null || !canMake(design)) {
            return false;
        }
        this.design = design;
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(design);
        this.signed = signed;
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.9F, 0.8F);
        return true;
    }

    /** Leaves off. If nothing's been done to it yet, it's all given back. */
    private void stop() {
        if (design != null && !used) {
            materials.forEach(inventory::placeItemBackInInventory);
        }
        forget();
    }

    private void forget() {
        design = null;
        materials = List.of();
        light(false);
    }

    /** It's finished, and {@code trace} is what was done: hands over what's come out. */
    public void done(byte[] trace) {
        if (design == null || viewer == null) {
            return;
        }
        // It can't have been at it for longer than there's been time for. (By the clock: a slow server isn't their doing.)
        int most = (int) Math.min(CageWork.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        int score = CageWork.of(design, trace.length <= most ? trace : java.util.Arrays.copyOf(trace, Math.max(0, most))).score();
        Machinists machinists = Machinists.get(viewer.server);
        CustomPart part = CustomParts.get(CageDesign.PART).with(design);
        Workmanship level = WheelMenu.best(score, machinists.rank(viewer.getUUID()));
        ItemStack out = CustomPartItem.withCraft(CustomPartItem.fresh(part), signed ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", ""));
        CarAdvancements.award(viewer, "own_cage");
        if (score >= PERFECT) {
            CarAdvancements.award(viewer, "dead_square");
        }
        CageTest test = design.test();
        boolean strong = true;
        for (CageTest.Hit hit : CageTest.Hit.values()) {
            strong &= test.guard(hit) >= STRONG;
        }
        if (strong) {
            CarAdvancements.award(viewer, "all_four_sides");
        }
        if (design.metal() != com.reiko.cars.chassis.FrameDesign.Metal.STEEL && test.mass <= LIGHT && test.guard() >= STRONG) {
            CarAdvancements.award(viewer, "light_and_strong");
        }
        machinists.practice(viewer.getUUID(), score / 15.0);
        out.onCraftedBy(viewer.level(), viewer, 1);
        inventory.placeItemBackInInventory(out);
        result.set(score + 1);
        made.set(made.get() + 1);
        refresh();
        level().playSound(null, pos, score >= 60 ? SoundEvents.SMITHING_TABLE_USE : SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.7F, score >= 60 ? 1.0F : 0.8F);
        forget();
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
        if (level().getBlockState(pos).getBlock() instanceof CageBenchBlock block) {
            block.light(level(), pos, lit);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (viewer != null && design != null) {
            stop();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level(), pos), player, ModBlocks.CAGE_BENCH.get());
    }
}
