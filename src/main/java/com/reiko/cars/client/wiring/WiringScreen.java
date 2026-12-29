package com.reiko.cars.client.wiring;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.custom.CustomCarCard;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.WiringPayload;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import com.reiko.cars.wiring.WiringWork;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A custom car's wiring, all of it at once: what turns things on down the left, the fuse box in the middle and what there is to turn on
 * down the right, with the wires between them. A circuit's picked in the middle; then a click on either side runs a wire to it, or pulls
 * that out again. Or a wire's dragged from one to the other. What's under it all is about the circuit, or the switch, that's picked.
 */
public final class WiringScreen extends Screen {
    private static final int WIDE = 412;
    private static final int HIGH = 228;
    private static final int LEFT = 7;
    private static final int LEFT_WIDE = 106;
    private static final int BOX = 154;
    private static final int BOX_WIDE = 104;
    private static final int RIGHT = 299;
    private static final int RIGHT_WIDE = 106;
    private static final int ROWS = 28;
    private static final int ROWS_HIGH = 154;
    private static final int BAR = 186;

    private static final int LABEL = 0xFF404040;
    private static final int MUTED = 0xFF6B6B6B;
    private static final int GREEN = 0xFF2E7D32;
    private static final int AMBER = 0xFF9A5B00;
    private static final int RED = 0xFFB3261E;

    private final CustomCar car;
    /** The circuit that's picked, or -1; and the switch, or -1. One or the other. */
    private int circuit;
    private int picked = -1;
    /** What a wire's being dragged from: a source, a circuit or a device, by its number, and which of those. */
    private enum End {
        SOURCE, CIRCUIT, DEVICE
    }

    @Nullable
    private End dragged;
    private int draggedFrom;
    private double pressedX;
    private double pressedY;
    private boolean moved;

    private EditBox name;
    private Button spring;
    private Button heavy;
    private Button flash;
    private Button clear;
    private Button reset;
    private Button auto;
    @Nullable
    private Component status;
    private int statusUntil;
    private int ticks;

    private WiringScreen(CustomCar car) {
        super(Component.translatable("gui.reikocars.wiring.title"));
        this.car = car;
    }

