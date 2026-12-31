package com.reiko.cars.custom;

import com.reiko.cars.blower.BlowerText;
import com.reiko.cars.cooling.CoolingText;
import com.reiko.cars.fuel.FuelText;
import com.reiko.cars.nitrous.NitrousText;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.TurboText;
import com.reiko.cars.wheels.Mounting;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A part for a custom car, off it. It goes on by hand: right-click the car with it (see {@link Assembly}). */
public final class CustomPartItem extends Item {
    private final CustomPart part;

    public CustomPartItem(CustomPart part, Properties properties) {
        super(properties);
        this.part = part;
    }

    public CustomPart part() {
        return part;
    }

    /** The part in {@code stack}, or null if it's something else. */
    @org.jetbrains.annotations.Nullable
    public static CustomPart of(ItemStack stack) {
        return !(stack.getItem() instanceof CustomPartItem item) ? null : item.part.isHandmade() ? item.part.with(design(stack)) : item.part;
    }

    /** What {@code stack} was made to, if somebody designed it themselves. */
    @org.jetbrains.annotations.Nullable
    private static PartDesign design(ItemStack stack) {
        for (var made : List.of(ModDataComponents.SPRING_DESIGN, ModDataComponents.KIT_DESIGN, ModDataComponents.LAMP_DESIGN, ModDataComponents.BRAKE_DESIGN, ModDataComponents.DASH_DESIGN, ModDataComponents.HEADER_DESIGN, ModDataComponents.GRIP_DESIGN, ModDataComponents.MUFFLER_DESIGN, ModDataComponents.BOX_DESIGN,
                ModDataComponents.BLOCK_DESIGN, ModDataComponents.BIKE_PART_DESIGN, ModDataComponents.ELECTRIC_DESIGN, ModDataComponents.WHEEL_DESIGN, ModDataComponents.SEAT_DESIGN, ModDataComponents.CAGE_DESIGN)) {
            PartDesign design = (PartDesign) stack.get(made.get());
            if (design != null) {
                return design;
            }
        }
        return null;
    }

    /** One of {@code part}, new; made to its design, if it has one. */
    public static ItemStack fresh(CustomPart part) {
        ItemStack stack = new ItemStack(com.reiko.cars.registry.ModItems.customPart(part));
        if (part.design() != null && part != CustomParts.get(part.id())) {
            if (part.design() instanceof com.reiko.cars.glass.LampDesign lamps) {
                stack.set(ModDataComponents.LAMP_DESIGN.get(), lamps);
            } else if (part.design() instanceof com.reiko.cars.wheels.WheelDesign wheel) {
                stack.set(ModDataComponents.WHEEL_DESIGN.get(), wheel);
            } else if (part.design() instanceof com.reiko.cars.brakes.BrakeDesign brake) {
                stack.set(ModDataComponents.BRAKE_DESIGN.get(), brake);
            } else if (part.design() instanceof com.reiko.cars.dashboard.DashDesign dash) {
                stack.set(ModDataComponents.DASH_DESIGN.get(), dash);
            } else if (part.design() instanceof com.reiko.cars.bikeparts.BikePartDesign bike) {
                stack.set(ModDataComponents.BIKE_PART_DESIGN.get(), bike);
            } else if (part.design() instanceof com.reiko.cars.headers.HeaderDesign headers) {
                stack.set(ModDataComponents.HEADER_DESIGN.get(), headers);
            } else if (part.design() instanceof com.reiko.cars.mufflers.MufflerDesign muffler) {
                stack.set(ModDataComponents.MUFFLER_DESIGN.get(), muffler);
            } else if (part.design() instanceof com.reiko.cars.grips.GripDesign grip) {
                stack.set(ModDataComponents.GRIP_DESIGN.get(), grip);
            } else if (part.design() instanceof com.reiko.cars.springs.SpringDesign spring) {
                stack.set(ModDataComponents.SPRING_DESIGN.get(), spring);
            } else if (part.design() instanceof com.reiko.cars.speaker.BoxDesign box) {
                stack.set(ModDataComponents.BOX_DESIGN.get(), box);
            } else if (part.design() instanceof com.reiko.cars.casting.BlockDesign block) {
                stack.set(ModDataComponents.BLOCK_DESIGN.get(), block);
            } else if (part.design() instanceof com.reiko.cars.electric.hand.HandDesign made) {
                stack.set(ModDataComponents.ELECTRIC_DESIGN.get(), made);
            } else if (part.design() instanceof com.reiko.cars.bodykit.KitDesign kit) {
                stack.set(ModDataComponents.KIT_DESIGN.get(), kit);
            } else if (part.design() instanceof com.reiko.cars.seats.SeatDesign seats) {
                stack.set(ModDataComponents.SEAT_DESIGN.get(), seats);
            } else if (part.design() instanceof com.reiko.cars.cage.CageDesign cage) {
                stack.set(ModDataComponents.CAGE_DESIGN.get(), cage);
            }
        }
        return stack;
    }

