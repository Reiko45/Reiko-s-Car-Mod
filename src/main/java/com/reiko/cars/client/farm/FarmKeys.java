package com.reiko.cars.client.farm;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.farm.FarmGear;
import com.reiko.cars.farm.Implement;
import com.reiko.cars.network.CarActionPayload;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The levers by a tractor's seat, and what the dashboard says about them: they're only there at the wheel of one that has what they work. */
public final class FarmKeys {
    private enum InTheField implements IKeyConflictContext {
        FRONT, DECK, UNLOAD, GUIDE;

        @Override
        public boolean isActive() {
            CustomCar car = driving(Minecraft.getInstance()) instanceof CustomCar custom ? custom : null;
            return car != null && Minecraft.getInstance().screen == null && switch (this) {
                case FRONT -> car.gear().hasFront();
                case DECK -> car.gear().hasDeck();
                case UNLOAD -> car.gear().unloads();
                case GUIDE -> car.gear().hasGuidance();
            } || this == UNLOAD && Minecraft.getInstance().screen == null && pullsWagon(driving(Minecraft.getInstance()));
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other instanceof InTheField;
        }
    }

    public static final KeyMapping FRONT = key("farm_front", InputConstants.KEY_V, InTheField.FRONT);
    public static final KeyMapping DECK = key("farm_deck", InputConstants.KEY_B, InTheField.DECK);
    public static final KeyMapping UNLOAD = key("farm_unload", InputConstants.KEY_U, InTheField.UNLOAD);
    public static final KeyMapping GUIDE = key("farm_guide", InputConstants.KEY_Y, InTheField.GUIDE);
    public static final List<KeyMapping> KEYS = List.of(FRONT, DECK, UNLOAD, GUIDE);
    /** How long a key's held before it's held and not pressed, in ticks. */
    private static final int HOLDS = 9;

    /** How long each key that does two things has been down, or -1; and whether what it does held has been done. */
    private static final int[] down = {-1, -1};
    private static final boolean[] held = new boolean[2];

    private FarmKeys() {
    }

    private static KeyMapping key(String name, int key, IKeyConflictContext where) {
        return new KeyMapping("key.reikocars." + name, where, InputConstants.Type.KEYSYM, key, "key.categories.reikocars");
    }

    @Nullable
    private static CarEntity driving(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == minecraft.player ? car : null;
    }

    private static boolean pullsWagon(@Nullable CarEntity car) {
        return car != null && car.trailer() instanceof CustomTrailer tool && Implement.tool(tool.build()) == Implement.WAGON;
    }

    private static void send(int action) {
        PacketDistributor.sendToServer(new CarActionPayload(action));
    }

    /** Every tick, before the other keys are looked at: with a tool behind, the hitch key ({@code hitch}) works it, and held lets it go. */
    public static void tick(Minecraft minecraft, KeyMapping hitch) {
        CarEntity car = driving(minecraft);
        both(0, minecraft, car != null && FarmGear.pulled(car) != null ? hitch : null, CarActionPayload.HITCH, CarActionPayload.LET_GO);
        CustomCar tractor = car instanceof CustomCar custom && custom.gear().isFarm() ? custom : null;
        both(1, minecraft, tractor != null && tractor.gear().hasLoader() ? FRONT : null, CarActionPayload.FRONT_TOOL, CarActionPayload.TIP_OUT);
        if (car == null) {
            return;
        }
        for (int i = 0; i < KEYS.size(); i++) {
            while (KEYS.get(i).consumeClick()) {
                send(switch (i) {
                    case 0 -> CarActionPayload.FRONT_TOOL;
                    case 1 -> CarActionPayload.DECK;
                    case 2 -> CarActionPayload.UNLOAD;
                    default -> CarActionPayload.GUIDE;
                });
            }
        }
    }

    /** One key that does {@code pressed}, or if it's held {@code longer}. */
    private static void both(int i, Minecraft minecraft, @Nullable KeyMapping key, int pressed, int longer) {
        if (key == null) {
            down[i] = -1;
            held[i] = false;
            return;
        }
        boolean clicked = false;
        while (key.consumeClick()) {
            clicked = true;
        }
        boolean isDown = key.isDown() && minecraft.screen == null;
        if (down[i] < 0 && !clicked) {
            return;
        }
        down[i] = Math.max(down[i], 0) + 1;
        if (isDown && down[i] >= HOLDS && !held[i]) {
            held[i] = true;
            send(longer);
        }
        if (!isDown) {
            if (!held[i]) {
                send(pressed);
            }
            down[i] = -1;
            held[i] = false;
        }
    }

    // ---- what the dashboard says ----

    private static final int PLAIN = 0xC0FFFFFF;
    private static final int LIT = 0xFFFFD54F;
    private static final int GOOD = 0xFFA5D6A7;
    private static final int BAD = 0xFFFF8A65;

