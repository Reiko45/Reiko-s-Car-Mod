package com.reiko.cars.electric.hand;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.HandBenchPayload;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.wheels.WheelMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
 * The menu of a {@link HandBench}. There's nothing to put in it: what's drawn up on the screen is made out of what the player's carrying. How it came out is worked out from
 * what they did (see {@link HandWork}). A run of battery modules is all made to the one that's done by hand.
 */
public final class HandBenchMenu extends AbstractContainerMenu {
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;

    private final HandBench bench;
    private final BlockPos pos;
    private final Inventory inventory;
    @Nullable
    private final ServerPlayer viewer;
    /** The name on what's signed: the viewer's shop, as they last stamped it on a part. */
    private final String shopName;
    private final DataSlot rank = DataSlot.standalone();
    /** How the last one came out, plus one, and how many there've been: so the screen knows when there's another. */
    private final DataSlot result = DataSlot.standalone();
    private final DataSlot times = DataSlot.standalone();

    // What's being made, on the server.
    @Nullable
    private HandDesign design;
    private int count;
    private boolean signed;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public HandBenchMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), null, buf.readEnum(HandBench.class), buf.readUtf());
    }

    private HandBenchMenu(int id, Inventory inventory, BlockPos pos, @Nullable ServerPlayer viewer, HandBench bench, String shopName) {
        super(ModMenus.HAND_BENCH.get(), id);
        this.bench = bench;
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
        addDataSlot(times);
        refresh();
    }

    public static HandBenchMenu create(int id, ServerPlayer player, BlockPos pos, HandBench bench) {
        return new HandBenchMenu(id, player.getInventory(), pos, player, bench, Machinists.get(player.server).shop(player.getUUID()));
    }

    static void open(ServerPlayer player, BlockPos pos, HandBench bench) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos, bench), bench.displayName()), buf -> {
            buf.writeBlockPos(pos);
            buf.writeEnum(bench);
            buf.writeUtf(Machinists.get(player.server).shop(player.getUUID()));
        });
    }

    private void refresh() {
        if (viewer != null) {
            rank.set(Machinists.get(viewer.server).rank(viewer.getUUID()).ordinal());
        }
    }

    public HandBench bench() {
        return bench;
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
        return times.get();
    }

    public int result() {
        return Math.max(0, result.get() - 1);
    }

    // ---- what it takes ----

    /** Whether {@code count} of {@code design} can be made here, and the player has what that takes. */
    public boolean canMake(HandDesign design, int count) {
        return design.bench() == bench && design.isSound() && count >= 1 && count <= design.most()
                && (inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, design.materials(), count, false));
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Takes what {@code count} of {@code design} are made of out of the player's inventory, and says what that was. */
    private List<ItemStack> take(HandDesign design, int count) {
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
    public void act(ServerPlayer player, HandBenchPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case HandBenchPayload.START -> start(action.design(), action.count(), action.signed());
            case HandBenchPayload.USED -> used |= design != null;
            case HandBenchPayload.DONE -> done(action.trace());
            case HandBenchPayload.STOP -> stop();
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on {@code count} of {@code design}. */
    public boolean start(HandDesign design, int count, boolean signed) {
        if (this.design != null || !canMake(design, count)) {
            return false;
        }
        this.design = design;
        this.count = count;
        this.signed = signed;
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(design, count);
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 1.2F);
        return true;
    }

    /** Leaves off. If nothing's been used yet, it's all given back. */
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
        int most = (int) Math.min(HandWork.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        int score = HandWork.of(design, trace.length <= most ? trace : java.util.Arrays.copyOf(trace, Math.max(0, most))).score();
        Machinists machinists = Machinists.get(viewer.server);
        Workmanship level = WheelMenu.best(score, machinists.rank(viewer.getUUID()));
        Craft craft = signed ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", "");
        award(design, score);
        machinists.practice(viewer.getUUID(), score / 14.0);
        for (int i = 0; i < count; i++) {
            ItemStack out = CustomPartItem.withCraft(CustomPartItem.fresh(design.made()), craft);
            out.onCraftedBy(viewer.level(), viewer, 1);
            inventory.placeItemBackInInventory(out);
        }
        result.set(score + 1);
        times.set(times.get() + 1);
        refresh();
        level().playSound(null, pos, score >= 60 ? SoundEvents.UI_STONECUTTER_TAKE_RESULT : SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.6F, score >= 60 ? 1.2F : 0.7F);
        forget();
    }

    private void award(HandDesign design, int score) {
        switch (design) {
            case StatorDesign stator -> {
                CarAdvancements.award(viewer, "own_coils");
                if (stator.shape() == StatorDesign.Wire.FLAT && stator.fill() >= 0.7F && score >= 80) {
                    CarAdvancements.award(viewer, "no_room_to_spare");
                }
            }
            case RotorDesign rotor -> {
                CarAdvancements.award(viewer, "opposites_attract");
                if (rotor.magnets() == RotorDesign.Magnets.LODESTONE) {
                    CarAdvancements.award(viewer, "animal_magnetism");
                }
            }
            case CellDesign cell -> {
                CarAdvancements.award(viewer, "own_cells");
                if (count >= 6 && score >= 60) {
                    CarAdvancements.award(viewer, "production_run");
                }
            }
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
        if (level().getBlockState(pos).getBlock() instanceof HandBenchBlock block) {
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
        return level().getBlockState(pos).getBlock() instanceof HandBenchBlock block && block.bench == bench && stillValid(ContainerLevelAccess.create(level(), pos), player, block);
    }
}
