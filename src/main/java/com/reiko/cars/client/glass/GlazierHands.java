package com.reiko.cars.client.glass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.WindowFitting;
import com.reiko.cars.custom.WindowFitting.Against;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.glass.Glazier;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.glass.PaneDesign;
import com.reiko.cars.glass.PaneItem;
import com.reiko.cars.network.GlazePayload;
import com.reiko.cars.registry.ModParticles;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A pane of glass in the player's hand, or a pair of suction cups. Held up to a custom car, it shows where the pane would go; and while the use key's held,
 * the hole's cut for it, round its outline, and in it goes. The wheel turns it, sneaking.
 */
public final class GlazierHands {
    private static final int GRAY = 0xFFA8B0BA;

    /** What's in hand is held up to, and why nothing can be done to it, if that's so. */
    private record Aim(CustomCar car, Layout layout, WindowFitting.Spot spot, ItemStack held, InteractionHand hand, boolean cups, @Nullable Component no) {
        boolean isSame(@Nullable Aim other) {
            return other != null && car == other.car && held == other.held && spot.slot() == other.spot.slot() && spot.against() == other.spot.against() && spot.which() == other.spot.which();
        }
    }

    @Nullable
    private static Aim aim;
    /** How far round the pane's been turned, in eighths. */
    private static int turn;
    /** What's being worked on, while the key's held: it stays where it was when that started. And how many ticks for. */
    @Nullable
    private static Aim working;
    private static int done;
    /** Till this tick, the key has to be let go first. */
    private static boolean finished;

    private GlazierHands() {
    }

    /** What they're holding a pane up to, for pictures and tests: how far on the work is, or -1 for nothing there. */
    public static float progress() {
        return aim == null ? -1.0F : working == null ? 0.0F : (float) done / whole(working);
    }

    private static int whole(Aim at) {
        return at.spot.against() == Against.METAL ? Glazier.CUTTING : Glazier.SWAPPING;
    }

