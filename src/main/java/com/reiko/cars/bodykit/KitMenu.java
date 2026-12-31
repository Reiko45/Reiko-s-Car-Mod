package com.reiko.cars.bodykit;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.network.KitMakingPayload;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.registry.ModSounds;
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
 * The Body Kit Bench's menu. There's nothing to put in it: what's drawn up on the screen is made out of what the player's carrying. While they're at it the materials
 * are here; how it came out is worked out from what they did (see {@link KitWork}).
 */
public final class KitMenu extends AbstractContainerMenu {
    /** How many more steps than there's been time for somebody can have done: the word to start may have been slow to come. */
    private static final int SLACK = 40;
    /** The same, for how long the rivet gun was held, in milliseconds. */
    private static final int SLACK_MILLIS = 1500;
    /** For those who can't have enough of them; and as much downforce as it takes for people to talk about it. */
    private static final int MANY_LAMPS = 6;
    private static final float GLUED = 0.09F;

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
    private KitDesign design;
    private boolean signed;
    private boolean used;
    private long since;
    private List<ItemStack> materials = List.of();

    /** The client's copy. */
    public KitMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), null, buf.readUtf());
    }

    private KitMenu(int id, Inventory inventory, BlockPos pos, @Nullable ServerPlayer viewer, String shopName) {
        super(ModMenus.BODY_KIT_BENCH.get(), id);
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

    public static KitMenu create(int id, ServerPlayer player, BlockPos pos) {
        return new KitMenu(id, player.getInventory(), pos, player, Machinists.get(player.server).shop(player.getUUID()));
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> create(id, player, pos), Component.translatable("container.reikocars.body_kit_bench")), buf -> {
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

    public boolean canMake(KitDesign design) {
        return design.isWhole() && (inventory.player.hasInfiniteMaterials() || PartRecipe.use(inventory.items, design.materials(), 1, false));
    }

    /** How many the player's carrying of what {@code material} takes. */
    public int carried(SizedIngredient material) {
        return inventory.items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
    }

    /** Takes what {@code design} is made of out of the player's inventory, and says what that was. */
    private List<ItemStack> take(KitDesign design) {
        List<ItemStack> before = inventory.items.stream().map(ItemStack::copy).toList();
        PartRecipe.use(inventory.items, design.materials(), 1, true);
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
    public void act(ServerPlayer player, KitMakingPayload action) {
        if (player != viewer || !stillValid(player)) {
            return;
        }
        switch (action.action()) {
            case KitMakingPayload.START -> {
                KitDesign asked = KitDesign.of(action.design());
                if (asked != null) {
                    start(asked, action.signed());
                }
            }
            case KitMakingPayload.USED -> used |= design != null;
            case KitMakingPayload.DONE -> done(action.trace(), action.rivets());
            case KitMakingPayload.STOP -> stop();
            default -> {
            }
        }
        broadcastChanges();
    }

    /** Starts on {@code design}. */
    public boolean start(KitDesign design, boolean signed) {
        if (this.design != null || !canMake(design)) {
            return false;
        }
        materials = inventory.player.hasInfiniteMaterials() ? List.of() : take(design);
        this.design = design;
        this.signed = signed;
        used = false;
        since = net.minecraft.Util.getMillis();
        light(true);
        level().playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.6F, 0.9F);
        return true;
    }

    /** Leaves off. If nothing's been done to it yet, what it's made of is given back. */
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

    /** It's finished: {@code trace} is how it was cut out, and {@code rivets} how long each of those was held for. Hands over what's come out. */
    public void done(byte[] trace, byte[] rivets) {
        if (design == null || viewer == null) {
            return;
        }
        // It can't have been at it for longer than there's been time for. (By the clock: a slow server isn't their doing.)
        long gone = net.minecraft.Util.getMillis() - since;
        int most = (int) Math.min(Tracing.LONGEST + Tracing.LEAD * 4, gone * 21L / 1000L + SLACK);
        Tracing cut = KitWork.cutting(design).after(trace, most);
        Rivets riveted = new Rivets(design).after(rivets, gone + SLACK_MILLIS);
        int score = KitWork.score(cut, riveted);
        Machinists machinists = Machinists.get(viewer.server);
        Workmanship level = WheelMenu.best(score, machinists.rank(viewer.getUUID()));
        Craft craft = signed ? new Craft(level, viewer.getGameProfile().getName(), machinists.shop(viewer.getUUID())) : new Craft(level, "", "");
        ItemStack out = CustomPartItem.withCraft(CustomPartItem.fresh(CustomParts.get(design.part()).with(design)), craft);
        CarAdvancements.award(viewer, "own_body_kit");
        if (riveted.isPerfect()) {
            CarAdvancements.award(viewer, "perfect_rivets");
        }
        if (design.count(KitThing.Kind.LAMP) + design.count(KitThing.Kind.BLOCK) >= MANY_LAMPS) {
            CarAdvancements.award(viewer, "many_lamps");
        }
        if (design.what == KitDesign.What.SPOILER && design.sums().press >= GLUED) {
            CarAdvancements.award(viewer, "glued_down");
        }
        machinists.practice(viewer.getUUID(), score / 15.0);
        out.onCraftedBy(viewer.level(), viewer, 1);
        inventory.placeItemBackInInventory(out);
        result.set(score + 1);
        made.set(made.get() + 1);
        refresh();
        level().playSound(null, pos, ModSounds.KIT_DONE.get(), SoundSource.BLOCKS, 0.9F, score >= 60 ? 1.0F : 0.8F);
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
        if (level().getBlockState(pos).getBlock() instanceof KitBenchBlock block) {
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
        return level().getBlockState(pos).getBlock() instanceof KitBenchBlock block && stillValid(ContainerLevelAccess.create(level(), pos), player, block);
    }
}
