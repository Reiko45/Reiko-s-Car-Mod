package com.reiko.cars.service;

import com.reiko.cars.climate.Coolant;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * One line of what a scan tool shows of a car as it runs: what the car's computer measures, next to what it ought to be. It takes some
 * working out: a battery that isn't charging is the alternator's doing only if that makes nothing, and otherwise it's what's in between.
 *
 * @param id    what's measured, for {@code service.reikocars.live.<id>}
 * @param value what it is
 * @param usual what it should be
 * @param off   how far it's from that: 0 it isn't, 1 it's a little, 2 it's nowhere near
 */
public record Reading(String id, Component value, Component usual, int off) {
    public Component label() {
        return Component.translatable("service.reikocars.live." + id);
    }

    private static Component plain(String format, Object... with) {
        return Component.literal(String.format(Locale.ROOT, format, with));
    }

    private static Component words(String key, Object... with) {
        return Component.translatable("service.reikocars.live." + key, with);
    }

    private static int off(boolean little, boolean far) {
        return far ? 2 : little ? 1 : 0;
    }

    /** {@code degrees} C, or in F for whoever likes it so. */
    private static Component degrees(double degrees, boolean fahrenheit) {
        return fahrenheit ? plain("%.0f °F", degrees * 1.8 + 32.0) : plain("%.0f °C", degrees);
    }

    /** What each cylinder gives of what it should, 0 to 1. */
    public static float[] cylinders(CustomCar car) {
        Symptoms is = car.symptoms();
        float[] out = new float[is.cylinders];
        boolean cold = car.heat() < Symptoms.WARM;
        for (int i = 0; i < out.length; i++) {
            out[i] = (is.dead & 1 << i) != 0 ? 0.0F : (is.weak & 1 << i) != 0 ? 0.62F : cold && is.unlit > 0.0 && car.service().plug(i).isDead() ? 0.5F : 1.0F;
        }
        return out;
    }

    /**
     * What there is to see of {@code car} with its engine turning at {@code rpm} and the pedal {@code pedal} of the way down.
     *
     * @param time for what won't hold still
     */
    public static List<Reading> of(CustomCar car, double rpm, double pedal, double time, boolean fahrenheit) {
        List<Reading> out = new ArrayList<>();
        Service is = car.service();
        Symptoms symptoms = car.symptoms();
        if (!car.isElectric() && car.build().has(PartSlot.ENGINE)) {
            engine(out, car, is, symptoms, rpm, pedal, time, fahrenheit);
        }
        List<String> pads = new ArrayList<>();
        for (Place place : Places.of(car)) {
            if (place.what() == What.PADS) {
                pads.add(String.format(Locale.ROOT, "%.0f", Math.ceil(is.pad(place.index()) * 12.0F)));
            }
        }
        if (!pads.isEmpty()) {
            float thinnest = car.servicing().thinnest();
            out.add(new Reading("pads", plain("%s mm", String.join(" ", pads)), words("over", plain("3 mm")), off(thinnest < Servicing.THIN, thinnest < 0.1F)));
        }
        return out;
    }

