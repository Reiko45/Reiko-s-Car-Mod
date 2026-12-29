package com.reiko.cars.tune;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.TunePayload;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** What a laptop does to the computer of a car it's plugged into, on the server; and who may plug one in. */
public final class Tuning {
    private Tuning() {
    }

    /** Why {@code player} can't plug into {@code at}, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, CarEntity at) {
        if (!(at instanceof CustomCar car) || !car.build().has(PartSlot.ENGINE_COMPUTER)) {
            return Component.translatable("tune.reikocars.no_computer");
        }
        if (!car.canManage(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        if (!car.build().has(PartSlot.ENGINE) || Engines.isMotor(car.build().part(PartSlot.ENGINE))) {
            return Component.translatable("tune.reikocars.no_engine");
        }
        return null;
    }

    /** The same, once it's plugged in: they still have the laptop, and are still there. */
    public static boolean isPluggedIn(Player player, CustomCar car) {
        return car.isAlive() && !LaptopItem.held(player).isEmpty() && mayNot(player, car) == null && (player.getVehicle() == car || !player.isPassenger() && car.isInReach(player));
    }

    public static void act(ServerPlayer player, CustomCar car, TunePayload payload) {
        if (!isPluggedIn(player, car)) {
            return;
        }
        Fitted computer = car.build().get(PartSlot.ENGINE_COMPUTER);
        switch (payload.action()) {
            case TunePayload.WRITE -> {
                EngineTune written = computer.tune().written(payload.tune(), computer.part());
                set(car, computer, written);
                sound(car, ModSounds.SCANNER_GOOD.get());
                car.log().hands(player);
                if (written.engine().equals(Engines.family(car.build().part(PartSlot.ENGINE)))) {
                    CarAdvancements.award(player, "wrote_map");
                }
            }
            case TunePayload.WIRE -> {
                if (payload.index() < 0 || payload.index() >= Harness.PINS || payload.value() >= Harness.PINS || car.isMoving()) {
                    return;
                }
                EngineTune before = computer.tune();
                Lead lead = Lead.ALL.get(payload.index());
                EngineTune wired = before.withWire(lead, Math.max(Harness.LOOSE, payload.value()));
                if (!wired.equals(before)) {
                    set(car, computer, wired);
                    sound(car, payload.value() < 0 ? ModSounds.SWITCH_CLICK.get() : ModSounds.WIRE_JOIN.get());
                    if (computer.part().stat("plugs") <= 0.0F && Harness.right(wired, computer.part(), car.build().part(PartSlot.ENGINE)) == Harness.PINS) {
                        CarAdvancements.award(player, "wired_engine");
                    }
                }
            }
            case TunePayload.SAVE -> {
                String name = StringUtil.filterText(payload.name()).strip();
                if (name.isEmpty()) {
                    return;
                }
                List<TuneFile> files = new ArrayList<>(LaptopItem.files(player));
                files.removeIf(file -> file.name().equals(name)); // (saved over)
                files.addFirst(new TuneFile(name, payload.tune()));
                keep(player, files.size() > TuneFile.MOST ? files.subList(0, TuneFile.MOST) : files);
            }
            case TunePayload.DELETE -> {
                List<TuneFile> files = new ArrayList<>(LaptopItem.files(player));
                if (payload.index() >= 0 && payload.index() < files.size()) {
                    files.remove(payload.index());
                    keep(player, files);
                }
            }
            default -> {
            }
        }
    }

    private static void set(CustomCar car, Fitted computer, EngineTune tune) {
        car.setBuild(car.build().with(PartSlot.ENGINE_COMPUTER, computer.withTune(tune)));
    }

    private static void sound(CustomCar car, SoundEvent sound) {
        Vec3 at = car.partPosition(PartSlot.ENGINE_COMPUTER);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    private static void keep(ServerPlayer player, List<TuneFile> files) {
        ItemStack laptop = LaptopItem.held(player);
        if (files.isEmpty()) {
            laptop.remove(ModDataComponents.TUNE_FILES.get());
        } else {
            laptop.set(ModDataComponents.TUNE_FILES.get(), List.copyOf(files));
        }
    }

    /** All of its wires at once, with a harness made for it: that's used up. */
    static void plugIn(ServerPlayer player, CustomCar car, ItemStack harness) {
        Fitted computer = car.build().get(PartSlot.ENGINE_COMPUTER);
        List<Integer> diagram = Harness.diagram(computer.part(), car.build().part(PartSlot.ENGINE));
        if (computer.part().stat("plugs") > 0.0F || computer.tune().wires().equals(diagram)) {
            player.displayClientMessage(Component.translatable("tune.reikocars.wired_already"), true);
            return;
        }
        set(car, computer, computer.tune().withWires(diagram));
        harness.consume(1, player);
        sound(car, ModSounds.WIRE_JOIN.get());
        player.displayClientMessage(Component.translatable("tune.reikocars.plugged_in", computer.part().displayName()), true);
    }
}
