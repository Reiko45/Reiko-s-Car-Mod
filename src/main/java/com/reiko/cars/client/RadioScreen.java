package com.reiko.cars.client;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.SoundSystem;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.radio.RadioMenu;
import com.reiko.cars.radio.RadioStation;
import com.reiko.economy.client.screen.ShopScreenBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;

/**
 * A car's radio: a green display with what's playing, power, the three station presets and DISC, volume, and the
 * disc slot, over the rider's inventory. With a sound system, the display has a meter on it too, and there's a row for
 * the bass and for showing it off.
 */
public final class RadioScreen extends ShopScreenBase<RadioMenu> {
    private static final int WIDTH = 176;
    private static final int LCD_TOP = 18;
    private static final int LCD_BOTTOM = 48;
    private static final int BUTTON_ROW = 52;
    private static final int VOLUME_ROW = 76;
    private static final int BASS_ROW = 98;
    private static final int METER = 24;
    private static final int LCD_BG = 0xFF1E2A1A;
    private static final int LCD_ON = 0xFF9CFF7A;
    private static final int LCD_DIM = 0xFF3F5A36;

    private final Button[] sources = new Button[CarRadio.DISC + 1];
    private Button power;
    @org.jetbrains.annotations.Nullable
    private Button show;
    /** How far across the meter's needle is, and the furthest it's been lately. */
    private float needle;
    private float held;

