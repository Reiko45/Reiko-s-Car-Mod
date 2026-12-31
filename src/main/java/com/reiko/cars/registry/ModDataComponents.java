package com.reiko.cars.registry;

import com.mojang.serialization.Codec;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.key.CarKey;
import com.reiko.cars.mail.Parcel;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data items carry: a picked-up car's fuel and wear (its paint uses vanilla's dyed colour), a picked-up tanker's load, a
 * broken gas pump's fuel and price, so nothing is lost when they're moved, and what's in a parcel and who it's for.
 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ReikoCars.MODID);

    /** MJ of fuel in the car's tank. */
    public static final Supplier<DataComponentType<Double>> FUEL = COMPONENTS.registerComponentType("fuel",
            builder -> builder.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));

    /** Millibuckets of water in a fire truck's tank. */
    public static final Supplier<DataComponentType<Integer>> WATER = COMPONENTS.registerComponentType("water",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The fuel left in a gas pump when it was broken. */
    public static final Supplier<DataComponentType<SimpleFluidContent>> PUMP_FUEL = COMPONENTS.registerComponentType("pump_fuel",
            builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** What was in a tanker trailer's tank when it was picked up. */
    public static final Supplier<DataComponentType<SimpleFluidContent>> TANK_FLUID = COMPONENTS.registerComponentType("tank_fluid",
            builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** What's in a Jerry Can. */
    public static final Supplier<DataComponentType<SimpleFluidContent>> CAN_FLUID = COMPONENTS.registerComponentType("can_fluid",
            builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    /** MJ stored in a charging station when it was broken. */
    public static final Supplier<DataComponentType<Long>> CHARGER_ENERGY = COMPONENTS.registerComponentType("charger_energy",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** A gas pump's price per bucket, or a charging station's per 1,000 MJ, in cents. */
    public static final Supplier<DataComponentType<Long>> PUMP_PRICE = COMPONENTS.registerComponentType("pump_price",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** A picked-up car's wear and tear. Missing means as new. */
    public static final Supplier<DataComponentType<CarCondition>> CONDITION = COMPONENTS.registerComponentType("condition",
            builder -> builder.persistent(CarCondition.CODEC).networkSynchronized(CarCondition.STREAM_CODEC));

    /** A parcel's addressee, sender, postage and contents. */
    public static final Supplier<DataComponentType<Parcel>> PARCEL = COMPONENTS.registerComponentType("parcel",
            builder -> builder.persistent(Parcel.CODEC).networkSynchronized(Parcel.STREAM_CODEC));

    /** What a cut key fits. */
    public static final Supplier<DataComponentType<CarKey>> CAR_KEY = COMPONENTS.registerComponentType("car_key",
            builder -> builder.persistent(CarKey.CODEC).networkSynchronized(CarKey.STREAM_CODEC));

    /** What a key somebody's made themselves is like. */
    public static final Supplier<DataComponentType<com.reiko.cars.key.KeyWork>> KEY_WORK = COMPONENTS.registerComponentType("key_work",
            builder -> builder.persistent(com.reiko.cars.key.KeyWork.CODEC).networkSynchronized(com.reiko.cars.key.KeyWork.STREAM_CODEC).cacheEncoding());

    /** The valet keys that are out for a picked-up car. */
    public static final Supplier<DataComponentType<java.util.List<com.reiko.cars.key.Valet>>> VALETS = COMPONENTS.registerComponentType("valets",
            builder -> builder.persistent(com.reiko.cars.key.Valet.CODEC.listOf()).networkSynchronized(com.reiko.cars.key.Valet.STREAM_CODEC.apply(ByteBufCodecs.list())));

    /** A picked-up car's or trailer's lock, so the keys cut for it still fit when it's put down again. */
    public static final Supplier<DataComponentType<Long>> LOCK = COMPONENTS.registerComponentType("lock",
            builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** A picked-up car's insurance, so its cover carries on when it's put down again. */
    public static final Supplier<DataComponentType<com.reiko.cars.insurance.Policy>> INSURANCE = COMPONENTS.registerComponentType("insurance",
            builder -> builder.persistent(com.reiko.cars.insurance.Policy.CODEC).networkSynchronized(com.reiko.cars.insurance.Policy.STREAM_CODEC));

    /** The marking a can of Road Paint is set to paint. */
    public static final Supplier<DataComponentType<com.reiko.cars.road.RoadMarking>> ROAD_MARKING = COMPONENTS.registerComponentType("road_marking",
            builder -> builder.persistent(com.reiko.cars.road.RoadMarking.CODEC).networkSynchronized(com.reiko.cars.road.RoadMarking.STREAM_CODEC));

    /** What's written in a picked-up car's logbook. */
    public static final Supplier<DataComponentType<com.reiko.cars.logbook.Logbook>> LOGBOOK = COMPONENTS.registerComponentType("logbook",
            builder -> builder.persistent(com.reiko.cars.logbook.Logbook.CODEC).networkSynchronized(com.reiko.cars.logbook.Logbook.STREAM_CODEC).cacheEncoding());

    /** A picked-up car's license plate, so it keeps it when it's put down again. */
    public static final Supplier<DataComponentType<String>> PLATE = COMPONENTS.registerComponentType("plate",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** A driver's license card: whose, its number, and its points and suspension when last looked at. */
    public static final Supplier<DataComponentType<com.reiko.cars.license.LicenseCard>> LICENSE = COMPONENTS.registerComponentType("license",
            builder -> builder.persistent(com.reiko.cars.license.LicenseCard.CODEC).networkSynchronized(com.reiko.cars.license.LicenseCard.STREAM_CODEC));

    /** A picked-up car's tuning, so it keeps it. */
    public static final Supplier<DataComponentType<com.reiko.cars.tuning.Upgrades>> UPGRADES = COMPONENTS.registerComponentType("upgrades",
            builder -> builder.persistent(com.reiko.cars.tuning.Upgrades.CODEC).networkSynchronized(com.reiko.cars.tuning.Upgrades.STREAM_CODEC));

    /** A picked-up car's race number and stripes. */
    public static final Supplier<DataComponentType<com.reiko.cars.tuning.Livery>> LIVERY = COMPONENTS.registerComponentType("livery",
            builder -> builder.persistent(com.reiko.cars.tuning.Livery.CODEC).networkSynchronized(com.reiko.cars.tuning.Livery.STREAM_CODEC));

    /** A picked-up car's dirt, 0 (clean) to 1 (filthy). */
    public static final Supplier<DataComponentType<Float>> DIRT = COMPONENTS.registerComponentType("dirt",
            builder -> builder.persistent(com.mojang.serialization.Codec.floatRange(0.0F, 1.0F))
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.FLOAT));

    /** What's been done for a picked-up car's paint by hand. */
    public static final Supplier<DataComponentType<com.reiko.cars.care.Care>> CARE = COMPONENTS.registerComponentType("care",
            builder -> builder.persistent(com.reiko.cars.care.Care.CODEC).networkSynchronized(com.reiko.cars.care.Care.STREAM_CODEC).cacheEncoding());

    /** The air in a picked-up car's tires, as a share of what ought to be in them. */
    public static final Supplier<DataComponentType<Float>> TIRE_PRESSURE = COMPONENTS.registerComponentType("tire_pressure",
            builder -> builder.persistent(com.mojang.serialization.Codec.floatRange(0.0F, com.reiko.cars.offroad.TirePressure.HARDEST))
                    .networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.FLOAT));

    /** The chains on a picked-up car's tires: see {@link com.reiko.cars.climate.Chains}. */
    public static final Supplier<DataComponentType<Integer>> CHAINS = COMPONENTS.registerComponentType("chains",
            builder -> builder.persistent(com.mojang.serialization.Codec.INT).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT));

    /** The garage doors a remote opens. */
    public static final Supplier<DataComponentType<com.reiko.cars.garage.RemoteLinks>> GARAGE_LINKS = COMPONENTS.registerComponentType("garage_links",
            builder -> builder.persistent(com.reiko.cars.garage.RemoteLinks.CODEC).networkSynchronized(com.reiko.cars.garage.RemoteLinks.STREAM_CODEC));

    /** What's fitted to a custom car's frame, and how tight, so it's all there when the car's put down again; or in an engine block. */
    public static final Supplier<DataComponentType<com.reiko.cars.custom.Build>> BUILD = COMPONENTS.registerComponentType("build",
            builder -> builder.persistent(com.reiko.cars.custom.Build.CODEC).networkSynchronized(com.reiko.cars.custom.Build.STREAM_CODEC).cacheEncoding());

    /** How well a custom car's part is made, if it isn't stock. */
    public static final Supplier<DataComponentType<com.reiko.cars.custom.Grade>> GRADE = COMPONENTS.registerComponentType("grade",
            builder -> builder.persistent(com.reiko.cars.custom.Grade.CODEC).networkSynchronized(com.reiko.cars.custom.Grade.STREAM_CODEC));

    /** Who made a custom car's part by hand, and how well. Missing means it's off the bench. */
    public static final Supplier<DataComponentType<com.reiko.cars.custom.Craft>> CRAFT = COMPONENTS.registerComponentType("craft",
            builder -> builder.persistent(com.reiko.cars.custom.Craft.CODEC).networkSynchronized(com.reiko.cars.custom.Craft.STREAM_CODEC));

    /** The part a machinist's blank is on the way to being, and how it's come out so far. */
    public static final Supplier<DataComponentType<com.reiko.cars.machining.Blank>> BLANK = COMPONENTS.registerComponentType("blank",
            builder -> builder.persistent(com.reiko.cars.machining.Blank.CODEC).networkSynchronized(com.reiko.cars.machining.Blank.STREAM_CODEC));

    /** How rusty a part off a wreck is, or a picked-up wreck's frame, 1 to 3. Missing means clean. */
    public static final Supplier<DataComponentType<Integer>> RUST = COMPONENTS.registerComponentType("rust",
            builder -> builder.persistent(Codec.intRange(0, com.reiko.cars.custom.Rust.ROTTEN)).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The finish of a picked-up car's or a part's paint: all of a {@link com.reiko.cars.paint.Paint} but its color. Missing means standard. */
    public static final Supplier<DataComponentType<Integer>> PAINT_COAT = COMPONENTS.registerComponentType("paint_coat",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT));

    /** What's in a spray gun. An empty one has none. */
    public static final Supplier<DataComponentType<com.reiko.cars.paint.SprayGunItem.Load>> SPRAY = COMPONENTS.registerComponentType("spray",
            builder -> builder.persistent(com.reiko.cars.paint.SprayGunItem.Load.CODEC).networkSynchronized(com.reiko.cars.paint.SprayGunItem.Load.STREAM_CODEC));

    /** Whether a picked-up custom car's a wreck, or was one. Missing means neither. */
    public static final Supplier<DataComponentType<com.reiko.cars.custom.Past>> PAST = COMPONENTS.registerComponentType("past",
            builder -> builder.persistent(com.reiko.cars.custom.Past.CODEC).networkSynchronized(com.reiko.cars.custom.Past.STREAM_CODEC));

    /** How a picked-up custom car's wired up. Missing means it isn't. */
    public static final Supplier<DataComponentType<com.reiko.cars.wiring.Wiring>> WIRING = COMPONENTS.registerComponentType("wiring",
            builder -> builder.persistent(com.reiko.cars.wiring.Wiring.CODEC).networkSynchronized(com.reiko.cars.wiring.Wiring.STREAM_CODEC).cacheEncoding());

    /** What's worn or gone wrong with a picked-up custom car, or with a part that's come off one, besides its {@link #PART_CONDITION}. */
    public static final Supplier<DataComponentType<com.reiko.cars.service.Service>> SERVICE = COMPONENTS.registerComponentType("service",
            builder -> builder.persistent(com.reiko.cars.service.Service.CODEC).networkSynchronized(com.reiko.cars.service.Service.STREAM_CODEC).cacheEncoding());
    /** What a spark plug that's come out of an engine looks like. */
    public static final Supplier<DataComponentType<com.reiko.cars.service.PlugLook>> PLUG_LOOK = COMPONENTS.registerComponentType("plug_look",
            builder -> builder.persistent(com.reiko.cars.service.PlugLook.CODEC).networkSynchronized(ByteBufCodecs.VAR_INT.map(
                    i -> com.reiko.cars.service.PlugLook.ALL[Math.floorMod(i, com.reiko.cars.service.PlugLook.ALL.length)], com.reiko.cars.service.PlugLook::ordinal)));

    /** What a picked-up food truck sells, and for how much. Missing means nothing. */
    public static final Supplier<DataComponentType<net.minecraft.world.item.component.CustomData>> FOOD_MENU = COMPONENTS.registerComponentType("food_menu",
            builder -> builder.persistent(net.minecraft.world.item.component.CustomData.CODEC).networkSynchronized(net.minecraft.world.item.component.CustomData.STREAM_CODEC));

    /** What's on a picked-up custom car's dash screen: its songs. Missing means nothing. */
    public static final Supplier<DataComponentType<net.minecraft.world.item.component.CustomData>> DASH = COMPONENTS.registerComponentType("dash",
            builder -> builder.persistent(net.minecraft.world.item.component.CustomData.CODEC).networkSynchronized(net.minecraft.world.item.component.CustomData.STREAM_CODEC));

    /** How a custom car's part has been adjusted, in steps from how it came (see {@link com.reiko.cars.custom.Dial}). */
    public static final Supplier<DataComponentType<Integer>> SETTING = COMPONENTS.registerComponentType("setting",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** What's left of an engine, a brake or a tire that's been driven on, 0 to 1. Missing means new. */
    public static final Supplier<DataComponentType<Float>> PART_CONDITION = COMPONENTS.registerComponentType("part_condition",
            builder -> builder.persistent(Codec.floatRange(0.0F, 1.0F)).networkSynchronized(ByteBufCodecs.FLOAT));

    /** What's in a car battery or a nitrous bottle, 0 to 1 (on the part, or on a picked-up car that has one). Missing means full. */
    public static final Supplier<DataComponentType<Float>> CHARGE = COMPONENTS.registerComponentType("charge",
            builder -> builder.persistent(Codec.floatRange(0.0F, 1.0F)).networkSynchronized(ByteBufCodecs.FLOAT));
    public static final Supplier<DataComponentType<Float>> NITROUS = COMPONENTS.registerComponentType("nitrous",
            builder -> builder.persistent(Codec.floatRange(0.0F, 1.0F)).networkSynchronized(ByteBufCodecs.FLOAT));
    /** How full a hybrid's little battery pack, or a range extender's tank, is; and how its driver had set its electric motors. */
    public static final Supplier<DataComponentType<Float>> RESERVE = COMPONENTS.registerComponentType("reserve",
            builder -> builder.persistent(Codec.floatRange(0.0F, 1.0F)).networkSynchronized(ByteBufCodecs.FLOAT));
    public static final Supplier<DataComponentType<Integer>> DRIVE_SETTINGS = COMPONENTS.registerComponentType("drive_settings",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The car a blueprint's of. A blank one has none. */
    public static final Supplier<DataComponentType<com.reiko.cars.custom.Blueprint>> BLUEPRINT = COMPONENTS.registerComponentType("blueprint",
            builder -> builder.persistent(com.reiko.cars.custom.Blueprint.CODEC).networkSynchronized(com.reiko.cars.custom.Blueprint.STREAM_CODEC).cacheEncoding());

    /** The design on a badge. A blank one has none. */
    public static final Supplier<DataComponentType<com.reiko.cars.badge.Badge>> BADGE = COMPONENTS.registerComponentType("badge",
            builder -> builder.persistent(com.reiko.cars.badge.Badge.CODEC).networkSynchronized(com.reiko.cars.badge.Badge.STREAM_CODEC).cacheEncoding());
    /** The badges on a picked-up car. */
    public static final Supplier<DataComponentType<com.reiko.cars.badge.Badges>> BADGES = COMPONENTS.registerComponentType("badges",
            builder -> builder.persistent(com.reiko.cars.badge.Badges.CODEC).networkSynchronized(com.reiko.cars.badge.Badges.STREAM_CODEC).cacheEncoding());
    /** The design on a car wrap (a blank one has none), or the one on a picked-up car. */
    public static final Supplier<DataComponentType<com.reiko.cars.wrap.Wrap>> WRAP = COMPONENTS.registerComponentType("wrap",
            builder -> builder.persistent(com.reiko.cars.wrap.Wrap.CODEC).networkSynchronized(com.reiko.cars.wrap.Wrap.STREAM_CODEC).cacheEncoding());

    /** The lines painted by hand on a picked-up car. */
    public static final Supplier<DataComponentType<com.reiko.cars.stripe.Stripes>> STRIPES = COMPONENTS.registerComponentType("stripes",
            builder -> builder.persistent(com.reiko.cars.stripe.Stripes.CODEC).networkSynchronized(com.reiko.cars.stripe.Stripes.STREAM_CODEC).cacheEncoding());
    /** What a striping brush has been dipped in, and how it's held. */
    public static final Supplier<DataComponentType<com.reiko.cars.stripe.StripingBrushItem.Dip>> STRIPING = COMPONENTS.registerComponentType("striping",
            builder -> builder.persistent(com.reiko.cars.stripe.StripingBrushItem.Dip.CODEC).networkSynchronized(com.reiko.cars.stripe.StripingBrushItem.Dip.STREAM_CODEC));

    /** What a part's covered in, when that isn't what it came in; or what a roll of upholstery is. */
    public static final Supplier<DataComponentType<com.reiko.cars.interior.Upholstery>> UPHOLSTERY = COMPONENTS.registerComponentType("upholstery",
            builder -> builder.persistent(com.reiko.cars.interior.Upholstery.CODEC).networkSynchronized(com.reiko.cars.interior.Upholstery.STREAM_CODEC));

    /** What's in an engine computer. Missing means nothing's been put in it, nor wired to it. */
    public static final Supplier<DataComponentType<com.reiko.cars.tune.EngineTune>> TUNE = COMPONENTS.registerComponentType("tune",
            builder -> builder.persistent(com.reiko.cars.tune.EngineTune.CODEC).networkSynchronized(com.reiko.cars.tune.EngineTune.STREAM_CODEC).cacheEncoding());
    /** The tunes kept on a Tuning Laptop, the latest first. Missing means none. */
    public static final Supplier<DataComponentType<java.util.List<com.reiko.cars.tune.TuneFile>>> TUNE_FILES = COMPONENTS.registerComponentType("tune_files",
            builder -> builder.persistent(com.reiko.cars.tune.TuneFile.CODEC.listOf(0, com.reiko.cars.tune.TuneFile.MOST)).networkSynchronized(com.reiko.cars.tune.TuneFile.LIST).cacheEncoding());

    /** The windows cut in a car's part, and what glass has been put in it. */
    public static final Supplier<DataComponentType<com.reiko.cars.glass.Glazing>> GLAZING = COMPONENTS.registerComponentType("glazing",
            builder -> builder.persistent(com.reiko.cars.glass.Glazing.CODEC).networkSynchronized(com.reiko.cars.glass.Glazing.STREAM_CODEC));

    /** What a pane of glass is made to. */
    public static final Supplier<DataComponentType<com.reiko.cars.glass.PaneDesign>> PANE = COMPONENTS.registerComponentType("pane",
            builder -> builder.persistent(com.reiko.cars.glass.PaneDesign.CODEC).networkSynchronized(com.reiko.cars.glass.PaneDesign.STREAM_CODEC));

    /** What a panel made at a Sheet Metal Bench has been worked into. */
    public static final Supplier<DataComponentType<com.reiko.cars.sheet.PanelShape>> PANEL_SHAPE = COMPONENTS.registerComponentType("panel_shape",
            builder -> builder.persistent(com.reiko.cars.sheet.PanelShape.CODEC).networkSynchronized(com.reiko.cars.sheet.PanelShape.STREAM_CODEC));

    /** What somebody's drawn up for a rim they've cast, or a tire they've pressed; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.wheels.WheelDesign>> WHEEL_DESIGN = COMPONENTS.registerComponentType("wheel_design",
            builder -> builder.persistent(com.reiko.cars.wheels.WheelDesign.CODEC).networkSynchronized(com.reiko.cars.wheels.WheelDesign.STREAM_CODEC));
    /** The tire that's been mounted on a rim, before it's on a car: see {@link com.reiko.cars.wheels.Mounting}. */
    public static final Supplier<DataComponentType<com.reiko.cars.custom.Fitted>> MOUNTED_TIRE = COMPONENTS.registerComponentType("mounted_tire",
            builder -> builder.persistent(com.reiko.cars.custom.Fitted.CODEC).networkSynchronized(com.reiko.cars.custom.Fitted.STREAM_CODEC));

    /** What a part's been buffed, plated or engraved with: see {@link com.reiko.cars.plating.Plating}. Missing means it's painted, or as it came. */
    public static final Supplier<DataComponentType<com.reiko.cars.plating.Plating>> PLATING = COMPONENTS.registerComponentType("plating",
            builder -> builder.persistent(com.reiko.cars.plating.Plating.CODEC).networkSynchronized(com.reiko.cars.plating.Plating.STREAM_CODEC));

    /** The cloth and resin a body part's made of: see {@link com.reiko.cars.composite.Composite}. Missing means it's metal. */
    public static final Supplier<DataComponentType<com.reiko.cars.composite.Composite>> COMPOSITE = COMPONENTS.registerComponentType("composite",
            builder -> builder.persistent(com.reiko.cars.composite.Composite.CODEC).networkSynchronized(com.reiko.cars.composite.Composite.STREAM_CODEC));
    /** What a mold's of, and what's lying in it. */
    public static final Supplier<DataComponentType<com.reiko.cars.composite.Mold>> PANEL_MOLD = COMPONENTS.registerComponentType("panel_mold",
            builder -> builder.persistent(com.reiko.cars.composite.Mold.CODEC).networkSynchronized(com.reiko.cars.composite.Mold.STREAM_CODEC));

    /** What somebody's drawn up for lights they've built; missing means plain ones. */
    public static final Supplier<DataComponentType<com.reiko.cars.glass.LampDesign>> LAMP_DESIGN = COMPONENTS.registerComponentType("lamp_design",
            builder -> builder.persistent(com.reiko.cars.glass.LampDesign.CODEC).networkSynchronized(com.reiko.cars.glass.LampDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for a brake they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.brakes.BrakeDesign>> BRAKE_DESIGN = COMPONENTS.registerComponentType("brake_design",
            builder -> builder.persistent(com.reiko.cars.brakes.BrakeDesign.CODEC).networkSynchronized(com.reiko.cars.brakes.BrakeDesign.STREAM_CODEC));

    /** What somebody's drawn up for a dashboard they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.dashboard.DashDesign>> DASH_DESIGN = COMPONENTS.registerComponentType("dash_design",
            builder -> builder.persistent(com.reiko.cars.dashboard.DashDesign.CODEC).networkSynchronized(com.reiko.cars.dashboard.DashDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for a grille, a bumper or a spoiler they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.bodykit.KitDesign>> KIT_DESIGN = COMPONENTS.registerComponentType("kit_design",
            builder -> builder.persistent(com.reiko.cars.bodykit.KitDesign.CODEC).networkSynchronized(com.reiko.cars.bodykit.KitDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for exhaust headers they've made; missing means plain ones. */
    public static final Supplier<DataComponentType<com.reiko.cars.headers.HeaderDesign>> HEADER_DESIGN = COMPONENTS.registerComponentType("header_design",
            builder -> builder.persistent(com.reiko.cars.headers.HeaderDesign.CODEC).networkSynchronized(com.reiko.cars.headers.HeaderDesign.STREAM_CODEC));

    /** What somebody's drawn up for a muffler they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.mufflers.MufflerDesign>> MUFFLER_DESIGN = COMPONENTS.registerComponentType("muffler_design",
            builder -> builder.persistent(com.reiko.cars.mufflers.MufflerDesign.CODEC).networkSynchronized(com.reiko.cars.mufflers.MufflerDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for a speaker box they've built; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.speaker.BoxDesign>> BOX_DESIGN = COMPONENTS.registerComponentType("box_design",
            builder -> builder.persistent(com.reiko.cars.speaker.BoxDesign.CODEC).networkSynchronized(com.reiko.cars.speaker.BoxDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for a steering wheel or a shift knob they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.grips.GripDesign>> GRIP_DESIGN = COMPONENTS.registerComponentType("grip_design",
            builder -> builder.persistent(com.reiko.cars.grips.GripDesign.CODEC).networkSynchronized(com.reiko.cars.grips.GripDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for seats they've made; missing means plain ones. */
    public static final Supplier<DataComponentType<com.reiko.cars.seats.SeatDesign>> SEAT_DESIGN = COMPONENTS.registerComponentType("seat_design",
            builder -> builder.persistent(com.reiko.cars.seats.SeatDesign.CODEC).networkSynchronized(com.reiko.cars.seats.SeatDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for a roll cage they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.cage.CageDesign>> CAGE_DESIGN = COMPONENTS.registerComponentType("cage_design",
            builder -> builder.persistent(com.reiko.cars.cage.CageDesign.CODEC).networkSynchronized(com.reiko.cars.cage.CageDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for an engine block they've cast; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.casting.BlockDesign>> BLOCK_DESIGN = COMPONENTS.registerComponentType("block_design",
            builder -> builder.persistent(com.reiko.cars.casting.BlockDesign.CODEC).networkSynchronized(com.reiko.cars.casting.BlockDesign.STREAM_CODEC));

    /** What somebody's drawn up for a gas tank or handlebars they've made; missing means plain ones. */
    public static final Supplier<DataComponentType<com.reiko.cars.bikeparts.BikePartDesign>> BIKE_PART_DESIGN = COMPONENTS.registerComponentType("bike_part_design",
            builder -> builder.persistent(com.reiko.cars.bikeparts.BikePartDesign.CODEC).networkSynchronized(com.reiko.cars.bikeparts.BikePartDesign.STREAM_CODEC));

    /** What somebody's drawn up for springs, shocks or a fork they've made; missing means plain ones. */
    public static final Supplier<DataComponentType<com.reiko.cars.springs.SpringDesign>> SPRING_DESIGN = COMPONENTS.registerComponentType("spring_design",
            builder -> builder.persistent(com.reiko.cars.springs.SpringDesign.CODEC).networkSynchronized(com.reiko.cars.springs.SpringDesign.STREAM_CODEC).cacheEncoding());

    /** What somebody's drawn up for coils, a rotor or a battery module they've made; missing means a plain one. */
    public static final Supplier<DataComponentType<com.reiko.cars.electric.hand.HandDesign>> ELECTRIC_DESIGN = COMPONENTS.registerComponentType("electric_design",
            builder -> builder.persistent(com.reiko.cars.electric.hand.HandDesign.CODEC).networkSynchronized(com.reiko.cars.electric.hand.HandDesign.STREAM_CODEC));

    private ModDataComponents() {
    }
}
