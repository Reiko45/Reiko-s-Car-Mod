package com.reiko.cars.dash;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.network.ContactsPayload;
import com.reiko.cars.network.PhonePayload;
import com.reiko.cars.network.PhoneTextPayload;
import com.reiko.cars.network.PlacePayload;
import com.reiko.cars.network.Tell;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Phone calls between cars with dash screens. One car rings another, with anybody aboard to answer it; up to {@link #MOST} can be in the same
 * call. While they are, what anybody aboard types in the chat is heard in those cars and nowhere else (or everywhere, if it starts with an
 * exclamation mark), and there are a few things to say at a tap, for a driver with their hands full.
 */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class CarPhones {
    /** How many cars there can be in a call; how long it rings for, and how often, in ticks. */
    public static final int MOST = 4;
    public static final int RINGS_FOR = 400;
    private static final int RINGS = 48;
    /** What can be said at a tap: {@code dash.reikocars.phone.say.<n>}. */
    public static final int PHRASES = 8;

    /** One car in a call. */
    private static final class Side {
        final CustomCar car;
        boolean talking;
        final long since;

        Side(CustomCar car, boolean talking) {
            this.car = car;
            this.talking = talking;
            this.since = car.level().getGameTime();
        }
    }

    /** A call: every car in it, or that's ringing to be. */
    public static final class Call {
        private final Map<UUID, Side> sides = new LinkedHashMap<>();
        /** When somebody first answered, or 0. */
        private long answered;

        public int talking() {
            return (int) sides.values().stream().filter(side -> side.talking).count();
        }

        public int size() {
            return sides.size();
        }
    }

    private static final Map<UUID, Call> CALLS = new HashMap<>();
    /** Who wants to go on talking to everybody. */
    private static final Set<UUID> ALOUD = new HashSet<>();

    private CarPhones() {
    }

    /** The call {@code car}'s in, or that's ringing in it. */
    @Nullable
    public static Call call(CustomCar car) {
        return CALLS.get(car.getUUID());
    }

    public static boolean isTalking(CustomCar car) {
        Call call = call(car);
        return call != null && call.sides.get(car.getUUID()).talking && call.talking() > 1;
    }

    public static boolean isRinging(CustomCar car) {
        Call call = call(car);
        return call != null && !call.sides.get(car.getUUID()).talking;
    }

    /** Whether anybody could answer it. */
    private static boolean isThere(CustomCar car) {
        return !car.isRemoved() && car.dash().isOn() && !car.dash().aboard().isEmpty();
    }

    /** Every car that could be called from {@code car}. */
    public static List<CustomCar> reachable(MinecraftServer server, CustomCar car) {
        List<CustomCar> out = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getVehicle() instanceof CustomCar other && other != car && !out.contains(other) && isThere(other) && !other.dash().isQuiet()) {
                out.add(other);
            }
        }
        return out;
    }

    // ---- calling, answering and hanging up ----

    /** Rings {@code to} from {@code from}, in the call that's already going on there if there is one. Says why not, if it can't. */
    @Nullable
    public static Component dial(CustomCar from, CustomCar to) {
        if (from == to || !isThere(from)) {
            return Component.translatable("dash.reikocars.phone.no_answer");
        }
        if (!isThere(to) || to.dash().isQuiet()) {
            return Component.translatable("dash.reikocars.phone.not_there");
        }
        if (call(to) != null) {
            return Component.translatable("dash.reikocars.phone.busy");
        }
        Call call = call(from);
        if (call == null) {
            call = new Call();
            call.sides.put(from.getUUID(), new Side(from, true));
            CALLS.put(from.getUUID(), call);
        } else if (!call.sides.get(from.getUUID()).talking) {
            return Component.translatable("dash.reikocars.phone.busy");
        } else if (call.size() >= MOST) {
            return Component.translatable("dash.reikocars.phone.full", MOST);
        }
        call.sides.put(to.getUUID(), new Side(to, false));
        CALLS.put(to.getUUID(), call);
        from.dash().called(to.getUUID(), to.dash().callerName(), CarDash.Recent.Way.OUT);
        ring(to);
        tell(call);
        return null;
    }

    public static void answer(CustomCar car) {
        Call call = call(car);
        if (call == null || call.sides.get(car.getUUID()).talking) {
            return;
        }
        call.sides.get(car.getUUID()).talking = true;
        if (call.answered == 0L) {
            call.answered = car.level().getGameTime();
        }
        car.dash().called(other(call, car), names(call, car), CarDash.Recent.Way.IN);
        for (Side side : call.sides.values()) {
            if (side.talking) {
                sound(side.car, ModSounds.PHONE_UP.get(), 0.6F);
                for (ServerPlayer player : side.car.dash().aboard()) {
                    CarAdvancements.award(player, "car_call");
                    if (call.talking() >= MOST) {
                        CarAdvancements.award(player, "party_line");
                    }
                    if (side.car == car || call.talking() == 2) {
                        player.displayClientMessage(Component.translatable(ALOUD.contains(player.getUUID()) ? "dash.reikocars.phone.connected" : "dash.reikocars.phone.connected_chat"), true);
                    }
                }
            }
        }
        tell(call);
    }

    /** {@code car} leaves the call it's in, or won't answer it. */
    public static void hangUp(CustomCar car) {
        leave(car, false);
    }

    private static void leave(CustomCar car, boolean missed) {
        Call call = CALLS.remove(car.getUUID());
        if (call == null) {
            return;
        }
        Side gone = call.sides.remove(car.getUUID());
        if (!gone.talking) {
            car.dash().called(other(call, car), names(call, car), missed ? CarDash.Recent.Way.MISSED : CarDash.Recent.Way.IN);
        }
        sound(car, ModSounds.PHONE_END.get(), 0.6F);
        tellNone(car);
        if (call.talking() == 0 || call.size() < 2) {
            // Nobody's left to talk to.
            for (Side side : List.copyOf(call.sides.values())) {
                CALLS.remove(side.car.getUUID());
                if (!side.talking) {
                    side.car.dash().called(car.getUUID(), car.dash().callerName(), CarDash.Recent.Way.MISSED);
                }
                sound(side.car, ModSounds.PHONE_END.get(), 0.6F);
                tellNone(side.car);
            }
            call.sides.clear();
        } else {
            tell(call);
        }
    }

    private static UUID other(Call call, CustomCar car) {
        return call.sides.keySet().stream().filter(id -> !id.equals(car.getUUID())).findFirst().orElse(car.getUUID());
    }

    /** Who's on the other end, or ends. */
    private static String names(Call call, CustomCar car) {
        return call.sides.values().stream().filter(side -> side.car != car && side.talking).map(side -> side.car.dash().callerName()).findFirst().orElse("");
    }

    private static void ring(CustomCar car) {
        sound(car, ModSounds.PHONE_RING.get(), 0.9F);
    }

    private static void sound(CustomCar car, SoundEvent sound, float volume) {
        if (!car.isRemoved()) {
            car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), sound, SoundSource.PLAYERS, volume, 1.0F);
        }
    }

    // ---- every tick ----

    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (!CALLS.isEmpty()) {
            tick();
        }
    }

    /** For the game's own tests too. */
    public static void tick() {
        for (Call call : List.copyOf(new HashSet<>(CALLS.values()))) {
            for (Side side : List.copyOf(call.sides.values())) {
                long ago = side.car.level().getGameTime() - side.since;
                if (!isThere(side.car)) {
                    leave(side.car, !side.talking);
                } else if (!side.talking && ago >= RINGS_FOR) {
                    leave(side.car, true);
                } else if (!side.talking && ago > 0 && ago % RINGS == 0) {
                    ring(side.car);
                } else if (ago % 40 == 39 && call.sides.containsKey(side.car.getUUID())) {
                    tell(call, side); // (somebody may have got in since)
                }
            }
        }
    }

    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent event) {
        CALLS.clear();
        ALOUD.clear();
    }

    // ---- talking ----

    /** The chat goes to the call: everything {@code player} types, till they hang up; or not any more. */
    public static void setAloud(ServerPlayer player, boolean aloud) {
        if (aloud) {
            ALOUD.add(player.getUUID());
        } else {
            ALOUD.remove(player.getUUID());
        }
    }

    public static boolean isAloud(ServerPlayer player) {
        return ALOUD.contains(player.getUUID());
    }

    @SubscribeEvent
    static void onChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!(player.getVehicle() instanceof CustomCar car) || !isTalking(car) || isAloud(player)) {
            return;
        }
        String text = event.getRawText();
        if (text.startsWith("!") && text.length() > 1) {
            event.setMessage(Component.literal(text.substring(1).strip()));
            return;
        }
        event.setCanceled(true);
        say(player, car, Component.literal(text));
    }

    /** {@code player} says something to everybody in the call, and so to those in the car with them. Returns how many heard it. */
    public static int say(ServerPlayer player, CustomCar car, Component text) {
        Call call = call(car);
        if (call == null || !isTalking(car)) {
            return 0;
        }
        int heard = 0;
        Component line = Component.translatable("dash.reikocars.phone.says", player.getDisplayName(), text).withStyle(ChatFormatting.AQUA);
        for (Side side : call.sides.values()) {
            if (side.talking) {
                for (ServerPlayer listener : side.car.dash().aboard()) {
                    listener.sendSystemMessage(line);
                    Tell.player(listener, new PhoneTextPayload(player.getGameProfile().getName(), text, listener == player));
                    heard++;
                }
            }
        }
        return heard;
    }

    /** Sends where {@code at} is to everybody else in the call: it turns up on their maps. */
    public static int sendPlace(ServerPlayer player, CustomCar car, String name, BlockPos at) {
        Call call = call(car);
        if (call == null || !isTalking(car)) {
            return 0;
        }
        int heard = 0;
        for (Side side : call.sides.values()) {
            if (side.talking && side.car != car) {
                for (ServerPlayer listener : side.car.dash().aboard()) {
                    Tell.player(listener, new PlacePayload(player.getGameProfile().getName(), name, at, player.level().dimension()));
                    heard++;
                }
            }
        }
        say(player, car, name.isEmpty() ? Component.translatable("dash.reikocars.phone.here_i_am", at.getX(), at.getZ())
                : Component.translatable("dash.reikocars.phone.here_is", name, at.getX(), at.getZ()));
        return heard;
    }

    // ---- telling those aboard how it's going ----

    private static void tell(Call call) {
        for (Side side : call.sides.values()) {
            tell(call, side);
        }
    }

    private static void tell(Call call, Side to) {
        List<PhonePayload.Party> parties = new ArrayList<>();
        for (Side side : call.sides.values()) {
            if (side != to) {
                parties.add(new PhonePayload.Party(side.car.getUUID(), side.car.dash().callerName(), side.car.getDisplayName(), side.car.color(), side.talking));
            }
        }
        for (ServerPlayer player : to.car.dash().aboard()) {
            Tell.player(player, new PhonePayload(to.car.getId(), !to.talking ? PhonePayload.RINGING : call.talking() > 1 ? PhonePayload.TALKING : PhonePayload.CALLING,
                    call.answered, isAloud(player), parties));
        }
    }

    private static void tellNone(CustomCar car) {
        for (ServerPlayer player : car.dash().aboard()) {
            Tell.player(player, new PhonePayload(car.getId(), PhonePayload.NOTHING, 0L, isAloud(player), List.of()));
        }
    }

    /** Who there is to call from {@code car}, and who's called lately. */
    public static void tellContacts(ServerPlayer player, CustomCar car) {
        List<ContactsPayload.Contact> contacts = new ArrayList<>();
        for (CustomCar other : reachable(player.server, car)) {
            double away = other.level() == car.level() ? Math.sqrt(other.distanceToSqr(car)) : -1.0;
            contacts.add(new ContactsPayload.Contact(other.getUUID(), other.dash().callerName(), other.getDisplayName(), other.plate(), other.color(), (int) away, call(other) != null));
        }
        contacts.sort(java.util.Comparator.comparing(contact -> contact.away() < 0 ? Integer.MAX_VALUE : contact.away()));
        Tell.player(player, new ContactsPayload(car.getId(), contacts, car.dash().recents()));
    }
}
