package com.reiko.cars.client.bodyshop;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.BodyShop.Does;
import com.reiko.cars.bodyshop.BodyShop.Job;
import com.reiko.cars.bodyshop.BodyToolItem;
import com.reiko.cars.bodyshop.HandWork;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.PanelWork.Finish;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.bodyshop.Panels;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

/** The rings on a dented car for whoever has a body shop tool in hand, one for each spot that wants doing; and the dust and the noise where somebody's sanding. */
public final class SpotMarks {
    private static final RenderType RING = RenderType.entityTranslucentEmissive(ReikoCars.id("textures/misc/spot_ring.png"));
    private static final double SEEN = 7.0;

    private SpotMarks() {
    }

    public static void draw(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || player == null || minecraft.level == null || minecraft.options.hideGui || player.isPassenger()
                || !(player.getMainHandItem().getItem() instanceof BodyToolItem tool)) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer buffer = null;
        Vec3 camera = event.getCamera().getPosition();
        PoseStack.Pose pose = event.getPoseStack().last();
        Job aimed = BodyHud.aimed();
        long now = minecraft.level.getGameTime();
        for (CarEntity car : minecraft.level.getEntitiesOfClass(CarEntity.class, player.getBoundingBox().inflate(SEEN))) {
            CarDamage damage = car.condition().damage();
            Panels panels = damage.worstDent() < PanelWork.STRAIGHT && damage.work().isNone() ? null : Panels.of(car);
            if (panels == null || damage.roof() > 0.1F || !car.canBeUsedBy(player)) {
                continue;
            }
            PartPicker.Spot frame = PartPicker.Spot.of(car);
            Vec3 shift = car.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).subtract(car.position()).subtract(camera);
            for (int i = 0; i < PanelWork.SPOTS; i++) {
                Spot is = panels.has(i) ? BodyShop.spot(car, i) : null;
                int color = is == null ? 0 : color(is, damage.work().wetFor(now), tool.does);
                if (color == 0) {
                    continue;
                }
                Vec3 look = panels.out(i).normalize();
                Vec3 out = frame.turned(look.x, look.y, look.z).normalize();
                Vec3 to = frame.toWorld(panels.at(i)).add(shift).add(out.scale(0.07));
                if (to.dot(out) > 0.0) {
                    continue; // (round the far side)
                }
                boolean on = aimed != null && aimed.car() == car && aimed.spot() == i;
                double half = on ? 0.2 : 0.13;
                Vec3 across = out.cross(new Vec3(0.0, 1.0, 0.0)).normalize().scale(half);
                Vec3 up = across.cross(out).normalize().scale(half);
                buffer = buffer == null ? buffers.getBuffer(RING) : buffer;
                for (int k = 0; k < 4; k++) {
                    float x = k == 0 || k == 3 ? -1.0F : 1.0F;
                    float y = k < 2 ? -1.0F : 1.0F;
                    Vec3 at = to.add(across.scale(x)).add(up.scale(y));
                    buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor((on ? 0xFF000000 : 0xB0000000) | color).setUv((x + 1.0F) / 2.0F, (1.0F - y) / 2.0F)
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
                }
            }
        }
        if (buffer != null) {
            buffers.endBatch(RING);
        }
    }

    /** What color a spot's ring is: orange where it's in, blue where it's out, pink while its filler's wet, green when it only wants paint. 0 for none. */
    private static int color(Spot is, int wet, Does tool) {
        if (is.isStraight()) {
            return 0;
        }
        if (is.coat() == Coat.PAINTED) {
            return is.finish().ordinal() >= Finish.GOOD.ordinal() ? 0 : 0xFF4A3C;
        }
        if (is.coat() == Coat.BARE && is.fill() > 0.0F && wet > 0) {
            return 0xFF8FA0;
        }
        if (is.coat() == Coat.BARE && is.finish().ordinal() >= Finish.GOOD.ordinal()) {
            return 0x5BE37D;
        }
        return Math.abs(is.level()) <= 0.02F ? 0xF2E27A : is.level() < 0.0F ? 0xFFA23C : 0x5AB4FF;
    }

    // ---------------------------------------------------------------- sanding

    private static final Map<Player, Sanding> PLAYING = new WeakHashMap<>();

    /** Whether {@code player}'s sanding, and how fast: how far the block goes each tick, in blocks; -1 if they aren't. */
    private static double sanding(Player player) {
        Job at = HandWork.working(player);
        HandWork work = at == null || at.does() != Does.SAND ? null : HandWork.of(player);
        return work == null ? -1.0 : work.rub();
    }

    public static void tick(Minecraft minecraft) {
        RandomSource random = minecraft.level.random;
        PLAYING.values().removeIf(AbstractTickableSoundInstance::isStopped);
        for (Player player : minecraft.level.players()) {
            double rub = sanding(player);
            if (rub < 0.0 || player.distanceToSqr(minecraft.player) > 24.0 * 24.0) {
                continue;
            }
            Sanding sound = PLAYING.get(player);
            if (sound == null || !minecraft.getSoundManager().isActive(sound)) {
                sound = new Sanding(player);
                PLAYING.put(player, sound);
                minecraft.getSoundManager().play(sound);
            }
            Job at = HandWork.working(player);
            Panels panels = Panels.of(at.car());
            if (rub > 0.012 && random.nextFloat() < rub * 12.0 && BodyShop.spot(at.car(), at.spot()).fill() > 0.0F) {
                Vec3 look = panels.out(at.spot());
                Vec3 to = BodyShop.inWorld(at.car(), panels, at.spot()).add(PartPicker.Spot.of(at.car()).turned(look.x, look.y, look.z).scale(0.08));
                minecraft.level.addParticle(HandWork.DUST, to.x + (random.nextDouble() - 0.5) * 0.3, to.y + (random.nextDouble() - 0.5) * 0.15, to.z + (random.nextDouble() - 0.5) * 0.3, 0.0, -0.02, 0.0);
            }
        }
    }

    /** Paper on filler, louder and higher the faster it's going; nothing at all when it's held still. */
    private static final class Sanding extends AbstractTickableSoundInstance {
        private final Player player;

        private Sanding(Player player) {
            super(ModSounds.SANDING.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.player = player;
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
            double rub = player.isRemoved() ? -1.0 : sanding(player);
            if (rub < 0.0) {
                stop();
                return;
            }
            follow();
            float fast = (float) Mth.clamp(rub / 0.08, 0.0, 1.0);
            volume = Mth.lerp(0.5F, volume, fast * 0.7F);
            pitch = 0.85F + 0.3F * fast;
        }

        private void follow() {
            x = player.getX();
            y = player.getEyeY() - 0.4;
            z = player.getZ();
        }
    }
}
