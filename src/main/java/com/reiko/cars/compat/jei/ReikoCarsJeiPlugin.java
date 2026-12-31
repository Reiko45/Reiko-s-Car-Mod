package com.reiko.cars.compat.jei;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.CarSaleScreen;
import com.reiko.cars.client.CarWorkbenchScreen;
import com.reiko.cars.client.DealershipScreen;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.workbench.CarAssemblyRecipe;
import com.reiko.cars.workbench.CarWorkbenchMenu;
import com.reiko.cars.wheels.WheelDesign;
import java.util.List;
import java.util.function.Function;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

/**
 * JEI support, loaded by JEI only when it's installed (nothing else in the mod touches JEI). Adds a "Car Workbench"
 * recipe page for building cars, with the workbench as the place to make them; makes the arrow in the workbench's
 * screen open that page; and lets JEI's "+" button put a car's parts into the workbench.
 *
 * <p>A "Parts Bench" page does the same for custom cars' frames and parts, one for each grade they come in.
 *
 * <p>"Machining" shows how the parts that can be made by hand are, step by step.
 *
 * <p>The other cars' parts are ordinary crafting-table recipes, which JEI shows on its own.
 */
@JeiPlugin
public final class ReikoCarsJeiPlugin implements IModPlugin {
    public static final RecipeType<RecipeHolder<CarAssemblyRecipe>> CAR_ASSEMBLY = RecipeType.createRecipeHolderType(ReikoCars.id("car_assembly"));
    static final RecipeType<PartJob> PARTS = new RecipeType<>(ReikoCars.id("part_fabrication"), PartJob.class);
    static final RecipeType<CustomPart> MACHINING = new RecipeType<>(ReikoCars.id("machining"), CustomPart.class);