    public static Grade grade(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.GRADE.get(), Grade.STOCK);
    }

    public static ItemStack withGrade(ItemStack stack, Grade grade) {
        if (grade == Grade.STOCK) {
            stack.remove(ModDataComponents.GRADE.get());
        } else {
            stack.set(ModDataComponents.GRADE.get(), grade);
        }
        return stack;
    }

    /** How rusty it is (see {@link Rust}). */
    public static int rust(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.RUST.get(), Rust.CLEAN);
    }

    /** How rusty the rustiest of it is: it, or what's in it if it's an engine. */
    static int worstRust(ItemStack stack) {
        return Math.max(rust(stack), stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY).worstRust());
    }

    /** With no rust on it, nor on anything in it. */
    static ItemStack scrubbed(ItemStack stack) {
        Build inside = stack.get(ModDataComponents.BUILD.get());
        if (inside != null) {
            stack.set(ModDataComponents.BUILD.get(), inside.clean());
        }
        return withRust(stack, Rust.CLEAN);
    }

    public static ItemStack withRust(ItemStack stack, int rust) {
        if (rust <= Rust.CLEAN) {
            stack.remove(ModDataComponents.RUST.get());
        } else {
            stack.set(ModDataComponents.RUST.get(), Rust.clamp(rust));
        }
        return stack;
    }

    /** Who made it by hand, and how well. */
    public static Craft craft(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CRAFT.get(), Craft.NONE);
    }

    public static ItemStack withCraft(ItemStack stack, Craft craft) {
        if (craft.equals(Craft.NONE)) {
            stack.remove(ModDataComponents.CRAFT.get());
        } else {
            stack.set(ModDataComponents.CRAFT.get(), craft);
        }
        return stack;
    }

    /** A brake with its disc {@code steps} out of true: see {@link com.reiko.cars.brakes.Warp}. */
    public static ItemStack withWarp(ItemStack stack, int steps) {
        if (steps <= 0) {
            stack.remove(ModDataComponents.SETTING.get());
        } else {
            stack.set(ModDataComponents.SETTING.get(), steps);
        }
        return stack;
    }

    /** Whether its color is really two, one for its left side and one for its right: see {@link com.reiko.cars.emergency.LampColors}. */
    public static boolean isTwoColored(CustomPart part) {
        return part.kind() == PartKind.LIGHT_BAR && part.stat("emergency") > 0.0F;
    }

    /** Its paint (see {@link Paint}). */
    public static int color(ItemStack stack) {
        Plating plating = stack.get(ModDataComponents.PLATING.get());
        if (plating != null) {
            return plating.paint();
        }
        com.reiko.cars.composite.Composite composite = stack.get(ModDataComponents.COMPOSITE.get());
        if (composite != null && !stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR)) {
            return composite.paint();
        }
        CustomPart part = of(stack);
        return Paint.on(stack, part == null ? Fitted.PRIMER : part.factoryColor());
    }

    /** {@code stack}'s part as it goes on a car, with {@code bolts} of its bolts tight. */
    public static Fitted fitted(ItemStack stack, int bolts) {
        return new Fitted(of(stack), grade(stack), bolts, color(stack), rust(stack), stack.getOrDefault(ModDataComponents.BUILD.get(), Build.EMPTY),
                setting(stack), craft(stack), stack.get(ModDataComponents.UPHOLSTERY.get()),
                stack.getOrDefault(ModDataComponents.TUNE.get(), EngineTune.NEW), stack.get(ModDataComponents.PANEL_SHAPE.get()),
                com.reiko.cars.setup.Alignment.FACTORY, stack.get(ModDataComponents.PLATING.get()), stack.get(ModDataComponents.GLAZING.get()),
                stack.get(ModDataComponents.COMPOSITE.get())); // (off the car, it isn't lined up with anything)
    }

    /** A rim's says how its tire was put on it, and there has to be one for that. */
    private static int setting(ItemStack stack) {
        return of(stack).kind() == PartKind.RIM && !Mounting.isWheel(stack) ? 0 : stack.getOrDefault(ModDataComponents.SETTING.get(), 0);
    }

    /** How full of nitrous a bottle is: a kit's, right to the top; one you've rolled yourself, not at all, till somebody fills it. */
    public static float nitrousIn(ItemStack stack) {
        CustomPart part = of(stack);
        return stack.getOrDefault(ModDataComponents.NITROUS.get(), part != null && part.isOwnBottle() ? 0.0F : 1.0F);
    }

    /** Whether {@code stack} is an engine built up from its block (or a gearbox, a driveline or an axle from its case), with nothing missing or loose. */
    public static boolean isBuilt(ItemStack stack) {
        return stack.has(ModDataComponents.BUILD.get()) && of(stack) != null && Engines.isFinished(fitted(stack, 0));
    }

    /** {@code fitted}, taken off, as an item. */
    public static ItemStack stack(Fitted fitted) {
        ItemStack stack = withRust(withGrade(fresh(fitted.part()), fitted.grade()), fitted.rust());
        if (fitted.plating() != null) {
            stack.set(ModDataComponents.PLATING.get(), fitted.plating());
        } else if (fitted.composite() != null) {
            stack.set(ModDataComponents.COMPOSITE.get(), fitted.composite());
            if (!fitted.isWoven()) {
                Paint.put(stack, fitted.color());
            }
        } else if (fitted.color() != fitted.part().factoryColor() && (stack.is(net.minecraft.tags.ItemTags.DYEABLE) || isTwoColored(fitted.part()))) { // (a bare one stacks with others like it)
            Paint.put(stack, fitted.color());
        }
        if (!fitted.inside().isEmpty()) {
            stack.set(ModDataComponents.BUILD.get(), fitted.inside());
        }
        if (fitted.setting() != 0 && fitted.part().kind() != PartKind.RIM) { // (a rim's is how its tire's on it: see Mounting)
            stack.set(ModDataComponents.SETTING.get(), fitted.setting());
        }
        if (fitted.cover() != null) {
            stack.set(ModDataComponents.UPHOLSTERY.get(), fitted.cover());
        }
        if (!fitted.tune().equals(EngineTune.NEW)) {
            stack.set(ModDataComponents.TUNE.get(), fitted.tune());
        }
        if (fitted.shape() != null) {
            stack.set(ModDataComponents.PANEL_SHAPE.get(), fitted.shape());
        }
        if (fitted.glazing() != null) {
            stack.set(ModDataComponents.GLAZING.get(), fitted.glazing());
        }
        return withCraft(stack, fitted.craft());
    }

    /** Takes whatever paint there is off {@code stack}: back to primer, or to its weave. */
    public static void barePaint(ItemStack stack) {
        stack.remove(net.minecraft.core.component.DataComponents.DYED_COLOR);
        stack.remove(ModDataComponents.PAINT_COAT.get());
    }

    @Override
    public Component getName(ItemStack stack) {
        Grade grade = grade(stack);
        Component name = stack.has(ModDataComponents.BUILD.get()) ? Engines.name(fitted(stack, 0)) : part.isHandmade() ? of(stack).displayName() : super.getName(stack);
        com.reiko.cars.composite.Composite composite = stack.get(ModDataComponents.COMPOSITE.get());
        name = composite == null ? name : Component.translatable("composite.reikocars.part", composite.material(), name);
        if (grade != Grade.STOCK) {
            name = Component.translatable("item.reikocars.graded", grade.displayName(), name).withStyle(grade.style);
        }
        name = craft(stack).on(name);
        int rust = rust(stack);
        name = rust == Rust.CLEAN ? name : Component.translatable("item.reikocars.graded", Rust.describe(part.kind(), rust), name);
        Fitted tire = Mounting.tire(stack);
        return tire == null ? name : Component.translatable("wheels.reikocars.wheel", name, tire.part().displayName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CustomPart part = of(stack);
        tooltip.add(part.about().copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        Craft craft = craft(stack);
        if (craft.isSigned()) {
            tooltip.add(craft.signature().copy().withStyle(ChatFormatting.YELLOW));
        }
        if (craft.level() != Workmanship.SOUND) {
            tooltip.add(Component.translatable("craft.reikocars.better", craft.level().displayName(), craft.level().percent()).withStyle(craft.level().style));
        }
        if (part.takesParts()) {
            PartText.engine(fitted(stack, 0), flag.hasShiftDown()).forEach(tooltip::add);
        } else {
            com.reiko.cars.sheet.PanelShape shape = com.reiko.cars.sheet.Panel.of(part) == null ? null : fitted(stack, 0).shape();
            com.reiko.cars.composite.Composite composite = stack.get(ModDataComponents.COMPOSITE.get());
            if (shape != null && composite == null) {
                tooltip.add((shape.strokes.isEmpty() ? Component.translatable("item.reikocars.panel.flat", shape.metal.displayName())
                        : Component.translatable("item.reikocars.panel.shaped", shape.metal.displayName(), shape.evenness())).withStyle(ChatFormatting.AQUA));
            }
            if (composite != null) {
                composite.addTo(tooltip, part, !stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR));
            }
            PartText.stats(composite != null ? fitted(stack, 0).weighed() : shape == null ? part : shape.tailored(part), grade(stack), rust(stack), craft.level()).forEach(line -> tooltip.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
        }
        com.reiko.cars.glass.Glazing glazing = stack.get(ModDataComponents.GLAZING.get());
        if (glazing != null) {
            if (glazing.glass != null) {
                tooltip.add(Component.translatable("glass.reikocars.has_glass", glazing.glass.design().displayName()).withStyle(ChatFormatting.AQUA));
            }
            glazing.cuts.forEach(cut -> tooltip.add(Component.translatable("glass.reikocars.has_window", cut.pane().design().displayName()).withStyle(ChatFormatting.AQUA)));
        }
        Plating plating = stack.get(ModDataComponents.PLATING.get());
        if (plating != null) {
            plating.addTo(tooltip);
        } else if (isTwoColored(part)) {
            tooltip.add(com.reiko.cars.emergency.LampColors.swatch(Paint.rgb(color(stack))));
        } else {
            Paint.addTo(tooltip, stack);
        }
        com.reiko.cars.interior.Upholstery cover = stack.get(ModDataComponents.UPHOLSTERY.get());
        if (cover != null && part.isCovered()) {
            tooltip.add(Component.translatable("item.reikocars.part.covered", cover.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
            cover.addTo(tooltip);
        } else if (part.isCovered()) {
            tooltip.add(Component.translatable("item.reikocars.part.can_cover").withStyle(ChatFormatting.DARK_GRAY));
        }
        Fitted tire = Mounting.tire(stack);
        if (tire != null) {
            PartText.wheel(tooltip, tire.part(), Mounting.grams(stack));
        }
        Integer setting = part.kind() == PartKind.RIM ? null : stack.get(ModDataComponents.SETTING.get());
        if (part.group() == PartKind.Group.GEARS) {
            PartText.cut(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (part.kind() == PartKind.BRAKE) {
            if (setting != null && setting > 0) {
                tooltip.add(Component.translatable("item.reikocars.part.warped", String.format(java.util.Locale.ROOT, "%.2f", com.reiko.cars.brakes.Warp.runout(setting) / 100.0F)).withStyle(ChatFormatting.GOLD));
            }
        } else if (com.reiko.cars.springs.Tired.canTire(part)) {
            if (setting != null && setting > 0) {
                tooltip.add((setting >= com.reiko.cars.springs.Tired.WORST ? Component.translatable("item.reikocars.part.snapped") : Component.translatable("item.reikocars.part.sagged", 14 * setting)).withStyle(ChatFormatting.GOLD));
            }
        } else if (com.reiko.cars.springs.Clicks.takes(part)) {
            com.reiko.cars.springs.Clicks.said(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (Sizes.of(part) != null) {
            TurboText.size(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (BlowerText.isMeasured(part)) {
            BlowerText.size(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (FuelText.isMeasured(part)) {
            FuelText.size(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (NitrousText.isMeasured(part)) {
            NitrousText.size(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (CoolingText.isMeasured(part)) {
            CoolingText.size(part, setting == null ? 0 : setting).forEach(tooltip::add);
        } else if (setting != null) {
            tooltip.add(Component.translatable("item.reikocars.part.setting", (setting > 0 ? "+" : "") + setting).withStyle(ChatFormatting.GRAY));
        }
        if (rust(stack) > Rust.CLEAN) {
            tooltip.add(Component.translatable(part.kind().isMetal() ? "item.reikocars.part.rusty" : "item.reikocars.part.grimy").withStyle(ChatFormatting.GOLD));
        }
        if (part.isComputer()) {
            PartText.tuned(stack.getOrDefault(ModDataComponents.TUNE.get(), EngineTune.NEW), part).forEach(tooltip::add);
        }
        Float condition = stack.get(ModDataComponents.PART_CONDITION.get());
        if (condition != null) {
            tooltip.add(Component.translatable("item.reikocars.car.condition", Math.round(condition * 100) + "%").withStyle(ChatFormatting.GRAY));
        }
        Float charge = part.kind() == PartKind.BATTERY ? stack.get(ModDataComponents.CHARGE.get()) : part.kind() == PartKind.NITROUS
                && (!part.isOwnBottle() || isBuilt(stack)) ? part.isOwnBottle() ? (Float) nitrousIn(stack) : stack.get(ModDataComponents.NITROUS.get()) : null;
        double holds = part.stat("store") * com.reiko.cars.car.FuelType.ELECTRIC.bucketEnergy;
        if (holds > 0.0) {
            charge = (float) Math.min(1.0, stack.getOrDefault(ModDataComponents.FUEL.get(), 0.0) / holds);
        }
        if (charge != null) {
            tooltip.add(Component.translatable("item.reikocars.part.charge", Math.round(charge * 100)).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(part.isToyOnly() ? "item.reikocars.part.fits_toy" : part.isBike() ? "item.reikocars.part.fits_bike" : BikePack.isShared(part) ? "item.reikocars.part.fits_both" : "item.reikocars.part.fits", part.kindName()).withStyle(ChatFormatting.DARK_GRAY));
        if (part.takesParts() ? !isBuilt(stack) : part.group() == PartKind.Group.ENGINE || part.kind().goesInCase()) {
            tooltip.add(Component.translatable(part.isCase() ? "item.reikocars.part.case_on_stand" : part.group() == PartKind.Group.GEARS ? "item.reikocars.part.in_case" : part.group() == PartKind.Group.BLOWER ? "item.reikocars.part.in_blower" : part.group() == PartKind.Group.FUEL ? "item.reikocars.part.in_fuel" : part.group() == PartKind.Group.NITROUS ? "item.reikocars.part.in_nitrous" : part.group() == PartKind.Group.COOLING ? "item.reikocars.part.in_cooling" : part.kind().goesInCase() ? "item.reikocars.part.in_turbo" : "item.reikocars.part.on_stand")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
