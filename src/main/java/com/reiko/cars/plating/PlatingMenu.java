package com.reiko.cars.plating;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.network.PlatingPayload;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.wheels.Forming;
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
 * The menu of the Buffing Wheel, the Plating Tank and the Engraver's Bench. The parts stay with whoever's at it all the while: one's
 * picked out of what they're carrying, and it's changed right there when it's done. How it came out is worked out from what they did
 * (see {@link Forming}).
 */
public final class PlatingMenu extends AbstractContainerMenu {
    /** The most of one part that can be done in one go. */
    public static final int MOST = 4;
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;

    public final PlatingShop shop;
    private final BlockPos pos;
    private final Inventory inventory;
    @Nullable
    private final ServerPlayer viewer;
    /** How the last one came out, plus one, and how many there've been: so the screen knows when there's another. */
    private final DataSlot result = DataSlot.standalone();
    private final DataSlot made = DataSlot.standalone();

    // What's being done, on the server.
    @Nullable
    private Plating wanted;
    private int slot;
    private ItemStack part = ItemStack.EMPTY;
    private int count;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public PlatingMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(PlatingShop.class), buf.readBlockPos(), null);
    }

    public PlatingMenu(int id, Inventory inventory, PlatingShop shop, BlockPos pos, @Nullable ServerPlayer viewer) {
        super(ModMenus.PLATING.get(), id);
        this.shop = shop;
        this.pos = pos;
        this.inventory = inventory;
        this.viewer = viewer;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int i = 0; i < inventory.items.size(); i++) {
            addSlot(new Slot(inventory, i, -10_000, -10_000));
        }
        addDataSlot(result);
        addDataSlot(made);
    }

    static void open(ServerPlayer player, BlockPos pos, PlatingShop shop) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new PlatingMenu(id, inventory, shop, pos, player), shop.displayName()), buf -> {
            buf.writeEnum(shop);
            buf.writeBlockPos(pos);
        });
    }

    public BlockPos pos() {
        return pos;
    }

    /** How many times something's been done since this was opened, and how the last came out, out of 100. */
    public int times() {
        return made.get();
    }

    public int result() {
        return Math.max(0, result.get() - 1);
    }

    // ---- what it takes ----

    /** What's in the player's {@code slot}. */
    public ItemStack carried(int slot) {
        return slot < 0 || slot >= inventory.items.size() ? ItemStack.EMPTY : inventory.items.get(slot);
    }

    /** Where in the player's inventory there's something that's metal: those that can be worked on here just now come first. */
    public List<Integer> parts() {
        List<Integer> ready = new ArrayList<>();
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < inventory.items.size(); i++) {
            CustomPart part = CustomPartItem.of(inventory.items.get(i));
            if (part != null && Platable.takes(part)) {
                (Platable.wrong(inventory.items.get(i), shop) == null ? ready : others).add(i);
            }
        }
        ready.addAll(others);
        return ready;
    }

    /** What it takes to make one part {@code plating} here. */
    public static List<SizedIngredient> materials(PlatingShop shop, Plating plating) {
        List<SizedIngredient> out = new ArrayList<>();
        switch (shop) {
            case WHEEL -> out.add(SizedIngredient.of(ModItems.POLISHING_COMPOUND.get(), 1));
            case TANK -> {
                plating.metal().materials().forEach(material -> add(out, material));
                if (plating.edges() != null) {
                    add(out, plating.edges().trim());
                }
            }
            case BENCH -> {
                SizedIngredient fill = plating.engraving() == null ? null : Plating.fillCost(plating.engraving());
                if (fill != null) {
                    out.add(fill);
                }
            }
        }
        return out;
    }

    /** Adds {@code more}, to what there is of the same if there's any. */
    private static void add(List<SizedIngredient> all, SizedIngredient more) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).ingredient().equals(more.ingredient())) {
                all.set(i, new SizedIngredient(more.ingredient(), all.get(i).count() + more.count()));
                return;
            }
        }
        all.add(more);
    }

    /** Whether there's enough to make {@code count} parts {@code plating}. */
    public boolean canPay(Plating plating, int count) {
        return inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, materials(shop, plating), count, false);
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** What {@code stack} is once {@code plating}'s been done to it here and it came out {@code score}: {@code plating}'s only for what this place does. */
    public static Plating after(PlatingShop shop, ItemStack stack, Plating plating, int score) {
        Plating now = stack.getOrDefault(ModDataComponents.PLATING.get(), Plating.POLISHED);
        return switch (shop) {
            case WHEEL -> now.withPolish(stack.has(ModDataComponents.PLATING.get()) ? Math.max(now.polish(), score) : score); // (going over it again never makes it worse)
            case TANK -> now.withMetal(plating.metal(), plating.sheen(), score).withEdges(plating.edges());
            case BENCH -> now.withEngraving(plating.engraving() == null ? null : plating.engraving().withCut(score));
        };
    }

    /** The game there is to it. */
    public static Forming forming(PlatingShop shop, Plating plating) {
        return switch (shop) {
            case WHEEL -> new Buffing();
            case TANK -> new Dipping(plating.metal(), plating.edges());
            case BENCH -> new Graving(plating.engraving() == null ? Engraving.PLAIN : plating.engraving());
        };
    }

    /** Whether {@code plating} is something to be done here at all. */
    public static boolean makes(PlatingShop shop, Plating plating) {
        return switch (shop) {
            case WHEEL -> true;
            case TANK -> plating.metal() != Plating.Metal.POLISHED || plating.edges() != null;
            case BENCH -> plating.engraving() != null;
        };
    }

    // ---- doing it ----

    /** Does what the player did at the screen. */
    public void act(ServerPlayer player, PlatingPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case PlatingPayload.START -> start(action.slot(), action.count(), action.plating());
            case PlatingPayload.USED -> used |= wanted != null;
            case PlatingPayload.DONE -> done(action.trace());
            case PlatingPayload.STOP -> stop();
            case PlatingPayload.STRIP -> strip(action.slot());
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on {@code count} of what's in {@code slot}, to have it {@code plating}. */
    public boolean start(int slot, int count, Plating plating) {
        ItemStack stack = carried(slot);
        if (wanted != null || !makes(shop, plating) || Platable.wrong(stack, shop) != null || count < 1 || count > Math.min(MOST, stack.getCount()) || !canPay(plating, count)) {
            return false;
        }
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(plating, count);
        wanted = plating;
        this.slot = slot;
        part = stack.copy();
        this.count = count;
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, switch (shop) {
            case WHEEL -> SoundEvents.GRINDSTONE_USE;
            case TANK -> SoundEvents.GENERIC_SPLASH;
            case BENCH -> SoundEvents.SMITHING_TABLE_USE;
        }, SoundSource.BLOCKS, 0.4F, 1.3F);
        return true;
    }

    /** Takes what it costs out of the player's inventory, and says what that was. */
    private List<ItemStack> take(Plating plating, int count) {
        List<ItemStack> before = inventory.items.stream().map(ItemStack::copy).toList();
        PartRecipe.use(inventory.items, materials(shop, plating), count, true);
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

    /** Leaves off. If nothing's been used up yet, it's given back. */
    private void stop() {
        if (wanted != null && !used) {
            materials.forEach(inventory::placeItemBackInInventory);
        }
        forget();
    }

    private void forget() {
        wanted = null;
        part = ItemStack.EMPTY;
        materials = List.of();
        light(false);
    }

    /** It's finished, and {@code trace} is what was done: changes the parts, where they are. */
    public void done(byte[] trace) {
        if (wanted == null || viewer == null) {
            return;
        }
        ItemStack stack = carried(slot);
        if (!ItemStack.isSameItemSameComponents(stack, part) || stack.getCount() < count) { // (it's been taken off them meanwhile)
            stop();
            return;
        }
        // It can't have been at it for longer than there's been time for. (By the clock: a slow server isn't their doing.)
        int most = (int) Math.min(Forming.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        Forming forming = forming(shop, wanted);
        for (int i = 0; i < Math.min(most, trace.length); i++) {
            forming.step(trace[i]);
        }
        int score = forming.score();
        Plating plating = after(shop, stack, wanted, score);
        change(slot, count, plating);
        award(plating);
        Machinists.get(viewer.server).practice(viewer.getUUID(), score / 30.0);
        result.set(score + 1);
        made.set(made.get() + 1);
        level().playSound(null, pos, score >= 60 ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, score >= 60 ? 1.0F : 0.35F, score >= 60 ? 1.2F : 0.9F);
        forget();
    }

    /** Makes {@code count} of what's in {@code slot} {@code plating}, or takes that off them if it's null. */
    private void change(int slot, int count, @Nullable Plating plating) {
        ItemStack stack = inventory.items.get(slot);
        ItemStack changed = stack.copyWithCount(count);
        if (plating == null) {
            changed.remove(ModDataComponents.PLATING.get());
        } else {
            changed.set(ModDataComponents.PLATING.get(), plating);
            changed.remove(net.minecraft.core.component.DataComponents.DYED_COLOR); // (what paint there was is buffed off)
        }
        if (stack.getCount() == count) {
            inventory.items.set(slot, changed);
        } else {
            stack.shrink(count);
            inventory.placeItemBackInInventory(changed);
        }
        inventory.setChanged();
    }

    /** Takes the plating off everything in {@code slot}, down to bare metal: that's quick, and costs nothing. */
    public boolean strip(int slot) {
        if (shop != PlatingShop.TANK || wanted != null || !carried(slot).has(ModDataComponents.PLATING.get())) {
            return false;
        }
        change(slot, carried(slot).getCount(), null);
        level().playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.3F, 1.4F);
        return true;
    }

    private void award(Plating plating) {
        CarAdvancements.award(viewer, shop == PlatingShop.WHEEL ? "buffed_part" : shop == PlatingShop.TANK ? "plated_part" : "engraved_part");
        if (shop == PlatingShop.TANK && (plating.edges() == Plating.Metal.GOLD || plating.metal() == Plating.Metal.GOLD)) {
            CarAdvancements.award(viewer, "gold_trim");
        }
        if (shop == PlatingShop.TANK && plating.metal() == Plating.Metal.CHROME && plating.quality() >= 90) {
            CarAdvancements.award(viewer, "show_chrome");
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
        if (level().getBlockState(pos).getBlock() instanceof PlatingShopBlock block) {
            block.light(level(), pos, lit);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (viewer != null && wanted != null) {
            stop();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return level().getBlockState(pos).getBlock() instanceof PlatingShopBlock block && block.shop == shop && stillValid(ContainerLevelAccess.create(level(), pos), player, block);
    }
}
