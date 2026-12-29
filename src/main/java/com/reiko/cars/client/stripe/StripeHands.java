package com.reiko.cars.client.stripe;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.client.wrap.WrapMap.Group;
import com.reiko.cars.network.StripeDipPayload;
import com.reiko.cars.network.StripePayload;
import com.reiko.cars.stripe.Line;
import com.reiko.cars.stripe.Stripes;
import com.reiko.cars.stripe.StripingBrushItem;
import com.reiko.cars.stripe.StripingBrushItem.Dip;
import com.reiko.cars.wrap.View;
import com.reiko.cars.wrap.WrapItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A striping brush in the player's hand. While it's pointed at a car, its tip rests on the bodywork; and while the use key's held it leaves a line
 * behind it, which follows the crosshair a little way behind, as if on a string, so that a shaky hand still pulls a smooth one. Sneaking
 * makes that string longer, and leans in close.
 */
public final class StripeHands implements StripingBrushItem.Hands {
    /** How far off a car can be painted on, in blocks. */
    private static final double POINTING = 5.0;
    /** How long the string is, in pixels: standing, and sneaking. */
    private static final float STRING = 0.45F;
    private static final float STEADY = 1.1F;
    /** How far the tip goes before that's another place on the line, and how far off that can be left out again. */
    private static final float STEP = 0.22F;
    private static final float SIMPLER = 0.035F;
    /** A jump longer than this, over a gap between two parts or round something, isn't painted. */
    private static final float JUMP = 3.5F;
    /** How long to wait for the server to have the line on the car, in ticks. */
    private static final int WAIT = 30;

    /** What's being done to one car. */
    static final class Pull {
        final CarEntity car;
        /** Where each group of its faces was drawn last, from its model's blocks to the world, about the camera; and what's on it. */
        private final Map<Group, Matrix4f> poses = new HashMap<>();
        @Nullable
        private StripeMap map;
        private Vec3 camera = Vec3.ZERO;
        /** Which way the brush is pointed: it trails behind the crosshair. */
        @Nullable
        private Vector3f way;
        /** Where its tip is, if it's on the car. */
        @Nullable
        private StripeMap.Hit tip;
        private boolean down;
        /** The line that's being pulled: what's done of it, and the places on the rest. */
        private final List<Line> done = new ArrayList<>();
        private final List<StripeMap.Hit> going = new ArrayList<>();
        /** What's been sent to the server and isn't on the car yet, and since when. */
        private final List<Line> sent = new ArrayList<>();
        private Stripes before = Stripes.NONE;
        private int sentAt;
        /** Where the rag's been since that was last sent. */
        private final List<StripeMap.Hit> rubbed = new ArrayList<>();

        private Pull(CarEntity car) {
            this.car = car;
        }

        void seen(StripeMap map, CarModel model, com.mojang.blaze3d.vertex.PoseStack pose) {
            this.map = map;
            poses.clear();
            model.onGroups(map.groups, pose, group -> poses.put(group, StripeLook.copy(pose)));
            camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        }

        /** What's not on the car yet: the line that's being pulled, those that are on their way to the server, and the tip of the brush. */
        @Nullable
        StripeMesh mesh(StripeMap map) {
            Dip dip = dip();
            if (dip == null) {
                return null;
            }
            List<Line> lines = new ArrayList<>(sent);
            lines.addAll(done);
            if (going.size() > 0) {
                lines.add(line(going, dip, dip.width(), false));
            }
            if (tip != null && !down) {
                lines.add(line(List.of(tip), dip, dip.rag() ? 12 : Math.max(8, dip.width()), dip.rag()));
            }
            return lines.isEmpty() ? null : new StripeMesh(map, lines);
        }
    }

    @Nullable
    private static Pull pull;
    /** What the brush has been set to by the mouse wheel, till the server's heard of it. */
    @Nullable
    private static Dip turned;
    private static int turnedAt;
    private static int strokes;

