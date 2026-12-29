package com.reiko.cars.wheels;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Wheel Balancer. It spins the wheel that's on it, and says how far out it is and where; then the wheel's turned by hand until its light
 * side's at the top, and a weight's clipped on there. How close that is to right shows the next time it's spun.
 */
public final class BalancerBlockEntity extends WheelStandBlockEntity {
    /** How long it spins to measure, and how fast at the most, in degrees a tick. */
    private static final int MEASURES = 60;
    private static final float FAST = 42.0F;
    /** How much of the wheel's weights one item is, in grams. */
    public static final int CLIP = 20;
    /** How far a tap turns the wheel, in degrees, and holding on, up to how far each time. */
    private static final float TAP = 5.0F;
    private static final float FASTEST = 14.0F;

    /** A weight that's been clipped on: where, from the wheel's own mark, and how big. */
    public record Clip(float angle, int grams) {
    }

    private ItemStack wheel = ItemStack.EMPTY;
    /** Where its heavy side is, in degrees round from its own mark, and by how much. */
    private float heavy;
    private float grams;
    /** How far round the wheel's been turned, with its mark at the top when it's 0. */
    private float angle;
    /** The game time it was set spinning, or 0. */
    private long spun;
    /** Whether it's been measured since anything changed. */
    private boolean known;
    private final java.util.ArrayList<Clip> clips = new java.util.ArrayList<>();
    private int turns;

    // On the client.
    private float shown;
    private float shownBefore;
    private boolean shownOnce;
    public boolean humming;

