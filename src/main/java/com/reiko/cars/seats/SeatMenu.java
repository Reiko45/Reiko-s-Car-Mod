package com.reiko.cars.seats;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.SeatMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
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
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * The Seat Bench's menu. There's nothing to put in it: what's drawn up on the screen is made out of what the player's carrying. While they're at it the materials
 * are here; how it came out is worked out from what they did (see {@link SeatWork}).
 */
public final class SeatMenu extends AbstractContainerMenu {
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;
    /** What it takes, out of 100, for it to be said how good somebody is at this; and how well a seat has to hold somebody, and how soft it has to be, for that to be. */
    public static final int PERFECT = 95;
    public static final float HUGS = 0.75F;
    public static final float SINKS = 0.85F;

    private final BlockPos pos;
    private final Inventory inventory;
    @Nullable
    private final ServerPlayer viewer;
    /** The name on what's signed: the viewer's shop, as they last stamped it on a part. */
    private final String shopName;
    private final DataSlot rank = DataSlot.standalone();
    /** How the last one came out, plus one, and how many there've been: so the screen knows when there's another. */
    private final DataSlot result = DataSlot.standalone();
    private final DataSlot made = DataSlot.standalone();

    // What's being made, on the server.
    @Nullable
    private SeatDesign design;
    private boolean signed;
    private boolean used;
    private boolean ownRoll;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public SeatMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), null, buf.readUtf());
    }

    private SeatMenu(int id, Inventory inventory, BlockPos pos, @Nullable ServerPlayer viewer, String shopName) {
        super(ModMenus.SEAT_BENCH.get(), id);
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

    public static SeatMenu create(int id, ServerPlayer player, BlockPos pos) {
        return new SeatMenu(id, player.getInventory(), pos, player, Machinists.get(player.server).shop(player.getUUID()));
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos), Component.translatable("container.reikocars.seat_bench")), buf -> {
            buf.writeBlockPos(pos);
            buf.writeUtf(Machinists.get(player.server).shop(player.getUUID()));
        });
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

    /** Whether the player's carrying a roll that somebody's sewn for just these: the same cloth, stitched the same way, in the same colors. */
    public boolean hasRoll(SeatDesign design) {
        return inventory.items.stream().anyMatch(stack -> stack.is(ModItems.UPHOLSTERY.get()) && UpholsteryItem.of(stack).equals(design.cover()));
    }

    /** The covers on the rolls the player's carrying, each of them once. */
    public List<Upholstery> rolls() {
        return inventory.items.stream().filter(stack -> stack.is(ModItems.UPHOLSTERY.get())).map(UpholsteryItem::of).distinct().toList();
    }

    /** What it takes for the player to make {@code design}: with a roll that's right for it, that's what they're covered with. */
    public List<SizedIngredient> materials(SeatDesign design) {
        if (!hasRoll(design)) {
            return design.materials();
        }
        List<SizedIngredient> out = new ArrayList<>(design.frameMaterials());
        out.add(new SizedIngredient(DataComponentIngredient.of(false, ModDataComponents.UPHOLSTERY.get(), design.cover(), ModItems.UPHOLSTERY.get()), 1));
        return out;
    }

    /** Whether the player has what it takes to make {@code design}. */
    public boolean canMake(SeatDesign design) {
        return inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, materials(design), 1, false);
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Takes what {@code design} is made of out of the player's inventory, and says what that was. */
    private List<ItemStack> take(SeatDesign design) {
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
    public void act(ServerPlayer player, SeatMakingPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case SeatMakingPayload.START -> start(action.design(), action.signed());
            case SeatMakingPayload.USED -> used |= design != null;
            case SeatMakingPayload.DONE -> done(action.trace());
            case SeatMakingPayload.STOP -> stop();
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on {@code design}. */
    public boolean start(SeatDesign design, boolean signed) {
        if (this.design != null || !canMake(design)) {
            return false;
        }
        this.design = design;
        ownRoll = hasRoll(design);
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(design);
        this.signed = signed;
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 0.9F);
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
        int most = (int) Math.min(SeatWork.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        int score = SeatWork.of(design, trace.length <= most * 2 ? trace : java.util.Arrays.copyOf(trace, Math.max(0, most) * 2)).score();
        Machinists machinists = Machinists.get(viewer.server);
        CustomPart part = CustomParts.get(SeatDesign.PART).with(design);
        Workmanship level = WheelMenu.best(score, machinists.rank(viewer.getUUID()));
        ItemStack out = CustomPartItem.withCraft(CustomPartItem.fresh(part), signed ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", ""));
        CarAdvancements.award(viewer, "own_seats");
        if (ownRoll) {
            CarAdvancements.award(viewer, "own_roll");
        }
        if (score >= PERFECT) {
            CarAdvancements.award(viewer, "snug_fit");
        }
        if (design.hold() >= HUGS) {
            CarAdvancements.award(viewer, "bear_hug");
        }
        if (design.comfort() >= SINKS) {
            CarAdvancements.award(viewer, "couch_potato");
        }
        machinists.practice(viewer.getUUID(), score / 15.0);
        out.onCraftedBy(viewer.level(), viewer, 1);
        inventory.placeItemBackInInventory(out);
        result.set(score + 1);
        made.set(made.get() + 1);
        refresh();
        level().playSound(null, pos, score >= 60 ? SoundEvents.VILLAGER_WORK_LEATHERWORKER : SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.7F, score >= 60 ? 1.0F : 0.8F);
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
        if (level().getBlockState(pos).getBlock() instanceof SeatBenchBlock block) {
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
        return stillValid(ContainerLevelAccess.create(level(), pos), player, ModBlocks.SEAT_BENCH.get());
    }
}