    /** What this player's doing to {@code car} with a brush, if anything. */
    @Nullable
    static Pull on(CarEntity car) {
        return pull != null && pull.car == car ? pull : null;
    }

    private static InteractionHand hand(LocalPlayer player) {
        return player.getMainHandItem().getItem() instanceof StripingBrushItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    /** The brush the player has in hand, as it's set; or null. */
    @Nullable
    private static Dip dip() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return null;
        }
        ItemStack held = player.getItemInHand(hand(player));
        return !(held.getItem() instanceof StripingBrushItem) ? null : turned != null ? turned : StripingBrushItem.dip(held);
    }

    @Override
    public void dip(InteractionHand hand) {
        if (pull == null || pull.tip == null) {
            StripeScreen.open(hand);
        }
    }

    // ---- lines out of places ----

    private static Line line(List<StripeMap.Hit> places, Dip dip, int width, boolean plain) {
        int[] points = new int[places.size() * 3];
        for (int i = 0; i < places.size(); i++) {
            points[i * 3] = Math.round(places.get(i).x() * Line.FINE);
            points[i * 3 + 1] = Math.round(places.get(i).y() * Line.FINE);
            points[i * 3 + 2] = Math.round(places.get(i).z() * Line.FINE);
        }
        return new Line(places.getFirst().view(), plain ? 0xE8E0D0 : dip.color(), plain ? Line.Sort.ENAMEL : dip.sort(), width, dip.mirrored() && !plain, false, points);
    }

    /** Ends the bit of line that's seen from one side. */
    private static void bit(Pull on, Dip dip) {
        if (!on.going.isEmpty()) {
            Line line = line(on.going, dip, dip.width(), false).simpler(SIMPLER);
            on.done.add(on.done.isEmpty() ? line : new Line(line.view, line.color, line.sort, line.width, line.mirrored, true, places(line)));
        }
        on.going.clear();
    }

    private static int[] places(Line line) {
        int[] out = new int[line.count() * 3];
        for (int i = 0; i < out.length; i++) {
            out[i] = line.raw(i / 3, i % 3);
        }
        return out;
    }

    /** Lifts the brush, and sends the server what it's painted. */
    private static void lift(Pull on) {
        on.down = false;
        Dip dip = dip();
        LocalPlayer player = Minecraft.getInstance().player;
        if (dip == null || player == null) {
            on.done.clear();
            on.going.clear();
            return;
        }
        rub(on, player);
        bit(on, dip);
        if (!on.done.isEmpty()) {
            if (on.sent.isEmpty()) {
                on.before = on.car.stripes();
            }
            PacketDistributor.sendToServer(new StripePayload(on.car.getId(), StripePayload.PAINT, new Stripes(on.done), hand(player) == InteractionHand.MAIN_HAND));
            on.sent.addAll(on.done);
            on.sentAt = on.car.tickCount;
            on.done.clear();
        }
    }

    private static void rub(Pull on, LocalPlayer player) {
        if (!on.rubbed.isEmpty()) {
            List<Line> rags = new ArrayList<>();
            int from = 0;
            for (int i = 1; i <= on.rubbed.size(); i++) { // (one for each side it's been on)
                if (i == on.rubbed.size() || on.rubbed.get(i).view() != on.rubbed.get(from).view()) {
                    rags.add(line(on.rubbed.subList(from, i), Dip.NEW, Line.FINE, true));
                    from = i;
                }
            }
            PacketDistributor.sendToServer(new StripePayload(on.car.getId(), StripePayload.WIPE, new Stripes(rags), hand(player) == InteractionHand.MAIN_HAND));
            on.rubbed.clear();
        }
    }

    // ---- every frame: where the tip is ----

    /** After the cars have been drawn, and with them where each of their parts is. */
    public static void onRenderStage(RenderLevelStageEvent event) {
        Pull on = pull;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || on == null || player == null) {
            return;
        }
        Dip dip = dip();
        if (on.map == null || on.poses.isEmpty() || dip == null) {
            on.tip = null;
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 eye = player.getEyePosition(partial).subtract(on.camera);
        Vec3 look = player.getViewVector(partial);
        Vector3f from = new Vector3f((float) eye.x, (float) eye.y, (float) eye.z);
        Vector3f to = new Vector3f((float) look.x, (float) look.y, (float) look.z);
        float away = on.tip == null ? 1.5F : Math.max(0.3F, on.tip.away());
        on.way = on.down && on.way != null ? trailing(on.way, to, (player.isShiftKeyDown() ? STEADY : STRING) / 16.0F / away) : to;
        StripeMap.Hit hit = on.map.hit(on.poses, from, on.way);
        on.tip = hit != null && hit.away() < POINTING ? hit : null;
        if (on.down) {
            if (dip.rag()) {
                rubbing(on);
            } else {
                painting(on, dip);
            }
        }
        on.poses.clear(); // (if it isn't drawn next time, it can't be painted on)
    }

    /** {@code way}, pulled along behind {@code to} on a string of so long an angle. */
    private static Vector3f trailing(Vector3f way, Vector3f to, float string) {
        float apart = way.distance(to);
        return apart <= string ? way : new Vector3f(to).lerp(way, string / apart).normalize();
    }

    private static float apart(StripeMap.Hit a, StripeMap.Hit b) {
        return Mth.sqrt(Mth.square(a.x() - b.x()) + Mth.square(a.y() - b.y()) + Mth.square(a.z() - b.z()));
    }

    private static void painting(Pull on, Dip dip) {
        StripeMap.Hit tip = on.tip;
        if (tip == null) {
            bit(on, dip); // off the edge of something: it goes on when it's back
            return;
        }
        if (on.going.isEmpty()) {
            on.going.add(tip);
            return;
        }
        StripeMap.Hit last = on.going.getLast();
        float apart = apart(last, tip);
        if (apart < STEP) {
            return;
        }
        strokes++;
        if (apart > JUMP) {
            bit(on, dip);
            on.going.add(tip);
        } else if (tip.view() != last.view()) {
            // Round a corner: both sides have the bit that goes over it.
            on.going.add(new StripeMap.Hit(last.view(), tip.x(), tip.y(), tip.z(), tip.away()));
            bit(on, dip);
            on.going.add(new StripeMap.Hit(tip.view(), last.x(), last.y(), last.z(), last.away()));
            on.going.add(tip);
        } else {
            on.going.add(tip);
            if (on.going.size() >= Line.MOST_POINTS) {
                bit(on, dip);
                on.going.add(tip);
            }
        }
    }

    private static void rubbing(Pull on) {
        StripeMap.Hit tip = on.tip;
        if (tip != null && (on.rubbed.isEmpty() || apart(on.rubbed.getLast(), tip) > 0.3F) && on.rubbed.size() < 100) {
            if (!on.rubbed.isEmpty() && on.rubbed.getLast().view() == tip.view() && apart(on.rubbed.getLast(), tip) < JUMP * 2.0F) {
                StripeMap.Hit last = on.rubbed.getLast();
                int bits = Mth.ceil(apart(last, tip) / 0.6F);
                for (int i = 1; i < bits; i++) {
                    float t = i / (float) bits;
                    on.rubbed.add(new StripeMap.Hit(tip.view(), Mth.lerp(t, last.x(), tip.x()), Mth.lerp(t, last.y(), tip.y()), Mth.lerp(t, last.z(), tip.z()), tip.away()));
                }
            }
            on.rubbed.add(tip);
        }
    }

    // ---- every tick: which car ----

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (turned != null && player != null && player.tickCount - turnedAt > 6) {
            PacketDistributor.sendToServer(new StripeDipPayload(turned, hand(player) == InteractionHand.MAIN_HAND));
            ItemStack held = player.getItemInHand(hand(player));
            if (held.getItem() instanceof StripingBrushItem) {
                held.set(com.reiko.cars.registry.ModDataComponents.STRIPING.get(), turned);
            }
            turned = null;
        }
        Pull on = pull;
        if (player == null || player.isPassenger() || player.isSpectator() || dip() == null || minecraft.screen != null) {
            if (on != null && on.down) {
                lift(on);
            }
            if (on != null && on.sent.isEmpty()) {
                pull = null;
            } else if (on != null) {
                settle(on);
            }
            return;
        }
        if (on != null) {
            settle(on);
            if (on.down && (!minecraft.options.keyUse.isDown() || on.car.isRemoved())) {
                lift(on);
            }
            if (on.down) {
                if (dip().rag()) {
                    if (player.tickCount % 3 == 0) {
                        rub(on, player);
                    }
                } else if (strokes > 0 && player.tickCount % 4 == 0) {
                    strokes = 0;
                    player.playSound(SoundEvents.BRUSH_GENERIC, 0.12F, 1.5F + player.getRandom().nextFloat() * 0.2F);
                }
                return;
            }
        }
        CarEntity car = pointedAt(minecraft, player);
        if (on == null || on.car != car && (car != null || on.sent.isEmpty())) {
            pull = car == null ? null : new Pull(car);
        } else if (car == null) {
            on.tip = null;
        }
    }

    /** Lets go of what's been sent once it's on the car, or if it never got there. */
    private static void settle(Pull on) {
        if (!on.sent.isEmpty() && (!on.car.stripes().equals(on.before) || on.car.tickCount - on.sentAt > WAIT)) {
            on.sent.clear();
        }
    }

    @Nullable
    private static CarEntity pointedAt(Minecraft minecraft, LocalPlayer player) {
        Vec3 eye = player.getEyePosition();
        double best = minecraft.hitResult instanceof BlockHitResult hit && hit.getType() != HitResult.Type.MISS ? Math.min(POINTING, hit.getLocation().distanceTo(eye) + 0.2) : POINTING;
        CarEntity out = null;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, new AABB(eye, eye).inflate(12.0))) {
            double away = away(car, eye, player.getViewVector(1.0F));
            if (away < best && WrapItem.takes(car.carType())) {
                best = away;
                out = car;
            }
        }
        return out;
    }

    /** How far along the player's look {@code car} is, as long, wide and high as it's drawn; or no end of a way. */
    private static double away(CarEntity car, Vec3 eye, Vec3 look) {
        float turn = car.getYRot() * Mth.DEG_TO_RAD;
        Vec3 from = eye.subtract(car.position()).yRot(turn);
        Vec3 way = look.yRot(turn);
        double half = car.carType().width * 0.55;
        double end = car.length() / 2.0 + 0.2;
        AABB box = new AABB(-half, 0.0, -end, half, car.carType().height + 0.5, end);
        return box.contains(from) ? 0.0 : box.clip(from, from.add(way.scale(POINTING * 2.0))).map(at -> at.distanceTo(from)).orElse(Double.MAX_VALUE);
    }

    // ---- keys ----

    /** The use key puts the brush down on the car, and the attack key wipes the last line off again. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        Pull on = pull;
        if (on == null || on.tip == null || player == null || dip() == null || !event.isUseItem() && !event.isAttack()) {
            return;
        }
        if (event.isUseItem() && event.getHand() != hand(player)) {
            event.setCanceled(true); // (nor does whatever's in the other hand get used on it)
            event.setSwingHand(false);
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        Component no = StripingBrushItem.refusal(player, on.car);
        if (no != null) {
            player.displayClientMessage(no, true);
        } else if (event.isAttack()) {
            if (!on.down && !on.car.stripes().isNone()) {
                PacketDistributor.sendToServer(new StripePayload(on.car.getId(), StripePayload.UNDO, Stripes.NONE, hand(player) == InteractionHand.MAIN_HAND));
            }
        } else if (!on.down) {
            if (!dip().rag() && on.car.stripes().full() >= 1.0F) {
                player.displayClientMessage(Component.translatable("stripe.reikocars.full"), true);
                return;
            }
            on.down = true;
            on.way = null;
            on.done.clear();
            on.going.clear();
            on.rubbed.clear();
        }
    }

    /** The mouse wheel holds it for a wider line, or a finer one. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        Dip dip = dip();
        if (pull == null || pull.tip == null || dip == null || dip.rag() || minecraft.screen != null || event.getScrollDeltaY() == 0.0 || pull.down) {
            return;
        }
        turned = dip.withWidth(dip.width() + (event.getScrollDeltaY() > 0.0 ? 2 : -2));
        turnedAt = minecraft.player.tickCount;
        event.setCanceled(true);
    }

    /** With the brush down, the hand moves slower; and sneaking, slower still. */
    public static void onTurn(CalculatePlayerTurnEvent event) {
        Pull on = pull;
        LocalPlayer player = Minecraft.getInstance().player;
        if (on != null && player != null && (on.down || on.tip != null && player.isShiftKeyDown())) {
            event.setMouseSensitivity(event.getMouseSensitivity() * (player.isShiftKeyDown() ? 0.45 : 0.75));
        }
    }

    /** Sneaking leans in close. */
    public static void onFov(ComputeFovModifierEvent event) {
        Pull on = pull;
        if (on != null && event.getPlayer().isShiftKeyDown() && (on.tip != null || on.down)) {
            event.setNewFovModifier(event.getNewFovModifier() * 0.45F);
        }
    }

    // ---- under the crosshair ----

    public static void draw(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        Pull on = pull;
        Dip dip = dip();
        if (on == null || on.tip == null || on.down || dip == null || minecraft.options.hideGui || minecraft.screen != null || minecraft.player == null) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        Component use = minecraft.options.keyUse.getTranslatedKeyMessage();
        Component refusal = StripingBrushItem.refusal(minecraft.player, on.car);
        if (refusal != null) {
            lines.add(refusal.copy().withStyle(ChatFormatting.RED));
        } else if (dip.rag()) {
            lines.add(Component.translatable("stripe.reikocars.hint.rub", use).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("stripe.reikocars.hint.paint", use).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("stripe.reikocars.hint.wheel", minecraft.options.keyShift.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY));
            if (!on.car.stripes().isNone()) {
                lines.add(Component.translatable("stripe.reikocars.hint.undo", minecraft.options.keyAttack.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY));
            }
        }
        int y = graphics.guiHeight() / 2 + 14;
        for (Component line : lines) {
            int width = minecraft.font.width(line);
            int x = (graphics.guiWidth() - width) / 2;
            graphics.fill(x - 3, y - 1, x + width + 3, y + 10, 0x90101418);
            graphics.drawString(minecraft.font, line, x, y + 1, -1, false);
            y += 11;
        }
    }

    /** The car nearest to the player that lines could go on, and that they're near enough to; or null. */
    @Nullable
    static CarEntity nearest(LocalPlayer player) {
        CarEntity best = null;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, player.getBoundingBox().inflate(StripingBrushItem.REACH))) {
            double away = car.distanceToSqr(player);
            if (StripingBrushItem.refusal(player, car) == null && away < StripingBrushItem.REACH * StripingBrushItem.REACH && (best == null || away < best.distanceToSqr(player))) {
                best = car;
            }
        }
        return best;
    }

    /** For the dev showcase: whether the brush is on a car, and how many places are on the line that's being pulled. */
    public static int pulling() {
        return pull == null || pull.tip == null ? -1 : pull.going.size() + pull.done.stream().mapToInt(Line::count).sum();
    }
}