    public static void open(CustomCar car) {
        Minecraft.getInstance().setScreen(new WiringScreen(car));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int left() {
        return (width - WIDE) / 2;
    }

    private int top() {
        return (height - HIGH) / 2;
    }

    @Override
    protected void init() {
        int x = left();
        int y = top() + BAR;
        auto = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wiring.auto"), button -> send(WiringPayload.AUTO, 0, 0, ""))
                .bounds(x + WIDE - 97, top() + 3, 90, 13).tooltip(Tooltip.create(Component.translatable("gui.reikocars.wiring.auto.about"))).build());
        heavy = addRenderableWidget(Button.builder(Component.empty(), button -> send(WiringPayload.HEAVY, circuit, 0, "")).bounds(x + 221, y, 58, 14)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.wiring.heavy.about", Circuit.THIN, Circuit.HEAVY))).build());
        flash = addRenderableWidget(Button.builder(Component.empty(), button -> send(WiringPayload.FLASH, circuit, 0, "")).bounds(x + 281, y, 48, 14)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.wiring.flash.about"))).build());
        clear = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wiring.clear"), button -> send(WiringPayload.CLEAR, circuit, 0, "")).bounds(x + 331, y, 74, 14)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.wiring.clear.about"))).build());
        reset = addRenderableWidget(Button.builder(Component.translatable("gui.reikocars.wiring.reset"), button -> send(WiringPayload.RESET, circuit, 0, "")).bounds(x + 331, y + 16, 74, 14).build());
        String kept = name == null ? "" : name.getValue();
        name = addRenderableWidget(new EditBox(font, x + 64, y, 96, 14, Component.translatable("gui.reikocars.wiring.name")));
        name.setMaxLength(Wiring.NAME_LENGTH);
        name.setHint(Component.translatable("gui.reikocars.wiring.name").withStyle(ChatFormatting.DARK_GRAY));
        name.setValue(kept);
        name.setResponder(text -> {
            if (picked >= 0 && !text.strip().equals(car.wiring().name(picked))) {
                send(WiringPayload.NAME, picked, 0, text);
            }
        });
        spring = addRenderableWidget(Button.builder(Component.empty(), button -> send(WiringPayload.SPRING, picked, 0, "")).bounds(x + 166, y, 110, 14)
                .tooltip(Tooltip.create(Component.translatable("gui.reikocars.wiring.spring.about"))).build());
        show();
    }

    @Override
    public void tick() {
        ticks++;
        if (car.isRemoved() || minecraft.player == null || minecraft.player.getVehicle() != car && !car.isInReach(minecraft.player)
                || !car.build().has(PartSlot.FUSE_BOX) && !car.build().has(PartSlot.SWITCH_PANEL)) {
            onClose();
            return;
        }
        circuit = Mth.clamp(circuit, picked >= 0 ? -1 : 0, Math.max(0, Wiring.box(car) - 1));
        if (picked >= Wiring.switches(car)) {
            picked = -1;
            circuit = 0;
        }
        show();
    }

    /** Which buttons there are, and what's on them. */
    private void show() {
        Wiring wiring = car.wiring();
        boolean box = Wiring.box(car) > 0;
        boolean onCircuit = picked < 0 && box;
        Circuit at = wiring.circuit(Math.max(0, circuit));
        auto.active = box;
        heavy.visible = flash.visible = clear.visible = onCircuit;
        heavy.setMessage(Component.translatable(at.heavy() ? "gui.reikocars.wiring.heavy" : "gui.reikocars.wiring.thin"));
        heavy.active = at.state() != Circuit.State.BURNT;
        flash.setMessage(Component.translatable(at.flash() ? "gui.reikocars.wiring.flashes" : "gui.reikocars.wiring.steady"));
        clear.active = !at.isEmpty();
        reset.visible = onCircuit && Wiring.hasBreakers(car) && at.state() == Circuit.State.BLOWN;
        name.visible = spring.visible = picked >= 0;
        if (picked >= 0) {
            spring.setMessage(Component.translatable(wiring.springs(picked) ? "gui.reikocars.wiring.springs" : "gui.reikocars.wiring.stays"));
        }
    }

    private void pickSwitch(int index) {
        picked = index;
        name.setValue(car.wiring().name(index));
        show();
    }

    private void pickCircuit(int index) {
        circuit = index;
        picked = -1;
        setFocused(null);
        show();
    }

    // ---- telling the server ----

    /** Does it, if it can be done; or says why not. */
    private void send(int action, int index, int value, String text) {
        WiringPayload payload = new WiringPayload(car.getId(), action, index, value, text);
        Component no = action == WiringPayload.PRESS || action == WiringPayload.RELEASE ? null : WiringWork.refusal(minecraft.player, car, payload);
        if (no != null) {
            status = no;
            statusUntil = ticks + 80;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.VILLAGER_NO, 1.0F, 0.4F));
            return;
        }
        status = null;
        PacketDistributor.sendToServer(payload);
    }

    /** Runs a wire between a source or a device and a circuit; or takes it out, if there's one. */
    private void join(End end, int what, int to) {
        if (Wiring.box(car) == 0) {
            return;
        }
        if (car.wiring().circuit(to).state() == Circuit.State.BURNT) {
            status = Component.translatable("gui.reikocars.wiring.is_burnt");
            statusUntil = ticks + 80;
            return;
        }
        send(end == End.SOURCE ? WiringPayload.SOURCE : WiringPayload.DEVICE, to, what, "");
    }

    /** From a switch straight to something it's to work: through a circuit it's on already, or the first with nothing in it. */
    private void join(Source source, Device device) {
        Wiring wiring = car.wiring();
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < Wiring.box(car); i++) {
                Circuit at = wiring.circuit(i);
                if (pass == 0 ? at.source() == source && at.state() != Circuit.State.BURNT : !at.isWired()) {
                    pickCircuit(i);
                    if (at.source() != source) {
                        send(WiringPayload.SOURCE, i, source.ordinal(), "");
                    }
                    if (status == null && !at.works(device)) {
                        send(WiringPayload.DEVICE, i, device.ordinal(), "");
                    }
                    return;
                }
            }
        }
        status = Component.translatable("gui.reikocars.wiring.full");
        statusUntil = ticks + 80;
    }

    // ---- where things are ----

    private List<Source> sources() {
        List<Source> out = new ArrayList<>();
        for (Source source : Source.ALL) {
            if (Wiring.has(car, source)) {
                out.add(source);
            }
        }
        return out;
    }

    private List<Device> devices() {
        List<Device> out = new ArrayList<>();
        for (Device device : Device.ALL) {
            if (device.isOn(car)) {
                out.add(device);
            }
        }
        return out;
    }

    private static int step(int rows) {
        return rows == 0 ? 14 : Math.min(14, ROWS_HIGH / rows);
    }

    private int rowAt(double x, double y, int from, int wide, int rows) {
        int at = Mth.floor((y - top() - ROWS) / step(rows));
        return x >= left() + from && x < left() + from + wide && y >= top() + ROWS && at < rows ? at : -1;
    }

    private int chipAt(double x, double y) {
        int at = Mth.floor((x - left() - 60) / 22);
        return picked < 0 && y >= top() + BAR && y < top() + BAR + 14 && x >= left() + 60 && at < chips() ? at : -1;
    }

    /** How many sizes of fuse there are to pick: a coin fits anything but a breaker. */
    private int chips() {
        return Circuit.FUSES.length + (Wiring.hasBreakers(car) ? 0 : 1);
    }

    private static int chip(int index) {
        return index < Circuit.FUSES.length ? Circuit.FUSES[index] : Circuit.COIN;
    }

    private int colorAt(double x, double y) {
        int at = Mth.floor((x - left() - 221) / 6.8);
        return picked < 0 && y >= top() + BAR + 17 && y < top() + BAR + 26 && x >= left() + 221 && at < 16 ? at : -1;
    }

    // ---- the mouse ----

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) {
            return true;
        }
        setFocused(null);
        List<Source> sources = sources();
        List<Device> devices = devices();
        int box = Wiring.box(car);
        int source = rowAt(x, y, LEFT, LEFT_WIDE, sources.size());
        int middle = rowAt(x, y, BOX, BOX_WIDE, box);
        int device = rowAt(x, y, RIGHT, RIGHT_WIDE, devices.size());
        if (source >= 0) {
            Source at = sources.get(source);
            if (at.isSwitch() && (button == 1 || x < left() + LEFT + 12)) {
                if (button == 1) {
                    click();
                    pickSwitch(at.ordinal());
                } else {
                    send(WiringPayload.PRESS, at.ordinal(), 0, "");
                    flipping = car.wiring().springs(at.ordinal()) ? at.ordinal() : -1;
                }
                return true;
            }
            take(End.SOURCE, at.ordinal(), x, y);
            return true;
        }
        if (middle >= 0) {
            click();
            pickCircuit(middle);
            take(End.CIRCUIT, middle, x, y);
            return true;
        }
        if (device >= 0) {
            take(End.DEVICE, devices.get(device).ordinal(), x, y);
            return true;
        }
        int chip = box > 0 ? chipAt(x, y) : -1;
        if (chip >= 0) {
            boolean same = car.wiring().circuit(circuit).fuse() == chip(chip) && car.wiring().circuit(circuit).state() == Circuit.State.OK;
            send(WiringPayload.FUSE, circuit, same ? 0 : chip(chip), "");
            return true;
        }
        int color = box > 0 ? colorAt(x, y) : -1;
        if (color >= 0) {
            send(WiringPayload.COLOR, circuit, color, "");
            return true;
        }
        return false;
    }

    /** The switch that's being held down with the mouse, and comes back with it. */
    private int flipping = -1;

    private void take(End end, int what, double x, double y) {
        dragged = end;
        draggedFrom = what;
        pressedX = x;
        pressedY = y;
        moved = false;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dragX, double dragY) {
        moved |= dragged != null && Math.abs(x - pressedX) + Math.abs(y - pressedY) > 6.0;
        return super.mouseDragged(x, y, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (flipping >= 0) {
            send(WiringPayload.RELEASE, flipping, 0, "");
            flipping = -1;
        }
        End from = dragged;
        dragged = null;
        if (from == null) {
            return super.mouseReleased(x, y, button);
        }
        List<Source> sources = sources();
        List<Device> devices = devices();
        if (!moved) {
            if (from != End.CIRCUIT) {
                join(from, draggedFrom, Math.max(0, circuit));
                if (picked >= 0) {
                    pickCircuit(Math.max(0, circuit));
                }
            }
            return true;
        }
        int source = rowAt(x, y, LEFT, LEFT_WIDE + 16, sources.size());
        int middle = rowAt(x, y, BOX - 16, BOX_WIDE + 32, Wiring.box(car));
        int device = rowAt(x, y, RIGHT - 16, RIGHT_WIDE + 16, devices.size());
        if (from == End.CIRCUIT && source >= 0) {
            join(End.SOURCE, sources.get(source).ordinal(), draggedFrom);
        } else if (from == End.CIRCUIT && device >= 0) {
            join(End.DEVICE, devices.get(device).ordinal(), draggedFrom);
        } else if (from != End.CIRCUIT && middle >= 0) {
            pickCircuit(middle);
            join(from, draggedFrom, middle);
        } else if (from == End.SOURCE && device >= 0) {
            join(Source.ALL[draggedFrom], devices.get(device));
        } else if (from == End.DEVICE && source >= 0) {
            join(sources.get(source), Device.ALL[draggedFrom]);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (!name.isFocused() && minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void removed() {
        if (flipping >= 0) {
            PacketDistributor.sendToServer(new WiringPayload(car.getId(), WiringPayload.RELEASE, flipping));
        }
        super.removed();
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.2F));
    }

    // ---- drawing ----

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        CustomCarCard.panel(graphics, left(), top(), WIDE, HIGH);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        Wiring wiring = car.wiring();
        graphics.drawString(font, font.plainSubstrByWidth(Component.translatable("gui.reikocars.wiring.of", car.kindName()).getString(), 180), x + 8, y + 6, LABEL, false);
        counts(graphics, x + 194, y + 2);
        graphics.drawString(font, Component.translatable("gui.reikocars.wiring.sources"), x + LEFT + 1, y + ROWS - 11, MUTED, false);
        int box = Wiring.box(car);
        Component middle = car.build().has(PartSlot.FUSE_BOX) ? car.build().part(PartSlot.FUSE_BOX).displayName() : Component.translatable("gui.reikocars.wiring.no_box_title");
        graphics.drawString(font, middle, x + BOX + 1, y + ROWS - 11, MUTED, false);
        graphics.drawString(font, Component.translatable("gui.reikocars.wiring.devices"), x + RIGHT + 1, y + ROWS - 11, MUTED, false);
        // The inside of the box, dark, and the floor under the wires.
        graphics.fill(x + LEFT, y + ROWS - 1, x + WIDE - LEFT, y + ROWS + ROWS_HIGH + 1, 0xFF23262B);
        graphics.fill(x + BOX - 1, y + ROWS - 1, x + BOX + BOX_WIDE + 1, y + ROWS + ROWS_HIGH + 1, 0xFF15171B);
        List<Source> sources = sources();
        List<Device> devices = devices();
        int overSource = rowAt(mouseX, mouseY, LEFT, LEFT_WIDE, sources.size());
        int overCircuit = rowAt(mouseX, mouseY, BOX, BOX_WIDE, box);
        int overDevice = rowAt(mouseX, mouseY, RIGHT, RIGHT_WIDE, devices.size());
        for (int i = 0; i < sources.size(); i++) {
            source(graphics, wiring, sources.get(i), y + ROWS + i * step(sources.size()), step(sources.size()), i == overSource);
        }
        for (int i = 0; i < devices.size(); i++) {
            device(graphics, wiring, devices.get(i), y + ROWS + i * step(devices.size()), step(devices.size()), i == overDevice);
        }
        for (int i = 0; i < box; i++) {
            circuit(graphics, wiring.circuit(i), i, y + ROWS + i * step(box), step(box), i == overCircuit);
        }
        if (box == 0) {
            graphics.drawWordWrap(font, Component.translatable("gui.reikocars.wiring.no_box"), x + BOX + 5, y + ROWS + 6, BOX_WIDE - 10, 0xFFB8C0C8);
        }
        wires(graphics, wiring, sources, devices, mouseX, mouseY);
        bar(graphics, wiring, x, y + BAR);
        if (dragged == null) {
            tooltips(graphics, wiring, sources, devices, overSource, overCircuit, overDevice, mouseX, mouseY);
        }
    }

    /** What's in their pockets to do it with. */
    private void counts(GuiGraphics graphics, int x, int y) {
        Item[] items = {ModItems.WIRE.get(), ModItems.HEAVY_WIRE.get(), ModItems.FUSE.get()};
        for (int i = 0; i < items.length; i++) {
            graphics.renderItem(new ItemStack(items[i]), x + i * 40, y);
            String count = minecraft.player.hasInfiniteMaterials() ? "\u221E" : Integer.toString(minecraft.player.getInventory().countItem(items[i]));
            graphics.drawString(font, count, x + 17 + i * 40, y + 5, LABEL, false);
        }
    }

    private void source(GuiGraphics graphics, Wiring wiring, Source source, int y, int high, boolean over) {
        int x = left() + LEFT;
        boolean on = car.isOn(source);
        boolean mine = picked < 0 && circuit >= 0 && wiring.circuit(circuit).source() == source;
        graphics.fill(x + 1, y, x + LEFT_WIDE - 1, y + high - 1, source.isSwitch() && picked == source.ordinal() ? 0xFF55606C : over ? 0xFF444B54 : mine ? 0xFF3B424B : 0xFF31363D);
        int middle = y + (high - 1) / 2;
        if (source.isSwitch()) {
            // A little toggle, up or down.
            graphics.fill(x + 4, middle - 4, x + 9, middle + 4, 0xFF14161A);
            graphics.fill(x + 5, on ? middle - 3 : middle, x + 8, on ? middle : middle + 3, on ? 0xFFFFC24A : 0xFF9AA3AD);
        } else {
            graphics.fill(x + 5, middle - 1, x + 8, middle + 2, on ? 0xFFFFC24A : 0xFF59616B);
        }
        Component text = source.isSwitch() ? Component.literal((source.ordinal() + 1) + " ").append(wiring.label(car, source.ordinal())) : source.displayName();
        write(graphics, text, x + 13, y, high, LEFT_WIDE - 24, on ? 0xFFFFE3A8 : 0xFFD6DBE0);
        socket(graphics, x + LEFT_WIDE - 6, middle);
    }

    private void device(GuiGraphics graphics, Wiring wiring, Device device, int y, int high, boolean over) {
        int x = left() + RIGHT;
        boolean on = car.isPowered(device);
        boolean mine = picked < 0 && circuit >= 0 && wiring.circuit(circuit).works(device);
        graphics.fill(x + 1, y, x + RIGHT_WIDE - 1, y + high - 1, over ? 0xFF444B54 : mine ? 0xFF3B424B : 0xFF31363D);
        String amps = device.amps(car) + "A";
        write(graphics, device.displayName(car), x + 11, y, high, RIGHT_WIDE - 18 - font.width(amps), on ? 0xFFFFE3A8 : 0xFFD6DBE0);
        write(graphics, Component.literal(amps), x + RIGHT_WIDE - 4 - font.width(amps), y, high, 40, 0xFF8E99A5);
        socket(graphics, x + 6, y + (high - 1) / 2);
    }

    private void circuit(GuiGraphics graphics, Circuit at, int index, int y, int high, boolean over) {
        int x = left() + BOX;
        boolean chosen = picked < 0 && index == circuit;
        graphics.fill(x + 1, y, x + BOX_WIDE - 1, y + high - 1, chosen ? 0xFF4A5663 : over ? 0xFF3A424B : 0xFF262A30);
        if (chosen) {
            graphics.renderOutline(x + 1, y, BOX_WIDE - 2, high - 1, 0xFFE8C96A);
        }
        write(graphics, Component.literal(Integer.toString(index + 1)), x + 12, y, high, 20, 0xFF8E99A5);
        fuse(graphics, at.fuse(), at.state(), x + 26, y + (high - 11) / 2, false);
        int amps = Device.amps(car, at.devices() & Device.on(car));
        Component says = at.state() == Circuit.State.BURNT ? Component.translatable("gui.reikocars.wiring.burnt")
                : at.state() == Circuit.State.BLOWN ? Component.translatable(Wiring.hasBreakers(car) ? "gui.reikocars.wiring.tripped" : "gui.reikocars.wiring.blown")
                : at.isWired() ? Component.literal(amps + "A") : Component.empty();
        int color = at.state() != Circuit.State.OK || at.fuse() > 0 && amps > at.fuse() ? 0xFFFF7A6A : amps > at.rating() ? 0xFFFFC24A : 0xFFB9E8BE;
        write(graphics, says, x + 50, y, high, 42, color);
        if (at.flash()) {
            boolean lit = ticks / 8 % 2 == 0;
            graphics.fill(x + BOX_WIDE - 18, y + high / 2 - 2, x + BOX_WIDE - 15, y + high / 2 + 1, lit ? 0xFFFFC24A : 0xFF59616B);
        }
        socket(graphics, x + 5, y + (high - 1) / 2);
        socket(graphics, x + BOX_WIDE - 6, y + (high - 1) / 2);
    }

    /** One line of {@code text}, cut short if there's no room for it, in the middle of a row. */
    private void write(GuiGraphics graphics, Component text, int x, int y, int high, int wide, int color) {
        String all = text.getString();
        if (font.width(all) > wide) {
            all = font.plainSubstrByWidth(all, wide - 4) + "..";
        }
        graphics.drawString(font, all, x, y + (high - 8) / 2, color, false);
    }

    private static void socket(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 2, y - 2, x + 3, y + 3, 0xFFB9874E);
        graphics.fill(x - 1, y - 1, x + 2, y + 2, 0xFF1A1206);
    }

    /** A blade fuse, in its color, with its size on it. {@code big} ones are to pick from. */
    private void fuse(GuiGraphics graphics, int amps, Circuit.State state, int x, int y, boolean big) {
        int w = 20;
        if (amps == 0) {
            graphics.renderOutline(x, y, w, 10, 0xFF4A515A);
            return;
        }
        boolean bad = state != Circuit.State.OK;
        int color = 0xFF000000 | (bad ? Sketch.mix(PanelView.fuseColor(amps), 0x14100E, 0.72F) : PanelView.fuseColor(amps));
        if (amps == Circuit.COIN) {
            graphics.fill(x + 6, y, x + 14, y + 10, color);
            graphics.fill(x + 5, y + 1, x + 15, y + 9, color);
            graphics.fill(x + 8, y + 3, x + 12, y + 7, 0xFF000000 | Sketch.shade(color, 0.75F));
            return;
        }
        graphics.fill(x, y, x + w, y + 10, color);
        graphics.fill(x, y + 9, x + w, y + 10, 0x50000000);
        String size = Integer.toString(amps);
        graphics.drawString(font, size, x + (w - font.width(size)) / 2 + 1, y + 1, bad ? 0xFF6A5C54 : 0xFFFFFFFF, !bad);
    }

    // ---- the wires ----

    private void wires(GuiGraphics graphics, Wiring wiring, List<Source> sources, List<Device> devices, int mouseX, int mouseY) {
        int x = left();
        int box = Wiring.box(car);
        graphics.flush();
        for (int pass = 0; pass < 2; pass++) { // (the picked one's on top)
            for (int i = 0; i < box; i++) {
                boolean chosen = picked < 0 && i == circuit;
                Circuit at = wiring.circuit(i);
                if (chosen != (pass == 1) || !at.isWired()) {
                    continue;
                }
                int color = 0xFF000000 | (chosen || picked >= 0 ? PanelView.wire(at) : Sketch.mix(PanelView.wire(at), 0x23262B, 0.45F));
                float thick = at.heavy() ? 3.0F : 1.7F;
                float y = middle(i, box);
                int from = at.source() == null ? -1 : sources.indexOf(at.source());
                if (from >= 0) {
                    wire(graphics, x + LEFT + LEFT_WIDE - 6, middle(from, sources.size()), x + BOX + 5, y, thick, color, i, at.state() == Circuit.State.BURNT);
                }
                for (int j = 0; j < devices.size(); j++) {
                    if (at.works(devices.get(j))) {
                        wire(graphics, x + BOX + BOX_WIDE - 6, y, x + RIGHT + 6, middle(j, devices.size()), thick, color, i + j, at.state() == Circuit.State.BURNT);
                    }
                }
            }
        }
        if (dragged != null && moved) {
            float fromX = x + (dragged == End.SOURCE ? LEFT + LEFT_WIDE - 6 : dragged == End.DEVICE ? RIGHT + 6 : mouseX < x + BOX + BOX_WIDE / 2 ? BOX + 5 : BOX + BOX_WIDE - 6);
            float fromY = switch (dragged) {
                case SOURCE -> middle(sources.indexOf(Source.ALL[draggedFrom]), sources.size());
                case CIRCUIT -> middle(draggedFrom, box);
                case DEVICE -> middle(devices.indexOf(Device.ALL[draggedFrom]), devices.size());
            };
            int color = 0xFF000000 | PanelView.bright(DyeColor.byId(wiring.circuit(Math.max(0, circuit)).color()));
            wire(graphics, fromX, fromY, mouseX, mouseY, 1.7F, color, 0, false);
        }
        graphics.flush();
    }

    private float middle(int row, int rows) {
        return top() + ROWS + row * step(rows) + (step(rows) - 1) / 2 + 0.5F;
    }

    /** One that hangs a little between its ends. A burnt one's come apart in the middle. */
    private static void wire(GuiGraphics graphics, float x0, float y0, float x1, float y1, float thick, int color, int which, boolean burnt) {
        float sag = 5.0F + which % 4 * 2.0F;
        int pieces = 16;
        float lastX = x0;
        float lastY = y0;
        for (int i = 1; i <= pieces; i++) {
            float t = i / (float) pieces;
            float ease = t * t * (3.0F - 2.0F * t);
            float x = Mth.lerp(t, x0, x1);
            float y = Mth.lerp(ease, y0, y1) + 4.0F * sag * t * (1.0F - t);
            if (!burnt || i < 7 || i > 10) {
                line(graphics, lastX, lastY + 1.2F, x, y + 1.2F, thick, 0x60000000);
                line(graphics, lastX, lastY, x, y, thick, color);
                line(graphics, lastX, lastY - thick * 0.22F, x, y - thick * 0.22F, thick * 0.3F, 0x48FFFFFF);
            }
            lastX = x;
            lastY = y;
        }
    }

    private static void line(GuiGraphics graphics, float x0, float y0, float x1, float y1, float thick, int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = Mth.sqrt(dx * dx + dy * dy);
        if (length < 0.001F) {
            return;
        }
        float ox = -dy / length * thick / 2.0F;
        float oy = dx / length * thick / 2.0F;
        dx *= 0.3F / length;
        dy *= 0.3F / length;
        Matrix4f pose = graphics.pose().last().pose();
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        // (Both ways round, or one that's drawn from right to left isn't seen.)
        consumer.addVertex(pose, x0 - dx - ox, y0 - dy - oy, 0.0F).setColor(color);
        consumer.addVertex(pose, x0 - dx + ox, y0 - dy + oy, 0.0F).setColor(color);
        consumer.addVertex(pose, x1 + dx + ox, y1 + dy + oy, 0.0F).setColor(color);
        consumer.addVertex(pose, x1 + dx - ox, y1 + dy - oy, 0.0F).setColor(color);
    }

    // ---- what's under it ----

    private void bar(GuiGraphics graphics, Wiring wiring, int x, int y) {
        if (picked >= 0) {
            graphics.drawString(font, Component.translatable("wiring.reikocars.source.switch", picked + 1), x + 9, y + 3, LABEL, false);
        } else if (Wiring.box(car) > 0) {
            Circuit at = wiring.circuit(circuit);
            graphics.drawString(font, Component.translatable("gui.reikocars.wiring.circuit", circuit + 1), x + 9, y + 3, LABEL, false);
            for (int i = 0; i < chips(); i++) {
                int chip = x + 60 + i * 22;
                if (at.fuse() == chip(i) && at.state() == Circuit.State.OK) {
                    graphics.fill(chip - 1, y + 1, chip + 21, y + 13, 0xFF202020);
                }
                fuse(graphics, chip(i), Circuit.State.OK, chip, y + 2, true);
            }
            for (int i = 0; i < 16; i++) {
                int from = x + 221 + Math.round(i * 6.8F);
                int to = x + 221 + Math.round((i + 1) * 6.8F) - 1;
                if (at.color() == i) {
                    graphics.fill(from - 1, y + 16, to + 1, y + 27, 0xFF202020);
                }
                graphics.fill(from, y + 17, to, y + 26, 0xFF000000 | PanelView.bright(DyeColor.byId(i)));
            }
        }
        Component says = null;
        int color = MUTED;
        if (status != null && ticks < statusUntil) {
            says = status;
            color = RED;
        } else if (picked >= 0) {
            says = Component.translatable("gui.reikocars.wiring.switch_help", WiringClient.SWITCHES.getTranslatedKeyMessage(), (picked + 1) % 10);
        } else if (Wiring.box(car) > 0) {
            Circuit at = wiring.circuit(circuit);
            int amps = Device.amps(car, at.devices() & Device.on(car));
            String key;
            if (at.state() == Circuit.State.BURNT) {
                key = "is_burnt";
                color = RED;
            } else if (at.state() == Circuit.State.BLOWN) {
                key = Wiring.hasBreakers(car) ? "is_tripped" : "is_blown";
                color = RED;
            } else if (!at.isWired()) {
                key = "empty";
            } else if (at.source() == null) {
                key = "no_source";
                color = AMBER;
            } else if (!Wiring.has(car, at.source())) {
                key = "switch_gone";
                color = AMBER;
            } else if (at.devices() == 0) {
                key = "no_devices";
                color = AMBER;
            } else if (at.fuse() == 0) {
                key = "no_fuse";
                color = AMBER;
            } else if (amps > at.fuse()) {
                key = "will_blow";
                color = RED;
            } else if (amps > at.rating()) {
                key = "will_burn";
                color = RED;
            } else if (at.fuse() == Circuit.COIN) {
                key = "coin";
                color = AMBER;
            } else if (at.fuse() > at.rating()) {
                key = "big_fuse";
                color = AMBER;
            } else {
                key = "fine";
                color = GREEN;
            }
            says = Component.translatable("gui.reikocars.wiring." + key, amps, at.fuse(), at.rating());
        }
        if (says != null) {
            int wide = picked >= 0 ? WIDE - 18 : 206;
            graphics.drawWordWrap(font, says, x + 9, y + 18, wide, color);
        }
    }

    private void tooltips(GuiGraphics graphics, Wiring wiring, List<Source> sources, List<Device> devices, int source, int circuit, int device, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        if (source >= 0) {
            Source at = sources.get(source);
            lines.add(at.isSwitch() && !wiring.name(at.ordinal()).isEmpty() ? Component.literal(wiring.name(at.ordinal())) : at.displayName());
            if (at.isSwitch()) {
                lines.add(gray(mouseX < left() + LEFT + 12 ? "gui.reikocars.wiring.tip.flip" : "gui.reikocars.wiring.tip.switch", this.circuit + 1));
            } else {
                lines.add(gray("gui.reikocars.wiring.tip." + at.id()));
            }
        } else if (circuit >= 0) {
            Circuit at = wiring.circuit(circuit);
            lines.add(Component.translatable("gui.reikocars.wiring.circuit", circuit + 1));
            if (at.source() != null) {
                lines.add(gray("gui.reikocars.wiring.tip.from", at.source().isSwitch() ? wiring.label(car, at.source().ordinal()) : at.source().displayName()));
            }
            if (at.devices() != 0) {
                lines.add(gray("gui.reikocars.wiring.tip.to", com.reiko.cars.wiring.CarWiring.names(car, at.devices())));
            }
            lines.add(gray("gui.reikocars.wiring.tip.circuit"));
        } else if (device >= 0) {
            Device at = devices.get(device);
            lines.add(at.displayName(car));
            lines.add(gray(at.moves && at != Device.HAZARDS ? "gui.reikocars.wiring.tip.moves" : "gui.reikocars.wiring.tip.runs", at.amps(car)));
        } else {
            int chip = Wiring.box(car) > 0 ? chipAt(mouseX, mouseY) : -1;
            if (chip >= 0) {
                boolean coin = chip(chip) == Circuit.COIN;
                lines.add(coin ? Component.translatable("gui.reikocars.wiring.tip.coin") : Component.translatable(Wiring.hasBreakers(car) ? "gui.reikocars.wiring.tip.breaker"
                        : "gui.reikocars.wiring.tip.fuse", chip(chip)));
                if (coin) {
                    lines.add(gray("gui.reikocars.wiring.tip.coin.about"));
                }
            }
        }
        if (!lines.isEmpty()) {
            graphics.renderTooltip(font, lines.stream().flatMap(line -> font.split(line, 190).stream()).toList(), mouseX, mouseY);
        }
    }

    private static Component gray(String key, Object... with) {
        return Component.translatable(key, with).withStyle(ChatFormatting.GRAY);
    }
}
