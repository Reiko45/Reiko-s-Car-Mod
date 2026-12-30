package com.reiko.cars.client.care;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.care.Care;
import com.reiko.cars.care.Care.Product;
import com.reiko.cars.care.CareHands;
import com.reiko.cars.care.CareToolItem;
import com.reiko.cars.care.Detailing;
import com.reiko.cars.care.Detailing.Does;
import com.reiko.cars.care.Detailing.Job;
import com.reiko.cars.care.Skin;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.registry.ModSounds;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** The dots on a car for whoever has something for its paint in hand, one wherever there's more to do, and a ring where their hand is; and the noise that makes. */
public final class CareMarks {
    private static final RenderType RING = RenderType.entityTranslucentEmissive(ReikoCars.id("textures/misc/spot_ring.png"));

    private CareMarks() {
    }

    public static void draw(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Job aimed = CareHud.aimed();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || player == null || minecraft.level == null || minecraft.options.hideGui || !CareHud.shown
                || aimed == null || aimed.car().isRemoved() || !(player.getMainHandItem().getItem() instanceof CareToolItem tool)) {
            return;
        }
        CarEntity car = aimed.car();
        Skin skin = Skin.of(car);
        if (skin == null || aimed.patch() < 0) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer buffer = buffers.getBuffer(RING);
        PoseStack.Pose pose = event.getPoseStack().last();
        PartPicker.Spot frame = PartPicker.Spot.of(car);
        Vec3 shift = car.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).subtract(car.position()).subtract(event.getCamera().getPosition());
        long now = minecraft.level.getGameTime();
        for (int i = 0; i < Skin.PATCHES; i++) {
            int color = skin.has(i) ? dot(player, car, i, tool.does, now) : 0;
            if (color != 0) {
                float[] at = skin.at(i);
                ring(buffer, pose, frame.toWorld(at).add(shift), frame.turned(at[3], at[4], at[5]).normalize(), 0.045, color);
            }
        }
        if (aimed.can()) {
            float[] at = skin.at(aimed.patch());
            ring(buffer, pose, aimed.inWorld().add(shift), frame.turned(at[3], at[4], at[5]).normalize(), Math.min(0.5, skin.gap(aimed.patch()) / 16.0 * 0.6), 0xD0FFFFFF);
        }
        buffers.endBatch(RING);
    }

    /** What color the dot on {@code patch} is, or 0 if it wants nothing more from {@code does}. */
    private static int dot(Player player, CarEntity car, int patch, Does does, long now) {
        Care care = car.care();
        Product film = care.filmOf(patch);
        if (does == Does.WIPE) {
            int age = film == null ? 0 : care.age(patch, now);
            return film == null ? 0 : age > film.late() ? 0xFFE2503C : age >= film.ready() ? 0xFF5BE37D : 0xB0E8A53C;
        }
        if (does == Does.CLAY && care.clay(patch) >= Detailing.DONE || does == Does.POLISH && care.gloss(patch) >= Detailing.best(care, patch) - 0.03F || film != null && care.film(patch) > 0.9F) {
            return 0;
        }
        return Detailing.job(player, car, patch, does).can() ? 0xB0FFFFFF : 0;
    }

    private static void ring(VertexConsumer buffer, PoseStack.Pose pose, Vec3 on, Vec3 out, double half, int color) {
        Vec3 to = on.add(out.scale(0.03));
        if (to.dot(out) > 0.0) {
            return; // (round the far side)
        }
        Vec3 across = Math.abs(out.y) > 0.95 ? new Vec3(1.0, 0.0, 0.0) : out.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 up = across.cross(out).normalize().scale(half);
        across = across.scale(half);
        for (int k = 0; k < 4; k++) {
            float x = k == 0 || k == 3 ? -1.0F : 1.0F;
            float y = k < 2 ? -1.0F : 1.0F;
            Vec3 at = to.add(across.scale(x)).add(up.scale(y));
            buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color).setUv((x + 1.0F) / 2.0F, (1.0F - y) / 2.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }

    // ---------------------------------------------------------------- what it sounds like

    private static final Map<Player, Rubbing> PLAYING = new WeakHashMap<>();
    /** How many patches of the car they're at were ready to be wiped, a tick ago. */
    private static int readyBefore;

    public static void tick(Minecraft minecraft) {
        PLAYING.values().removeIf(AbstractTickableSoundInstance::isStopped);
        for (Player player : minecraft.level.players()) {
            Job at = CareHands.working(player);
            if (at == null || player.distanceToSqr(minecraft.player) > 24.0 * 24.0) {
                continue;
            }
            Rubbing sound = PLAYING.get(player);
            if (sound == null || sound.does != at.does() || !minecraft.getSoundManager().isActive(sound)) {
                sound = new Rubbing(player, at.does());
                PLAYING.put(player, sound);
                minecraft.getSoundManager().play(sound);
            }
            if (at.does() == Does.CLAY && minecraft.level.random.nextFloat() < CareHands.of(player).rub() * 3.0) {
                Vec3 drop = at.inWorld();
                minecraft.level.addParticle(ParticleTypes.FALLING_WATER, drop.x, drop.y, drop.z, 0.0, 0.0, 0.0); // (it's rubbed wet)
            }
        }
        glint(minecraft);
        Job aimed = CareHud.aimed();
        int ready = 0;
        if (aimed != null) {
            Care care = aimed.car().care();
            for (int i = 0; i < Skin.PATCHES && care.drying() > 0.0F; i++) {
                ready += care.film(i) > 0.0F && care.age(i, minecraft.level.getGameTime()) >= care.filmOf(i).ready() ? 1 : 0;
            }
            if (ready > 0 && readyBefore == 0) {
                minecraft.player.playSound(ModSounds.CARE_READY.get(), 0.5F, 1.2F);
            }
        }
        readyBefore = ready;
    }

    /** Now and then a car nearby that's polished, and clean, catches the light somewhere. */
    private static void glint(Minecraft minecraft) {
        if (minecraft.level.getGameTime() % 20L != 0L || !com.reiko.cars.client.CarsClientConfig.paintReflections()) {
            return;
        }
        for (CarEntity car : minecraft.level.getEntitiesOfClass(CarEntity.class, minecraft.player.getBoundingBox().inflate(16.0))) {
            Skin skin = car.care().shine() < 0.6F || car.dirt() >= Detailing.CLEAN ? null : Skin.of(car);
            int patch = minecraft.level.random.nextInt(Skin.PATCHES);
            if (skin != null && skin.has(patch) && car.care().gloss(patch) >= 0.9F && car.care().film(patch) <= 0.0F && minecraft.level.random.nextFloat() < 0.5F) {
                float[] at = skin.at(patch);
                Vec3 to = PartPicker.Spot.of(car).toWorld(new float[] {at[0] + at[3] * 0.6F, at[1] + at[4] * 0.6F, at[2] + at[5] * 0.6F});
                minecraft.level.addParticle(ParticleTypes.WAX_OFF, to.x, to.y, to.z, 0.0, 0.0, 0.0);
            }
        }
    }

    private static SoundEvent sound(Does does) {
        return does == Does.POLISH ? ModSounds.CARE_POLISHER.get() : does == Does.CLAY ? ModSounds.CARE_CLAY.get() : ModSounds.CARE_CLOTH.get();
    }

    /** A hand going over paint, louder the faster that is; or a polisher, that runs for as long as the key's held. */
    private static final class Rubbing extends AbstractTickableSoundInstance {
        private final Player player;
        private final Does does;

        private Rubbing(Player player, Does does) {
            super(sound(does), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.player = player;
            this.does = does;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.01F;
            follow();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Job at = player.isRemoved() ? null : CareHands.working(player);
            if (at == null || at.does() != does) {
                stop();
                return;
            }
            follow();
            float fast = (float) Mth.clamp(CareHands.of(player).rub() / 0.09, 0.0, 1.0);
            volume = Mth.lerp(0.4F, volume, does == Does.POLISH ? 0.6F : fast * 0.7F);
            pitch = does == Does.POLISH ? 0.86F + 0.16F * fast : 0.85F + 0.3F * fast;
        }

        private void follow() {
            x = player.getX();
            y = player.getEyeY() - 0.4;
            z = player.getZ();
        }
    }
}
