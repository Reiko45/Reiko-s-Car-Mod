package com.reiko.cars.mufflers;

import com.reiko.cars.mufflers.MufflerDesign.Extra;
import com.reiko.cars.mufflers.MufflerDesign.Finish;
import com.reiko.cars.mufflers.MufflerDesign.Metal;
import com.reiko.cars.mufflers.MufflerDesign.Packing;
import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.mufflers.MufflerDesign.Shell;
import com.reiko.cars.sound.Muffling.Kind;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Mufflers to start from. */
public enum MufflerPreset {
    /** One that turns the gas round in the middle: quiet enough for anybody's street. */
    EVERYDAY(Shell.OVAL, 9, 5, Metal.ALUMINIZED, Finish.BRUSHED, 2, Packing.FIBERGLASS, Extra.NONE, open(8, 2), turn(16, 1)),
    /** Packed at both ends and turned round between: you'd not know the engine was on. */
    LIBRARY(Shell.OVAL, 13, 7, Metal.STAINLESS, Finish.POLISHED, 2, Packing.BASALT, Extra.NONE, packed(8, 1), turn(14, 5), packed(8, 1)),
    /** Two empty rooms and holes that don't line up: the chop at every stop light. */
    TWO_ROOM(Shell.BOX, 10, 4, Metal.ALUMINIZED, Finish.BLACK, 4, Packing.FIBERGLASS, Extra.NONE, open(12, 4), open(12, 4)),
    /** The same with four: deeper and quieter, and it still talks. */
    FOUR_ROOM(Shell.BOX, 11, 5, Metal.ALUMINIZED, Finish.PAINTED, 4, Packing.FIBERGLASS, Extra.NONE, open(10, 7), open(6, 5), open(6, 5), open(6, 7)),
    /** A straight pipe with packing round it, in a long thin can. */
    BULLET(Shell.ROUND, 4, 4, Metal.ALUMINIZED, Finish.PAINTED, 3, Packing.FIBERGLASS, Extra.NONE, packed(28, 1)),
    /** Short, wide open, and only there because the rules say so. */
    RACE(Shell.ROUND, 5, 5, Metal.TITANIUM, Finish.BRUSHED, 6, Packing.STEEL_WOOL, Extra.NONE, packed(16, 2)),
    /** Two rooms with next to no holes into them, for the drone on a long road, and some packing for the rest. */
    DRONE_KILLER(Shell.OVAL, 11, 6, Metal.STAINLESS, Finish.BRUSHED, 4, Packing.BASALT, Extra.NONE, hums(14, 1), packed(10, 1), hums(7, 4)),
    /** Quiet till the valve's opened. */
    TWO_FACED(Shell.OVAL, 11, 5, Metal.STAINLESS, Finish.BLACK, 4, Packing.BASALT, Extra.VALVE, packed(7, 1), turn(12, 3), packed(7, 1)),
    /** Stuffed with whatever was in the barn. */
    SHEEPISH(Shell.ROUND, 7, 7, Metal.ALUMINIZED, Finish.BRUSHED, 3, Packing.WOOL, Extra.NONE, packed(24, 1)),
    /** Everybody will ask you to stop. */
    TEAKETTLE(Shell.ROUND, 5, 5, Metal.CARBON, Finish.POLISHED, 4, Packing.FIBERGLASS, Extra.WHISTLE, open(14, 1), packed(10, 0));

    public final MufflerDesign design;

    MufflerPreset(Shell shell, int wide, int tall, Metal metal, Finish finish, int bore, Packing packing, Extra extra, Room... rooms) {
        this.design = new MufflerDesign(shell, wide, tall, metal, finish, bore, List.of(rooms), packing, extra);
    }

    private static Room open(int length, int tune) {
        return new Room(Kind.OPEN, length, tune);
    }

    private static Room packed(int length, int tune) {
        return new Room(Kind.PACKED, length, tune);
    }

    private static Room hums(int length, int tune) {
        return new Room(Kind.RESONATOR, length, tune);
    }

    private static Room turn(int length, int tune) {
        return new Room(Kind.TURN, length, tune);
    }

    /** Which of these {@code design} is, or null if it's somebody's own. */
    @Nullable
    public static MufflerPreset of(MufflerDesign design) {
        return Arrays.stream(values()).filter(preset -> preset.design.equals(design)).findFirst().orElse(null);
    }

    public Component displayName() {
        return MufflerDesign.word("preset", this);
    }
}