    @Nullable
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return ReikoCars.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CarAssemblyCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PartCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MachiningCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    /** A junk engine and a race one are different things to look up, and so are a frame and a car that's been built on it. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        for (CustomPart part : CustomParts.ALL) {
            if (part.design() instanceof com.reiko.cars.bikeparts.BikePartDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.BIKE_PART_DESIGN.get()));
            } else if (part.id().equals(com.reiko.cars.mufflers.MufflerDesign.PART)) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.MUFFLER_DESIGN.get()));
            } else if (part.id().equals(com.reiko.cars.headers.HeaderDesign.PART)) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.HEADER_DESIGN.get()));
            } else if (part.id().equals(com.reiko.cars.casting.BlockDesign.PART)) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.BLOCK_DESIGN.get()));
            } else if (part.id().equals(com.reiko.cars.brakes.BrakeDesign.PART)) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.BRAKE_DESIGN.get()));
            } else if (part.id().equals(com.reiko.cars.dashboard.DashDesign.PART)) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.DASH_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.grips.GripDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.GRIP_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.speaker.BoxDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.BOX_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.electric.hand.HandDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.ELECTRIC_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.bodykit.KitDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.KIT_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.springs.SpringDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.SPRING_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.seats.SeatDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.SEAT_DESIGN.get()));
            } else if (part.design() instanceof com.reiko.cars.cage.CageDesign) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.CAGE_DESIGN.get()));
            } else if (part.kind().graded) {
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(ModDataComponents.GRADE.get()));
            } else if (part.isHandmade()) {
                boolean lamps = part.id().equals(LampDesign.HEADLIGHTS) || part.id().equals(LampDesign.TAILLIGHTS);
                registration.registerSubtypeInterpreter(ModItems.customPart(part), new Subtype(lamps ? ModDataComponents.LAMP_DESIGN.get() : ModDataComponents.WHEEL_DESIGN.get()));
            }
        }
        registration.registerSubtypeInterpreter(ModItems.WINDOW_GLASS.get(), new Subtype(ModDataComponents.PANE.get()));
        registration.registerSubtypeInterpreter(ModItems.MACHINIST_BLANK.get(), new Subtype(ModDataComponents.BLANK.get()));
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                registration.registerSubtypeInterpreter(ModItems.car(type), new Subtype(ModDataComponents.BUILD.get()));
            }
        }
        for (TrailerType type : TrailerType.values()) {
            if (type.isCustom()) {
                registration.registerSubtypeInterpreter(ModItems.trailer(type), new Subtype(ModDataComponents.BUILD.get()));
            }
        }
    }

    /** Tells items apart by one of their components. */
    private record Subtype(DataComponentType<?> component) implements ISubtypeInterpreter<ItemStack> {
        @Nullable
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            return stack.get(component);
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            Object value = stack.get(component);
            return value == null ? "" : value.toString();
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            registration.addRecipes(CAR_ASSEMBLY, CarWorkbenchMenu.sortedRecipes(level.getRecipeManager()));
            registration.addRecipes(PARTS, PartJob.all(level.getRecipeManager()));
        }
        registration.addRecipes(MACHINING, MachiningCategory.all());
        // What no recipe says: where junk comes from, what a brush is for, what a machine shop does, how a car's painted, cut up or crashed, and what to do with a badge or a wrap.
        for (ItemLike thing : List.of(ModItems.WIRE_BRUSH, ModItems.SCRAP_METAL, ModBlocks.CRUSHED_CAR, ModBlocks.SCRAP_HEAP, ModBlocks.LATHE,
                ModBlocks.MILLING_MACHINE, ModBlocks.PAINT_BOOTH, ModBlocks.BOOTH_FLOOR, ModItems.SPRAY_GUN, ModItems.BADGE, ModItems.CAR_WRAP,
                ModItems.ANGLE_GRINDER, ModItems.WELDER, ModItems.WELDING_ROD, ModItems.WELDING_MASK, ModItems.BODY_SECTION, ModItems.WIRE, ModItems.HEAVY_WIRE,
                ModItems.FUSE, ModItems.WIRE_STRIPPERS, ModItems.LOCK_PICKS,
                ModItems.BODY_HAMMER, ModItems.BODY_FILLER, ModItems.SANDING_BLOCK, ModItems.TOUCH_UP_PAINT, ModBlocks.SEWING_MACHINE, ModItems.UPHOLSTERY,
                ModItems.SCAN_TOOL, ModItems.SOCKET_WRENCH, ModItems.DRAIN_PAN, ModItems.USED_OIL,
                ModBlocks.GEAR_CUTTER, ModBlocks.TURBO_BENCH, ModBlocks.BLOWER_BENCH, ModBlocks.FUEL_BENCH, ModBlocks.NITROUS_BENCH, ModBlocks.COOLING_BENCH, ModItems.JET_KIT, ModItems.TUNING_LAPTOP, ModItems.PLUG_IN_HARNESS,
                ModBlocks.SHEET_BENCH, ModItems.customPart(CustomParts.get("hood_handmade")), ModItems.customPart(CustomParts.get("fenders_handmade")), ModItems.customPart(CustomParts.get("door_handmade")),
                ModItems.customPart(CustomParts.get("roof_handmade")), ModItems.customPart(CustomParts.get("trunk_handmade")), ModItems.AIRBAG_CHARGE, ModBlocks.FRAME_TABLE, ModBlocks.ALIGNMENT_RACK, ModBlocks.TURN_PLATE, ModItems.TIRE_PYROMETER,
                ModBlocks.BUFFING_WHEEL, ModBlocks.PLATING_TANK, ModBlocks.ENGRAVERS_BENCH, ModItems.POLISHING_COMPOUND,
                ModBlocks.LAYUP_TABLE, ModBlocks.AUTOCLAVE, ModItems.FIBERGLASS_CLOTH, ModItems.CARBON_CLOTH, ModItems.ARAMID_CLOTH, ModItems.HONEYCOMB_CORE, ModItems.EPOXY_RESIN,
                ModItems.PANEL_MOLD, ModItems.PATCH_KIT,
                ModItems.CLAY_BAR, ModItems.CAR_POLISHER, ModItems.CAR_WAX, ModItems.CERAMIC_COATING, ModItems.MICROFIBER_CLOTH,
                ModBlocks.WHEEL_FOUNDRY, ModBlocks.TIRE_PRESS, ModBlocks.TIRE_MACHINE, ModBlocks.WHEEL_BALANCER, ModItems.WHEEL_WEIGHTS,
                ModItems.customPart(CustomParts.get(WheelDesign.RIM)), ModItems.customPart(CustomParts.get(WheelDesign.TIRE)),
                ModBlocks.BRAKE_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.brakes.BrakeDesign.PART)),
                ModBlocks.DASH_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART)),
                ModBlocks.BODY_KIT_BENCH, ModItems.customPart(CustomParts.get("grille_handmade")), ModItems.customPart(CustomParts.get("bumper_front_handmade")),
                ModItems.customPart(CustomParts.get("bumper_rear_handmade")), ModItems.customPart(CustomParts.get("spoiler_handmade")),
                ModBlocks.HEADER_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.headers.HeaderDesign.PART)),
                ModBlocks.MUFFLER_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.mufflers.MufflerDesign.PART)), ModItems.MUFFLER_PACKING,
                ModBlocks.KEY_BENCH, ModItems.CAR_KEY,
                ModBlocks.CARVING_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.grips.GripDesign.WHEEL)), ModItems.customPart(CustomParts.get(com.reiko.cars.grips.GripDesign.KNOB)),
                ModBlocks.SEAT_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.seats.SeatDesign.PART)),
                ModBlocks.CAGE_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.cage.CageDesign.PART)),
                ModBlocks.SPEAKER_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.speaker.BoxDesign.PART)),
                ModBlocks.ENGINE_FOUNDRY, ModItems.customPart(CustomParts.get(com.reiko.cars.casting.BlockDesign.PART)),
                ModBlocks.WINDING_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.electric.hand.StatorDesign.PART)), ModItems.customPart(CustomParts.get(com.reiko.cars.electric.hand.RotorDesign.PART)),
                ModBlocks.CELL_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.electric.hand.CellDesign.PART)),
                ModBlocks.MOTORCYCLE_BENCH, ModItems.customPart(CustomParts.get(com.reiko.cars.bikeparts.TankDesign.PART)), ModItems.customPart(CustomParts.get(com.reiko.cars.bikeparts.BarsDesign.PART)),
                ModItems.customPart(CustomParts.get(com.reiko.cars.bikeparts.FairingDesign.PART)), ModItems.customPart(CustomParts.get(com.reiko.cars.bikeparts.TailDesign.PART)),
                ModItems.customPart(CustomParts.get(com.reiko.cars.bikeparts.SaddleDesign.PART)),
                ModBlocks.SPRING_BENCH, ModItems.SHOCK_SPANNER, ModItems.customPart(CustomParts.get("springs_handmade")), ModItems.customPart(CustomParts.get("shocks_handmade")),
                ModItems.customPart(CustomParts.get("fork_handmade")), ModItems.customPart(CustomParts.get("bikeshocks_handmade")),
                ModBlocks.LAMP_BENCH, ModBlocks.GLASS_BENCH, ModItems.WINDOW_GLASS, ModItems.SUCTION_CUPS,
                ModItems.customPart(CustomParts.get(LampDesign.HEADLIGHTS)), ModItems.customPart(CustomParts.get(LampDesign.TAILLIGHTS)))) {
            ItemStack stack = new ItemStack(thing);
            registration.addItemStackInfo(stack, Component.translatable("jei.reikocars.about." + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModItems.CAR_WORKBENCH.get(), CAR_ASSEMBLY);
        registration.addRecipeCatalyst(ModItems.PARTS_BENCH.get(), PARTS);
        registration.addRecipeCatalyst(ModItems.LATHE.get(), MACHINING);
        registration.addRecipeCatalyst(ModItems.MILLING_MACHINE.get(), MACHINING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(CarWorkbenchScreen.class, CarWorkbenchScreen.ARROW_X, CarWorkbenchScreen.ARROW_Y,
                CarWorkbenchScreen.ARROW_WIDTH, CarWorkbenchScreen.ARROW_HEIGHT, CAR_ASSEMBLY);
        // A custom car's card stands beside these.
        registration.addGuiContainerHandler(DealershipScreen.class, new Beside<>(DealershipScreen::cardArea));
        registration.addGuiContainerHandler(CarSaleScreen.class, new Beside<>(CarSaleScreen::cardArea));
    }

    /** Keeps JEI's lists off what a screen draws beside itself. */
    private record Beside<T extends AbstractContainerScreen<?>>(Function<T, Rect2i> area) implements IGuiContainerHandler<T> {
        @Override
        public List<Rect2i> getGuiExtraAreas(T screen) {
            Rect2i covered = area.apply(screen);
            return covered == null ? List.of() : List.of(covered);
        }
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new WorkbenchTransferHandler(registration.getTransferHelper()), CAR_ASSEMBLY);
        registration.addRecipeTransferHandler(new PartsBenchTransferHandler(), PARTS);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /** JEI's runtime while a world is open, for the dev showcase to open recipe pages. */
    @Nullable
    public static IJeiRuntime runtime() {
        return runtime;
    }
}