    public BalancerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WHEEL_BALANCER.get(), pos, state);
    }

    public ItemStack wheel() {
        return wheel;
    }

    /** What it reads: how many grams, to the nearest five. */
    public int reading() {
        return Math.round(grams / Balance.STEP) * Balance.STEP;
    }

    public boolean isKnown() {
        return known;
    }

    public boolean isSpinning() {
        return spun != 0L;
    }

    public List<Clip> clips() {
        return clips;
    }

    /** How far the wheel's light side is from the top, -180 to 180: more than 0, and it's to the right of it. */
    public float off() {
        return Mth.wrapDegrees(heavy + 180.0F + angle);
    }

    /** As near the top as there's any use in. */
    public boolean isLinedUp() {
        return Math.abs(off()) <= TAP * 0.55F;
    }

    // ---- what's done to it ----

    @Override
    protected void used(Player player, ItemStack held, double side, boolean again) {
        if (player.isSecondaryUseActive() && held.isEmpty()) {
            if (!again && !wheel.isEmpty()) {
                off(player);
            }
            return;
        }
        if (wheel.isEmpty()) {
            if (again) {
                return;
            }
            if (Mounting.isWheel(held)) {
                put(held.copyWithCount(1));
                held.consume(1, player);
            } else {
                say(player, Component.translatable("wheels.reikocars.balancer.wants_wheel"));
            }
            return;
        }
        if (isSpinning() || !isFresh()) {
            return;
        }
        if (held.is(ModItems.WHEEL_WEIGHTS.get())) {
            if (!again) {
                clip(player, held);
            }
        } else if (!known || reading() <= Balance.GOOD) {
            if (!again) {
                spin();
            }
        } else {
            turns = again ? turns + 1 : 0;
            turn((side < 0.0 ? -1.0F : 1.0F) * Math.min(FASTEST, TAP + Math.max(0, turns - 3) * 1.5F));
        }
    }

    public void put(ItemStack stack) {
        wheel = stack;
        grams = Mounting.grams(stack);
        heavy = level == null ? 0.0F : level.random.nextFloat() * 360.0F;
        angle = level == null ? 0.0F : level.random.nextFloat() * 360.0F;
        known = false;
        spun = 0L;
        clips.clear();
        letGo();
        play(SoundEvents.CHAIN_PLACE, 0.9F, 0.9F);
        changed();
    }

    private void off(Player player) {
        give(player, takeAll().getFirst());
        letGo();
        play(SoundEvents.CHAIN_BREAK, 0.8F, 1.0F);
        changed();
    }

    @Override
    public List<ItemStack> takeAll() {
        if (wheel.isEmpty()) {
            return List.of();
        }
        ItemStack out = Mounting.withGrams(wheel, Math.round(grams));
        wheel = ItemStack.EMPTY;
        clips.clear();
        known = false;
        spun = 0L;
        return List.of(out);
    }

    /** Sets it spinning, to measure it. */
    public void spin() {
        spun = Math.max(1L, now());
        known = false;
        letGo();
        changed();
    }

    /** Turns it by hand. */
    public void turn(float by) {
        angle = Mth.wrapDegrees(angle + by);
        play(SoundEvents.CHAIN_STEP, 0.25F, 1.4F);
        changed();
    }

    /** Clips a weight on at the top: as heavy as it reads, if there's enough of them in {@code held}. */
    public void clip(Player player, ItemStack held) {
        if (!known) {
            say(player, Component.translatable("wheels.reikocars.balancer.spin_first"));
            return;
        }
        int wants = reading();
        if (wants <= Balance.GOOD) {
            say(player, Component.translatable("wheels.reikocars.balancer.good"));
            return;
        }
        int clipped = player.hasInfiniteMaterials() ? wants : Math.min(wants, held.getCount() * CLIP);
        held.consume(Mth.ceil((float) clipped / CLIP), player);
        float at = Mth.wrapDegrees(-angle);
        clips.add(new Clip(at, clipped));
        // The two of them together: a heavy side, and what's been put opposite it.
        double h = Math.toRadians(heavy);
        double w = Math.toRadians(at);
        double x = grams * Math.sin(h) + clipped * Math.sin(w);
        double y = grams * Math.cos(h) + clipped * Math.cos(w);
        grams = (float) Math.min(Balance.WORST, Math.hypot(x, y));
        heavy = (float) Math.toDegrees(Math.atan2(x, y));
        known = false;
        letGo();
        play(ModSounds.WEIGHT_CLIP.get(), 0.9F, 1.0F);
        changed();
    }

    // ---- as time goes by ----

    @Override
    protected void serverTick() {
        if (isSpinning() && now() - spun >= MEASURES) {
            spun = 0L;
            known = true;
            // It stops where it likes: a whole number of taps from where its light side's at the top.
            angle = Mth.wrapDegrees(180.0F - heavy + TAP * (4 + level.random.nextInt((int) (360.0F / TAP) - 8)));
            boolean good = reading() <= Balance.GOOD;
            play(good ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_BIT.value(), 0.6F, good ? 1.5F : 0.8F);
            if (good && !clips.isEmpty() && holder instanceof ServerPlayer player) {
                CarAdvancements.award(player, "balanced_wheel");
            }
            changed();
        }
    }

    @Override
    protected void clientTick() {
        shownBefore = shown;
        if (isSpinning()) {
            float ticks = now() - spun;
            shown += FAST * Math.min(1.0F, ticks / 14.0F) * Mth.clamp((MEASURES - ticks) / 16.0F, 0.15F, 1.0F);
            if (!humming) {
                com.reiko.cars.client.wheels.WheelSound.start(this);
            }
        } else {
            float to = Mth.wrapDegrees(angle - shown);
            shown += shownOnce ? Math.abs(to) < 0.05F ? to : to * 0.4F : to;
            shownOnce = true;
        }
        if (Math.abs(shown) > 3600.0F) {
            shownBefore -= 3600.0F * Math.signum(shown);
            shown -= 3600.0F * Math.signum(shown);
        }
    }

    /** How far round the wheel is, in degrees, clockwise from the front. */
    public float angle(float partialTick) {
        return Mth.lerp(partialTick, shownBefore, shown);
    }

    // ---- saving ----

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (wheel.isEmpty()) {
            return;
        }
        tag.put("Wheel", wheel.save(registries));
        tag.putFloat("Heavy", heavy);
        tag.putFloat("Grams", grams);
        tag.putFloat("Angle", angle);
        tag.putLong("Spun", spun);
        tag.putBoolean("Known", known);
        ListTag list = new ListTag();
        for (Clip clip : clips) {
            CompoundTag each = new CompoundTag();
            each.putFloat("At", clip.angle);
            each.putInt("Grams", clip.grams);
            list.add(each);
        }
        tag.put("Clips", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        wheel = tag.contains("Wheel") ? ItemStack.parseOptional(registries, tag.getCompound("Wheel")) : ItemStack.EMPTY;
        heavy = tag.getFloat("Heavy");
        grams = tag.getFloat("Grams");
        angle = tag.getFloat("Angle");
        spun = tag.getLong("Spun");
        known = tag.getBoolean("Known");
        clips.clear();
        for (Tag each : tag.getList("Clips", Tag.TAG_COMPOUND)) {
            clips.add(new Clip(((CompoundTag) each).getFloat("At"), ((CompoundTag) each).getInt("Grams")));
        }
    }
}
