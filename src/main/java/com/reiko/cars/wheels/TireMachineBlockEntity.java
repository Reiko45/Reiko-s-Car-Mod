package com.reiko.cars.wheels;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A Tire Machine. A rim's clamped to its table and a tire's laid on that; then, with use held, the table turns and works both the tire's
 * beads over the edge, and after that there's air to put in it, till both have popped out against the rim. The same goes the other way.
 */
public final class TireMachineBlockEntity extends WheelStandBlockEntity {
    /** How it stands: nothing on it, a rim, a tire lying on the rim, a tire that's on but has no air in it, or a wheel. */
    public enum Stage {
        EMPTY, RIM, LOOSE, SEATING, WHEEL
    }

    /** How long it takes to work both beads over, or off, in ticks. */
    public static final int OVER = 70;
    /** How much air it gets in a tick, and how fast it runs out when there's too much, in psi. */
    private static final float FILLS = 0.32F;
    private static final float BLEEDS = 0.12F;
    /** Where it ought to be, and where a tire's had enough. */
    public static final float LOW = 32.0F;
    public static final float HIGH = 38.0F;
    public static final float BURSTS = 52.0F;
    /** What's left of a tire that's burst, against what there was. */
    private static final float TORN = 0.6F;

    private Stage stage = Stage.EMPTY;
    private ItemStack rim = ItemStack.EMPTY;
    private ItemStack tire = ItemStack.EMPTY;
    /** How far a job's got, 0 to 1; and how much air there is in it. */
    private float work;
    private float psi;
    /** What each bead pops out at, and how many have. */
    private final float[] pops = new float[2];
    private int popped;
    private boolean turning;
    /** Whether there's air going in. */
    private boolean filling;

    // On the client: how far round the table's got, in degrees, and what's shown of the rest.
    private float spin;
    private float spinBefore;
    private float shownWork;
    private float shownWorkBefore;
    private float shownPsi;
    private float shownPsiBefore;
    public boolean humming;

