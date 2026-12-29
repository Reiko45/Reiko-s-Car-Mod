package com.reiko.cars.dash;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.radio.CarRadio;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;

/** What somebody aboard does on a dash screen that the server has to know about: its phone and its music. */
public final class DashWork {
    /** How long the name of a place that's sent to somebody can be. */
    public static final int NAME = 32;

    private DashWork() {
    }

    public static void act(ServerPlayer player, DashPayload payload) {
        if (!(player.getVehicle() instanceof CustomCar car) || !car.dash().isOn()) {
            return;
        }
        CarDash dash = car.dash();
        Component no = null;
        switch (payload.action()) {
            case DashPayload.CONTACTS -> CarPhones.tellContacts(player, car);
            case DashPayload.CALL -> {
                CustomCar to = CarPhones.reachable(player.server, car).stream().filter(other -> other.getUUID().equals(payload.car())).findFirst().orElse(null);
                no = to == null ? Component.translatable("dash.reikocars.phone.not_there") : CarPhones.dial(car, to);
            }
            case DashPayload.ANSWER -> CarPhones.answer(car);
            case DashPayload.HANG_UP -> CarPhones.hangUp(car);
            case DashPayload.SAY -> {
                if (payload.index() >= 0 && payload.index() < CarPhones.PHRASES) {
                    CarPhones.say(player, car, Component.translatable("dash.reikocars.phone.say." + payload.index()));
                }
            }
            case DashPayload.SEND_PLACE -> CarPhones.sendPlace(player, car, name(payload.text()), payload.at());
            case DashPayload.CHAT -> CarPhones.setAloud(player, payload.index() != 0);
            case DashPayload.QUIET -> dash.setQuiet(payload.index() != 0);
            case DashPayload.RADIO -> {
                if (payload.index() >= CarRadio.BUTTON_POWER && payload.index() <= CarRadio.BUTTON_MORE_BASS) {
                    CarRadio.press(car, payload.index());
                }
            }
            case DashPayload.PLAY -> dash.play(payload.index());
            case DashPayload.STOP -> dash.stop();
            case DashPayload.SKIP -> dash.skip(payload.index() < 0 ? -1 : 1);
            case DashPayload.SHUFFLE -> dash.shuffle();
            case DashPayload.COPY -> no = dash.copy(player);
            case DashPayload.ERASE -> dash.erase(payload.index());
            case DashPayload.SET_OFF -> CarAdvancements.award(player, "dash_map");
            default -> {
            }
        }
        if (no != null) {
            player.displayClientMessage(no, true);
        }
    }

    private static String name(String text) {
        String tidy = StringUtil.filterText(text).strip();
        return tidy.length() > NAME ? tidy.substring(0, NAME) : tidy;
    }
}
