package com.reiko.cars.client.interior;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.SewingMenu;
import com.reiko.cars.interior.Sewn;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.network.SewPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintCost;
import com.reiko.economy.client.screen.ShopScreenBase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Sewing Machine's screen: a part of the nearest custom car (or a few parts to try it on, if there isn't one) in what's made up, over
 * what a roll of that takes; and on the right the fabric, the pattern, and the three colors.
 */
public final class SewingScreen extends ShopScreenBase<SewingMenu> {
    private static final int WIDTH = 336;
    private static final int HEIGHT = 214;
    private static final int LEFT_X = 8;
    private static final int LEFT_WIDTH = 194;
    private static final int VIEW_Y = 18;
    private static final int VIEW_HEIGHT = 122;
    private static final int NAME_Y = VIEW_Y + VIEW_HEIGHT + 5;
    private static final int COST_Y = NAME_Y + 19;
    private static final int BUTTONS_Y = HEIGHT - 26;
    private static final int RIGHT_X = LEFT_X + LEFT_WIDTH + 8;
    private static final int RIGHT_WIDTH = WIDTH - 8 - RIGHT_X;
    /** The swatches, eight to a row: how big, and how big each one's picture is. */
    private static final int CELL = 14;
    private static final int SWATCH = 24;
    private static final int FABRICS_Y = 28;
    private static final int STITCHES_Y = FABRICS_Y + CELL + 13;
    private static final int COLORS_Y = STITCHES_Y + CELL + 5;
    private static final int COLOR_WIDTH = 38;
    private static final int COLOR_HEIGHT = 14;
    private static final int HEX_Y = COLORS_Y + COLOR_HEIGHT + 4;
    private static final int MIX_Y = HEX_Y + 14;
    private static final int MIX_HEIGHT = 40;
    private static final int MIX_WIDTH = RIGHT_WIDTH - 14;
    private static final int HUE_X = RIGHT_X + MIX_WIDTH + 4;
    private static final int HUE_WIDTH = 10;
    private static final int DYES_Y = MIX_Y + MIX_HEIGHT + 5;
    private static final int DYE_STEP = 15;
    private static final int DYE_HEIGHT = 9;
    private static final int DIM = 0xFF5B6470;
    private static final int BAD = 0xFFB3261E;
    private static final String[] COLORS = {"main", "insert", "thread"};
    /** How near a car has to be to try things on. */
    private static final double NEAR = 12.0;
    /** What to try it on without one. */
    private static final List<String> SHOWN = List.of("seat_leather", "seat_rally", "door_plain", "dash_basic", "wheel_sport", "saddle_spring");

    /** What the mouse has hold of. */
    private enum Hold {
        NOTHING, MIX, HUE, PART
    }

    /** What was made up last, for the next time. */
    private static Upholstery last = Upholstery.PLAIN;

    /** Whether whoever's playing has turned the part, or gone on to another: they don't need telling again. */
    private static boolean told;

    /** One of the little squares of cloth. */
    private static final class Swatch {
        private final ResourceLocation id;
        private final DynamicTexture texture;
        @Nullable
        private Upholstery shows;

        Swatch(String name) {
            id = ReikoCars.id("dynamic/sewing/" + name);
            texture = new DynamicTexture(new NativeImage(SWATCH, SWATCH, false));
            net.minecraft.client.Minecraft.getInstance().getTextureManager().register(id, texture);
        }

        void show(Upholstery cover) {
            NativeImage image = texture.getPixels();
            if (cover.equals(shows) || image == null) {
                return;
            }
            int[] texels = Sewn.swatch(cover, SWATCH, 0);
            for (int i = 0; i < texels.length; i++) {
                image.setPixelRGBA(i % SWATCH, i / SWATCH, texels[i]);
            }
            texture.upload();
            shows = cover;
        }
    }

