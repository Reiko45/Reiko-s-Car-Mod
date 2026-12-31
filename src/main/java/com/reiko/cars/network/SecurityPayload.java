package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: a button on a car's key (in hand {@code index}: 0 the main one, 1 the other), a pin pushed in a lock, or two wires touched
 * together. What {@code index} and {@code value} are is each one's own business.
 */
public record SecurityPayload(int action, int index, float value) implements CustomPacketPayload {
    /** On the key: asks how the car is, locks or unlocks it, starts or stops it, sets the alarm off or stops it, and has it flash and honk. */
    public static final int ASK = 0;
    public static final int LOCK = 1;
    public static final int START = 2;
    public static final int PANIC = 3;
    public static final int FIND = 4;
    /** Turns its engine off from afar, or lets it start again; moves its hidden switch to place {@code value}; and forgets what its dashcam saw. */
    public static final int CUT = 5;
    public static final int HIDE = 6;
    public static final int FORGET = 7;
    /** Pin {@code index} pushed up to {@code value}; and they've put the picks away. */
    public static final int PUSH = 10;
    public static final int LEAVE_LOCK = 11;
    /** Under the dash: the cover off; wire {@code index} touched to wire {@code value}; feeling for a switch in place {@code index}. */
    public static final int COVER_OFF = 20;
    public static final int TOUCH = 21;
    public static final int SEARCH = 22;
    /** With the wires still hanging out: back together, or put away by whoever has the key; and they've left them alone. */
    public static final int AGAIN = 23;
    public static final int TIDY = 24;
    public static final int LEAVE_WIRES = 25;
    /** On the key again: it comes to whoever's holding it, rolls out straight ahead or straight back, or goes off and parks. Pressed again, it stops. */
    public static final int COME = 30;
    public static final int AHEAD = 31;
    public static final int BACK = 32;
    public static final int GO_PARK = 33;
    /** Only on a key that's been made with a button for it: opens the driver's door, the trunk or the top, or shuts it again; and lights its lights for a bit. */
    public static final int DOOR = 34;
    public static final int TRUNK = 35;
    public static final int TOP = 36;
    public static final int LIGHTS = 37;

    public static final Type<SecurityPayload> TYPE = new Type<>(ReikoCars.id("security"));
    public static final StreamCodec<ByteBuf, SecurityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SecurityPayload::action,
            ByteBufCodecs.VAR_INT, SecurityPayload::index,
            ByteBufCodecs.FLOAT, SecurityPayload::value,
            SecurityPayload::new);

    public SecurityPayload(int action) {
        this(action, 0, 0.0F);
    }

    public SecurityPayload(int action, int index) {
        this(action, index, 0.0F);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
