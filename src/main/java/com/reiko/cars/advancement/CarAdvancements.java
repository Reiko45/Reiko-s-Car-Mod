package com.reiko.cars.advancement;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The mod's advancements (in {@code data/reikocars/advancement}, written by {@code tools/advancements}): what happens on
 * the road, told to the {@link CarTrigger} as named events. Server side.
 *
 * <p>The events: {@code drive} (behind the wheel), {@code trip} (blocks driven without getting out), {@code fuel},
 * {@code charge}, {@code out_of_fuel}, {@code buy_car}, {@code fleet} (cars owned), {@code license}, {@code plate},
 * {@code camera}, {@code crash}, {@code repair}, {@code wash}, {@code hitch}, {@code semi}, {@code camper}, {@code tune},
 * {@code race_win}, {@code pave} (blocks of road laid in one go), {@code garage}, {@code job} (any car job), and
 * {@code job_} plus the job's action ({@code job_taxi_ride}, {@code job_bus_stop}, {@code job_parcel_delivered},
 * {@code job_tow}...). For drifting: {@code sideways} (any drift), {@code drift} (what it scored), {@code drift_links} (how many times it swung over) and
 * {@code doughnuts}. For custom cars: {@code first_part}, {@code built_by_hand}, {@code class_points} (what a finished one
 * scores), {@code rust_bucket} (finished, and in the lowest class), {@code nitrous}, {@code part_fell_off}, {@code engine_builder}
 * (put one together on a stand), {@code blown_engine}, {@code dyno} (measured one) and {@code dyno_power} (what it made); {@code gearbox_builder},
 * {@code driveline_builder} and {@code axle_builder} (the same, on a stand), {@code own_ratio} and {@code own_final} (cut a gear), {@code stripped_gear} and
 * {@code snapped_driveline}; {@code turbo_builder} (on a stand), {@code own_wheel} (cut one), {@code dead_true} (balanced one that well), {@code own_boost} and
 * {@code thirty_pounds} (drove on it), {@code popped_off} (a hose) and {@code shrapnel} (a wheel);
 * {@code blower_builder}, {@code own_rotors}, {@code own_pulley} and {@code snug_rotors} (fitted them that well), {@code belted_up} and {@code twenty_pounds} (drove on it),
 * {@code blower_belt} (snapped one), {@code seized_rotors} and {@code cheap_insurance} (a burst panel went); {@code carb_builder}, {@code injection_builder} and {@code pump_builder}
 * (on a stand), {@code made_to_measure} (anything on a Fuel Bench), {@code dead_even} (a set of injectors), {@code not_a_drop} (a tank), {@code three_tans} (jets that are right) and
 * {@code own_fuel} (drove on all of it); {@code own_block} (cast one), {@code sweet_sixteen}, {@code nether_block}, {@code drove_own_block} and {@code cracked_block};
 * {@code own_coils} and {@code no_room_to_spare} (flat wire, packed that full), {@code opposites_attract} (a rotor) and {@code animal_magnetism} (with lodestone), {@code own_cells} and
 * {@code production_run} (six good ones at once), {@code bike_pack_builder} and {@code drove_own_electric} (on nothing but those);
 * {@code bike_engine_builder} and {@code two_stroke_builder} (on a stand); {@code bottle_builder} and {@code stage_builder} (on a stand), {@code proof_tested} (a bottle, to the mark), {@code own_nitrous}, {@code three_stages}, {@code big_shot}
 * and {@code purged} (used what they'd built), {@code nitrous_cough}, {@code nitrous_melt} and {@code bottle_pops} (used too much of it, too lean or too hot); {@code radiator_builder} and {@code waterpump_builder} (on a stand), {@code fine_solder} (all eight tubes), {@code fanless_boil} (in traffic),
 * {@code burst_hose}, {@code own_cooling} (drove on all of it), {@code oil_cooled} (with nothing but air and that), {@code cool_desert} and {@code cool_thousand} (flat out, for 40 seconds);
 * {@code own_speaker_box}, {@code airtight} (as good as they come), {@code nothing_to_hide} (clear, and lit), {@code below_the_music} (tuned that low) and {@code tight_squeeze} (fitted one);
 * {@code wired_engine}, {@code wrote_map}, {@code dialed_in} (made a twentieth more than the factory's maps do) and {@code engine_knocked}. For
 * custom motorcycles: {@code built_bike} and {@code wheelie}. For custom semis and buses: {@code own_rig} (hitched a semi-trailer to
 * one), {@code sleeper_cab} (slept in one), {@code own_bus} (stopped at a bus stop) and {@code train_horn}. For
 * painting: {@code paint} (anything, at a Paint Booth or with a Spray Gun), {@code paint_} plus the finish, and {@code all_chrome}. For
 * wrecks: {@code strip} (took a part off one), {@code restored} and {@code restored_points} (what a restored one scores). For parts
 * made by hand: {@code machined} (finished one), {@code masterpiece}, {@code machinist} (a rank, 1 to 3) and {@code own_work}
 * (fitted one they'd signed). For wheels: {@code cast_rim}, {@code cured_tire}, {@code own_tread} (one they drew), {@code mounted_tire} and
 * {@code balanced_wheel}. For bodywork: {@code bodywork} (mended a side by hand), {@code flawless_bodywork}, {@code bad_bodywork} and
 * {@code metal_finish} (got a dent out with nothing but a hammer). For plating: {@code buffed_part}, {@code plated_part}, {@code show_chrome} (as good as chrome
 * gets), {@code gold_trim} and {@code engraved_part}. For looking after paint: {@code clayed_car}, {@code polished_car}, {@code waxed_car}, {@code coated_car} (all of
 * it) and {@code flawless_coating}. For servicing custom cars: {@code serviced} (finished any job that was due),
 * {@code oil_change}, {@code oil_on_the_floor}, {@code belt_snapped}, {@code check_engine} (its light came on), {@code found_fault} (tested something
 * and it was bad), {@code fixed_fault} and {@code light_out} (cleared the codes with everything put right).
 * For tractors, combines and what they pull: {@code built_tractor}, {@code field_work} (blocks worked), {@code plowed_up} (found something under the grass), {@code nine_wide}
 * (with a tool that wide), {@code overloaded} (bogged down), {@code baled}, {@code round_bale}, {@code harvested}, {@code unloaded} (a grain tank),
 * {@code loader}, {@code mowed_lawn} and {@code striped_lawn}.
 */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class CarAdvancements {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, ReikoCars.MODID);
    public static final DeferredHolder<CriterionTrigger<?>, CarTrigger> CAR = TRIGGERS.register("car", CarTrigger::new);

    /** How often a trip's length is reported, in blocks. */
    static final double TRIP_STEP = 50.0;
    /** A gap this long (ticks) between one tick of driving and the next is a new trip: they got out. */
    public static final int TRIP_BREAK = 20;

    /** Each driver's trip so far: the car, how far, when they last drove, and how far had been reported. */
    private static final Map<UUID, Trip> TRIPS = new HashMap<>();

    private CarAdvancements() {
    }

    /** {@code player} did {@code event}. */
    public static void award(@Nullable ServerPlayer player, String event) {
        reach(player, event, 1.0);
    }

    /** {@code player} has got to {@code value} of {@code event} (blocks driven, cars owned...). */
    public static void reach(@Nullable ServerPlayer player, String event, double value) {
        if (player != null && !player.isRemoved()) {
            CAR.get().trigger(player, event, value);
        }
    }

    /** {@code player} did one of the car jobs' {@code action}s (a taxi ride, a bus stop, a parcel delivered...). */
    public static void job(@Nullable ServerPlayer player, ResourceLocation action) {
        award(player, "job");
        award(player, "job_" + action.getPath());
    }

    /** {@code player}'s driving {@code car}: {@code moved} blocks this tick. Counts the trip, from getting in to getting out. */
    public static void drove(ServerPlayer player, CarEntity car, double moved) {
        long now = player.server.getTickCount();
        Trip trip = TRIPS.get(player.getUUID());
        if (trip == null || !trip.car.equals(car.getUUID()) || now - trip.last > TRIP_BREAK) {
            trip = new Trip(car.getUUID());
            TRIPS.put(player.getUUID(), trip);
            award(player, "drive");
        }
        trip.last = now;
        trip.blocks += moved;
        if (trip.blocks >= trip.reported + TRIP_STEP) {
            trip.reported = Math.floor(trip.blocks / TRIP_STEP) * TRIP_STEP;
            reach(player, "trip", trip.blocks);
        }
    }

    /** Logging in: the cars they own already count (from before there were advancements, say). */
    @SubscribeEvent
    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            reach(player, "fleet", com.reiko.cars.gps.CarLocator.get(player.server).ownedBy(player.getUUID()));
        }
    }

    /** Logging out ends a trip. */
    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TRIPS.remove(event.getEntity().getUUID());
    }

    /** The blocks {@code player}'s driven this trip, or 0. */
    public static double tripBlocks(UUID player) {
        Trip trip = TRIPS.get(player);
        return trip == null ? 0.0 : trip.blocks;
    }

    private static final class Trip {
        final UUID car;
        long last;
        double blocks;
        double reported;

        Trip(UUID car) {
            this.car = car;
        }
    }
}
