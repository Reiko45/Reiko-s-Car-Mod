package com.reiko.cars.client.guide;

import com.reiko.cars.client.custom.CustomCarCard;
import com.reiko.cars.client.custom.PlanPicture;
import com.reiko.cars.client.plan.PlannerScreen;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.guide.FirstBuild;
import com.reiko.cars.guide.Starters;
import com.reiko.cars.network.FirstBuildPayload;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** Where a first build begins: four cars that are easy to make. Pick one, and it's a step at a time from there. */
public final class FirstBuildScreen extends Screen {
    private static final int LABEL = 0xFF404040;
    private static final int MUTED = 0xFF5F5F5F;
    private static final int GOLD = 0xFFFFC83D;
    private static final int GAP = 4;

    private record Card(Starters.Starter starter, Component name, Component about, Component takes) {
    }

    @Nullable
    private final Screen parent;
    private List<Card> cards = List.of();
    private int across;
    private int down;
    private int left;
    private int top;

    private FirstBuildScreen(@Nullable Screen parent) {
        super(Component.translatable("first_build.reikocars.title"));
        this.parent = parent;
    }

    public static void open(@Nullable Screen parent) {
        Minecraft.getInstance().setScreen(new FirstBuildScreen(parent));
    }

    /** Has the player walked through building {@code plan}. */
    public static void start(Blueprint plan) {
        PacketDistributor.sendToServer(new FirstBuildPayload(FirstBuildPayload.START, plan.code()));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        across = Mth.clamp(width - 12, 300, 400);
        down = Mth.clamp(height - 12, 212, 232);
        left = (width - across) / 2;
        top = (height - down) / 2;
        cards = new ArrayList<>();
        for (Starters.Starter each : Starters.all()) {
            ShoppingList list = ShoppingList.of(each.plan(""), null, List.of());
            int most = list.materials(PartRecipe.sorted(minecraft.level.getRecipeManager())).stream().findFirst().map(material -> material.count()).orElse(0);
            cards.add(new Card(each, Component.translatable("starter.reikocars." + each.id()), Component.translatable("starter.reikocars." + each.id() + ".about"),
                    Component.translatable("first_build.reikocars.takes", list.needed(), most)));
        }
        FirstBuild guide = FirstBuild.of(minecraft.player);
        int y = top + down - 25;
        Button own = addRenderableWidget(Button.builder(Component.translatable("first_build.reikocars.own"), button -> PlannerScreen.open(this)).bounds(left + across - 8 - 100, y, 100, 17).build());
        own.setTooltip(Tooltip.create(Component.translatable("first_build.reikocars.own.hint")));
        if (guide.isOn()) {
            addRenderableWidget(Button.builder(Component.translatable("first_build.reikocars.stop"), button -> tell(FirstBuildPayload.STOP)).bounds(left + 8, y, 60, 17).build())
                    .setTooltip(Tooltip.create(Component.translatable("first_build.reikocars.stop.hint")));
            addRenderableWidget(Button.builder(Component.translatable(guide.hidden() ? "first_build.reikocars.show" : "first_build.reikocars.hide"),
                    button -> tell(guide.hidden() ? FirstBuildPayload.SHOW : FirstBuildPayload.HIDE)).bounds(left + 71, y, 80, 17).build());
        }
    }

    private void tell(byte action) {
        PacketDistributor.sendToServer(new FirstBuildPayload(action));
        onClose();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private int cardWidth() {
        return (across - 16 - GAP) / 2;
    }

    private int cardHeight() {
        return (down - 36 - 30 - GAP) / 2;
    }

    private int cardX(int i) {
        return left + 8 + i % 2 * (cardWidth() + GAP);
    }

    private int cardY(int i) {
        return top + 34 + i / 2 * (cardHeight() + GAP);
    }

    private int cardAt(double mouseX, double mouseY) {
        for (int i = 0; i < cards.size(); i++) {
            if (mouseX >= cardX(i) && mouseX < cardX(i) + cardWidth() && mouseY >= cardY(i) && mouseY < cardY(i) + cardHeight()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left, top, across, down);
        graphics.drawString(font, title, left + 8, top + 7, LABEL, false);
        FirstBuild guide = FirstBuild.of(minecraft.player);
        Component how = guide.isOn() ? Component.translatable("first_build.reikocars.building", guide.plan().title()) : Component.translatable("first_build.reikocars.pick");
        int y = top + 17;
        for (FormattedCharSequence line : font.split(how, across - 16).stream().limit(2).toList()) {
            graphics.drawString(font, line, left + 8, y, MUTED, false);
            y += 9;
        }
        int over = cardAt(mouseX, mouseY);
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            int x = cardX(i);
            y = cardY(i);
            int wide = cardWidth();
            int high = cardHeight();
            graphics.fill(x, y, x + wide, y + high, over == i ? 0xFF2D66AC : 0xFF1F4E8C);
            for (int at = 7; at < wide; at += 8) {
                graphics.fill(x + at, y, x + at + 1, y + high, 0x30FFFFFF);
            }
            for (int at = 7; at < high; at += 8) {
                graphics.fill(x, y + at, x + wide, y + at + 1, 0x30FFFFFF);
            }
            int size = Math.min(high - 4, 66);
            PlanPicture.icon(graphics, card.starter.type(), card.starter.build(), card.starter.color(), Livery.PLAIN, x + 2, y + (high - size) / 2, size);
            int tx = x + size + 4;
            graphics.drawString(font, card.name, tx, y + 5, 0xFFFFFFFF, true);
            int ty = y + 16;
            for (FormattedCharSequence line : font.split(card.about, x + wide - tx - 3).stream().limit((high - 28) / 9).toList()) {
                graphics.drawString(font, line, tx, ty, 0xFFC9DBF0, false);
                ty += 9;
            }
            graphics.drawString(font, card.takes, tx, y + high - 11, GOLD, false);
            if (over == i) {
                graphics.renderOutline(x, y, wide, high, GOLD);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int at = cardAt(mouseX, mouseY);
        if (button == 0 && at >= 0) {
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
            start(cards.get(at).starter.plan(cards.get(at).name.getString()));
            onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
