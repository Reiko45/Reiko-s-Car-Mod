package com.reiko.cars.construction;

import com.reiko.cars.car.CarEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The wheel loader. With its bucket down it scoops up whatever's loose in front as it drives in: earth, sand, gravel,
 * snow, and things lying on the ground. The right button lifts the bucket over a truck's side (and lets it down again),
 * and then the left one tips it out.
 */
public final class WheelLoader extends Grader {
    private static final float[] PACE = {1.0F, 1.0F, 0.1F, 0.1F};
    /** How high the bucket's floor is when it's lifted, and when it's carried. */
    public static final float LIFTED = 3.35F;
    private static final float CARRIED = 0.4F;

    WheelLoader(CarEntity car) {
        super(car);
    }

    @Override
    protected Vector3f stowed() {
        return new Vector3f(0.0F, 0.0F, CARRIED);
    }

    @Override
    protected float[] pace() {
        return PACE;
    }

    @Override
    protected float curlTarget() {
        return flag(TIPPING) ? -1.0F : down() ? 0.0F : 1.0F;
    }

    @Override
    protected boolean down() {
        return working() && !flag(RAISED);
    }

    @Override
    protected double edge() {
        return 4.0;
    }

    @Override
    protected int headroom() {
        return 3;
    }

    @Override
    protected boolean takes(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_SHOVEL) || state.canBeReplaced() || state.is(Blocks.SNOW_BLOCK) || state.is(BlockTags.LEAVES)
                || state.getDestroySpeed(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) == 0.0F;
    }

    @Override
    protected float power() {
        return 2.0F;
    }

    @Override
    public double limit(double top) {
        return flag(RAISED) ? Math.min(top, 0.18) : working() ? Math.min(top, 0.22) : top;
    }

    @Override
    protected boolean start(ServerPlayer driver) {
        flag(RAISED, false);
        return super.start(driver);
    }

    @Override
    protected void work(ServerLevel level, ServerPlayer driver) {
        if (!working()) {
            return;
        }
        if (clicked(SECONDARY)) {
            boolean lift = !flag(RAISED);
            flag(RAISED, lift);
            hydraulics(lift ? 1.1F : 0.85F);
            if (!lift) {
                super.start(driver); // back down to the ground, wherever that is now
            }
        }
        if (flag(RAISED)) {
            boolean tip = held(PRIMARY);
            if (tip && !flag(TIPPING)) {
                hydraulics(1.25F);
                if (car.bed().isEmpty()) {
                    tell(driver, Component.translatable("machine.reikocars.bucket_empty"));
                }
            }
            flag(TIPPING, tip);
            flag(DIGGING, false);
            aimBlade(LIFTED);
            if (tip && curl < -0.55F && !car.bed().isEmpty()) {
                Vec3 lip = lip();
                double ground = Earthworks.groundUnder(level, lip, 8);
                BlockPos onto = BlockPos.containing(lip.x, (Double.isNaN(ground) ? car.getY() : ground) - 0.01, lip.z);
                tipOut(level, driver, lip, onto, 8);
            }
            return;
        }
        flag(TIPPING, false);
        aimBlade(held(PRIMARY) ? -0.15F : 0.0F);
        int gone = height < 0.6F ? cut(level, driver) + pickUp(level) : 0;
        flag(DIGGING, gone > 0);
        if (gone > 0) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "dig");
        }
    }

    /** What's lying on the ground in front goes in the bucket too. */
    private int pickUp(ServerLevel level) {
        Vec3 middle = car.position().add(car.forward().scale(edge() - 0.6));
        int picked = 0;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(middle, middle).inflate(2.4, 1.6, 2.4),
                item -> item.isAlive() && inFront(item.position()))) {
            ItemStack left = Earthworks.load(car, item.getItem());
            if (left.getCount() != item.getItem().getCount()) {
                picked += item.getItem().getCount() - left.getCount();
                if (left.isEmpty()) {
                    item.discard();
                } else {
                    item.setItem(left);
                }
                loadChanged();
            }
        }
        return picked;
    }

    private boolean inFront(Vec3 at) {
        Vec3 off = at.subtract(car.position());
        double ahead = off.dot(car.forward());
        return ahead > 1.6 && ahead < edge() + 0.5 && Math.abs(off.dot(car.left())) < 1.9;
    }

    /** Where the bucket's lip is as it tips. */
    private Vec3 lip() {
        ArmGeometry.Joint lip = ArmGeometry.loader(height, curl).bucket().at(ArmGeometry.LOADER_LIP * 0.9, -4.0);
        return car.position().add(car.forward().scale(lip.out() / 16.0)).add(0.0, lip.up() / 16.0, 0.0);
    }
}
