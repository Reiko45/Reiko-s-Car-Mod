package com.reiko.cars.client.home;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Room;
import com.reiko.cars.home.Ware;
import com.reiko.economy.api.EconomyApi;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;

/** What an open food truck has out: something of everything it sells on the counter, and what each costs on the menu board beside it. */
public final class CounterView {
    private static final double GOODS = 32.0;
    private static final double WRITING = 20.0;
    /** How big what's on the counter is, in pixels. */
    private static final float BIG = 3.6F;
    private static final float LINE = 10.0F;

    private CounterView() {
    }

    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        if (distance > GOODS || !car.home().isServing()) {
            return;
        }
        List<Ware> wares = car.home().wares();
        if (wares.isEmpty()) {
            return;
        }
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        light = com.reiko.cars.home.Home.lit(light);
        List<float[]> spots = Room.points(car.layout(), "counter_spots");
        int spot = 0;
        for (Ware ware : wares) {
            if (ware.stock() > 0 && spot < spots.size()) {
                float[] at = spots.get(spot++);
                pose.pushPose();
                pose.translate(at[0], at[1] + BIG / 2.0F, at[2]);
                pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
                pose.scale(BIG, BIG, BIG);
                Minecraft.getInstance().getItemRenderer().renderStatic(ware.item(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, car.level(), car.getId() + spot);
                pose.popPose();
            }
        }
        CustomPart board = car.build().part(PartSlot.MENU_BOARD);
        float[] size = board == null || distance > WRITING ? null : Room.board(car.layout());
        List<float[]> face = size == null ? List.of() : Room.points(car.layout(), "menu_face");
        if (!face.isEmpty()) {
            float[] at = face.getFirst();
            pose.pushPose();
            pose.translate(at[0] + (board.is("menu_lit") ? 1.32F : board.is("menu_neon") ? 0.86F : 0.76F), at[1], at[2]); // (as thick as it is)
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            float edge = board.is("menu_neon") ? 3.6F : 1.8F; // (inside its tubes, or its frame)
            write(board, wares, size[0] - edge, size[1] - edge, pose, buffers, light);
            pose.popPose();
        }
        pose.popPose();
    }

    /** The menu, in the middle of a board {@code wide} by {@code high} pixels: a heading, then a line each. */
    private static void write(CustomPart board, List<Ware> wares, float wide, float high, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean lit = board.is("menu_lit");
        boolean neon = board.is("menu_neon");
        int heading = lit ? 0xFFC0261E : neon ? 0xFFFF7AC0 : 0xFFF2D66A;
        int name = lit ? 0xFF1C1C20 : neon ? 0xFF9FEBFF : 0xFFF4F3EC;
        int gone = lit ? 0xFF9A9890 : neon ? 0xFF4C6A78 : 0xFF8C8F8A;
        int glow = lit || neon ? LightTexture.FULL_BRIGHT : light;
        Font font = Minecraft.getInstance().font;
        float scale = Math.min(0.155F, high / ((wares.size() + 1.2F) * LINE));
        float width = wide / scale;
        pose.pushPose();
        pose.scale(scale, -scale, scale);
        float y = -(wares.size() + 1.2F) * LINE / 2.0F;
        Component title = Component.translatable("home.reikocars.menu");
        line(font, title.getVisualOrderText(), -font.width(title) / 2.0F, y, 1.0F, heading, pose, buffers, glow);
        y += LINE * 1.2F;
        for (Ware ware : wares) {
            boolean left = ware.stock() > 0;
            Component price = left ? ware.price() == 0 ? Component.translatable("gui.reikocars.home.free") : Component.literal(EconomyApi.get().format(ware.price())) : Component.translatable("gui.reikocars.sold_out");
            float priced = Math.min(font.width(price), width * 0.45F);
            line(font, price.getVisualOrderText(), width / 2.0F - priced, y, priced / font.width(price), left ? heading : gone, pose, buffers, glow);
            float room = width - priced - 4.0F;
            Component called = ware.item().getHoverName();
            float squeeze = Math.clamp(room / Math.max(1, font.width(called)), 0.62F, 1.0F); // (long names are written narrower, and very long ones cut off)
            String text = font.plainSubstrByWidth(called.getString(), (int) (room / squeeze));
            line(font, Component.literal(text).getVisualOrderText(), -width / 2.0F, y, squeeze, left ? name : gone, pose, buffers, glow);
            y += LINE;
        }
        pose.popPose();
    }

    private static void line(Font font, FormattedCharSequence text, float x, float y, float squeeze, int color, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(squeeze, 1.0F, 1.0F);
        font.drawInBatch(text, 0.0F, 0.0F, color, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        pose.popPose();
    }
}
