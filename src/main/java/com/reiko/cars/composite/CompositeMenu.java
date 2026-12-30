package com.reiko.cars.composite;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.CompositePayload;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wheels.WheelMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * The Layup Table's menu, and the Autoclave's. There's nothing to put in either: what's worked on is what the player's carrying, and it stays where it
 * is. While they're at it the cloth and the resin are here; how it came out is worked out from what they did (see {@link HandJob}).
 */
public final class CompositeMenu extends AbstractContainerMenu {
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;

    /** What's to be done with something. */
    public enum Work {
        /** Taking a mold off a part. */
        MOLD,
        /** Laying cloth and resin up in one. */
        LAYUP,
        /** Getting what's in it out, once it's hard, and cutting its edges. */
        TRIM,
        /** Baking what's in it, before it is. */
        BAKE
    }

    public final CompositeShop shop;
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

    // What's being done, on the server.
    @Nullable
    private Work work;
    private Composite plan = Composite.CARBON;
    @Nullable
    private DyeColor gel;
    private boolean signed;
    private int slot;
    private ItemStack on = ItemStack.EMPTY;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public CompositeMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(CompositeShop.class), buf.readBlockPos(), null, buf.readUtf());
    }

    private CompositeMenu(int id, Inventory inventory, CompositeShop shop, BlockPos pos, @Nullable ServerPlayer viewer, String shopName) {
        super(ModMenus.COMPOSITES.get(), id);
        this.shop = shop;
        this.pos = pos;
        this.inventory = inventory;
        this.viewer = viewer;
        this.shopName = shopName;
        // Out of sight: they're only here so the client keeps hearing what the player's carrying.
        for (int i = 0; i < inventory.items.size(); i++) {
            addSlot(new Slot(inventory, i, -10_000, -10_000));
        }
        addDataSlot(rank);
        addDataSlot(result);
        addDataSlot(made);
        refresh();
    }

    public static CompositeMenu create(int id, ServerPlayer player, BlockPos pos, CompositeShop shop) {
        return new CompositeMenu(id, player.getInventory(), shop, pos, player, Machinists.get(player.server).shop(player.getUUID()));
    }

    static void open(ServerPlayer player, BlockPos pos, CompositeShop shop) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos, shop), shop.displayName()), buf -> {
            buf.writeEnum(shop);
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

    public int times() {
        return made.get();
    }

    public int result() {
        return Math.max(0, result.get() - 1);
    }

    // ---- what there is to do ----

    /** What's in the player's {@code slot}. */
    public ItemStack carried(int slot) {
        return slot < 0 || slot >= inventory.items.size() ? ItemStack.EMPTY : inventory.items.get(slot);
    }

    /** What's to be done here with {@code stack}, whether or not it's ready for that; null for nothing. */
    @Nullable
    public Work work(ItemStack stack) {
        Mold mold = Mold.of(stack);
        if (mold != null) {
            return shop == CompositeShop.AUTOCLAVE ? mold.isEmpty() ? null : Work.BAKE : mold.isEmpty() ? Work.LAYUP : Work.TRIM;
        }
        return shop == CompositeShop.TABLE && Moldable.takes(CustomPartItem.of(stack)) ? Work.MOLD : null;
    }

    /** What's in the way of doing that just now, or null. */
    @Nullable
    public Component wrong(ItemStack stack) {
        Work work = work(stack);
        if (work == null) {
            return Component.translatable("gui.reikocars.composite.nothing." + shop.getSerializedName());
        }
        Mold mold = Mold.of(stack);
        return switch (work) {
            case MOLD -> Moldable.wrong(stack);
            case LAYUP -> mold.pulls() <= 0 ? Component.translatable("gui.reikocars.composite.worn_out") : null;
            case TRIM -> {
                long left = mold.layup().left(level().getGameTime());
                yield left <= 0L ? null : Component.translatable("gui.reikocars.composite.still_wet", MoldItem.time(left));
            }
            case BAKE -> mold.layup().baked() ? Component.translatable("gui.reikocars.composite.baked_already")
                    : mold.layup().left(level().getGameTime()) <= 0L ? Component.translatable("gui.reikocars.composite.hard_already") : null;
        };
    }

    /** Where in the player's inventory there's something to work on here: those that are ready come first, molds before parts. */
    public List<Integer> things() {
        List<List<Integer>> all = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        for (int i = 0; i < inventory.items.size(); i++) {
            ItemStack stack = inventory.items.get(i);
            Work work = work(stack);
            if (work != null) {
                all.get(wrong(stack) != null ? 2 : work == Work.MOLD ? 1 : 0).add(i);
            }
        }
        return all.stream().flatMap(List::stream).toList();
    }

    /** What it takes to do {@code work} with {@code stack}, laid up as {@code plan}. */
    public static List<SizedIngredient> materials(@Nullable Work work, ItemStack stack, Composite plan, @Nullable DyeColor gel) {
        if (work == Work.MOLD) {
            return Composite.tooling(CustomPartItem.of(stack));
        }
        if (work != Work.LAYUP) {
            return List.of();
        }
        List<SizedIngredient> out = plan.materials(Mold.of(stack).part());
        if (gel != null) {
            Composite.add(out, SizedIngredient.of(DyeItem.byColor(gel), 1));
        }
        return out;
    }

    public boolean canPay(List<SizedIngredient> materials) {
        return inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, materials, 1, false);
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** The game there is to it. */
    public static HandJob job(Work work, ItemStack stack, Composite plan) {
        Mold mold = Mold.of(stack);
        return switch (work) {
            case MOLD -> new Rolling(Bed.of(CustomPartItem.of(stack), CustomPartItem.fitted(stack, 0).shape()), 3, Weave.CHOPPED);
            case LAYUP -> new Rolling(mold.bed(), plan.layers(), plan.weave());
            case TRIM -> new Trimming(mold.bed());
            case BAKE -> new Baking(mold.layup().composite().fiber());
        };
    }

    // ---- doing it ----

    /** Does what the player did at the screen. */
    public void act(ServerPlayer player, CompositePayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case CompositePayload.START -> start(action.slot(), action.plan(), action.gel().orElse(null), action.signed());
            case CompositePayload.USED -> used |= work != null;
            case CompositePayload.DONE -> done(action.trace());
            case CompositePayload.STOP -> stop();
            case CompositePayload.SAND -> sand(action.slot());
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on what's in {@code slot}: only what's drawn up of {@code plan} counts, and that only for laying up. */
    public boolean start(int slot, Composite plan, @Nullable DyeColor gel, boolean signed) {
        ItemStack stack = carried(slot);
        Work next = work(stack);
        Composite asked = plan.asPlan();
        if (work != null || next == null || wrong(stack) != null) {
            return false;
        }
        List<SizedIngredient> costs = materials(next, stack, asked, gel);
        if (!canPay(costs)) {
            return false;
        }
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(costs);
        // (Taking that may have moved things about, but never what's being worked on.)
        work = next;
        this.plan = asked;
        this.gel = gel;
        this.signed = signed;
        this.slot = slot;
        on = stack.copy();
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true, switch (next) {
            case MOLD -> stack.copyWithCount(1);
            case LAYUP -> Mold.of(stack).with(new Mold.Layup(asked, Optional.ofNullable(gel), 0L, false)).stack();
            default -> stack.copy();
        });
        level().playSound(null, pos, switch (next) {
            case MOLD, LAYUP -> SoundEvents.WOOL_PLACE;
            case TRIM -> SoundEvents.IRON_TRAPDOOR_OPEN;
            case BAKE -> SoundEvents.IRON_DOOR_CLOSE;
        }, SoundSource.BLOCKS, 0.7F, 0.9F);
        return true;
    }

    /** Takes what it costs out of the player's inventory, and says what that was. */
    private List<ItemStack> take(List<SizedIngredient> costs) {
        List<ItemStack> before = inventory.items.stream().map(ItemStack::copy).toList();
        PartRecipe.use(inventory.items, costs, 1, true);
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
        if (work != null && !used) {
            materials.forEach(inventory::placeItemBackInInventory);
        }
        forget();
    }

    private void forget() {
        work = null;
        on = ItemStack.EMPTY;
        materials = List.of();
        light(false, ItemStack.EMPTY);
    }

    /** It's finished, and {@code trace} is what was done: hands over what's come of it. */
    public void done(byte[] trace) {
        if (work == null || viewer == null) {
            return;
        }
        ItemStack stack = carried(slot);
        if (!ItemStack.isSameItemSameComponents(stack, on)) { // (it's been taken off them meanwhile)
            stop();
            return;
        }
        // It can't have been at it for longer than there's been time for. (By the clock: a slow server isn't their doing.)
        int most = (int) Math.min(HandJob.LONGEST, (net.minecraft.Util.getMillis() - since) * 21L / 1000L + SLACK);
        HandJob job = job(work, stack, plan);
        job.replay(trace, most);
        int score = job.score();
        Machinists machinists = Machinists.get(viewer.server);
        Mold mold = Mold.of(stack);
        switch (work) {
            case MOLD -> {
                inventory.placeItemBackInInventory(Mold.off(CustomPartItem.fitted(stack, 0), score).stack());
                CarAdvancements.award(viewer, "panel_mold");
            }
            case LAYUP -> inventory.items.set(slot, mold.with(new Mold.Layup(plan.withWork(score, 0, 0, mold.fine()), Optional.ofNullable(gel), level().getGameTime(), false)).stack());
            case BAKE -> {
                Composite wet = mold.layup().composite();
                // (The pressure gets some of the air out that rolling left in, too.)
                Composite baked = wet.withWork(Math.min(100, wet.wet() + (100 - wet.wet()) * score / 400), score, 0, wet.mold());
                inventory.items.set(slot, mold.with(new Mold.Layup(baked, mold.layup().gel(), mold.layup().since(), true)).stack());
                if (score >= 90) {
                    CarAdvancements.award(viewer, "autoclave");
                }
            }
            case TRIM -> pull(mold, score, machinists);
        }
        inventory.setChanged();
        Machinists.learned(viewer, score / 25.0);
        result.set(score + 1);
        made.set(made.get() + 1);
        refresh();
        level().playSound(null, pos, work == Work.TRIM ? ModSounds.PANEL_RELEASE.get() : score >= 60 ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F, score >= 60 ? 1.1F : 0.85F);
        forget();
    }

    /** What's in {@code mold} is out of it, and its edges have been cut. */
    private void pull(Mold mold, int score, Machinists machinists) {
        Composite hard = mold.layup().hardened();
        Composite done = hard.withWork(hard.wet(), hard.cure(), score, hard.mold());
        Workmanship level = WheelMenu.best(done.quality(), machinists.rank(viewer.getUUID()));
        Craft craft = signed ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", "");
        Fitted out = mold.cast(done, Mold.Layup.paint(done, mold.layup().gel().orElse(null))).withCraft(craft);
        ItemStack part = CustomPartItem.stack(out);
        part.onCraftedBy(viewer.level(), viewer, 1);
        Mold after = mold.used();
        inventory.items.set(slot, after.pulls() > 0 ? after.stack() : ItemStack.EMPTY);
        if (after.pulls() <= 0) {
            viewer.displayClientMessage(Component.translatable("gui.reikocars.composite.mold_gone"), false);
            level().playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.7F, 0.8F);
        }
        inventory.placeItemBackInInventory(part);
        CarAdvancements.award(viewer, done.fiber() == Fiber.GLASS ? "fiberglass_part" : "carbon_part");
        if (done.quality() >= 95) {
            CarAdvancements.award(viewer, "flawless_weave");
        }
    }

    /** Takes the paint off a part that has cloth in it, back to its weave: that's quick, and costs nothing. */
    public boolean sand(int slot) {
        ItemStack stack = carried(slot);
        if (shop != CompositeShop.TABLE || work != null || !Moldable.isPaintedOver(stack)) {
            return false;
        }
        CustomPartItem.barePaint(stack);
        inventory.setChanged();
        level().playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.4F, 1.5F);
        return true;
    }

    /** Has {@code ticks} more have gone by since it was started. (For game tests, which don't wait about.) */
    public void waited(int ticks) {
        since -= ticks * 50L;
    }

    // ---- the menu ----

    private Level level() {
        return inventory.player.level();
    }

    private void light(boolean lit, ItemStack shown) {
        if (level().getBlockState(pos).getBlock() instanceof CompositeShopBlock block) {
            block.light(level(), pos, lit);
            if (level().getBlockEntity(pos) instanceof LayupTableBlockEntity table) {
                table.show(shown);
            }
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (viewer != null && work != null) {
            stop();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return level().getBlockState(pos).getBlock() instanceof CompositeShopBlock block && block.shop == shop && stillValid(ContainerLevelAccess.create(level(), pos), player, block);
    }
}
