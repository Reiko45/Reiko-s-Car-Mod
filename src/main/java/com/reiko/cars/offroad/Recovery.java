package com.reiko.cars.offroad;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What somebody standing by a car does for it off the road: digs it out, puts boards under its wheels, and sees to the air in its tires. */
public final class Recovery {
    /** How much of the right amount of air goes out through a valve, and in from a foot pump, at a time. */
    private static final float LET_OUT = -0.05F;
    private static final float PUMPED = 0.04F;
    /** How deep it has to be for there to be anything to dig. */
    private static final float WORTH_DIGGING = 0.03F;

    private Recovery() {
    }

    /** {@code player} using what's in their {@code hand} on {@code car}: PASS if that's nothing to do with any of this. */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = car.level().isClientSide;
        if (car.hasPassenger(player) || car.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (held.is(ModItems.TIRE_GAUGE.get()) || held.is(ModItems.FOOT_PUMP.get())) {
            if (!client) {
                tires(car, player, held);
            }
            player.swing(hand);
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(ModItems.TIRE_PYROMETER.get())) {
            return com.reiko.cars.setup.PyrometerItem.useOn(car, player, hand);
        }
        if (held.is(ModItems.TRACTION_BOARD.get())) {
            if (!client) {
                board(car, player, held);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(ItemTags.SHOVELS) && car.sunk() > WORTH_DIGGING) {
            if (player.getCooldowns().isOnCooldown(held.getItem())) {
                return InteractionResult.CONSUME;
            }
            if (car.level() instanceof ServerLevel level) {
                car.footing().dig();
                held.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                BlockState ground = level.getBlockState(car.getOnPos());
                Vec3 at = car.position().add(player.position().subtract(car.position()).normalize().scale(car.carType().width * 0.6));
                if (!ground.isAir()) {
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, car.getY() + 0.2, at.z, 14, 0.3, 0.1, 0.3, 0.05);
                }
                player.displayClientMessage(car.sunk() > WORTH_DIGGING ? Component.translatable("offroad.reikocars.dug", Math.round(car.dug() * 100.0F))
                        : Component.translatable("offroad.reikocars.dug_out"), true);
            }
            player.getCooldowns().addCooldown(held.getItem(), 12);
            player.swing(hand);
            return InteractionResult.sidedSuccess(client);
        }
        return InteractionResult.PASS;
    }

    // ---- air ----

    private static void tires(CarEntity car, Player player, ItemStack held) {
        if (!TirePressure.has(car)) {
            player.displayClientMessage(Component.translatable("offroad.reikocars.no_tires"), true);
            return;
        }
        boolean pump = held.is(ModItems.FOOT_PUMP.get());
        boolean works = pump || player.isSecondaryUseActive();
        if (works && !car.canBeUsedBy(player)) {
            player.displayClientMessage(Component.translatable("car.reikocars.not_yours", car.ownerName()), true);
            return;
        }
        if (works) {
            car.footing().air(pump ? PUMPED : LET_OUT);
        }
        player.displayClientMessage(reading(car), true);
    }

    /** "Tires: 18 of 32 psi", and what that's good for. */
    public static Component reading(CarEntity car) {
        float pressure = car.tirePressure();
        String good = pressure <= 0.02F ? "flat" : pressure < TirePressure.SLIPS_OFF && !TirePressure.isBolted(car) ? "very_low" : pressure < TirePressure.LOW ? "low" : pressure <= 1.05F ? "right" : "hard";
        return Component.translatable("offroad.reikocars.reading", TirePressure.describe(car), TirePressure.standard(car), Component.translatable("offroad.reikocars.reading." + good));
    }

    // ---- boards ----

    /** Pushes a board in under whichever of its driven wheels hasn't got one. */
    private static void board(CarEntity car, Player player, ItemStack held) {
        Drivetrain drive = car.drivetrain();
        Tread tread = Tread.of(car);
        int laid = 0;
        for (int wheel : new int[] {2, 3, 0, 1}) {
            if (laid == 2 || held.isEmpty() || !(wheel < 2 ? drive.front() : drive.rear()).isDriven() || wheel % 2 == 1 && car.carType().isBike()) {
                continue;
            }
            double[] foot = Terrain.foot(car, wheel);
            Terrain.Spot spot = Terrain.under(car.level(), Terrain.at(car, foot), Footing.KERB, 1.0, tread);
            if (!Double.isNaN(spot.height()) && lay(car.level(), Terrain.at(car, foot), spot.height(), car.getDirection(), player)) {
                held.consume(1, player);
                laid++;
            }
        }
        player.displayClientMessage(Component.translatable(laid > 0 ? "offroad.reikocars.boards_in" : "offroad.reikocars.boards_no_room"), true);
        if (laid > 0 && car.sunk() > WORTH_DIGGING && player instanceof ServerPlayer server) {
            CarAdvancements.award(server, "boards");
        }
    }

    private static boolean lay(Level level, Vec3 at, double height, Direction way, Player player) {
        BlockPos pos = BlockPos.containing(at.x, height + 0.01, at.z);
        BlockState board = ModBlocks.TRACTION_BOARD.get().defaultBlockState().setValue(TractionBoardBlock.FACING, way);
        // (On mud, which is a little lower than a block, there's the mud itself in the way: it lies on top.)
        if (Mth.frac(height) > 0.5) {
            pos = BlockPos.containing(at.x, Math.ceil(height), at.z);
        }
        if (!level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty() || !board.canSurvive(level, pos) || !level.mayInteract(player, pos)) {
            return false;
        }
        level.setBlock(pos, board, Block.UPDATE_ALL);
        level.playSound(null, pos, board.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 0.9F);
        return true;
    }
}