    public TireMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TIRE_MACHINE.get(), pos, state);
    }

    public Stage stage() {
        return stage;
    }

    /** The rim that's on it, or the wheel. */
    public ItemStack rim() {
        return rim;
    }

    public ItemStack tire() {
        return tire;
    }

    public int popped() {
        return popped;
    }

    public boolean isTurning() {
        return turning;
    }

    public float psi() {
        return psi;
    }

    public boolean isBeingFilled() {
        return filling;
    }

    // ---- what's done to it ----

    @Override
    protected void used(Player player, ItemStack held, double side, boolean again) {
        CustomPart part = CustomPartItem.of(held);
        if (player.isSecondaryUseActive() && held.isEmpty()) {
            if (!again) {
                off(player);
            }
            return;
        }
        switch (stage) {
            case EMPTY -> {
                if (again) {
                    return;
                }
                if (part == null || part.kind() != PartKind.RIM || !Mounting.isRound(part)) {
                    say(player, Component.translatable("wheels.reikocars.machine.wants_rim"));
                } else {
                    rim = held.copyWithCount(1);
                    held.consume(1, player);
                    stage = Mounting.isWheel(rim) ? Stage.WHEEL : Stage.RIM;
                    psi = stage == Stage.WHEEL ? 35.0F : 0.0F;
                    popped = stage == Stage.WHEEL ? 2 : 0;
                    work = 0.0F;
                    letGo();
                    play(SoundEvents.CHAIN_PLACE, 0.9F, 0.8F);
                    changed();
                }
            }
            case RIM -> {
                if (again) {
                    return;
                }
                CustomPart on = CustomPartItem.of(rim);
                if (part == null || part.kind() != PartKind.TIRE) {
                    say(player, Component.translatable("wheels.reikocars.machine.wants_tire"));
                } else if (on != null && Mounting.refusal(on, part) instanceof Component no) {
                    say(player, no);
                } else {
                    lay(held);
                    held.consume(1, player);
                }
            }
            default -> {
            }
        }
    }

    /** Lays {@code stack}'s tire on the rim. */
    public void lay(ItemStack stack) {
        tire = stack.copyWithCount(1);
        stage = Stage.LOOSE;
        work = 0.0F;
        letGo();
        play(SoundEvents.WOOL_PLACE, 1.0F, 0.7F);
        changed();
    }

    /** Whatever comes off first goes to {@code player}. */
    private void off(Player player) {
        switch (stage) {
            case LOOSE -> {
                give(player, tire);
                tire = ItemStack.EMPTY;
                stage = Stage.RIM;
            }
            case SEATING -> say(player, Component.translatable("wheels.reikocars.machine.finish"));
            case RIM, WHEEL -> {
                give(player, rim);
                rim = ItemStack.EMPTY;
                stage = Stage.EMPTY;
            }
            default -> {
                return;
            }
        }
        work = 0.0F;
        letGo();
        if (stage != Stage.SEATING) {
            play(SoundEvents.CHAIN_BREAK, 0.8F, 0.9F);
        }
        changed();
    }

    @Override
    public List<ItemStack> takeAll() {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : List.of(rim, tire)) {
            if (!stack.isEmpty()) {
                out.add(stack);
            }
        }
        rim = ItemStack.EMPTY;
        tire = ItemStack.EMPTY;
        stage = Stage.EMPTY;
        return out;
    }

    // ---- as time goes by ----

    @Override
    protected void serverTick() {
        boolean held = isHeld() && (stage == Stage.LOOSE || stage == Stage.SEATING || stage == Stage.WHEEL);
        boolean wasTurning = turning;
        turning = held && stage != Stage.SEATING;
        boolean wasFilling = filling;
        filling = held && stage == Stage.SEATING;
        switch (stage) {
            case LOOSE -> {
                if (held) {
                    float before = work;
                    work = Math.min(1.0F, work + 1.0F / OVER);
                    if (before < 0.5F && work >= 0.5F) {
                        play(ModSounds.TIRE_BEAD.get(), 0.5F, 0.8F);
                    }
                    if (work >= 1.0F) {
                        over();
                    }
                }
            }
            case SEATING -> air(held);
            case WHEEL -> {
                if (held) {
                    // Out with the air, and then off it comes.
                    if (psi > 0.0F) {
                        if (psi > 34.0F) {
                            play(ModSounds.TIRE_HISS.get(), 0.7F, 1.0F);
                        }
                        psi = Math.max(0.0F, psi - 1.6F);
                    } else {
                        work = Math.min(1.0F, work + 1.0F / OVER);
                        if (work >= 1.0F) {
                            apart();
                        }
                    }
                } else if (work > 0.0F || psi < 35.0F) {
                    work = 0.0F;
                    psi = Math.min(35.0F, psi + 1.0F);
                }
            }
            default -> {
            }
        }
        if (held && now() % 2 == 0 || turning != wasTurning || filling != wasFilling || stage == Stage.WHEEL && !held && psi < 35.0F || stage == Stage.SEATING && !held && psi > HIGH) {
            changed();
        }
    }

    /** Both beads are over. */
    private void over() {
        stage = Stage.SEATING;
        work = 0.0F;
        psi = 0.0F;
        popped = 0;
        pops[0] = Mth.nextFloat(level.random, 13.0F, 21.0F);
        pops[1] = Mth.nextFloat(level.random, 22.0F, 30.0F);
        letGo();
        play(ModSounds.TIRE_BEAD.get(), 0.5F, 0.7F);
        changed();
    }

    /** Puts air in it, or lets out what's too much. */
    private void air(boolean held) {
        if (held) {
            float before = psi;
            psi += FILLS;
            for (int i = popped; i < 2; i++) {
                if (psi >= pops[i]) {
                    popped = i + 1;
                    play(ModSounds.TIRE_BEAD.get(), 1.0F, i == 0 ? 1.0F : 1.1F);
                }
            }
            if ((int) (before / 3.0F) != (int) (psi / 3.0F)) {
                play(ModSounds.TIRE_AIR.get(), 0.4F, 0.9F + psi * 0.008F);
            }
            if (psi >= BURSTS) {
                burst();
            }
        } else if (psi > HIGH) {
            psi = Math.max(HIGH, psi - BLEEDS);
        } else if (psi >= LOW && popped == 2) {
            finish();
        }
    }

    /** It's on. How far out of balance it's come is chance, and how true the two of them were made. */
    private void finish() {
        int grams = Balance.fresh(level.random, CustomPartItem.craft(rim).level(), CustomPartItem.craft(tire).level());
        rim = Mounting.wheel(rim, tire, grams);
        tire = ItemStack.EMPTY;
        stage = Stage.WHEEL;
        psi = 35.0F;
        work = 0.0F;
        letGo();
        play(SoundEvents.NOTE_BLOCK_BELL.value(), 0.6F, 1.2F);
        if (holder instanceof ServerPlayer player) {
            CarAdvancements.award(player, "mounted_tire");
        }
        changed();
    }

    /** The tire's off again: it's handed over, and the rim stays. */
    private void apart() {
        ItemStack off = Mounting.tireOf(rim);
        rim = Mounting.rim(rim);
        stage = Stage.RIM;
        work = 0.0F;
        psi = 0.0F;
        letGo();
        play(ModSounds.TIRE_BEAD.get(), 0.8F, 0.7F);
        if (holder != null) {
            give(holder, off);
        } else {
            net.minecraft.world.level.block.Block.popResource(level, worldPosition.above(), off);
        }
        changed();
    }

    /** Too much air: it lets go with a bang. */
    private void burst() {
        ItemStack torn = tire.copy();
        torn.set(ModDataComponents.PART_CONDITION.get(), Math.max(0.05F, Math.round(tire.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F) * TORN * 100.0F) / 100.0F));
        tire = ItemStack.EMPTY;
        stage = Stage.RIM;
        psi = 0.0F;
        popped = 0;
        letGo();
        play(ModSounds.TIRE_BURST.get(), 1.2F, 1.0F);
        net.minecraft.world.level.block.Block.popResource(level, worldPosition.above(), torn);
        if (level instanceof ServerLevel server) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 14, 0.3, 0.1, 0.3, 0.08);
        }
        if (holder != null) {
            Vec3 away = holder.position().subtract(Vec3.atBottomCenterOf(worldPosition)).multiply(1.0, 0.0, 1.0).normalize();
            holder.push(away.x * 0.5, 0.25, away.z * 0.5);
            holder.hurtMarked = true;
            say(holder, Component.translatable("wheels.reikocars.machine.burst"));
        }
        changed();
    }

    @Override
    protected void clientTick() {
        spinBefore = spin;
        if (turning) {
            spin += 7.0F;
        }
        if (spin >= 360.0F) {
            spin -= 360.0F;
            spinBefore -= 360.0F;
        }
        shownWorkBefore = shownWork;
        shownWork = Math.abs(work - shownWork) > 0.3F ? work : Mth.lerp(0.5F, shownWork, work);
        shownPsiBefore = shownPsi;
        shownPsi = Math.abs(psi - shownPsi) > 12.0F ? psi : Mth.lerp(0.5F, shownPsi, psi);
        if (turning && !humming) {
            com.reiko.cars.client.wheels.WheelSound.start(this);
        }
    }

    public float spin(float partialTick) {
        return Mth.lerp(partialTick, spinBefore, spin);
    }

    public float work(float partialTick) {
        return Mth.lerp(partialTick, shownWorkBefore, shownWork);
    }

    public float psi(float partialTick) {
        return Mth.lerp(partialTick, shownPsiBefore, shownPsi);
    }

    // ---- saving ----

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("Stage", stage.name());
        if (!rim.isEmpty()) {
            tag.put("Rim", rim.save(registries));
        }
        if (!tire.isEmpty()) {
            tag.put("Tire", tire.save(registries));
        }
        tag.putFloat("Work", work);
        tag.putFloat("Psi", psi);
        tag.putFloat("Pop1", pops[0]);
        tag.putFloat("Pop2", pops[1]);
        tag.putInt("Popped", popped);
        tag.putBoolean("Turning", turning);
        tag.putBoolean("Filling", filling);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        rim = tag.contains("Rim") ? ItemStack.parseOptional(registries, tag.getCompound("Rim")) : ItemStack.EMPTY;
        tire = tag.contains("Tire") ? ItemStack.parseOptional(registries, tag.getCompound("Tire")) : ItemStack.EMPTY;
        work = tag.getFloat("Work");
        psi = tag.getFloat("Psi");
        pops[0] = tag.getFloat("Pop1");
        pops[1] = tag.getFloat("Pop2");
        popped = tag.getInt("Popped");
        turning = tag.getBoolean("Turning");
        filling = tag.getBoolean("Filling");
        try {
            stage = Stage.valueOf(tag.getString("Stage"));
        } catch (IllegalArgumentException e) {
            stage = Stage.EMPTY;
        }
        if (rim.isEmpty()) {
            stage = Stage.EMPTY;
        } else if (stage == Stage.EMPTY || tire.isEmpty() && (stage == Stage.LOOSE || stage == Stage.SEATING)) {
            stage = Mounting.isWheel(rim) ? Stage.WHEEL : Stage.RIM;
        }
    }
}