    private final List<Swatch> fabrics = new ArrayList<>();
    private final List<Swatch> stitches = new ArrayList<>();
    private Upholstery cover;
    /** Which of its colors is being mixed: 0 to 2. */
    private int color;
    private float hue;
    private float saturation;
    private float brightness;

    /** What it's shown on. */
    private final List<Fitted> parts = new ArrayList<>();
    private int shown;
    private float yaw = -32.0F;
    private float yawBefore = yaw;
    private Hold hold = Hold.NOTHING;
    private Button one;
    private Button many;
    private EditBox hex;
    private boolean typing = true;

    public SewingScreen(SewingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, HEIGHT);
        ItemStack held = inventory.player.getMainHandItem();
        cover = held.getItem() instanceof UpholsteryItem ? UpholsteryItem.of(held) : last;
        CustomCar car = inventory.player.level().getEntitiesOfClass(CustomCar.class, inventory.player.getBoundingBox().inflate(NEAR)).stream()
                .min(java.util.Comparator.comparingDouble(near -> near.distanceToSqr(inventory.player))).orElse(null);
        if (car != null) {
            List<CustomPart> seen = new ArrayList<>();
            for (PartSlot slot : Assembly.covered(car.build())) {
                Fitted fitted = car.build().get(slot);
                if (!seen.contains(fitted.part())) { // (one door's enough)
                    seen.add(fitted.part());
                    parts.add(fitted);
                }
            }
        }
        if (parts.isEmpty()) {
            SHOWN.stream().map(CustomParts::get).forEach(part -> parts.add(Fitted.tight(part)));
        }
        mixing(0);
    }

    @Override
    protected void init() {
        super.init();
        if (fabrics.isEmpty()) {
            Fabric.ALL.forEach(fabric -> fabrics.add(new Swatch(fabric.id())));
            Stitch.ALL.forEach(stitch -> stitches.add(new Swatch("stitch_" + stitch.id())));
        }
        addRenderableWidget(Button.builder(Component.literal("<"), button -> step(-1)).bounds(leftPos + LEFT_X, topPos + NAME_Y - 3, 14, 14).build());
        addRenderableWidget(Button.builder(Component.literal(">"), button -> step(1)).bounds(leftPos + LEFT_X + LEFT_WIDTH - 14, topPos + NAME_Y - 3, 14, 14).build());
        one = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.sewing_machine.one"), button -> sew(1))
                .bounds(leftPos + LEFT_X, topPos + BUTTONS_Y, LEFT_WIDTH, 18).build());
        many = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.sewing_machine.many", SewingMenu.MANY), button -> sew(SewingMenu.MANY))
                .bounds(leftPos + RIGHT_X, topPos + BUTTONS_Y, RIGHT_WIDTH, 18).build());
        hex = addRenderableWidget(new EditBox(font, leftPos + RIGHT_X + RIGHT_WIDTH - 50, topPos + HEX_Y - 2, 50, 12, Component.translatable("gui.reikocars.paint_booth.hex")));
        hex.setMaxLength(7);
        hex.setFilter(text -> text.matches("#?[0-9a-fA-F]*"));
        hex.setResponder(text -> {
            String digits = text.startsWith("#") ? text.substring(1) : text;
            if (typing && digits.length() == 6) {
                set(Integer.parseInt(digits, 16));
                mixing(color);
            }
        });
        showHex();
        refresh();
    }

    @Override
    public void removed() {
        super.removed();
        last = cover;
        for (List<Swatch> row : List.of(fabrics, stitches)) {
            row.forEach(swatch -> minecraft.getTextureManager().release(swatch.id));
            row.clear();
        }
    }

    private void sew(int rolls) {
        PacketDistributor.sendToServer(new SewPayload(cover, rolls));
    }

    private void step(int way) {
        shown = Math.floorMod(shown + way, parts.size());
    }

    // ---- what's made up ----

    private int rgb() {
        return color == 0 ? cover.main() : color == 1 ? cover.insert() : cover.thread();
    }

    /** Gives the color that's being mixed another. */
    private void set(int rgb) {
        cover = new Upholstery(cover.fabric(), cover.stitch(), color == 0 ? rgb : cover.main(), color == 1 ? rgb : cover.insert(), color == 2 ? rgb : cover.thread());
    }

    /** Goes over to mixing color {@code which}. */
    private void mixing(int which) {
        color = which;
        int rgb = rgb();
        float[] hsv = java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null);
        hue = hsv[1] <= 0.0F ? hue : hsv[0]; // (a gray hasn't got one: leave the slider be)
        saturation = hsv[1];
        brightness = hsv[2];
    }

    private void showHex() {
        if (hex != null && !hex.isFocused()) {
            typing = false;
            hex.setValue(Paint.hex(rgb()));
            typing = true;
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        yawBefore = yaw;
        if (hold != Hold.PART) {
            yaw += 0.7F;
        }
        refresh();
    }

    private void refresh() {
        one.active = menu.canSew(cover.fabric(), 1);
        many.active = menu.canSew(cover.fabric(), SewingMenu.MANY);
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
        int x0 = leftPos + LEFT_X;
        int y0 = topPos + VIEW_Y;
        sunken(graphics, x0, y0, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT, 0xFF1C1F24);
        graphics.fillGradient(x0, y0, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT, 0xFF4A4038, 0xFF1B1714);
        Fitted on = parts.get(shown);
        graphics.enableScissor(x0, y0, x0 + LEFT_WIDTH, y0 + VIEW_HEIGHT);
        PartPreview.draw(graphics, on.part(), Paint.rgb(on.color()), cover, x0 + LEFT_WIDTH / 2.0F, y0 + VIEW_HEIGHT * 0.52F, LEFT_WIDTH - 16, VIEW_HEIGHT - 16,
                Mth.lerp(partialTick, yawBefore, yaw));
        graphics.disableScissor();
        drawSwatches(graphics);
        drawColors(graphics);
        drawMix(graphics);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, fit(cover.fabric().displayName(), RIGHT_WIDTH), RIGHT_X, FABRICS_Y - 10, LABEL_COLOR, false);
        graphics.drawString(font, fit(cover.stitch().displayName(), RIGHT_WIDTH), RIGHT_X, STITCHES_Y - 10, LABEL_COLOR, false);
        graphics.drawString(font, Component.translatable("gui.reikocars.paint_booth.color"), RIGHT_X, HEX_Y, LABEL_COLOR, false);
        Component name = fit(parts.get(shown).part().displayName(), LEFT_WIDTH - 34);
        graphics.drawString(font, name, LEFT_X + (LEFT_WIDTH - font.width(name)) / 2, NAME_Y, LABEL_COLOR, false);
        int x = LEFT_X;
        boolean free = minecraft.player.hasInfiniteMaterials();
        for (SizedIngredient material : cover.fabric().materials()) {
            graphics.renderFakeItem(example(material), x, COST_Y);
            String count = "x" + material.count();
            graphics.drawString(font, count, x + 18, COST_Y + 5, free || menu.carried(material) >= material.count() ? LABEL_COLOR : BAD, false);
            x += 24 + font.width(count);
        }
        graphics.drawString(font, fit(Component.translatable(free ? "gui.reikocars.paint_booth.free" : "gui.reikocars.sewing_machine.each"), LEFT_X + LEFT_WIDTH - x - 2), x + 2, COST_Y + 5, DIM, false);
    }

    /** One of the things {@code material} can be, each for a second or so. */
    private static ItemStack example(SizedIngredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
    }

    private void drawSwatches(GuiGraphics graphics) {
        for (Fabric fabric : Fabric.ALL) {
            // (In the main color, with the other one where it's woven in.)
            fabrics.get(fabric.ordinal()).show(new Upholstery(fabric, Stitch.PLAIN, cover.insert(), cover.main(), cover.thread()));
            drawSwatch(graphics, fabrics.get(fabric.ordinal()), fabric.ordinal(), FABRICS_Y, fabric == cover.fabric());
        }
        for (Stitch stitch : Stitch.ALL) {
            stitches.get(stitch.ordinal()).show(new Upholstery(cover.fabric(), stitch, cover.main(), cover.insert(), cover.thread()));
            drawSwatch(graphics, stitches.get(stitch.ordinal()), stitch.ordinal(), STITCHES_Y, stitch == cover.stitch());
        }
    }

    private void drawSwatch(GuiGraphics graphics, Swatch swatch, int column, int row, boolean picked) {
        int x = leftPos + RIGHT_X + column * (CELL + 1) - 1;
        int y = topPos + row;
        graphics.fill(x, y, x + CELL, y + CELL, picked ? 0xFFFFFFFF : 0xFF555555);
        if (picked) {
            graphics.fill(x + 1, y + CELL + 1, x + CELL - 1, y + CELL + 2, 0xFF373737);
        }
        graphics.blit(swatch.id, x + 1, y + 1, CELL - 2, CELL - 2, 0.0F, 0.0F, SWATCH, SWATCH, SWATCH, SWATCH);
    }

    private void drawColors(GuiGraphics graphics) {
        int[] rgb = {cover.main(), cover.insert(), cover.thread()};
        for (int i = 0; i < 3; i++) {
            int x = leftPos + RIGHT_X + i * (COLOR_WIDTH + 2);
            int y = topPos + COLORS_Y;
            graphics.fill(x, y, x + COLOR_WIDTH, y + COLOR_HEIGHT, i == color ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(x + 1, y + 1, x + COLOR_WIDTH - 1, y + COLOR_HEIGHT - 1, 0xFF000000 | rgb[i]);
            Component name = Component.translatable("gui.reikocars.sewing_machine." + COLORS[i]);
            boolean light = (rgb[i] >> 16 & 255) * 3 + (rgb[i] >> 8 & 255) * 6 + (rgb[i] & 255) > 1300;
            graphics.drawString(font, name, x + (COLOR_WIDTH - font.width(name)) / 2, y + 3, light ? 0xFF202020 : 0xFFF0F0F0, false);
        }
    }

    private void drawMix(GuiGraphics graphics) {
        // Across: how much color there is in it. Up: how bright it is.
        int x0 = leftPos + RIGHT_X;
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
            int rgb = Paint.rgb(PaintCost.DYES.get(i));
            int x = x0 + i % 8 * DYE_STEP;
            int y = topPos + DYES_Y + i / 8 * DYE_HEIGHT;
            graphics.fill(x, y, x + DYE_STEP - 1, y + DYE_HEIGHT - 1, rgb == rgb() ? 0xFFFFFFFF : 0xFF555555);
            graphics.fill(x + 1, y + 1, x + DYE_STEP - 2, y + DYE_HEIGHT - 2, 0xFF000000 | rgb);
        }
    }

    // ---- the mouse ----

    /** Which swatch of the row at {@code row} the mouse is on, or -1. */
    private int swatchAt(double mouseX, double mouseY, int row) {
        double y = mouseY - topPos - row;
        int column = Mth.floor((mouseX - leftPos - RIGHT_X + 1) / (CELL + 1));
        return y < 0 || y >= CELL || column < 0 || column >= 8 ? -1 : column;
    }

    private int colorAt(double mouseX, double mouseY) {
        double y = mouseY - topPos - COLORS_Y;
        int column = Mth.floor((mouseX - leftPos - RIGHT_X) / (COLOR_WIDTH + 2));
        return y < 0 || y >= COLOR_HEIGHT || column < 0 || column >= 3 ? -1 : column;
    }

    @Nullable
    private DyeColor dyeAt(double mouseX, double mouseY) {
        int column = Mth.floor((mouseX - leftPos - RIGHT_X) / DYE_STEP);
        int row = Mth.floor((mouseY - topPos - DYES_Y) / DYE_HEIGHT);
        return column < 0 || column >= 8 || row < 0 || row >= 2 ? null : PaintCost.DYES.get(row * 8 + column);
    }

    private boolean overPart(double mouseX, double mouseY) {
        double x = mouseX - leftPos - LEFT_X;
        double y = mouseY - topPos - VIEW_Y;
        return x >= 0 && x < LEFT_WIDTH && y >= 0 && y < VIEW_HEIGHT;
    }

    private void tooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hold != Hold.NOTHING) {
            return;
        }
        int fabric = swatchAt(mouseX, mouseY, FABRICS_Y);
        int stitch = swatchAt(mouseX, mouseY, STITCHES_Y);
        DyeColor dye = dyeAt(mouseX, mouseY);
        if (fabric >= 0) {
            Fabric pointed = Fabric.ALL.get(fabric);
            List<Component> lines = new ArrayList<>(List.of(pointed.displayName()));
            for (SizedIngredient material : pointed.materials()) {
                lines.add(Component.translatable("gui.reikocars.paint_booth.so_many", material.count(), example(material).getHoverName()).withStyle(ChatFormatting.GRAY));
            }
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        } else if (stitch >= 0) {
            graphics.renderTooltip(font, Stitch.ALL.get(stitch).displayName(), mouseX, mouseY);
        } else if (dye != null) {
            graphics.renderTooltip(font, Component.translatable("color.minecraft." + dye.getName()), mouseX, mouseY);
        } else if (!told && overPart(mouseX, mouseY)) {
            graphics.renderTooltip(font, font.split(Component.translatable("gui.reikocars.sewing_machine.take").withStyle(ChatFormatting.GRAY), 170), mouseX, mouseY);
        }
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
        if (overPart(mouseX, mouseY) && button <= 1) {
            told = true;
            if (button == 1) {
                cover = parts.get(shown).covering();
                mixing(color);
                click();
                refresh();
            } else {
                hold = Hold.PART;
            }
            return true;
        }
        if (button == 0) {
            int fabric = swatchAt(mouseX, mouseY, FABRICS_Y);
            int stitch = swatchAt(mouseX, mouseY, STITCHES_Y);
            int picked = colorAt(mouseX, mouseY);
            DyeColor dye = dyeAt(mouseX, mouseY);
            if (fabric >= 0 || stitch >= 0 || picked >= 0 || dye != null) {
                if (fabric >= 0) {
                    cover = new Upholstery(Fabric.ALL.get(fabric), cover.stitch(), cover.main(), cover.insert(), cover.thread());
                } else if (stitch >= 0) {
                    cover = new Upholstery(cover.fabric(), Stitch.ALL.get(stitch), cover.main(), cover.insert(), cover.thread());
                } else if (picked >= 0) {
                    mixing(picked);
                } else {
                    set(Paint.rgb(dye));
                    mixing(color);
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

    private void slide(double mouseX, double mouseY) {
        float down = (float) Mth.clamp((mouseY - topPos - MIX_Y) / (MIX_HEIGHT - 1.0), 0.0, 1.0);
        if (hold == Hold.HUE) {
            hue = down;
        } else {
            saturation = (float) Mth.clamp((mouseX - leftPos - RIGHT_X) / (MIX_WIDTH - 1.0), 0.0, 1.0);
            brightness = 1.0F - down;
        }
        set(Mth.hsvToRgb(Math.min(hue, 0.9999F), saturation, brightness) & 0xFFFFFF);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        switch (hold) {
            case MIX, HUE -> slide(mouseX, mouseY);
            case PART -> {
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
        return was != Hold.NOTHING || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (overPart(mouseX, mouseY) && scrollY != 0.0) {
            step(scrollY < 0.0 ? 1 : -1);
            told = true;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (hex.isFocused() && key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            return hex.keyPressed(key, scan, modifiers) || hex.canConsumeInput();
        }
        return super.keyPressed(key, scan, modifiers);
    }
}