    /** The use key: started here rather than by the game, since a car's hitbox is only as long as it's wide. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!event.isUseItem() || player == null || !PaneItem.isForWindows(player.getItemInHand(event.getHand())) || aim == null || aim.hand != event.getHand()) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (working != null || finished) {
            return;
        }
        if (aim.no != null) {
            player.displayClientMessage(aim.no, true);
            finished = true;
            return;
        }
        working = aim;
        done = 0;
        send(working, GlazePayload.START);
    }

    private static void send(Aim at, int does) {
        WindowFitting.Spot spot = at.spot;
        int which = spot.against() == Against.METAL ? GlazePayload.NEW : spot.against() == Against.WINDOW ? GlazePayload.OWN : spot.which();
        PacketDistributor.sendToServer(new GlazePayload(at.car.getId(), does, spot.slot().ordinal(), which, at.cups || does == GlazePayload.START ? Optional.empty() : Optional.ofNullable(spot.cut()),
                at.hand == InteractionHand.MAIN_HAND));
    }

    /** Sneaking, the wheel turns what's held up. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (aim == null || aim.cups || aim.spot.against() != Against.METAL || working != null || minecraft.screen != null || minecraft.player == null || !minecraft.player.isShiftKeyDown()
                || event.getScrollDeltaY() == 0.0) {
            return;
        }
        turn = Math.floorMod(turn + (event.getScrollDeltaY() > 0.0 ? 1 : -1), 8);
        event.setCanceled(true);
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            aim = working = null;
            return;
        }
        boolean down = minecraft.options.keyUse.isDown() && minecraft.screen == null;
        finished &= down;
        aim = find(minecraft, player);
        if (working == null) {
            return;
        }
        // (Looking a little aside doesn't matter; looking at something else does.)
        if (!down || !working.isSame(aim) || working.car.isRemoved()) {
            working = null;
            return;
        }
        done++;
        sparks(minecraft, working, (float) done / whole(working));
        if (done % 6 == 1) {
            player.swing(working.hand);
        }
        if (done >= whole(working)) {
            send(working, working.cups ? GlazePayload.TAKE : GlazePayload.PUT);
            working = null;
            finished = true;
        }
    }

    @Nullable
    private static Aim find(Minecraft minecraft, LocalPlayer player) {
        InteractionHand hand = PaneItem.isForWindows(player.getMainHandItem()) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack held = player.getItemInHand(hand);
        if (!PaneItem.isForWindows(held) || player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        double most = minecraft.hitResult instanceof BlockHitResult hit && hit.getType() != HitResult.Type.MISS ? Math.min(Glazier.REACH, hit.getLocation().distanceTo(eye) + 0.2) : Glazier.REACH;
        List<CustomCar> cars = new ArrayList<>(player.level().getEntitiesOfClass(CustomCar.class, new AABB(eye, eye).inflate(12.0)));
        cars.sort(Comparator.comparingDouble(car -> car.distanceToSqr(eye)));
        Glazing.Pane pane = PaneItem.pane(held);
        for (CustomCar car : cars) {
            if (!car.frame().stock.isEmpty() || !PartPicker.through(car, car.frame(), eye, look, most)) {
                continue;
            }
            PartPicker.Spot stands = PartPicker.Spot.of(car);
            WindowFitting.Spot spot = WindowFitting.find(car.layout(), stands.toModel(eye), stands.turn(look), most / stands.pixel(), pane, turn, player.isShiftKeyDown());
            if (spot == null) {
                continue;
            }
            Component no = Glazier.refusal(player, car, spot.slot());
            if (no == null && pane == null && spot.against() == Against.WINDOW && Glazier.glazing(car.build().get(spot.slot())).glass == null) {
                no = Glazier.say("no.stays");
            }
            if (no == null && pane != null && spot.no() == null && spot.against() != Against.METAL) {
                Glazing glazing = Glazier.glazing(car.build().get(spot.slot()));
                if (spot.against() == Against.WINDOW ? pane.equals(glazing.glass) : spot.which() < glazing.cuts.size() && spot.cut().pane().equals(glazing.cuts.get(spot.which()).pane())) {
                    no = Glazier.say("no.same");
                }
            }
            return new Aim(car, car.layout(), spot, held, hand, pane == null, no != null ? no : spot.no() == null ? null : Glazier.say("no." + spot.no()));
        }
        return null;
    }

    /** Off the metal where it's being cut, which goes round the outline. */
    private static void sparks(Minecraft minecraft, Aim at, float progress) {
        float[][] line = at.spot.line(at.layout);
        if (at.cups || at.spot.against() != Against.METAL || line.length < 3) {
            return;
        }
        RandomSource random = minecraft.level.random;
        float along = Math.min(0.999F, progress) * line.length;
        float[] a = line[(int) along];
        float[] b = line[((int) along + 1) % line.length];
        float part = along - (int) along;
        PartPicker.Spot stands = PartPicker.Spot.of(at.car);
        float[] way = at.spot.out(at.layout);
        Vec3 out = stands.turned(way[0], way[1], way[2]);
        Vec3 from = stands.toWorld(new float[] {a[0] + (b[0] - a[0]) * part, a[1] + (b[1] - a[1]) * part, a[2] + (b[2] - a[2]) * part}).add(out.scale(0.03));
        Vec3 on = stands.turned(a[0] - b[0], a[1] - b[1], a[2] - b[2]).normalize().scale(0.16);
        for (int i = 0; i < 6; i++) {
            Vec3 thrown = on.scale(0.6 + random.nextDouble()).add(out.scale(0.09)).add((random.nextDouble() - 0.5) * 0.14, random.nextDouble() * 0.12, (random.nextDouble() - 0.5) * 0.14);
            minecraft.level.addParticle(ModParticles.METAL_SPARK.get(), from.x, from.y, from.z, thrown.x, thrown.y, thrown.z);
        }
    }

    // ---- what they see ----

