package com.reiko.cars.client.bodykit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitDesign.What;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.custom.CustomCarIcons;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.paint.Paint;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** The car on the last tab of a {@link KitScreen}, for seeing how what's been drawn looks on one: the one that's standing nearby, or any there is. */
final class KitCar {
    /** The one that was looked at last, or null for the one nearby; and what it was painted: a dye's number, or -1 for its own color. */
    @Nullable
    private static CarType type;
    private static int paint = -1;
    private static boolean wearing;

    /** What stands nearby, or null. */
    @Nullable
    private Blueprint near;
    private float yaw = 150.0F;
    private float close = 1.0F;

    /** Looks round for a car. */
    void look(Minecraft minecraft) {
        CustomCar car = minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(14.0), each -> !each.build().isEmpty()).stream()
                .min(Comparator.comparingDouble(each -> each.distanceToSqr(minecraft.player))).orElse(null);
        near = car == null ? null : Blueprint.of(car, "");
    }

    /** Turns it round, so that whatever {@code what} is is in front. */
    void face(What what) {
        yaw = KitView.isAhead(what) ? 152.0F : 28.0F;
        close = 1.0F;
    }

    void turn(float byX, float byY) {
        yaw += byX * 0.8F;
        zoom(-byY * 0.12F);
    }

    void zoom(float by) {
        close = Math.clamp(close * (float) Math.pow(1.12, by), 0.5F, 2.6F);
    }

    boolean isWearing() {
        return wearing;
    }

    void wear(boolean all) {
        wearing = all;
    }

    private static boolean takes(CarType type, What what) {
        return FrameKind.of(type) != null && FrameKind.of(type).takes(what.slot, CustomParts.get(what.part));
    }

    /** Those there's a place for {@code what} on; null is the one nearby. */
    private List<CarType> all(What what) {
        List<CarType> out = new ArrayList<>();
        if (near != null && takes(near.frame(), what)) {
            out.add(null);
        }
        for (CarType each : CarType.values()) {
            if (each.isCustom() && takes(each, what)) {
                out.add(each);
            }
        }
        return out;
    }

    /** Goes on to the next car, or back. */
    void step(What what, int by) {
        List<CarType> all = all(what);
        type = all.get(Math.floorMod(all.indexOf(now(what)) + by, all.size()));
    }

    @Nullable
    private CarType now(What what) {
        List<CarType> all = all(what);
        return all.contains(type) ? type : all.contains(CarType.MIDSIZE_FRAME) && !all.contains(null) ? CarType.MIDSIZE_FRAME : all.getFirst();
    }

    Component name() {
        return type == null && near != null ? KitScreen.say("car.near") : Component.translatable("item.reikocars." + (type == null ? CarType.MIDSIZE_FRAME : type).id());
    }

    void paint(int by) {
        paint = Math.floorMod(paint + 1 + by, DyeColor.values().length + 1) - 1;
    }

    Component paintName() {
        return paint < 0 ? KitScreen.say("car.own_paint") : Component.translatable("color.minecraft." + DyeColor.byId(paint).getName());
    }

    int chip() {
        return paint < 0 ? -1 : Paint.rgb(DyeColor.byId(paint));
    }

    /** {@code build} with {@code design} on it, and if they're wanted, whatever was drawn last of the other three. */
    private static Build dressed(FrameKind frame, Build build, KitDesign design, int color) {
        for (What what : What.values()) {
            CustomPart part = CustomParts.get(what.part).with(what == design.what ? design : KitScreen.last(what));
            if ((wearing || what == design.what) && frame.takes(what.slot, part)) {
                build = build.with(what.slot, Fitted.tight(part).withColor(color));
            }
        }
        return build;
    }

    void draw(GuiGraphics graphics, KitDesign design, float cx, float cy, float width, float height) {
        CarType shown = now(design.what);
        boolean nearby = shown == null;
        CarType on = nearby ? near.frame() : shown;
        Build plain = nearby ? near.build() : Examples.of(on);
        int first = nearby ? near.color() : Examples.color(on);
        int color = paint < 0 ? first : Paint.rgb(DyeColor.byId(paint));
        FrameKind frame = FrameKind.of(on);
        Build build = dressed(frame, plain, design, color);
        float size = Math.min(width * 0.86F, height * 2.5F) * 0.92F * close;
        // The end with the new part on it is in the middle, unless it's all of the car that's looked at.
        PoseStack at = new PoseStack();
        CustomCarIcons.pose(at, frame.shaped(build.work()), build, size, yaw);
        List<Layout.Piece> own = Layout.of(frame, build).pieces(design.what.slot, build.get(design.what.slot));
        Vector3f middle = new Vector3f(0.0F, on.height * 0.4F, (KitView.isAhead(design.what) ? frame.nose : frame.tail) / 16.0F);
        if (!own.isEmpty()) {
            Layout.Piece piece = own.getFirst();
            middle.set(0.0F, (piece.at(1) + (piece.mesh.min[1] + piece.mesh.max[1]) / 2.0F) / 16.0F, (piece.at(2) + (piece.mesh.min[2] + piece.mesh.max[2]) / 2.0F) / 16.0F);
        }
        Vector3f end = at.last().pose().transformPosition(middle);
        float follow = Mth.clamp((close - 0.5F) / 0.4F, 0.0F, 1.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, size * 0.5F);
        PartPreview.draw(graphics, on, build, color, nearby && paint < 0 ? near.livery() : Livery.PLAIN, cx - end.x * 0.8F * follow, cy + height * 0.06F - end.y * follow, size, yaw);
        graphics.pose().popPose();
    }
}
