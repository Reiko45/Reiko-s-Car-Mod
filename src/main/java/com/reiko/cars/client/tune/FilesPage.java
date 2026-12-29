package com.reiko.cars.client.tune;

import com.reiko.cars.custom.Engines;
import com.reiko.cars.network.TunePayload;
import com.reiko.cars.tune.LaptopItem;
import com.reiko.cars.tune.TuneFile;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** The tunes that are kept on the laptop itself: they go from car to car with it. */
final class FilesPage extends TuningScreen.Page {
    private static final int LIST_Y = 24;
    private static final int ROW = 16;

    private EditBox name;
    private List<TuneFile> shown = List.of();

    private static List<TuneFile> files() {
        return LaptopItem.files(Minecraft.getInstance().player);
    }

    @Override
    void init(int x, int y) {
        String kept = name == null ? "" : name.getValue();
        name = screen.box(new EditBox(screen.font(), x + 1, y + 1, 180, 14, Component.translatable("tune.reikocars.files.name")));
        name.setMaxLength(TuneFile.NAME_LENGTH);
        name.setHint(Component.translatable("tune.reikocars.files.name").withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(kept);
        screen.put(new TuningScreen.Key(x + 186, y + 1, 60, Component.translatable("tune.reikocars.files.save"), () -> false, () -> {
            if (!name.getValue().isBlank()) {
                screen.send(TunePayload.SAVE, 0, 0, name.getValue());
                screen.say(Component.translatable("tune.reikocars.files.saved"));
            }
        }));
        shown = files();
        for (int i = 0; i < shown.size(); i++) {
            int index = i;
            screen.put(new TuningScreen.Key(x + 226, y + LIST_Y + i * ROW, 44, Component.translatable("tune.reikocars.files.open"), () -> false, () -> {
                screen.change(shown.get(index).tune());
                name.setValue(shown.get(index).name());
                screen.say(Component.translatable("tune.reikocars.files.opened"));
            }));
            screen.put(new TuningScreen.Key(x + 273, y + LIST_Y + i * ROW, 50, Component.translatable("tune.reikocars.files.delete"), () -> false, () -> screen.send(TunePayload.DELETE, index, 0, "")));
        }
    }

    @Override
    void tick() {
        if (!files().equals(shown)) {
            screen.again();
        }
    }

    @Override
    void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick) {
        for (int i = 0; i < shown.size(); i++) {
            TuneFile file = shown.get(i);
            int at = y + LIST_Y + i * ROW;
            graphics.fill(x, at, x + 224, at + 14, TuningScreen.PANEL);
            graphics.drawString(screen.font(), file.name(), x + 4, at + 3, TuningScreen.INK, false);
            Component family = file.tune().engine().isEmpty() ? Component.literal("-") : Engines.familyName(file.tune().engine());
            boolean fits = file.tune().engine().equals(Engines.family(screen.engine().part()));
            graphics.drawString(screen.font(), family, x + 220 - screen.font().width(family), at + 3, fits ? TuningScreen.GREEN : TuningScreen.MUTED, false);
        }
        if (shown.isEmpty()) {
            screen.wrap(graphics, Component.translatable("tune.reikocars.files.none", TuneFile.MOST), x, y + LIST_Y + 4, TuningScreen.PAGE_WIDTH, TuningScreen.MUTED);
        }
    }
}
