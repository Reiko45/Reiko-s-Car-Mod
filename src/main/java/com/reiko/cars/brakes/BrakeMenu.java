package com.reiko.cars.brakes;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.BrakeMakingPayload;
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
 * The Brake Bench's menu. There's nothing to put in it: what's drawn up on the screen is made out of what the player's carrying. While they're at it the materials
 * are here; how it came out is worked out from what they did (see {@link BrakeWork}). A warped disc is trued up on it too: whichever one's in the player's hand.
 */
public final class BrakeMenu extends AbstractContainerMenu {
    /** One for each side of a car. */
    public static final int PAIR = 2;
    /** Truing up what's in hand, rather than making any. */
    public static final int TRUE_UP = 0;
    /** How well a disc has to be turned to come out flat; under that it's only half as bad as it was. */
    public static final int FLAT = 60;
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;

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
    private BrakeDesign design;
    private int count;
    private boolean signed;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public BrakeMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), null, buf.readUtf());
    }

    private BrakeMenu(int id, Inventory inventory, BlockPos pos, @Nullable ServerPlayer viewer, String shopName) {
        super(ModMenus.BRAKE_BENCH.get(), id);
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

    public static BrakeMenu create(int id, ServerPlayer player, BlockPos pos) {
        return new BrakeMenu(id, player.getInventory(), pos, player, Machinists.get(player.server).shop(player.getUUID()));
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos), Component.translatable("container.reikocars.brake_bench")), buf -> {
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

    public boolean canMake(BrakeDesign design, int count) {
        return count == TRUE_UP ? warped() != null : inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, design.materials(), count, false);
    }

    /** The brake in the player's hand, if it's one with a disc that's warped. */
    @Nullable
    public Fitted warped() {
        ItemStack held = inventory.getSelected();
        Fitted fitted = CustomPartItem.of(held) == null ? null : CustomPartItem.fitted(held, 0);
        return Warp.of(fitted) > 0 ? fitted : null;
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Takes what {@code count} of {@code design} are made of out of the player's inventory, and says what that was. */
    private List<ItemStack> take(BrakeDesign design, int count) {
        List<ItemStack> before = inventory.items.stream().map(ItemStack::copy).toList();
        PartRecipe.use(inventory.items, design.materials(), count, true);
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
    public void act(ServerPlayer player, BrakeMakingPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case BrakeMakingPayload.START -> start(action.design(), action.count(), action.signed());
            case BrakeMakingPayload.USED -> used |= design != null;
            case BrakeMakingPayload.DONE -> done(action.trace());
            case BrakeMakingPayload.STOP -> stop();
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on {@code count} (1, or a {@link #PAIR}) of {@code design}; or on truing up the one in hand, if it's {@link #TRUE_UP}. */
    public boolean start(BrakeDesign design, int count, boolean signed) {
        if (this.design != null || count != TRUE_UP && count != 1 && count != PAIR || !canMake(design, count)) {
            return false;
        }
        Fitted warped = warped();
        // (The disc itself is what's worked on, whatever the screen says it is. It stays where it is meanwhile.)
        this.design = count == TRUE_UP ? (BrakeDesign) warped.part().design() : design;
        materials = count == TRUE_UP || inventory.player.hasInfiniteMaterials() ? List.of() : take(design, count);
        this.count = count;
        this.signed = signed;
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.6F, 1.1F);
        return true;
    }

    /** Leaves off. If what it's made of hasn't been cut yet, it's given back. */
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
        int most = (int) Math.min(BrakeWork.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        int score = BrakeWork.of(design, count != TRUE_UP, trace.length <= most ? trace : java.util.Arrays.copyOf(trace, Math.max(0, most))).score();
        Machinists machinists = Machinists.get(viewer.server);
        if (count == TRUE_UP) {
            trueUp(score);
        } else {
            CustomPart part = CustomParts.get(BrakeDesign.PART).with(design);
            Workmanship level = WheelMenu.best(score, machinists.rank(viewer.getUUID()));
            ItemStack out = CustomPartItem.withCraft(CustomPartItem.fresh(part), signed ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", ""));
            CarAdvancements.award(viewer, "own_brake");
            machinists.practice(viewer.getUUID(), score / 15.0);
            out.setCount(count);
            out.onCraftedBy(viewer.level(), viewer, count);
            inventory.placeItemBackInInventory(out);
        }
        result.set(score + 1);
        made.set(made.get() + 1);
        refresh();
        level().playSound(null, pos, score >= 60 ? SoundEvents.ANVIL_LAND : SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.35F, score >= 60 ? 1.6F : 0.8F);
        forget();
    }

    /** The one in hand's been turned, {@code score} well. */
    private void trueUp(int score) {
        Fitted warped = warped();
        if (warped == null || !warped.part().design().equals(design)) {
            return; // (it's been put away, or swapped for another)
        }
        int left = score >= FLAT ? 0 : Warp.of(warped) / 2;
        CustomPartItem.withWarp(inventory.getSelected(), left);
        inventory.setChanged();
        if (left == 0) {
            CarAdvancements.award(viewer, "skimmed_disc");
        }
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
        if (level().getBlockState(pos).getBlock() instanceof BrakeBenchBlock block) {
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
        return stillValid(ContainerLevelAccess.create(level(), pos), player, ModBlocks.BRAKE_BENCH.get());
    }
}