    private static void engine(List<Reading> out, CustomCar car, Service is, Symptoms symptoms, double rpm, double pedal, double time, boolean fahrenheit) {
        boolean diesel = Symptoms.isDiesel(car);
        double heat = car.heat();
        out.add(new Reading("rpm", plain("%.0f", Math.round(rpm / 10.0) * 10.0), plain("%.0f - %.0f", car.stats().engine.idle, car.stats().engine.redline), 0));
        out.add(new Reading("heat", degrees(heat, fahrenheit), words("under", degrees(car.hotAt(), fahrenheit)), off(heat > car.hotAt(), heat > car.boilsAt())));
        if (car.build().has(PartSlot.RADIATOR)) {
            boolean stuck = is.has(Fault.THERMOSTAT);
            double through = heat < 60.0 ? CustomCar.COLD + (heat - CustomCar.COLD) * 0.3 : stuck ? CustomCar.COLD + 9.0 : heat - 11.0; // (it opens when the engine's warm)
            out.add(new Reading("radiator", degrees(through, fahrenheit), words(heat < 60.0 ? "radiator_cold" : "radiator_hot"), off(false, stuck && heat >= 60.0)));
            Fitted fan = CoolingSystem.on(car.build(), PartSlot.FAN);
            boolean own = CoolingSystem.core(car.build()) != null;
            boolean turned = own && fan != null && CoolingSystem.spun(fan.part()) != CoolingSystem.MOTOR; // (by the engine, whenever that's running)
            boolean wants = turned || heat > 88.0;
            boolean dead = is.has(Fault.FAN_RELAY) && Fault.FAN_RELAY.canBe(car);
            out.add(new Reading("fan", words(own && fan == null ? "fan_none" : !wants ? "fan_off" : dead ? "fan_dead" : "fan_on"), words("fan_usual"), off(false, wants && dead)));
        }
        if (Coolant.isUsedBy(car)) {
            float level = car.coolant();
            out.add(new Reading("coolant", plain("%.0f%%", 100.0 * level), words("over", plain("80%%")), off(level < 0.8F, level < Coolant.LOW)));
        }
        boolean hose = is.has(Fault.HOSE);
        boolean filter = is.has(Fault.FUEL_FILTER) && Fault.FUEL_FILTER.canBe(car);
        double choked = Mth.clamp(1.0 - (car.build().has(PartSlot.INTAKE) ? is.airFilter() : 1.0F) / Symptoms.WORN, 0.0, 1.0);
        double busy = Mth.clamp(rpm / Math.max(1.0, car.stats().engine.redline), 0.0, 1.0);
        double trim = 1.5 * Math.sin(time * 0.11) + (hose ? 29.0 - 16.0 * busy : 0.0) + (filter ? 12.0 + 18.0 * busy : 0.0) - (is.has(Fault.SENSOR) ? 26.0 : 0.0) - 17.0 * choked;
        out.add(new Reading("trim", plain("%+.0f%%", trim), plain("-10 - +10%%"), off(Math.abs(trim) > 10.0, Math.abs(trim) > 18.0)));
        double pressure = filter ? 1.5 - 0.7 * Math.max(pedal, busy) : 3.6;
        out.add(new Reading("fuel_pressure", plain("%.1f bar", pressure), plain("3.0 - 4.0 bar"), off(false, filter)));
        if (!diesel) {
            double vacuum = (hose ? 31.0 : 64.0) * (1.0 - 0.85 * pedal);
            out.add(new Reading("vacuum", plain("%.0f kPa", vacuum), pedal > 0.2 ? words("vacuum_idle") : plain("55 - 70 kPa"), off(false, hose && pedal <= 0.2)));
            boolean stuck = is.has(Fault.SENSOR);
            double swing = stuck ? 0.08 : (symptoms.rich ? 0.75 : symptoms.lean ? 0.22 : 0.45) + (symptoms.rich || symptoms.lean ? 0.12 : 0.36) * Math.sin(time * 0.55);
            out.add(new Reading("oxygen", plain("%.2f V", swing), words("oxygen_usual"), off(symptoms.rich || symptoms.lean, stuck)));
        } else if (symptoms.cylinders > 0) {
            int lit = symptoms.cylinders - (int) Math.round(symptoms.unlit * symptoms.cylinders);
            out.add(new Reading("glow", words("glow_lit", lit, symptoms.cylinders), words("glow_usual"), off(lit < symptoms.cylinders, symptoms.unlit > 0.5)));
        }
        if (car.build().has(PartSlot.INTAKE)) {
            out.add(new Reading("airflow", plain("%.0f%%", 100.0 - 45.0 * choked), words("over", plain("85%%")), off(choked > 0.05, choked > 0.4)));
        }
        if (car.build().has(PartSlot.ALTERNATOR)) {
            boolean dead = symptoms.beltGone || is.has(Fault.REGULATOR);
            double makes = dead ? 0.0 : symptoms.slips ? 12.9 : 14.4;
            out.add(new Reading("alternator", plain("%.1f V", makes), plain("13.8 - 14.8 V"), off(symptoms.slips, dead)));
        }
        if (car.build().has(PartSlot.BATTERY)) {
            boolean charging = car.build().has(PartSlot.ALTERNATOR) && symptoms.charging >= 0.5;
            double volts = car.charge() <= 0.0F ? 9.4 : charging ? 14.2 : 11.6 + 1.0 * car.charge();
            out.add(new Reading("battery", plain("%.1f V", volts), plain("13.5 - 14.8 V"), off(!charging, volts < 11.9)));
        }
        float oil = car.condition().oil();
        double bar = oil <= 0.0F || is.drain() == 0 ? 0.2 : (1.4 + 3.0 * busy) * Math.min(1.0, 0.25 + oil * 1.6) * (is.oilFilter() < 0.1F ? 0.45 : is.oilFilter() < 0.25F ? 0.8 : 1.0) * (is.drain() < Service.TIGHT ? 0.6 : 1.0);
        out.add(new Reading("oil_pressure", plain("%.1f bar", bar), words("over", plain("1.0 bar")), off(bar < 1.0, bar < 0.6)));
    }
}