    public RadioScreen(RadioMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, WIDTH, menu.inventoryY() + 82);
        this.inventoryLabelY = menu.inventoryY() - 11;
    }

    @org.jetbrains.annotations.Nullable
    private SoundSystem system() {
        return menu.hasSystem() && car() instanceof CustomCar custom ? custom.stats().sound : null;
    }

    private CarEntity car() {
        return minecraft.level.getEntity(menu.carId()) instanceof CarEntity car ? car : null;
    }

    private void press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    @Override
    protected void init() {
        super.init();
        int x = leftPos + 8;
        int down = topPos + menu.down();
        int y = down + BUTTON_ROW;
        power = addRenderableWidget(Button.builder(Component.literal("⏻"), b -> press(CarRadio.BUTTON_POWER))
                .bounds(x, y, 20, 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_power"))).build());
        x += 22;
        for (RadioStation station : RadioStation.values()) {
            int i = station.ordinal();
            sources[i] = addRenderableWidget(Button.builder(Component.literal(station.frequency()), b -> press(CarRadio.BUTTON_SOURCE + i))
                    .bounds(x, y, 34, 18).tooltip(Tooltip.create(station.displayName())).build());
            x += 36;
        }
        sources[CarRadio.DISC] = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.radio_disc"), b -> press(CarRadio.BUTTON_SOURCE + CarRadio.DISC))
                .bounds(x, y, WIDTH - 8 - (x - leftPos), 18).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_disc_hint"))).build());
        addRenderableWidget(Button.builder(Component.literal("-"), b -> press(CarRadio.BUTTON_QUIETER))
                .bounds(leftPos + 8, down + VOLUME_ROW, 16, 16).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_quieter"))).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> press(CarRadio.BUTTON_LOUDER))
                .bounds(leftPos + 102, down + VOLUME_ROW, 16, 16).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_louder"))).build());
        show = null;
        SoundSystem system = system();
        if (system != null && system.hasBass()) {
            addRenderableWidget(Button.builder(Component.literal("-"), b -> press(CarRadio.BUTTON_LESS_BASS))
                    .bounds(leftPos + 8, down + BASS_ROW, 16, 16).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_less_bass"))).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> press(CarRadio.BUTTON_MORE_BASS))
                    .bounds(leftPos + 102, down + BASS_ROW, 16, 16).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_more_bass"))).build());
            show = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.radio_show"), b -> press(CarRadio.BUTTON_SHOW))
                    .bounds(leftPos + 122, down + BASS_ROW, 46, 16).tooltip(Tooltip.create(Component.translatable("gui.reikocars.radio_show_hint"))).build());
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        CarEntity car = car();
        if (car == null) {
            return;
        }
        int state = car.radioState();
        float now = CarRadio.on(state) && car instanceof CustomCar custom && system() != null && RadioPlayer.isPlaying(car)
                ? Mth.clamp((custom.decibels() - 60.0F) / 90.0F, 0.05F, 1.0F) * (0.55F + 0.45F * Math.max(RadioPlayer.bass(car, 0.0F), RadioPlayer.loudness(car, 0.0F))) : 0.0F;
        needle = Math.max(now, needle * 0.8F);
        held = Math.max(needle, held - 0.012F);
        if (show != null && car instanceof CustomCar custom) {
            show.setMessage(Component.translatable(custom.isShowing() ? "gui.reikocars.radio_show_end" : "gui.reikocars.radio_show"));
        }
        for (int i = 0; i < sources.length; i++) {
            // the button for what's playing is pressed in
            sources[i].active = !(CarRadio.on(state) && CarRadio.source(state) == i);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawPanel(graphics, leftPos, topPos, imageWidth, imageHeight);
        // the display, set into the dash
        int x0 = leftPos + 8;
        int x1 = leftPos + imageWidth - 8;
        graphics.fill(x0 - 1, topPos + LCD_TOP - 1, x1 + 1, topPos + LCD_BOTTOM + menu.down() + 1, 0xFF373737);
        graphics.fill(x0, topPos + LCD_TOP, x1, topPos + LCD_BOTTOM + menu.down(), LCD_BG);
        drawSlot(graphics, leftPos + RadioMenu.DISC_X, topPos + menu.down() + RadioMenu.DISC_Y);
        drawPlayerInventory(graphics, leftPos + 8, topPos + menu.inventoryY());
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, LABEL_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        CarEntity car = car();
        if (car == null) {
            return;
        }
        int state = car.radioState();
        boolean on = CarRadio.on(state);
        int source = CarRadio.source(state);
        int textX = 12;
        int right = imageWidth - 12;
        if (!on) {
            graphics.drawString(font, Component.translatable("gui.reikocars.radio_off"), textX, LCD_TOP + 11, LCD_DIM, false);
        } else {
            Component top;
            if (source == CarRadio.DISC) {
                top = Component.translatable("gui.reikocars.radio_disc_mode");
            } else {
                RadioStation station = RadioStation.byIndex(source);
                top = Component.translatable("gui.reikocars.radio_fm", station.frequency(), station.displayName());
            }
            graphics.drawString(font, fit(top, right - textX - 30), textX, LCD_TOP + 5, LCD_ON, false);
            Component playing = RadioPlayer.trackTitle(car);
            if (playing == null) {
                ItemStack disc = car.radioDiscPlaying();
                playing = source == CarRadio.DISC
                        ? (disc.isEmpty() ? Component.translatable("gui.reikocars.radio_no_disc")
                        : JukeboxSong.fromStack(minecraft.level.registryAccess(), disc).map(song -> song.value().description()).orElse(disc.getHoverName()))
                        : Component.translatable("gui.reikocars.radio_tuning");
            }
            String bass = system() != null && system().hasBass() ? "BASS " + CarRadio.bass(state) : "";
            graphics.drawString(font, fit(playing, right - textX - (bass.isEmpty() ? 0 : font.width(bass) + 6)), textX, LCD_TOP + 17, LCD_ON, false);
            graphics.drawString(font, bass, right - font.width(bass), LCD_TOP + 17, LCD_ON, false);
            String vol = "VOL " + CarRadio.volume(state);
            graphics.drawString(font, vol, right - font.width(vol), LCD_TOP + 5, LCD_ON, false);
            if (menu.hasSystem() && car instanceof CustomCar custom) {
                String loud = custom.decibels() + " dB";
                graphics.drawString(font, loud, right - font.width(loud), LCD_TOP + 29, LCD_ON, false);
                int cells = METER;
                for (int i = 0; i < cells; i++) {
                    float at = (i + 0.5F) / cells;
                    boolean furthest = held > 0.03F && Math.round(held * cells - 0.5F) == i;
                    graphics.fill(textX + i * 4, LCD_TOP + 29, textX + i * 4 + 3, LCD_TOP + 36, at <= needle || furthest ? i >= cells * 4 / 5 ? 0xFFFF7A5C : LCD_ON : LCD_DIM);
                }
            }
        }
        // the volume bar between - and +
        bar(graphics, menu.down() + VOLUME_ROW, CarRadio.volume(state), on ? 0xFF4CAF50 : 0xFF6E8B6E);
        SoundSystem system = system();
        if (system != null && system.hasBass()) {
            bar(graphics, menu.down() + BASS_ROW, CarRadio.bass(state), on ? 0xFF3F7FD9 : 0xFF6E7B8B);
        }
        graphics.drawString(font, Component.translatable("gui.reikocars.radio_disc_slot"), RadioMenu.DISC_X - 4 - font.width(Component.translatable("gui.reikocars.radio_disc_slot")),
                menu.down() + RadioMenu.DISC_Y + 4, LABEL_COLOR, false);
    }

    /** How far up something's turned, between its - and its +. */
    private static void bar(GuiGraphics graphics, int row, int turned, int color) {
        for (int i = 0; i < CarRadio.MAX_VOLUME; i++) {
            int x = 28 + i * 7;
            graphics.fill(x, row + 4 + 9 - (3 + i) + 1, x + 5, row + 4 + 10, i < turned ? color : 0xFF8B8B8B);
        }
    }
}