    /** The pane, held up where it'd go, and the line round it; cut as far as that's been done. */
    public static void onRenderStage(RenderLevelStageEvent event) {
        Aim at = working != null ? working : aim;
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || at == null || minecraft.options.hideGui || at.car.isRemoved()) {
            return;
        }
        float[][] line = at.spot.line(at.layout);
        if (line.length < 3) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        PartPicker.Spot stands = PartPicker.Spot.of(at.car);
        Vec3 camera = event.getCamera().getPosition();
        PoseStack.Pose pose = event.getPoseStack().last();
        float[] way = at.spot.out(at.layout);
        Vec3 out = stands.turned(way[0], way[1], way[2]).normalize();
        if (!at.cups && at.spot.no() == null && at.spot.cut() != null) {
            PaneDesign design = at.spot.cut().pane().design();
            float share = PaneLook.share(design, Workmanship.SOUND);
            VertexConsumer glass = buffers.getBuffer(RenderType.entityTranslucent(PaneLook.texture(design, Workmanship.SOUND)));
            for (float[] point : at.spot.sheet(at.layout)) {
                Vec3 to = stands.toWorld(point).add(out.scale(0.012)).subtract(camera);
                PaneLook.vertex(pose, glass, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xC0FFFFFF, (float) to.x, (float) to.y, (float) to.z, point[3], point[4] * share, (float) out.x, (float) out.y, (float) out.z);
            }
            buffers.endBatch(RenderType.entityTranslucent(PaneLook.texture(design, Workmanship.SOUND)));
        }
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        int plain = at.no != null ? HandTools.BAD : at.cups ? HandTools.LOOSE : 0xFFE9F1F4;
        float along = working == null ? 0.0F : Math.min(1.0F, (done + event.getPartialTick().getGameTimeDeltaPartialTick(false)) / whole(working)) * line.length;
        for (int i = 0; i < line.length; i++) {
            Vec3 a = stands.toWorld(line[i]).add(out.scale(0.016)).subtract(camera);
            Vec3 b = stands.toWorld(line[(i + 1) % line.length]).add(out.scale(0.016)).subtract(camera);
            Vec3 on = b.subtract(a).normalize();
            int color = i < along ? 0xFFFFA030 : plain;
            lines.addVertex(pose, (float) a.x, (float) a.y, (float) a.z).setColor(color).setNormal(pose, (float) on.x, (float) on.y, (float) on.z);
            lines.addVertex(pose, (float) b.x, (float) b.y, (float) b.z).setColor(color).setNormal(pose, (float) on.x, (float) on.y, (float) on.z);
        }
        buffers.endBatch(RenderType.lines());
    }

    /** Beside the crosshair: what it's held up to, and what to do. */
    public static void draw(GuiGraphics graphics, DeltaTracker delta) {
        Aim at = working != null ? working : aim;
        Minecraft minecraft = Minecraft.getInstance();
        if (at == null || minecraft.options.hideGui || minecraft.screen != null || minecraft.player == null || at.car.isRemoved() || !at.car.build().has(at.spot.slot())) {
            return;
        }
        List<HandTools.Line> lines = new ArrayList<>();
        int widest = Math.min(160, graphics.guiWidth() / 2 - 24);
        WindowFitting.Spot spot = at.spot;
        Component use = minecraft.options.keyUse.getTranslatedKeyMessage();
        HandTools.add(lines, minecraft.font, widest, at.car.build().part(spot.slot()).displayName(), 0xFFFFFFFF);
        Glazing glazing = Glazier.glazing(at.car.build().get(spot.slot()));
        // (What's just been taken out is aimed at for a moment yet.)
        Glazing.Pane there = spot.against() == Against.WINDOW ? glazing.glass : spot.against() == Against.CUT && spot.which() < glazing.cuts.size() ? glazing.cuts.get(spot.which()).pane() : null;
        if (spot.against() != Against.METAL) {
            HandTools.add(lines, minecraft.font, widest, there == null ? Glazier.say("there_own") : Glazier.say("there", there.design().displayName()), GRAY);
        }
        if (at.no != null) {
            HandTools.add(lines, minecraft.font, widest, at.no, HandTools.BAD);
        } else {
            HandTools.add(lines, minecraft.font, widest, Glazier.say(at.cups ? "do_take" : spot.against() == Against.METAL ? "do_cut" : "do_put", use), HandTools.GOOD);
        }
        if (!at.cups && spot.against() == Against.METAL) {
            PaneDesign design = PaneItem.of(at.held);
            if (spot.cut() != null && spot.no() == null && design != null && !spot.cut().pane().design().equals(design)) {
                PaneDesign less = spot.cut().pane().design();
                HandTools.add(lines, minecraft.font, widest, Glazier.say("trimmed", less.wide, less.tall), HandTools.LOOSE);
            }
            HandTools.add(lines, minecraft.font, widest, Glazier.say("sneak", minecraft.options.keyShift.getTranslatedKeyMessage()), GRAY);
        }
        HandTools.drawLines(graphics, minecraft.font, lines, 0, at.no == null ? HandTools.GOOD : HandTools.BAD);
        if (working != null) {
            int wide = 90;
            int x = graphics.guiWidth() / 2 - wide - 16;
            int y = graphics.guiHeight() / 2 - 2;
            float progress = Math.min(1.0F, (done + delta.getGameTimeDeltaPartialTick(false)) / whole(working));
            graphics.fill(x - 1, y - 1, x + wide + 1, y + 4, 0xB0101216);
            graphics.fill(x, y, x + Math.round(wide * progress), y + 3, HandTools.LOOSE);
        }
    }
}
