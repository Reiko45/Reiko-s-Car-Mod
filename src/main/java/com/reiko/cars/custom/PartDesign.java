package com.reiko.cars.custom;

import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.electric.hand.CellDesign;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.electric.hand.RotorDesign;
import com.reiko.cars.electric.hand.StatorDesign;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.What;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.WheelDesign;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * What somebody's drawn up for a part they make themselves: a rim, a tire ({@link WheelDesign}), a pair of lights ({@link LampDesign}), a brake ({@link BrakeDesign}),
 * a dashboard ({@link DashDesign}), a set of exhaust headers ({@link HeaderDesign}), a muffler ({@link MufflerDesign}), an engine block ({@link BlockDesign}), a steering wheel or a shift knob ({@link GripDesign}), a speaker box ({@link BoxDesign}),
 * a car's seats ({@link SeatDesign}), a roll cage ({@link CageDesign}), a grille, a bumper or a spoiler ({@link KitDesign}), a pair of springs or shocks or a motorcycle's fork ({@link SpringDesign}), a motorcycle's gas tank or handlebars ({@link com.reiko.cars.bikeparts.BikePartDesign}), or an electric motor's
 * coils, its rotor or a battery module ({@link HandDesign}).
 * It's part of the {@link CustomPart} it's of, so whatever asks a part for its numbers gets what this one's come to, and wherever a part's
 * kept, its design is too.
 */
public interface PartDesign {
    /** As long as a {@link #code} gets. */
    int LONGEST = 1200;

    StreamCodec<ByteBuf, PartDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        PartDesign design = of(code);
        return design == null ? RimDesign.PLAIN : design;
    }, PartDesign::code);

    /** Which part it's a design for. */
    String part();

    /** All there is to it, in letters and numbers: the first says what sort it is. */
    String code();

    Component displayName();

    /** {@code plain}, the part there is for this, made to this design. */
    CustomPart on(CustomPart plain);

    /** What it takes to make one. */
    List<SizedIngredient> materials();

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    static PartDesign of(String code) {
        return code.startsWith(LampDesign.LETTER) ? LampDesign.of(code) : code.startsWith(BrakeDesign.LETTER) ? BrakeDesign.of(code)
                : code.startsWith(DashDesign.LETTER) ? DashDesign.of(code)
                : code.startsWith(TankDesign.LETTER) ? TankDesign.of(code)
                : code.startsWith(BarsDesign.LETTER) ? BarsDesign.of(code)
                : ShapedDesign.isOne(code) ? ShapedDesign.read(code)
                : code.startsWith(HeaderDesign.LETTER) ? HeaderDesign.of(code)
                : code.startsWith(GripDesign.LETTER) ? GripDesign.of(code)
                : code.startsWith(BoxDesign.LETTER) ? BoxDesign.of(code)
                : code.startsWith(BlockDesign.LETTER) ? BlockDesign.of(code)
                : code.startsWith(MufflerDesign.LETTER) ? MufflerDesign.of(code)
                : code.startsWith(SeatDesign.LETTER) ? SeatDesign.of(code)
                : code.startsWith(CageDesign.LETTER) ? CageDesign.of(code)
                : code.startsWith(HandDesign.COILS) || code.startsWith(HandDesign.CELLS) ? HandDesign.of(code)
                : code.startsWith(KitDesign.LETTER) ? KitDesign.of(code)
                : SpringDesign.isOne(code) ? SpringDesign.of(code) : WheelDesign.of(code);
    }

    /** What a part of somebody's own is made to till they say otherwise, or null for one that nobody designs. */
    @Nullable
    static PartDesign plain(String part) {
        KitDesign.What kit = KitDesign.What.of(part);
        if (kit != null) {
            return KitDesign.plain(kit);
        }
        What sprung = What.of(part);
        if (sprung != null) {
            return SpringDesign.plain(sprung);
        }
        return switch (part) {
            case WheelDesign.RIM -> RimDesign.PLAIN;
            case WheelDesign.TIRE -> com.reiko.cars.wheels.TireDesign.PLAIN;
            case LampDesign.HEADLIGHTS -> LampDesign.plain(false);
            case LampDesign.TAILLIGHTS -> LampDesign.plain(true);
            case BrakeDesign.PART -> BrakeDesign.PLAIN;
            case DashDesign.PART -> com.reiko.cars.dashboard.DashPreset.DAILY.design;
            case HeaderDesign.PART -> HeaderDesign.PLAIN;
            case MufflerDesign.PART -> MufflerDesign.plain();
            case GripDesign.WHEEL -> GripDesign.plain(true);
            case GripDesign.KNOB -> GripDesign.plain(false);
            case BoxDesign.PART -> BoxDesign.plain();
            case BlockDesign.PART -> BlockDesign.PLAIN;
            case SeatDesign.PART -> SeatDesign.PLAIN;
            case CageDesign.PART -> CageDesign.plain();
            case TankDesign.PART -> TankDesign.plain();
            case BarsDesign.PART -> BarsDesign.plain();
            case FairingDesign.PART -> FairingDesign.plain();
            case TailDesign.PART -> TailDesign.plain();
            case SaddleDesign.PART -> SaddleDesign.plain();
            case StatorDesign.PART -> StatorDesign.PLAIN;
            case RotorDesign.PART -> RotorDesign.PLAIN;
            case CellDesign.PART -> CellDesign.PLAIN;
            default -> null;
        };
    }

    /** {@code count} of what's in the tag {@code tag}. */
    static SizedIngredient some(String tag, int count) {
        return SizedIngredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(tag)), count);
    }
}
