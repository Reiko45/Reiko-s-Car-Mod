package com.reiko.cars.construction;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.trailer.TrailerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The crane. Standing on its outriggers, its hook follows where the driver looks; the left button lowers it onto a
 * vehicle, or a block, and lifts it, and the right one sets it down there. A block keeps what's in it: a chest its
 * things, a furnace its fire. A vehicle on the hook rides the crane as a passenger, as a car does on a tow truck.
 */
public final class Crane extends Machine {
    /** Blocks the crane won't lift, though it could. */
    public static final TagKey<Block> CANT_LIFT = BlockTags.create(ReikoCars.id("crane_cant_lift"));
    private static final float[] PACE = {2.2F, 0.24F, 0.24F, 0.03F};
    /** The slings between the hook and the top of what it holds. */
    public static final double SLINGS = 0.9;
    public static final double BLOCK_SLINGS = 0.55;
    private static final double RANGE = 40.0;

    /** What's in the block on the hook, on the server. */
    @Nullable
    private CompoundTag inside;
    /** Where it's lowering the hook, once the driver's said to. */
    @Nullable
    private Vector3f lowering;
    @Nullable
    private CarEntity reachingFor;
    @Nullable
    private BlockPos reachingForBlock;

    Crane(CarEntity car) {
        super(car);
    }

    @Override
    protected Vector3f stowed() {
        return new Vector3f(0.0F, 4.45F, 2.55F);
    }

    @Override
    protected float[] pace() {
        return PACE;
    }

    /** How far it's set up: 1 is on its outriggers, with its boom raised. */
    @Override
    protected float curlTarget() {
        return working() ? 1.0F : 0.0F;
    }

    @Override
    public float cabSwing() {
        return swing;
    }

    @Override
    public double drawnWithin() {
        return 22.0;
    }

    @Override
    public boolean anchored() {
        return working() || curl > 0.02F;
    }

    // ---- what's on the hook ----

    /** The vehicle on the hook, if there's one. */
    @Nullable
    public CarEntity vehicle() {
        for (Entity passenger : car.getPassengers()) {
            if (passenger instanceof CarEntity hung) {
                return hung;
            }
        }
        return null;
    }

    /** The block on the hook, or air. */
    public BlockState block() {
        return car.machineLoadBlock();
    }

    @Override
    public boolean carrying() {
        return !block().isAir() || vehicle() != null;
    }

    @Override
    protected void showLoad() {
        // (what's on the hook is told as it's picked up and set down)
    }

    /** Where the hook is. */
    public Vec3 hook() {
        return inWorld(swing, reach, height);
    }

    @Override
    public Vec3 hangs(CarEntity hung) {
        return hook().subtract(0.0, SLINGS + hung.carType().height, 0.0);
    }

    private static double hangsBelow(CarEntity hung) {
        return SLINGS + hung.carType().height;
    }

    /** Whether the crane can lift {@code target}: another vehicle the driver may use, with nobody in it and nothing hitched to it. */
    public boolean lifts(CarEntity target, Player driver) {
        return target != car && target.isAlive() && !target.isPassenger() && target.getPassengers().isEmpty() && target.canBeUsedBy(driver)
                && (target.owner() == null || target.holdsKeyFor(driver) || !com.reiko.cars.garage.GarageDoors.garaged(target))
                && (target.machine() == null || !target.machine().anchored());
    }