    private static Component line(String key, Object... with) {
        return Component.translatable("hud.reikocars.farm." + key, with);
    }

    /** Lines over the dashboard, nearest it first, with what color each is. */
    public static void hints(CarEntity car, Component hitch, BiConsumer<Component, Integer> out) {
        Implement tool = FarmGear.pulled(car);
        if (tool != null && car.trailer() instanceof CustomTrailer trailer) {
            Component name = trailer.build().has(PartSlot.TOOL) ? trailer.build().part(PartSlot.TOOL).displayName() : trailer.kindName();
            out.accept(line(tool.isDown() ? "tool_up" : "tool_down", hitch, name), tool.isDown() ? LIT : PLAIN);
            int does = Implement.tool(trailer.build());
            if (tool.isDown() && (does == Implement.SQUARE_BALES || does == Implement.ROUND_BALES)) {
                out.accept(line("chamber", Math.round(tool.fill() * 100.0F)), GOOD);
            } else if (trailer.cargoRows() > 0) {
                int full = Math.round(trailer.full() * 100.0F);
                out.accept(line(does == Implement.WAGON ? "bales" : "hopper", full), full == 0 && does != Implement.WAGON ? BAD : PLAIN);
            } else if (does == Implement.SPRAY) {
                out.accept(line("water", trailer.shownFluid().getAmount() / 1000), trailer.shownFluid().isEmpty() ? BAD : PLAIN);
            }
        }
        if (pullsWagon(car) && !(car instanceof CustomCar custom && custom.gear().isFarm())) {
            out.accept(line("stack", UNLOAD.getTranslatedKeyMessage()), PLAIN);
        }
        if (!(car instanceof CustomCar tractor) || !tractor.gear().isFarm()) {
            pull(car, out);
            return;
        }
        FarmGear gear = tractor.gear();
        boolean lowered = tractor.isPlowDown();
        if (gear.hasFront()) {
            Component name = tractor.build().part(PartSlot.PLOW).displayName();
            out.accept(gear.hasLoader() && !lowered && tractor.machineLoad() > 0 ? line("tip", FRONT.getTranslatedKeyMessage(), tractor.machineLoad(), FarmGear.BUCKET)
                    : line(lowered ? "tool_raise" : "tool_lower", FRONT.getTranslatedKeyMessage(), name), lowered ? LIT : PLAIN);
            if (gear.hasLoader() && lowered) {
                out.accept(line("bucket", tractor.machineLoad(), FarmGear.BUCKET), tractor.machineLoad() >= FarmGear.BUCKET ? BAD : GOOD);
            }
        }
        if (gear.hasDeck()) {
            out.accept(line(gear.isDeckDown() ? "tool_raise" : "tool_lower", DECK.getTranslatedKeyMessage(), tractor.build().part(PartSlot.BELLY).displayName()), gear.isDeckDown() ? LIT : PLAIN);
        }
        if (gear.unloads()) {
            boolean auger = gear.hasAuger();
            int full = Math.round(gear.full() * 100.0F);
            out.accept(auger ? line(gear.isAugerOut() ? "auger_in" : "auger_out", UNLOAD.getTranslatedKeyMessage(), full) : pullsWagon(car) ? line("stack", UNLOAD.getTranslatedKeyMessage())
                    : line("bagger", UNLOAD.getTranslatedKeyMessage(), full), gear.isPouring() ? LIT : full >= 95 ? BAD : PLAIN);
        }
        if (!gear.unloads() && tractor.build().has(PartSlot.BAGGER)) {
            int full = Math.round(gear.full() * 100.0F);
            out.accept(line("catcher", full), full >= 95 ? BAD : PLAIN);
        }
        if (gear.hasGuidance()) {
            out.accept(line(gear.isGuided() ? "guide_off" : "guide_on", GUIDE.getTranslatedKeyMessage()), gear.isGuided() ? GOOD : PLAIN);
        }
        pull(car, out);
        if (gear.isWorking() && tractor.build().has(PartSlot.DASHBOARD) && tractor.build().part(PartSlot.DASHBOARD).stat("watch") > 0.0F) {
            out.accept(line("monitor", String.format(Locale.ROOT, "%,d", gear.done()), Math.round(FarmGear.draft(car)), Math.round(FarmGear.drawbar(car))), GOOD);
        }
    }

    /** How it's managing, if what it's pulling is nearly as much as it can, or more. */
    private static void pull(CarEntity car, BiConsumer<Component, Integer> out) {
        double strength = FarmGear.strength(car);
        if (strength < 0.95) {
            out.accept(line(FarmGear.isBogged(car) ? "bogged" : "heavy", Math.round(FarmGear.draft(car)), Math.round(FarmGear.drawbar(car))), FarmGear.isBogged(car) ? 0xFFFF5252 : BAD);
        }
    }
}
