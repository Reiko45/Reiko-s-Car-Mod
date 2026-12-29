package com.reiko.cars.client.logbook;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.keyrack.KeyRackBlockEntity;
import com.reiko.cars.logbook.CarRegister;
import com.reiko.cars.logbook.CarRegister.Place;
import com.reiko.cars.network.CollectionActionPayload;
import com.reiko.cars.network.CollectionActionPayload.Action;
import com.reiko.cars.network.CollectionPayload;
import com.reiko.cars.network.CollectionPayload.Row;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A list of cars, on the pages of a book: all the reader's own, or those whose keys belong on a key rack. The one that's picked is on the
 * right-hand page, with where it is, how it is, and what can be done about it from here.
 */
public final class CollectionScreen extends Screen {
    private static final int ROW = 25;
    private static final int LIST_TOP = Pages.TOP + 13;
    private static final float SMALL = 0.75F;

    private final CollectionPayload shown;
    private int picked;
    private int left;
    private int top;
    private float scroll;
    private float yaw = 215.0F;
    private long lastFrame = Util.getMillis();
    private int ticks;
    @Nullable
    private CarEntity car;

    private CollectionScreen(CollectionPayload shown, int picked, float scroll) {
        super(shown.rack().isEmpty() ? Component.translatable("gui.reikocars.collection.title")
                : shown.owner().isEmpty() ? Component.translatable("block.reikocars.key_rack") : Component.translatable("gui.reikocars.collection.rack", shown.owner()));
        this.shown = shown;
        this.picked = Mth.clamp(picked, 0, Math.max(0, shown.rows().size() - 1));
        this.scroll = scroll;
    }

    public static void open(CollectionPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        CollectionScreen before = minecraft.screen instanceof CollectionScreen screen && screen.shown.rack().equals(payload.rack()) ? screen : null;
        minecraft.setScreen(new CollectionScreen(payload, before == null ? 0 : before.picked, before == null ? 0.0F : before.scroll));
    }

    Optional<BlockPos> rack() {
        return shown.rack();
    }

    @Nullable
    private Row row() {
        return picked < shown.rows().size() ? shown.rows().get(picked) : null;
    }

    @Nullable
    private CarRegister.Entry entry() {
        Row row = row();
        return row == null ? null : row.car().orElse(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        left = (width - Pages.WIDTH) / 2;
        top = (height - Pages.HEIGHT) / 2;
        CarRegister.Entry entry = entry();
        car = entry == null ? null : Pages.find(entry);
        int x = left + Pages.RIGHT;
        int half = (Pages.PAGE - 3) / 2;
        int y = top + Pages.BOTTOM - 13;
        if (entry != null) {
            boolean rack = shown.rack().isPresent();
            button(x, y, half, "read", Action.READ, true);
            button(x + half + 3, y, half, "flash", Action.FLASH, car != null);
            boolean up = entry.place() == Place.LIFT;
            if (up) {
                button(x, y - 16, rack && row().here() ? half : Pages.PAGE, "lower", Action.LOWER, near(entry));
            }
            if (rack && row().here()) {
                button(up ? x + half + 3 : x, y - 16, up ? half : Pages.PAGE, "take", Action.TAKE, true);
            }
        } else if (row() != null && row().here()) {
            button(x, y, Pages.PAGE, "take", Action.TAKE, true);
        }
        if (shown.rack().isPresent() && shown.mine()) {
            Pages.Ink share = addRenderableWidget(new Pages.Ink(left + Pages.LEFT, top + Pages.BOTTOM - 13, Pages.PAGE, 13,
                    Component.translatable(shown.shared() ? "gui.reikocars.collection.shared" : "gui.reikocars.collection.private"), false, () -> false, () -> send(Action.SHARE)));
            share.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.collection.share.hint")));
        }
        scroll = Mth.clamp(scroll, 0.0F, furthest());
    }

    private static boolean near(CarRegister.Entry entry) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.level.dimension().equals(entry.pos().dimension())
                && minecraft.player.distanceToSqr(Vec3.atCenterOf(entry.pos().pos())) <= KeyRackBlockEntity.REACH * KeyRackBlockEntity.REACH;
    }

    private void button(int x, int y, int width, String key, Action action, boolean active) {
        Pages.Ink button = addRenderableWidget(new Pages.Ink(x, y, width, 13, Component.translatable("gui.reikocars.collection." + key), false, () -> false, () -> send(action)));
        button.active = active;
        button.setTooltip(Tooltip.create(Component.translatable("gui.reikocars.collection." + key + ".hint")));
    }

    private void send(Action action) {
        Row row = row();
        UUID id = row == null || row.car().isEmpty() ? Util.NIL_UUID : row.car().get().car();
        PacketDistributor.sendToServer(new CollectionActionPayload(action, shown.rack(), row == null ? -1 : row.hook(), id, ""));
        if (action == Action.LOWER) {
            onClose(); // (to see it come)
        }
    }

