package com.reiko.cars.custom;

import com.reiko.cars.custom.PartPicker.Spot;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Something that parts go on by hand: a custom car, or an engine on its stand. The rules for both are {@link Assembly}'s. */
public interface Workpiece {
    /** What's on it, or in it. */
    Build build();

    void setBuild(Build build);

    /** Where everything on it is. */
    Layout layout();

    /** Where it stands. */
    Spot spot();

    /** How far up from where it's made what moves of what's in {@code slot} is right now, in the model's pixels: a plow that isn't at work. */
    default float raised(PartSlot slot) {
        return 0.0F;
    }

    /** How far open its doors, its top and the rest of what opens on it are. */
    default Leaf.Openings openings() {
        return Leaf.Openings.SHUT;
    }

    Level workLevel();

    /** Whether it's gone, and there's nothing to work on any more. */
    boolean isGone();

    /** Whether {@code player} is near enough to work on it. */
    boolean isInReach(Player player);

    /** Why {@code player} may not work on it right now, or null if they may. */
    @Nullable
    Component mayNot(Player player);

    /** Why {@code fitted} can't go in {@code slot}, or null if it can. */
    @Nullable
    Component refusal(PartSlot slot, Fitted fitted);

    /**
     * Which slot {@code part} goes in, for someone at {@code from} looking along {@code way} (in the model's pixels); null if there's
     * nowhere on this for one.
     */
    @Nullable
    PartSlot slotFor(CustomPart part, Vec3 from, Vec3 way);

    /** Why what's in {@code slot} can't come off, or null if it can. */
    @Nullable
    Component stuck(PartSlot slot);

    /** Brings what a part has in it, or how worn it is, from {@code stack} now that it's gone in {@code slot}. */
    void settle(PartSlot slot, ItemStack stack);

    /** Takes what's in {@code slot} off, as items. */
    List<ItemStack> takeOff(PartSlot slot);

    /** The paint on what it's all built on: a car's frame, or an engine's block. */
    int baseColor();

    void setBaseColor(int color);

    /** How rusty what's in {@code slot} is (see {@link Rust}), or what it's all built on if that's null. */
    int rust(@Nullable PartSlot slot);

    /** How many of its parts are rusty or grimy, what it's built on among them. */
    int rustLeft();

    /** Why a brush can't get at what's in {@code slot}, or null if it can. */
    @Nullable
    Component hidden(@Nullable PartSlot slot);

    /** One stroke of a wire brush on what's in {@code slot}, or on what it's all built on. Enough of them take off a level of rust: true if that did. */
    boolean brush(@Nullable PartSlot slot, boolean atOnce);

    /** What's still between it and working. */
    List<BuildStats.Problem> problems();

    /** What it's called. */
    Component workName();

    /** What {@code slot} is called on it. */
    default Component slotName(PartSlot slot) {
        return slot.displayName();
    }

    /** The middle of what's in {@code slot}, in the world; or its own middle, if there's nothing there. */
    default Vec3 partPosition(PartSlot slot) {
        CustomPart part = build().part(slot);
        float[] middle = part == null ? null : layout().middle(slot, part);
        return middle == null ? middle() : spot().toWorld(middle);
    }

    /** Its own middle. */
    Vec3 middle();

    /**
     * Why {@code player} can't get at {@code slot} the way things are, whatever's in it, or null if they can: under a shut hood, say, or a
     * car's wheels with the car standing on them. {@code moves} is whether a part's to go on or come off, not only have its bolts turned.
     */
    @Nullable
    default Component outOfReach(Player player, PartSlot slot, boolean moves) {
        return null;
    }

    /** How many bolts one go with a wrench turns. */
    default int turns() {
        return 1;
    }

    /** Why an engine can't be swung in or out of it right now, whatever's bolted to what; or null if it can: a hood that's shut. */
    @Nullable
    default Component closed() {
        return null;
    }

    /** Told on the server when somebody puts some work into it (taking things off it doesn't count). */
    default void claim(Player player) {
    }

    /** Told on the server when somebody's done up the last of a part's bolts. */
    default void worked(Player player) {
    }
}
