package com.reiko.cars.client.paint;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarRenderer;
import com.reiko.cars.client.custom.CustomCarIcons;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.network.PaintBoothPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintBoothBlockEntity;
import com.reiko.cars.paint.PaintBoothMenu;
import com.reiko.cars.paint.PaintCost;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.paint.PaintScope;
import com.reiko.cars.paint.SprayGunItem;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Paint Booth's screen: the car in the paint that's mixed, before any of it's on, over which of it to paint and what that takes;
 * and on the right the mixing, a finish and any color at all.
 */
public final class PaintBoothScreen extends ShopScreenBase<PaintBoothMenu> {
    private static final int WIDTH = 336;
    private static final int HEIGHT = 214;
    private static final int LEFT_X = 8;
    private static final int LEFT_WIDTH = 194;
    private static final int VIEW_Y = 18;
    private static final int VIEW_HEIGHT = 118;
    private static final int SCOPES_Y = VIEW_Y + VIEW_HEIGHT + 4;
    private static final int ABOUT_Y = SCOPES_Y + 17;
    private static final int COST_Y = ABOUT_Y + 11;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int RIGHT_X = LEFT_X + LEFT_WIDTH + 8;
    private static final int RIGHT_WIDTH = WIDTH - 8 - RIGHT_X;
    private static final int FINISHES_Y = 28;
    private static final int CELL = 23;
    private static final int PER_ROW = 5;
    private static final int COLOR_Y = FINISHES_Y + CELL * 2 + 4;
    private static final int MIX_Y = COLOR_Y + 13;
    private static final int MIX_HEIGHT = 44;
    private static final int MIX_WIDTH = RIGHT_WIDTH - 14;
    private static final int HUE_X = RIGHT_X + MIX_WIDTH + 4;
    private static final int HUE_WIDTH = 10;
    private static final int DYES_Y = MIX_Y + MIX_HEIGHT + 5;
    private static final int DYE_STEP = 14;
    private static final int DYE_HEIGHT = 9;
    private static final int SECOND_Y = DYES_Y + 2 * DYE_HEIGHT + 5;
    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    /** A model that stands in the world just as it is in itself, for {@link PartPicker}. */
    private static final PartPicker.Spot AS_IT_IS = new PartPicker.Spot(Vec3.ZERO, 180.0F, 1.0, 0.0F, 0.0F);

    /** What the mouse has hold of. */
    private enum Hold {
        NOTHING, MIX, HUE, CAR
    }

    private PaintFinish finish;
    private DyeColor second;
    /** The color, as its place on the wheel, how much color there is in it, and how bright it is: each 0 to 1. */
    private float hue;
    private float saturation;
    private float brightness;
    /** The color exactly, if it was picked and not mixed (the three above don't come back as quite what went in); or -1. */
    private int exact = -1;
    private PaintScope scope = PaintScope.WHOLE;

    private float yaw = 38.0F;
    private float yawBefore = yaw;
    private Hold hold = Hold.NOTHING;
    private boolean dragged;
    /** The part the mouse is over, on the car; or null. */
    @Nullable
    private PartPicker.Hit over;

    private final Button[] groups = new Button[PaintScope.Group.ALL.size()];
    private Button spray;
    private Button fill;
    private EditBox hex;
    private boolean typing = true;

    public PaintBoothScreen(PaintBoothMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        finish = Paint.finish(menu.mixed());
        second = Paint.second(menu.mixed()) == null ? DyeColor.PURPLE : Paint.second(menu.mixed());
        mix(Paint.rgb(menu.mixed()));
    }