    /** Whether the crane can lift the block at {@code pos}: one whole block, that isn't half of something bigger, nor too hard. */
    public static boolean liftsBlock(Level level, BlockPos pos, BlockState state, Player driver) {
        float hardness = state.getDestroySpeed(level, pos);
        if (!CarsConfig.get(CarsConfig.CRANE_LIFTS_BLOCKS) || state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty() || hardness < 0.0F
                || hardness > 60.0F || state.is(CANT_LIFT) || state.getPistonPushReaction() == PushReaction.DESTROY
                || state.getCollisionShape(level, pos).isEmpty()) {
            return false;
        }
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || state.hasProperty(BlockStateProperties.BED_PART)
                || state.hasProperty(BlockStateProperties.EXTENDED) && state.getValue(BlockStateProperties.EXTENDED)) {
            return false;
        }
        String mod = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
        if (state.hasBlockEntity() && (mod.equals(ReikoCars.MODID) || mod.equals("reikoeconomy"))) {
            return false; // shops, pumps and doors belong to someone, and to where they are
        }
        return !(level.getBlockEntity(pos) instanceof BaseContainerBlockEntity box) || box.canOpen(driver);
    }

    // ---- working it ----

    @Override
    protected boolean start(ServerPlayer driver) {
        if (!car.standingStill() || !car.onGround()) {
            tell(driver, Component.translatable("machine.reikocars.crane.stand_still"));
            return false;
        }
        return true;
    }

    @Override
    protected boolean stop(ServerPlayer driver) {
        if (carrying()) {
            tell(driver, Component.translatable("machine.reikocars.crane.still_loaded"));
            return false;
        }
        lowering = null;
        return true;
    }

    @Override
    protected void work(ServerLevel level, ServerPlayer driver) {
        if (!working()) {
            return;
        }
        if (curl < 0.98F) {
            // Still putting its outriggers out: the boom comes up over the front first.
            car.setArmTarget(new Vector3f(0.0F, 6.0F, 4.0F));
            return;
        }
        Aim aim = aim(driver, RANGE);
        if (carrying()) {
            setDown(level, driver, aim);
        } else {
            pickUp(level, driver, aim);
        }
        flag(DIGGING, lowering != null);
    }

    /** With nothing on it, the hook hangs over what the driver's looking at; the left button lowers it and hooks on. */
    private void pickUp(ServerLevel level, ServerPlayer driver, Aim aim) {
        if (!held(PRIMARY)) {
            lowering = null;
            reachingFor = null;
            reachingForBlock = null;
        }
        if (lowering == null) {
            CarEntity target = aim.vehicle();
            BlockPos block = aim.block();
            Vec3 top = target != null ? target.position().add(0.0, target.carType().height, 0.0)
                    : block != null ? Vec3.atBottomCenterOf(block).add(0.0, 1.0, 0.0) : aim.at();
            car.setArmTarget(armTo(top.add(0.0, 1.8, 0.0)));
            if (!clicked(PRIMARY)) {
                return;
            }
            if (target != null && !lifts(target, driver)) {
                tell(driver, Component.translatable(target.canBeUsedBy(driver) ? "machine.reikocars.crane.cant_lift_occupied" : "machine.reikocars.crane.cant_lift_locked",
                        target.getDisplayName()));
                return;
            }
            if (target == null && (block == null || !liftsBlock(level, block, level.getBlockState(block), driver))) {
                if (block != null) {
                    tell(driver, Component.translatable("machine.reikocars.crane.cant_lift", level.getBlockState(block).getBlock().getName()));
                }
                return;
            }
            Vec3 hold = top.add(0.0, target != null ? SLINGS : BLOCK_SLINGS, 0.0);
            Vector3f there = armTo(hold);
            if (inWorld(there.x, there.y, there.z).distanceTo(hold) > 0.6) {
                tell(driver, Component.translatable("machine.reikocars.out_of_reach"));
                return;
            }
            lowering = there;
            reachingFor = target;
            reachingForBlock = target == null ? block : null;
            winch(0.9F);
        }
        car.setArmTarget(lowering);
        if (!settled(0.12)) {
            return;
        }
        if (reachingFor != null) {
            if (lifts(reachingFor, driver)) {
                reachingFor.stopDead();
                if (reachingFor.startRiding(car, true)) {
                    hooked(level, driver, reachingFor.getDisplayName());
                }
            }
        } else if (reachingForBlock != null) {
            take(level, driver, reachingForBlock);
        }
        lowering = null;
        reachingFor = null;
        reachingForBlock = null;
    }

    /** The block it would pick up, or where the one on its hook would go. */
    @Nullable
    @Override
    public Target target(Player driver) {
        Aim at = aim(driver, RANGE);
        if (!working() || curl < 0.98F || at.block() == null || vehicle() != null) {
            return null;
        }
        BlockPos pos = at.block();
        boolean ready;
        if (carrying()) {
            pos = BlockPos.containing(spot(at, null));
            ready = car.level().getBlockState(pos).canBeReplaced();
        } else {
            ready = liftsBlock(car.level(), pos, car.level().getBlockState(pos), driver);
        }
        Vec3 hold = Vec3.atBottomCenterOf(pos).add(0.0, 1.0 + BLOCK_SLINGS, 0.0);
        Vector3f there = armTo(hold);
        return new Target(pos, Shapes.block(), ready && inWorld(there.x, there.y, there.z).distanceTo(hold) < 0.6);
    }

    /** Where what's on the hook goes down: what the driver's looking at, or in front of it if that's the side of something. */
    private static Vec3 spot(Aim aim, @Nullable CarEntity hung) {
        Vec3 spot = aim.at();
        if (aim.block() != null && aim.face().getAxis().isHorizontal()) {
            spot = spot.add(Vec3.atLowerCornerOf(aim.face().getNormal()).scale(hung != null ? hung.carType().width / 2.0 + 0.3 : 0.5));
        }
        if (hung == null) {
            BlockPos column = BlockPos.containing(spot);
            spot = new Vec3(column.getX() + 0.5, spot.y, column.getZ() + 0.5); // blocks go down square on the grid
        }
        return spot;
    }

    /** Takes the block at {@code pos} up off the ground, with what's in it. */
    private void take(ServerLevel level, ServerPlayer driver, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!liftsBlock(level, pos, state, driver) || !Earthworks.allowed(level, driver, pos, state)) {
            tell(driver, Component.translatable("machine.reikocars.crane.cant_lift", state.getBlock().getName()));
            return;
        }
        BlockEntity entity = level.getBlockEntity(pos);
        inside = entity == null ? null : entity.saveWithId(level.registryAccess());
        if (state.hasProperty(BlockStateProperties.CHEST_TYPE)) {
            state = state.setValue(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE); // one half of a double chest
        }
        // Gone before the block is, so it doesn't spill what's in it.
        level.removeBlockEntity(pos);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        car.setMachineLoad(1, state);
        hooked(level, driver, state.getBlock().getName());
    }

    private void hooked(ServerLevel level, ServerPlayer driver, Component what) {
        Vec3 at = hook();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1.2F, 0.7F);
        winch(1.1F);
        driver.displayClientMessage(Component.translatable("machine.reikocars.crane.hooked", what), true);
        com.reiko.cars.advancement.CarAdvancements.award(driver, "crane");
    }

    /** Loaded, what's on the hook hangs clear of where the driver's looking; the right button lowers it till it's down. */
    private void setDown(ServerLevel level, ServerPlayer driver, Aim aim) {
        CarEntity hung = vehicle();
        double below = hung != null ? hangsBelow(hung) : 1.0 + BLOCK_SLINGS;
        if (!held(SECONDARY)) {
            lowering = null;
        }
        if (lowering == null) {
            Vector3f over = armTo(spot(aim, hung).add(0.0, below + 1.6, 0.0));
            car.setArmTarget(over);
            if (!clicked(SECONDARY) && !(held(SECONDARY) && settled(0.3))) {
                return;
            }
            if (!settled(0.3)) {
                return; // on its way: it starts down when it's there
            }
            lowering = new Vector3f(over);
            winch(0.9F);
        }
        if (hung != null) {
            lowerVehicle(level, driver, hung);
        } else {
            lowerBlock(level, driver);
        }
    }

    private void lowerVehicle(ServerLevel level, ServerPlayer driver, CarEntity hung) {
        Vec3 at = hangs(hung);
        AABB box = hung.getType().getDimensions().makeBoundingBox(at);
        boolean clear = level.noBlockCollision(hung, box);
        if (clear && level.noBlockCollision(hung, box.move(0.0, -0.3, 0.0)) && at.y > level.getMinBuildHeight()) {
            car.setArmTarget(new Vector3f(lowering.x, lowering.y, height - 0.6F));
            return;
        }
        if (!clear) {
            tell(driver, Component.translatable("machine.reikocars.crane.no_room"));
            lowering = null;
            return;
        }
        hung.stopRiding();
        hung.stopDead();
        hung.moveTo(at.x, at.y, at.z, hung.getYRot(), 0.0F);
        unhooked(level, driver, hung.getDisplayName());
    }

    private void lowerBlock(ServerLevel level, ServerPlayer driver) {
        Vec3 bottom = hook().subtract(0.0, 1.0 + BLOCK_SLINGS, 0.0);
        BlockPos at = BlockPos.containing(bottom.x, bottom.y + 0.35, bottom.z);
        BlockPos under = at.below();
        boolean down = !level.getBlockState(under).canBeReplaced() || !level.getBlockState(at).canBeReplaced();
        if (!down && bottom.y > level.getMinBuildHeight()) {
            car.setArmTarget(new Vector3f(lowering.x, lowering.y, height - 0.6F));
            return;
        }
        if (bottom.y - at.getY() > 0.12 && level.getBlockState(at).canBeReplaced()) {
            car.setArmTarget(new Vector3f(lowering.x, lowering.y, height - (float) (bottom.y - at.getY())));
            return; // the last little bit
        }
        BlockState state = Block.updateFromNeighbourShapes(block(), level, at);
        BlockState there = level.getBlockState(at);
        if (state.isAir() || !there.canBeReplaced() || !state.canSurvive(level, at) || !level.isUnobstructed(state, at, CollisionContext.empty())
                || !Earthworks.allowed(level, driver, at, there)) {
            tell(driver, Component.translatable("machine.reikocars.crane.no_room"));
            lowering = null;
            return;
        }
        level.setBlock(at, state, Block.UPDATE_ALL);
        restore(level, at);
        level.playSound(null, at, state.getSoundType(level, at, car).getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.8F);
        Component name = state.getBlock().getName();
        inside = null;
        car.setMachineLoad(0, Blocks.AIR.defaultBlockState());
        unhooked(level, driver, name);
    }

    /** Puts back what was in the block. */
    private void restore(ServerLevel level, BlockPos at) {
        BlockEntity entity = level.getBlockEntity(at);
        if (inside != null && entity != null) {
            entity.loadWithComponents(inside, level.registryAccess());
            entity.setChanged();
            level.sendBlockUpdated(at, level.getBlockState(at), level.getBlockState(at), Block.UPDATE_ALL);
        }
    }

    private void unhooked(ServerLevel level, ServerPlayer driver, Component what) {
        lowering = null;
        Vec3 at = hook();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1.0F, 0.8F);
        car.setArmTarget(new Vector3f(swing, reach, height + 1.0F));
        driver.displayClientMessage(Component.translatable("machine.reikocars.crane.set_down", what), true);
    }

    private void winch(float pitch) {
        hydraulics(pitch);
    }

    // ---- saving ----

    @Override
    public void save(CompoundTag tag) {
        super.save(tag);
        if (!block().isAir()) {
            tag.put("Hook", NbtUtils.writeBlockState(block()));
            if (inside != null) {
                tag.put("Inside", inside);
            }
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        BlockState held = tag.contains("Hook") ? NbtUtils.readBlockState(car.level().holderLookup(Registries.BLOCK), tag.getCompound("Hook"))
                : Blocks.AIR.defaultBlockState();
        inside = tag.contains("Inside") ? tag.getCompound("Inside") : null;
        car.setMachineLoad(held.isAir() ? 0 : 1, held);
    }

    /** Broken up with a block on its hook: that falls, with what's in it. */
    @Override
    public void broken() {
        if (block().isAir() || !(car.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos at = BlockPos.containing(hook().subtract(0.0, 1.0 + BLOCK_SLINGS, 0.0));
        while (!level.getBlockState(at).canBeReplaced() && at.getY() < level.getMaxBuildHeight()) {
            at = at.above();
        }
        FallingBlockEntity falling = FallingBlockEntity.fall(level, at, block());
        falling.blockData = inside;
        inside = null;
        car.setMachineLoad(0, Blocks.AIR.defaultBlockState());
    }

    /** The boom, this frame. */
    public ArmGeometry.Crane boom(float partialTick) {
        return ArmGeometry.crane(reach(partialTick), height(partialTick), Mth.smoothstep(curl(partialTick)));
    }
}
