package com.reiko.cars.hop;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/** What a hop stick has seen: how high the last hop beside it was, and the highest of each driver. Heights are in model pixels, 16 to a block. */
public final class HopStickBlockEntity extends BlockEntity {
    /** How near a car has to stand, in blocks from its side. */
    private static final double NEAR = 2.2;
    /** Less than this is only the car rocking on its springs. */
    private static final float LEAST = 2.0F;
    private static final int KEPT = 5;
    /** An inch, and a centimetre, for one pixel. */
    public static final float INCHES = 39.37F / 16.0F;
    public static final float CENTIMETRES = 100.0F / 16.0F;
    /** What a hop has to be for its driver to be known for it. */
    public static final float HIGH = 30.0F / INCHES;
    public static final float SKY_HIGH = 80.0F / INCHES;

    /** One driver's highest hop. */
    public record Best(UUID who, String name, String car, float height) {
    }

    private final List<Best> best = new ArrayList<>();
    private float last;
    // The hop that's being watched.
    private int car = -1;
    private float highest;
    private boolean up;
    // On a client: where the slider on the ruler is, and was a tick ago.
    private float slider;
    private float sliderWas;

    public HopStickBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOP_STICK.get(), pos, state);
    }

    public List<Best> best() {
        return best;
    }

    public float last() {
        return last;
    }

    public float slider(float partialTick) {
        return Mth.lerp(partialTick, sliderWas, slider);
    }

    int signal() {
        return Mth.clamp(Math.round(last / 3.0F), 0, 15);
    }

    /** The car beside it that hops, or null: the one that's in the air, if any. */
    @Nullable
    private CustomCar beside() {
        CustomCar out = null;
        for (CustomCar each : level.getEntitiesOfClass(CustomCar.class, new AABB(worldPosition).inflate(6.0, 2.0, 6.0))) {
            AABB box = each.getBoundingBox();
            double dx = Math.max(0.0, Math.max(box.minX - worldPosition.getX() - 0.5, worldPosition.getX() + 0.5 - box.maxX));
            double dz = Math.max(0.0, Math.max(box.minZ - worldPosition.getZ() - 0.5, worldPosition.getZ() + 0.5 - box.maxZ));
            if (each.stance().hops() && dx * dx + dz * dz < NEAR * NEAR && (out == null || each.stance().isFlying() && !out.stance().isFlying())) {
                out = each;
            }
        }
        return out;
    }

    /** How high its highest wheel is over the foot of the ruler. */
    private float height(CustomCar car) {
        float high = 0.0F;
        for (int wheel = 0; wheel < 4; wheel++) {
            float off = car.stance().wheelUp(wheel, 1.0F);
            high = off <= 0.0F ? high : Math.max(high, off + (float) (car.getY() - worldPosition.getY()) * 16.0F);
        }
        return high;
    }

    void tick() {
        sliderWas = slider;
        CustomCar on = car >= 0 && level.getEntity(car) instanceof CustomCar watched && !watched.isRemoved() ? watched : null;
        if (on == null || !up) {
            // (Looking for one every other tick is soon enough: a hop takes several to get anywhere.)
            on = level.getGameTime() % 2 == 0 ? beside() : null;
        }
        if (on == null) {
            up = false;
            car = -1;
            return;
        }
        car = on.getId();
        float high = height(on);
        if (!up && on.stance().isFlying() && high > LEAST) {
            up = true;
            highest = 0.0F;
        }
        if (up) {
            highest = Math.max(highest, high);
            slider = highest;
            if (!on.stance().isFlying()) {
                up = false;
                if (level instanceof ServerLevel server) {
                    landed(server, on, highest);
                }
            }
        }
    }

    private void landed(ServerLevel level, CustomCar car, float height) {
        last = height;
        Entity driver = car.getControllingPassenger();
        boolean record = best.isEmpty() || height > best.getFirst().height + 0.05F;
        if (driver instanceof ServerPlayer player) {
            Best before = best.stream().filter(each -> each.who.equals(player.getUUID())).findFirst().orElse(null);
            boolean own = before == null || height > before.height;
            if (own) {
                best.remove(before);
                best.add(new Best(player.getUUID(), player.getGameProfile().getName(), car.getName().getString(), height));
                best.sort(Comparator.comparingDouble(each -> -each.height));
                while (best.size() > KEPT) {
                    best.removeLast();
                }
            }
            MutableComponent said = reading(height);
            player.displayClientMessage(record ? Component.translatable("hop.reikocars.record", said).withStyle(ChatFormatting.GOLD)
                    : own ? Component.translatable("hop.reikocars.own_best", said).withStyle(ChatFormatting.GREEN) : said, true);
            if (height >= HIGH) {
                CarAdvancements.award(player, "hop_stick");
            }
            if (height >= SKY_HIGH) {
                CarAdvancements.award(player, "sky_high");
            }
            if (record) {
                BlockPos top = worldPosition.above(HopStickBlock.TALL - 1);
                level.playSound(null, top, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.5F, 1.2F);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, top.getX() + 0.5, top.getY() + 0.6, top.getZ() + 0.5, 14, 0.5, 0.4, 0.5, 0.0);
            }
        }
        changed();
    }

    /** {@code height} as it's read off the ruler, both ways: 52 in (132 cm). */
    public static MutableComponent reading(float height) {
        return Component.translatable("hop.reikocars.height", Math.round(height * INCHES), Math.round(height * CENTIMETRES));
    }

    /** Used by {@code player}: says who's hopped how high; sneaking, wipes that off. */
    void use(ServerPlayer player) {
        if (player.isShiftKeyDown() && !best.isEmpty()) {
            best.clear();
            last = 0.0F;
            changed();
            level.playSound(null, worldPosition, SoundEvents.WOOL_STEP, SoundSource.BLOCKS, 1.0F, 1.2F);
            player.displayClientMessage(Component.translatable("hop.reikocars.wiped"), true);
        } else if (best.isEmpty()) {
            player.displayClientMessage(Component.translatable("hop.reikocars.empty"), true);
        } else {
            player.sendSystemMessage(Component.translatable("hop.reikocars.list").withStyle(ChatFormatting.GOLD));
            for (int i = 0; i < best.size(); i++) {
                Best each = best.get(i);
                player.sendSystemMessage(Component.translatable("hop.reikocars.list.line", i + 1, each.name, reading(each.height), each.car));
            }
        }
    }

    private void changed() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        for (int i = 0; i < HopStickBlock.TALL; i++) {
            level.updateNeighbourForOutputSignal(worldPosition.above(i), getBlockState().getBlock());
        }
    }

    // ---- keeping it ----

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Last", last);
        ListTag list = new ListTag();
        for (Best each : best) {
            CompoundTag one = new CompoundTag();
            one.putUUID("Who", each.who);
            one.putString("Name", each.name);
            one.putString("Car", each.car);
            one.putFloat("Height", each.height);
            list.add(one);
        }
        tag.put("Best", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        last = tag.getFloat("Last");
        best.clear();
        ListTag list = tag.getList("Best", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(KEPT, list.size()); i++) {
            CompoundTag one = list.getCompound(i);
            if (one.hasUUID("Who")) {
                best.add(new Best(one.getUUID("Who"), one.getString("Name"), one.getString("Car"), one.getFloat("Height")));
            }
        }
        if (!up) {
            slider = last;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