    @Override
    protected void init() {
        super.init();
        int width = (LEFT_WIDTH - 4) / groups.length;
        for (PaintScope.Group group : PaintScope.Group.ALL) {
            int i = group.ordinal();
            groups[i] = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.paint_booth." + group.name().toLowerCase(Locale.ROOT)), button -> scope = PaintScope.of(group))
                    .bounds(leftPos + LEFT_X + i * (width + 1), topPos + SCOPES_Y, width, 13).build());
        }
        fill = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.paint_booth.fill"), button -> send(PaintBoothPayload.FILL))
                .bounds(leftPos + LEFT_X, topPos + BUTTONS_Y, LEFT_WIDTH, 18).build());
        spray = addRenderableWidget(Button.builder(Component.empty(), button -> send(PaintBoothPayload.SPRAY))
                .bounds(leftPos + RIGHT_X, topPos + BUTTONS_Y, RIGHT_WIDTH, 18).build());
        hex = addRenderableWidget(new EditBox(font, leftPos + RIGHT_X + RIGHT_WIDTH - 50, topPos + COLOR_Y - 1, 50, 12, Component.translatable("gui.reikocars.paint_booth.hex")));
        hex.setMaxLength(7);
        hex.setFilter(text -> text.matches("#?[0-9a-fA-F]*"));
        hex.setResponder(text -> {
            String digits = text.startsWith("#") ? text.substring(1) : text;
            if (typing && digits.length() == 6) {
                mix(Integer.parseInt(digits, 16));
            }
        });
        showHex();
        refresh();
    }

    private void send(int action) {
        PacketDistributor.sendToServer(new PaintBoothPayload(action, paint(), scope.code()));
    }

    // ---- the paint ----

    private int rgb() {
        return exact >= 0 ? exact : Mth.hsvToRgb(Math.min(hue, 0.9999F), saturation, brightness) & 0xFFFFFF;
    }

    /** What's mixed. */
    private int paint() {
        return Paint.of(rgb(), finish, second);
    }

    private void mix(int rgb) {
        float[] hsv = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        hue = hsv[1] <= 0.0F ? hue : hsv[0]; // (a gray hasn't got one: leave the slider be)
        saturation = hsv[1];
        brightness = hsv[2];
        exact = rgb;
    }

    private void showHex() {
        if (hex != null && !hex.isFocused()) {
            typing = false;
            hex.setValue(Paint.hex(rgb()));
            typing = true;
        }
    }

    // ---- the car ----

    @Nullable
    private CarEntity car() {
        return minecraft.level != null && menu.carId() >= 0 && minecraft.level.getEntity(menu.carId()) instanceof CarEntity car ? car : null;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        yawBefore = yaw;
        if (hold != Hold.CAR && over == null) {
            yaw += 0.8F;
        }
        refresh();
    }

    private void refresh() {
        CarEntity car = car();
        boolean custom = car instanceof CustomCar;
        if (!custom || scope.slot() != null && !((CustomCar) car).build().has(scope.slot())) {
            scope = custom || scope.group() != null && car == null ? PaintScope.of(java.util.Objects.requireNonNullElse(scope.group(), PaintScope.Group.WHOLE)) : PaintScope.WHOLE;
        }
        for (PaintScope.Group group : PaintScope.Group.ALL) {
            groups[group.ordinal()].active = (custom || car != null && group == PaintScope.Group.WHOLE) && !PaintScope.of(group).spots(car).isEmpty();
            groups[group.ordinal()].setTooltip(groups[group.ordinal()].active || car == null ? null
                    : Tooltip.create(Component.translatable(custom ? "gui.reikocars.paint_booth.nothing" : "gui.reikocars.paint_booth.whole_only")));
        }
        PaintBoothBlockEntity.Status status = menu.status();
        spray.setMessage(Component.translatable(status == PaintBoothBlockEntity.Status.SPRAYING ? "gui.reikocars.paint_booth.spraying" : "gui.reikocars.paint_booth.spray"));
        Component no = whyNot(car, status);
        spray.active = no == null;
        spray.setTooltip(no == null ? null : Tooltip.create(no));
        boolean gun = SprayGunItem.toFill(minecraft.player, paint()) != null;
        List<PaintCost.Need> pot = PaintCost.of(paint(), 1);
        fill.active = gun && PaintCost.canPay(minecraft.player, pot);
        fill.setTooltip(Tooltip.create(!gun ? Component.translatable("gui.reikocars.paint_booth.no_gun")
                : Component.translatable("gui.reikocars.paint_booth.fill.about", SprayGunItem.FULL, list(pot))));
    }

    /** Why the paint can't go on, or null if it can. */
    @Nullable
    private Component whyNot(@Nullable CarEntity car, PaintBoothBlockEntity.Status status) {
        if (car == null || status != PaintBoothBlockEntity.Status.READY) {
            return Component.translatable("gui.reikocars.paint_booth." + status.name().toLowerCase(Locale.ROOT));
        }
        if (scope.spots(car).isEmpty()) {
            return Component.translatable("gui.reikocars.paint_booth.nothing");
        }
        if (PaintBoothBlockEntity.isDone(car, paint(), scope)) {
            return Component.translatable("gui.reikocars.paint_booth.done");
        }
        List<PaintCost.Need> needs = PaintCost.of(paint(), scope.pots(car));
        return PaintCost.canPay(minecraft.player, needs) ? null : Component.translatable("gui.reikocars.paint_booth.needs", list(needs));
    }

    private static Component list(List<PaintCost.Need> needs) {
        Component list = Component.empty();
        for (PaintCost.Need need : needs) {
            list = list.copy().append(list.getString().isEmpty() ? "" : ", ").append(Component.translatable("gui.reikocars.paint_booth.so_many", need.count(), need.displayName()));
        }
        return list;
    }

    // ---- drawing ----

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        tooltips(graphics, mouseX, mouseY);
    }

    private static void sunken(GuiGraphics graphics, int x0, int y0, int x1, int y1, int fill) {
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF373737);
        graphics.fill(x0, y0, x1 + 1, y1 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x1, y1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        showHex();
        drawView(graphics, Mth.lerp(partialTick, yawBefore, yaw), mouseX, mouseY);
        drawMix(graphics);
        for (Button group : groups) { // (a rim round the one that's picked)
            if (scope.group() != null && group == groups[scope.group().ordinal()] && group.active) {
                graphics.fill(group.getX() - 1, group.getY() - 1, group.getX() + group.getWidth() + 1, group.getY() + group.getHeight() + 1, 0xFFFFFFFF);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        CarEntity car = car();
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        if (car != null) {
            Component name = fit(car.getDisplayName(), WIDTH - 24 - font.width(title));
            graphics.drawString(font, name, WIDTH - 8 - font.width(name), titleLabelY, DIM, false);
        }
        graphics.drawString(font, finish.displayName(), RIGHT_X, FINISHES_Y - 10, LABEL_COLOR, false);
        graphics.drawString(font, Component.translatable("gui.reikocars.paint_booth.color"), RIGHT_X, COLOR_Y + 1, LABEL_COLOR, false);
        if (finish.hasSecond()) {
            graphics.drawString(font, Component.translatable("gui.reikocars.paint_booth.second"), RIGHT_X, SECOND_Y, LABEL_COLOR, false);
        }
        drawAbout(graphics, car);
    }

    /** The car in what's mixed, or a ball of it if there's no car. */
    private void drawView(GuiGraphics graphics, float yaw, int mouseX, int mouseY) {
        int x0 = leftPos + LEFT_X;
        int y0 = topPos + VIEW_Y;
        sunken(graphics, x0, y0, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT, 0xFF3A4048, 0xFF15171B);
        CarEntity car = car();
        PaintBoothBlockEntity.Status status = menu.status();
        float cx = x0 + LEFT_WIDTH / 2.0F;
        float cy = y0 + VIEW_HEIGHT * 0.5F;
        graphics.enableScissor(x0, y0, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT);
        over = null;
        boolean spraying = status == PaintBoothBlockEntity.Status.SPRAYING;
        if (car instanceof CustomCar custom) {
            if (!spraying && hold == Hold.NOTHING && mouseX >= x0 && mouseX < x0 + LEFT_WIDTH && mouseY >= y0 && mouseY < y0 + VIEW_HEIGHT) {
                over = pick(custom, cx, cy, yaw, mouseX, mouseY);
            }
            Build build = custom.build();
            int frame = custom.color();
            for (PaintScope.Spot spot : spraying ? List.<PaintScope.Spot>of() : scope.spots(custom)) {
                if (spot.slot() == null) {
                    frame = paint();
                } else {
                    build = build.with(spot.slot(), build.get(spot.slot()).withColor(paint()));
                }
            }
            PartPreview.draw(graphics, custom.carType(), build, frame, custom.livery(), cx, cy, carWidth(), yaw);
        } else if (car != null) {
            CarRenderer.preview(graphics, car, spraying ? car.color() : paint(), cx, cy, carWidth(), yaw);
        } else {
            PaintSwatch.draw(graphics, paint(), cx, y0 + 44.0F, 32.0F);
        }
        graphics.disableScissor();
        // (Whatever's over the car has to be in front of it.)
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        if (spraying) {
            int done = Math.round((LEFT_WIDTH - 20) * menu.progress());
            graphics.fill(x0 + 10, y0 + VIEW_HEIGHT - 10, x0 + LEFT_WIDTH - 10, y0 + VIEW_HEIGHT - 5, 0xFF000000);
            graphics.fill(x0 + 10, y0 + VIEW_HEIGHT - 10, x0 + 10 + done, y0 + VIEW_HEIGHT - 5, 0xFF000000 | rgb());
        } else if (car == null || status != PaintBoothBlockEntity.Status.READY) {
            List<FormattedCharSequence> lines = font.split(Component.translatable("gui.reikocars.paint_booth." + status.name().toLowerCase(Locale.ROOT)), LEFT_WIDTH - 20);
            int y = y0 + VIEW_HEIGHT - 4 - lines.size() * 10;
            graphics.fill(x0, y - 3, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT, 0xA0000000);
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, x0 + (LEFT_WIDTH - font.width(line)) / 2, y, 0xFFE8EAED, false);
                y += 10;
            }
        }
        graphics.pose().popPose();
    }

    private static float carWidth() {
        return LEFT_WIDTH * 0.8F;
    }

    /** What part the mouse is over on the car as it's drawn, the nearest; or null. */
    @Nullable
    private static PartPicker.Hit pick(CustomCar car, float cx, float cy, float yaw, double mouseX, double mouseY) {
        PoseStack pose = new PoseStack();
        pose.translate(cx, cy, 0.0F);
        CustomCarIcons.pose(pose, car.frame(), car.build(), carWidth(), yaw);
        Matrix4f back = pose.last().pose().invert(new Matrix4f());
        Vector3f from = back.transformPosition((float) mouseX, (float) mouseY, 1000.0F, new Vector3f()).mul(16.0F);
        Vector3f to = back.transformPosition((float) mouseX, (float) mouseY, -1000.0F, new Vector3f()).mul(16.0F);
        Vec3 eye = new Vec3(from);
        Vec3 way = new Vec3(to).subtract(eye);
        List<PartPicker.Hit> hits = PartPicker.along(AS_IT_IS, car.layout(), eye, way, way.length());
        for (PartPicker.Hit hit : hits) { // through the glass and past what isn't painted, to what is
            if (hit.slot() == null || Assembly.takesPaint(car.layout(), hit.slot())) {
                return hit;
            }
        }
        return null;
    }

    /** Which of it's to be painted, what's on that now, and what it takes. */
    private void drawAbout(GuiGraphics graphics, @Nullable CarEntity car) {
        if (car == null) {
            graphics.drawString(font, fit(Component.translatable("gui.reikocars.paint_booth.gun_only"), LEFT_WIDTH), LEFT_X, ABOUT_Y, DIM, false);
        } else {
            Component what = scope.describe(car);
            Integer now = null;
            if (car instanceof CustomCar custom) {
                Fitted fitted = scope.slot() == null ? null : custom.build().get(scope.slot());
                now = fitted != null ? (Integer) fitted.color() : scope.group() == PaintScope.Group.FRAME ? (Integer) custom.color() : null;
            } else {
                now = car.color();
            }
            graphics.drawString(font, fit(what, LEFT_WIDTH - 90), LEFT_X, ABOUT_Y, LABEL_COLOR, false);
            if (now != null) {
                Component on = fit(Paint.describe(now), 80);
                int width = font.width(on);
                graphics.drawString(font, on, LEFT_X + LEFT_WIDTH - width, ABOUT_Y, DIM, false);
                graphics.fill(LEFT_X + LEFT_WIDTH - width - 11, ABOUT_Y, LEFT_X + LEFT_WIDTH - width - 3, ABOUT_Y + 8, 0xFF373737);
                graphics.fill(LEFT_X + LEFT_WIDTH - width - 10, ABOUT_Y + 1, LEFT_X + LEFT_WIDTH - width - 4, ABOUT_Y + 7, 0xFF000000 | Paint.rgb(now));
            }
        }
        int x = LEFT_X;
        for (PaintCost.Need need : needs(car)) {
            graphics.renderFakeItem(need.example(), x, COST_Y);
            boolean enough = PaintCost.isFree(minecraft.player) || need.held(minecraft.player) >= need.count();
            String count = "x" + need.count();
            graphics.drawString(font, count, x + 18, COST_Y + 5, enough ? LABEL_COLOR : BAD, false);
            x += 24 + font.width(count);
        }
        if (PaintCost.isFree(minecraft.player)) {
            graphics.drawString(font, Component.translatable("gui.reikocars.paint_booth.free"), x + 2, COST_Y + 5, DIM, false);
        }
    }

    /** What it takes to paint what's picked; or to fill a spray gun, if there's no car. */
    private List<PaintCost.Need> needs(@Nullable CarEntity car) {
        return PaintCost.of(paint(), car == null ? 1 : scope.pots(car));
    }

    private void drawMix(GuiGraphics graphics) {
        int x0 = leftPos + RIGHT_X;
        for (PaintFinish each : PaintFinish.SPRAYED) {
            int x = x0 + each.ordinal() % PER_ROW * (CELL + 1);
            int y = topPos + FINISHES_Y + each.ordinal() / PER_ROW * CELL;
            boolean picked = each == finish;
            graphics.fill(x, y, x + CELL, y + CELL - 1, picked ? 0xFFFFFFFF : 0xFF8B8B8B);
            graphics.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 2, picked ? 0xFF4A5058 : 0xFFA9A9A9);
            PaintSwatch.draw(graphics, Paint.of(rgb(), each, second), x + CELL / 2.0F, y + (CELL - 1) / 2.0F, 9.0F);
        }
        // Across: how much color there is in it. Up: how bright it is.
        int y0 = topPos + MIX_Y;
        sunken(graphics, x0, y0, x0 + MIX_WIDTH, y0 + MIX_HEIGHT, 0xFF000000);
        for (int i = 0; i < MIX_WIDTH; i++) {
            graphics.fillGradient(x0 + i, y0, x0 + i + 1, y0 + MIX_HEIGHT, 0xFF000000 | Mth.hsvToRgb(Math.min(hue, 0.9999F), i / (MIX_WIDTH - 1.0F), 1.0F), 0xFF000000);
        }
        int hx = leftPos + HUE_X;
        sunken(graphics, hx, y0, hx + HUE_WIDTH, y0 + MIX_HEIGHT, 0xFF000000);
        for (int i = 0; i < MIX_HEIGHT; i++) {
            graphics.fill(hx, y0 + i, hx + HUE_WIDTH, y0 + i + 1, 0xFF000000 | Mth.hsvToRgb(i / (float) MIX_HEIGHT, 1.0F, 1.0F));
        }
        int hy = y0 + Math.round(hue * (MIX_HEIGHT - 1));
        graphics.fill(hx - 2, hy - 1, hx + HUE_WIDTH + 2, hy + 2, 0xFF202020);
        graphics.fill(hx - 1, hy, hx + HUE_WIDTH + 1, hy + 1, 0xFFFFFFFF);
        int mx = x0 + Math.round(saturation * (MIX_WIDTH - 1));
        int my = y0 + Math.round((1.0F - brightness) * (MIX_HEIGHT - 1));
        graphics.fill(mx - 3, my - 3, mx + 4, my + 4, 0xFF202020);
        graphics.fill(mx - 2, my - 2, mx + 3, my + 3, 0xFFFFFFFF);
        graphics.fill(mx - 1, my - 1, mx + 2, my + 2, 0xFF000000 | rgb());
        for (int i = 0; i < PaintCost.DYES.size(); i++) {
            int x = x0 + i % 8 * (DYE_STEP + 1);
            dye(graphics, x, topPos + DYES_Y + i / 8 * DYE_HEIGHT, DYE_STEP, PaintCost.DYES.get(i), Paint.rgb(PaintCost.DYES.get(i)) == rgb());
            if (finish.hasSecond()) {
                dye(graphics, x0 + 51 + i % 8 * 9, topPos + SECOND_Y - 4 + i / 8 * DYE_HEIGHT, 8, PaintCost.DYES.get(i), PaintCost.DYES.get(i) == second);
            }
        }
    }

    private static void dye(GuiGraphics graphics, int x, int y, int width, DyeColor dye, boolean picked) {
        graphics.fill(x, y, x + width, y + DYE_HEIGHT - 1, picked ? 0xFFFFFFFF : 0xFF555555);
        graphics.fill(x + 1, y + 1, x + width - 1, y + DYE_HEIGHT - 2, 0xFF000000 | Paint.rgb(dye));
    }

    // ---- the mouse ----

    @Nullable
    private PaintFinish finishAt(double mouseX, double mouseY) {
        int column = Mth.floor((mouseX - leftPos - RIGHT_X) / (CELL + 1));
        int row = Mth.floor((mouseY - topPos - FINISHES_Y) / CELL);
        int at = row * PER_ROW + column;
        return column < 0 || column >= PER_ROW || row < 0 || at >= PaintFinish.SPRAYED.size() ? null : PaintFinish.SPRAYED.get(at);
    }

    @Nullable
    private DyeColor dyeAt(double mouseX, double mouseY, int x0, int y0, int step) {
        int column = Mth.floor((mouseX - leftPos - x0) / step);
        int row = Mth.floor((mouseY - topPos - y0) / DYE_HEIGHT);
        return column < 0 || column >= 8 || row < 0 || row >= 2 ? null : PaintCost.DYES.get(row * 8 + column);
    }

    @Nullable
    private DyeColor firstAt(double mouseX, double mouseY) {
        return dyeAt(mouseX, mouseY, RIGHT_X, DYES_Y, DYE_STEP + 1);
    }

    @Nullable
    private DyeColor secondAt(double mouseX, double mouseY) {
        return finish.hasSecond() ? dyeAt(mouseX, mouseY, RIGHT_X + 51, SECOND_Y - 4, 9) : null;
    }

    private void tooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hold != Hold.NOTHING) {
            return;
        }
        PaintFinish pointed = finishAt(mouseX, mouseY);
        DyeColor dye = firstAt(mouseX, mouseY) != null ? firstAt(mouseX, mouseY) : secondAt(mouseX, mouseY);
        if (pointed != null) {
            List<Component> lines = new ArrayList<>(List.of(pointed.displayName(), pointed.about().copy().withStyle(ChatFormatting.GRAY)));
            wrapped(graphics, lines, mouseX, mouseY);
        } else if (dye != null) {
            graphics.renderTooltip(font, Component.translatable("color.minecraft." + dye.getName()), mouseX, mouseY);
        } else if (over != null && car() instanceof CustomCar custom) {
            Fitted fitted = over.slot() == null ? null : custom.build().get(over.slot());
            int now = fitted == null ? custom.color() : fitted.color();
            int rust = fitted == null ? custom.frameRust() : fitted.rust();
            wrapped(graphics, List.of(over.slot() == null ? Component.translatable("custom.reikocars.panel.frame") : custom.frame().slotName(over.slot()), Paint.swatch(now),
                    rust > Rust.CLEAN ? Component.translatable("custom.reikocars.paint_flakes").withStyle(ChatFormatting.RED)
                            : Component.translatable("gui.reikocars.paint_booth.pick").withStyle(ChatFormatting.DARK_GRAY)), mouseX, mouseY);
        } else {
            int x = mouseX - leftPos - LEFT_X;
            for (PaintCost.Need need : needs(car())) {
                int width = 24 + font.width("x" + need.count());
                if (x >= 0 && x < width && mouseY >= topPos + COST_Y && mouseY < topPos + COST_Y + 16) {
                    wrapped(graphics, List.of(need.displayName(), Component.translatable("gui.reikocars.paint_booth.have", need.held(minecraft.player), need.count())
                            .withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
                    return;
                }
                x -= width;
            }
        }
    }

    private void wrapped(GuiGraphics graphics, List<Component> lines, int mouseX, int mouseY) {
        graphics.renderTooltip(font, lines.stream().flatMap(line -> font.split(line, 170).stream()).toList(), mouseX, mouseY);
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (!hex.isMouseOver(mouseX, mouseY)) {
            hex.setFocused(false);
        }
        if (x >= LEFT_X && x < LEFT_X + LEFT_WIDTH && y >= VIEW_Y && y < VIEW_Y + VIEW_HEIGHT && button <= 1) {
            if (button == 1 && over != null && car() instanceof CustomCar custom) {
                // Takes the paint off the part, as a color to mix.
                Fitted fitted = over.slot() == null ? null : custom.build().get(over.slot());
                take(fitted == null ? custom.color() : fitted.color());
                click();
            } else if (button == 0) {
                hold = Hold.CAR;
                dragged = false;
            }
            return true;
        }
        if (button == 0) {
            PaintFinish picked = finishAt(mouseX, mouseY);
            DyeColor first = firstAt(mouseX, mouseY);
            DyeColor other = secondAt(mouseX, mouseY);
            if (picked != null || first != null || other != null) {
                if (picked != null) {
                    finish = picked;
                } else if (first != null) {
                    mix(Paint.rgb(first));
                } else {
                    second = other;
                }
                click();
                refresh();
                return true;
            }
            hold = y < MIX_Y || y >= MIX_Y + MIX_HEIGHT ? Hold.NOTHING : x >= RIGHT_X && x < RIGHT_X + MIX_WIDTH ? Hold.MIX
                    : x >= HUE_X && x < HUE_X + HUE_WIDTH ? Hold.HUE : Hold.NOTHING;
            if (hold != Hold.NOTHING) {
                slide(mouseX, mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void take(int paint) {
        finish = Paint.finish(paint);
        second = Paint.second(paint) == null ? second : Paint.second(paint);
        mix(Paint.rgb(paint));
    }

    private void slide(double mouseX, double mouseY) {
        float down = (float) Mth.clamp((mouseY - topPos - MIX_Y) / (MIX_HEIGHT - 1.0), 0.0, 1.0);
        exact = -1;
        if (hold == Hold.HUE) {
            hue = down;
        } else {
            saturation = (float) Mth.clamp((mouseX - leftPos - RIGHT_X) / (MIX_WIDTH - 1.0), 0.0, 1.0);
            brightness = 1.0F - down;
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        switch (hold) {
            case MIX, HUE -> slide(mouseX, mouseY);
            case CAR -> {
                dragged |= Math.abs(dragX) + Math.abs(dragY) > 0.5;
                yaw += (float) dragX * 1.2F;
                yawBefore = yaw;
            }
            default -> {
                return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        Hold was = hold;
        hold = Hold.NOTHING;
        if (was == Hold.CAR && !dragged && car() instanceof CustomCar custom && menu.status() != PaintBoothBlockEntity.Status.SPRAYING) {
            PartPicker.Hit hit = pick(custom, leftPos + LEFT_X + LEFT_WIDTH / 2.0F, topPos + VIEW_Y + VIEW_HEIGHT * 0.5F, yaw, mouseX, mouseY);
            PartSlot slot = hit == null ? null : hit.slot();
            scope = hit == null || scope.slot() != null && scope.slot() == slot ? PaintScope.WHOLE : PaintScope.of(slot);
            click();
            refresh();
        }
        return was != Hold.NOTHING || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (hex.isFocused() && key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) { // (the inventory key is a letter that isn't in a number, but still)
            return hex.keyPressed(key, scan, modifiers) || hex.canConsumeInput();
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