    @Override
    public void tick() {
        if (++ticks % 20 == 0 && entry() != null && (car == null || car.isRemoved())) {
            car = Pages.find(entry());
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ---- drawing ----

    private int listBottom() {
        return shown.rack().isPresent() && shown.mine() ? Pages.BOTTOM - 16 : Pages.BOTTOM;
    }

    private int furthest() {
        return Math.max(0, shown.rows().size() * ROW - (listBottom() - LIST_TOP));
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        Pages.book(graphics, left, top);
        int x = left + Pages.LEFT;
        graphics.drawString(font, Pages.fit(font, title, Pages.PAGE), x, top + Pages.TOP, Pages.INK, false);
        if (shown.rows().isEmpty()) {
            int y = top + LIST_TOP + 4;
            for (FormattedCharSequence line : font.split(Component.translatable(shown.rack().isPresent() ? "gui.reikocars.collection.no_keys" : "gui.reikocars.collection.no_cars"), Pages.PAGE)) {
                graphics.drawString(font, line, x, y, Pages.FADED, false);
                y += 10;
            }
            return;
        }
        drawList(graphics, mouseX, mouseY);
        drawPicked(graphics);
    }

    private void drawList(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = left + Pages.LEFT;
        int y0 = top + LIST_TOP;
        int y1 = top + listBottom();
        int wide = Pages.PAGE - (furthest() > 0 ? 6 : 0);
        graphics.enableScissor(x, y0, x + Pages.PAGE, y1);
        for (int i = 0; i < shown.rows().size(); i++) {
            int y = y0 + i * ROW - (int) scroll;
            if (y + ROW <= y0 || y >= y1) {
                continue;
            }
            Row row = shown.rows().get(i);
            if (i == picked) {
                graphics.fill(x, y, x + wide, y + ROW - 1, 0xFFDCCBA4);
            } else if (rowAt(mouseX, mouseY) == i) {
                graphics.fill(x, y, x + wide, y + ROW - 1, Pages.SHADE);
            }
            graphics.fill(x, y + ROW - 1, x + wide, y + ROW, Pages.RULE);
            graphics.renderItem(icon(row), x + 1, y + 4);
            if (row.hook() >= 0 && !row.here()) {
                graphics.pose().pushPose();
                graphics.pose().translate(0.0F, 0.0F, 200.0F);
                graphics.fill(x + 1, y + 4, x + 17, y + 20, i == picked ? 0xB0DCCBA4 : 0xB0F4EBD6); // (it isn't there: only where it goes)
                graphics.pose().popPose();
            }
            Component name = row.car().map(Pages::name).orElseGet(() -> Component.translatable(row.vehicle()));
            graphics.drawString(font, Pages.fit(font, name, wide - 21), x + 20, y + 3, Pages.INK, false);
            Component second = !row.taker().isEmpty() ? Component.translatable("gui.reikocars.collection.taken", row.taker())
                    : row.car().map(entry -> entry.plate().isEmpty() ? Pages.distance(entry.blocks())
                            : Component.translatable("gui.reikocars.collection.row", entry.plate(), Pages.distance(entry.blocks()))).orElseGet(() -> Component.translatable("gui.reikocars.collection.away"));
            Pages.small(graphics, font, Pages.fit(font, second, (int) ((wide - 21) / SMALL)), x + 20, y + 13, SMALL, row.taker().isEmpty() ? Pages.FADED : Pages.RED);
        }
        graphics.disableScissor();
        if (furthest() > 0) {
            int bar = x + Pages.PAGE - 3;
            int room = y1 - y0;
            int length = Math.max(12, room * room / (room + furthest()));
            int at = y0 + Math.round((room - length) * scroll / furthest());
            graphics.fill(bar, y0, bar + 3, y1, Pages.SHADE);
            graphics.fill(bar, at, bar + 3, at + length, 0xFFA08D6B);
        }
    }

    /** On a rack, its key; otherwise the car. */
    private ItemStack icon(Row row) {
        if (row.hook() >= 0) {
            ItemStack key = new ItemStack(ModItems.CAR_KEY.get());
            key.set(ModDataComponents.CAR_KEY.get(), new com.reiko.cars.key.CarKey(0L, row.vehicle(), row.color(), ""));
            return key;
        }
        return row.car().map(Pages::item).orElse(ItemStack.EMPTY);
    }

    private void drawPicked(GuiGraphics graphics) {
        Row row = row();
        int x = left + Pages.RIGHT;
        int y = top + Pages.TOP;
        CarRegister.Entry entry = entry();
        if (entry == null) {
            graphics.drawString(font, Pages.fit(font, Component.translatable(row.vehicle()), Pages.PAGE), x, y, Pages.INK, false);
            for (FormattedCharSequence line : font.split(Component.translatable("gui.reikocars.collection.away.hint"), Pages.PAGE)) {
                y += 10;
                graphics.drawString(font, line, x, y + 4, Pages.FADED, false);
            }
            return;
        }
        graphics.drawString(font, Pages.fit(font, Pages.name(entry), Pages.PAGE), x, y, Pages.INK, false);
        int y0 = y + 12;
        int y1 = y0 + 56;
        graphics.fill(x, y0, x + Pages.PAGE, y1, 0xFFCBBB98);
        graphics.fill(x + 1, y0 + 1, x + Pages.PAGE - 1, y1 - 1, 0xFFDFE5E4);
        graphics.fill(x + 1, y1 - 16, x + Pages.PAGE - 1, y1 - 1, 0xFFC4C6BF);
        long now = Util.getMillis();
        yaw = (yaw + Math.min(0.25F, (now - lastFrame) / 1000.0F) * 20.0F) % 360.0F;
        lastFrame = now;
        graphics.enableScissor(x + 1, y0 + 1, x + Pages.PAGE - 1, y1 - 1);
        Pages.picture(graphics, entry, car, x + Pages.PAGE / 2.0F, (y0 + y1) / 2.0F + 1.0F, 92.0F, yaw);
        graphics.disableScissor();
        y = y1 + 4;
        for (FormattedCharSequence line : font.split(where(entry), Pages.PAGE)) {
            graphics.drawString(font, line, x, y, Pages.INK, false);
            y += 9;
        }
        y += 2;
        Component far = Component.translatable(entry.owners() == 1 ? "gui.reikocars.collection.far.one" : "gui.reikocars.collection.far", Pages.distance(entry.blocks()), entry.owners());
        Pages.small(graphics, font, Pages.fit(font, far, (int) (Pages.PAGE / SMALL)), x, y, SMALL, Pages.FADED);
        y += 8;
        if (!entry.driver().isEmpty()) {
            Pages.small(graphics, font, Pages.fit(font, Component.translatable("gui.reikocars.collection.last_driver", entry.driver()), (int) (Pages.PAGE / SMALL)), x, y, SMALL, Pages.FADED);
            y += 8;
        }
        if (!row.taker().isEmpty()) {
            Pages.small(graphics, font, Pages.fit(font, Component.translatable("gui.reikocars.collection.has_key", row.taker()), (int) (Pages.PAGE / SMALL)), x, y, SMALL, Pages.RED);
            y += 8;
        }
        y += 1;
        int half = (Pages.PAGE - 7) / 2;
        for (int i = 0; i < 2; i++) {
            float full = i == 0 ? entry.fuel() : entry.condition();
            int at = x + i * (half + 7);
            Pages.small(graphics, font, Component.translatable(i == 0 ? "gui.reikocars.logbook.fuel" : "gui.reikocars.logbook.condition").getVisualOrderText(), at, y, SMALL, Pages.FADED);
            Pages.gauge(graphics, at, y + 7, half, full, Pages.howFull(full));
        }
    }

    /** Where it is, in words. */
    private Component where(CarRegister.Entry entry) {
        BlockPos pos = entry.pos().pos();
        boolean here = minecraft.level.dimension().equals(entry.pos().dimension());
        int away = here ? (int) Math.sqrt(minecraft.player.distanceToSqr(Vec3.atCenterOf(pos))) : -1;
        Component spot = !here ? Component.translatable("gui.reikocars.collection.dimension", Pages.dimension(entry.pos().dimension()))
                : away < 2 ? Component.translatable("gui.reikocars.collection.here") : away < 64 ? Component.translatable("gui.reikocars.collection.near", away)
                : Component.translatable("gui.reikocars.collection.at", pos.getX(), pos.getY(), pos.getZ(), away);
        return switch (entry.place()) {
            case PARKED -> Component.translatable("gui.reikocars.collection.parked", spot);
            case LIFT -> Component.translatable("gui.reikocars.collection.lift", entry.deck(), spot);
            case DRIVEN -> Component.translatable("gui.reikocars.collection.driven", entry.driver(), spot);
            case CARRIED -> Component.translatable("gui.reikocars.collection.carried", spot);
            case IMPOUNDED -> Component.translatable("gui.reikocars.collection.impounded", spot);
        };
    }

    // ---- the pointer ----

    private int rowAt(double mouseX, double mouseY) {
        int x = left + Pages.LEFT;
        if (mouseX < x || mouseX >= x + Pages.PAGE || mouseY < top + LIST_TOP || mouseY >= top + listBottom()) {
            return -1;
        }
        int row = (int) (mouseY - top - LIST_TOP + scroll) / ROW;
        return row < shown.rows().size() ? row : -1;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Mth.clamp(scroll - (float) scrollY * ROW, 0.0F, furthest());
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int row = rowAt(mouseX, mouseY);
        if (button == 0 && row >= 0) {
            if (row != picked) {
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                picked = row;
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
