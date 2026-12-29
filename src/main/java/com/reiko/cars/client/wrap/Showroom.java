package com.reiko.cars.client.wrap;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.wrap.WrapItem;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** The cars a wrap can be tried on in its designer: the one beside the player, and one of every sort there is, none of them really there. */
final class Showroom {
    private static final List<CarType> TYPES = Arrays.stream(CarType.values()).filter(WrapItem::takes)
            .filter(type -> !type.isCustom() || Examples.of(type) != null && !Examples.of(type).isEmpty()).toList();
    /** What was looked at last. */
    private static CarType last = CarType.values()[0];

    @Nullable
    private final CarEntity beside;
    private final List<CarType> types = new ArrayList<>();
    private int at;
    @Nullable
    private CarEntity shown;

    /** {@code beside} is the player's own, or null if there's none near. */
    Showroom(@Nullable CarEntity beside) {
        this.beside = beside;
        if (beside != null) {
            types.add(beside.carType());
        }
        types.addAll(TYPES);
        at = beside != null ? 0 : Math.max(0, types.indexOf(last));
    }

    /** The one that's in it now: a clean copy, that stands still. */
    @Nullable
    CarEntity car() {
        if (shown == null && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
            shown = isBeside() ? copy(beside) : make(types.get(at));
            if (shown != null) {
                shown.setPos(Minecraft.getInstance().player.position());
            }
        }
        return shown;
    }

    boolean isBeside() {
        return beside != null && at == 0;
    }

    Component name() {
        CarEntity car = car();
        return car == null ? Component.empty() : isBeside() ? beside.getName() : car.getName();
    }

    void step(int by) {
        at = Math.floorMod(at + by, types.size());
        last = types.get(at);
        shown = null;
    }

    /** Goes to the first one of this sort. */
    void show(CarType type) {
        step(Math.max(0, types.indexOf(type)) - at);
    }

    @Nullable
    private static CarEntity make(CarType type) {
        CarEntity car = ModEntities.car(type).create(Minecraft.getInstance().level);
        if (car instanceof CustomCar custom) {
            custom.setBuild(Examples.of(type));
            custom.setColor(Examples.color(type));
        }
        return car;
    }

    @Nullable
    private static CarEntity copy(CarEntity from) {
        CarEntity car = ModEntities.car(from.carType()).create(Minecraft.getInstance().level);
        if (car == null) {
            return null;
        }
        car.setUpgrades(from.upgrades());
        if (car instanceof CustomCar custom && from instanceof CustomCar was) {
            custom.setBuild(was.build());
            custom.setFrameRust(was.frameRust());
            custom.setPast(was.past());
        } else if (from.isRestomod()) {
            car.setRestomodBuild(from.restomodBuild());
        }
        car.setColor(from.color());
        car.setLivery(from.livery());
        car.setBadges(from.badges());
        car.setPlate(from.plate());
        return car;
    }
}
