package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/** What a {@link Blueprint} takes, sort by sort: how many of each are on the car already, how many the player's carrying, and how many are still to be made. */
public record ShoppingList(List<Line> lines) {
    /** How far off, in blocks, a car can be for it to be the one that's being built. */
    private static final double NEARBY = 10.0;

    /**
     * So many of one part.
     *
     * @param part  the part, or null for the frame
     * @param frame the frame of the car it's for, or null if it's for a {@code trailer}
     * @param design what the frame's to be like, if it's one of somebody's own; {@code own} is the same for a trailer's
     * @param sections whether it's Body Sections, to make the frame longer (and {@code part} is null)
     * @param grade the least it's to be made to: a better one will do
     */
    public record Line(@Nullable CustomPart part, @Nullable CarType frame, @Nullable FrameDesign design, boolean sections, @Nullable TrailerType trailer, @Nullable TrailerDesign own, Grade grade,
            int needed, int fitted, int carried) {
        Line(CustomPart part, CarType frame, Grade grade, int needed, int fitted, int carried) {
            this(part, frame, null, false, null, null, grade, needed, fitted, carried);
        }

        /** What it is without anything on it, if it's a frame: a car's, or a trailer's. */
        private net.minecraft.world.item.Item bare() {
            return trailer != null ? ModItems.trailer(trailer) : ModItems.car(frame);
        }

        /** Whether it's what everything else goes on. */
        public boolean isFrame() {
            return part == null && !sections;
        }

        /** How many are neither on the car nor in the player's pockets. */
        public int missing() {
            return Math.max(0, needed - fitted - carried);
        }

        public PartKind.Group group() {
            return part == null ? PartKind.Group.FRAMES : part.group();
        }

        public ItemStack stack() {
            return sections ? new ItemStack(ModItems.BODY_SECTION.get()) : design != null ? FrameTableBlockEntity.frame(design, false) : own != null ? FrameTableBlockEntity.frame(own, false) : part == null ? new ItemStack(bare()) : CustomPartItem.withGrade(CustomPartItem.fresh(part), grade);
        }

        public Component name() {
            return stack().getHoverName();
        }

        /** Which of {@code recipes} makes it, or -1 if a data pack's taken that away or it's made on a Frame Table. */
        public int recipeIndex(List<RecipeHolder<PartRecipe>> recipes) {
            if (design != null || own != null || sections) { // (those are crafted)
                return -1;
            }
            for (int i = 0; i < recipes.size(); i++) {
                ItemStack made = recipes.get(i).value().result(Grade.STOCK);
                if (part == null ? made.is(bare()) : CustomPartItem.of(made) == part) {
                    return i;
                }
            }
            return -1;
        }
    }

    /**
     * What {@code blueprint} takes.
     *
     * @param on      a car or a trailer that's being built to it, or null
     * @param carried what the player has on them
     */
    public static ShoppingList of(Blueprint blueprint, @Nullable Workpiece on, List<ItemStack> carried) {
        boolean started = on != null && isFor(blueprint, on);
        List<Line> lines = new ArrayList<>();
        Metalwork.Form form = blueprint.build().work().form();
        lines.add(blueprint.isTrailer() ? frame(blueprint.trailer(), form.trailer(), started, carried) : frame(blueprint.frame(), form.design(), started, carried));
        CarType rear = form.rear();
        if (rear != null) { // it's half of another one
            Metalwork.Form is = started ? on.build().work().form() : null;
            lines.add(frame(rear, form.rearDesign(), started && is.rear() == rear && isSame(is.rearDesign(), form.rearDesign()), carried));
        }
        int sections = form.stretch() / Metalwork.SECTION;
        if (sections > 0) {
            int in = started ? Math.min(sections, on.build().work().form().stretch() / Metalwork.SECTION) : 0;
            lines.add(new Line(null, blueprint.frame(), null, true, null, null, Grade.STOCK, sections, in,
                    Math.min(sections - in, carried.stream().filter(stack -> stack.is(ModItems.BODY_SECTION.get())).mapToInt(ItemStack::getCount).sum())));
        }
        // How many of each, and how many of those are on it.
        for (PartSlot slot : blueprint.build().slots()) {
            Fitted wanted = blueprint.build().get(slot);
            Fitted there = started ? on.build().get(slot) : null;
            add(lines, blueprint.frame(), there, wanted);
            for (PartSlot in : wanted.inside().slots()) { // what goes in the engine
                add(lines, blueprint.frame(), there == null ? null : there.inside().get(in), wanted.inside().get(in));
            }
        }
        carried = carried.stream().flatMap(ShoppingList::opened).toList();
        // The pickiest first, so that a race part goes where only a race part will do.
        lines.sort(Comparator.comparing(Line::grade).reversed());
        int[] left = carried.stream().mapToInt(ItemStack::getCount).toArray();
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            int have = 0;
            for (int j = 0; line.part != null && j < left.length; j++) {
                ItemStack stack = carried.get(j);
                if (line.part.equals(CustomPartItem.of(stack)) && CustomPartItem.grade(stack).ordinal() >= line.grade.ordinal()) {
                    int taken = Math.min(left[j], line.needed - line.fitted - have);
                    left[j] -= taken;
                    have += taken;
                }
            }
            if (line.part != null) {
                lines.set(i, new Line(line.part, line.frame, line.grade, line.needed, line.fitted, have));
            }
        }
        lines.sort(Comparator.comparing(Line::group).thenComparingInt(line -> line.part == null ? -1 : line.part.index()).thenComparing(Line::grade));
        return new ShoppingList(List.copyOf(lines));
    }

    private static Line frame(CarType type, @Nullable FrameDesign design, boolean there, List<ItemStack> carried) {
        return new Line(null, type, design, false, null, null, Grade.STOCK, 1, there ? 1 : 0, there ? 0
                : (int) carried.stream().filter(stack -> stack.getItem() instanceof CarItem car && car.carType() == type && isSame(CustomCarItem.build(stack).work().form().design(), design)).count());
    }

    private static Line frame(TrailerType type, @Nullable TrailerDesign design, boolean there, List<ItemStack> carried) {
        return new Line(null, null, null, false, type, design, Grade.STOCK, 1, there ? 1 : 0, there ? 0
                : (int) carried.stream().filter(stack -> stack.getItem() instanceof CustomTrailerItem trailer && trailer.trailerType() == type && isSame(CustomCarItem.build(stack).work().form().trailer(), design)).count());
    }

    private static boolean isSame(@Nullable TrailerDesign a, @Nullable TrailerDesign b) {
        return a == null || b == null ? a == b : a.named("").equals(b.named(""));
    }

    /** Whether two frames are cut the same, whatever they're called. */
    private static boolean isSame(@Nullable FrameDesign a, @Nullable FrameDesign b) {
        return a == null || b == null ? a == b : a.named("").equals(b.named(""));
    }

    /** Whether {@code on}, a car or a trailer, stands on the frame that {@code blueprint}'s for. */
    public static boolean isFor(Blueprint blueprint, Workpiece on) {
        if (on instanceof CustomTrailer trailer) {
            return trailer.trailerType() == blueprint.trailer() && isSame(trailer.build().work().form().trailer(), blueprint.build().work().form().trailer());
        }
        return !blueprint.isTrailer() && on instanceof CustomCar car && car.carType() == blueprint.frame() && isSame(car.build().work().form().design(), blueprint.build().work().form().design());
    }

    /** One more of {@code wanted}, which {@code there} will do for if it's as good. */
    private static void add(List<Line> lines, CarType frame, @Nullable Fitted there, Fitted wanted) {
        int fitted = satisfies(there, wanted) ? 1 : 0;
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            if (wanted.part().listed().equals(line.part) && line.grade == wanted.grade()) {
                lines.set(i, new Line(line.part, line.frame, line.grade, line.needed + 1, line.fitted + fitted, 0));
                return;
            }
        }
        lines.add(new Line(wanted.part().listed(), frame, wanted.grade(), 1, fitted, 0));
    }

    /** {@code stack}, and if it's an engine built by hand, what's in it. */
    private static Stream<ItemStack> opened(ItemStack stack) {
        CustomPart part = CustomPartItem.of(stack);
        if (com.reiko.cars.wheels.Mounting.isWheel(stack)) {
            return Stream.of(com.reiko.cars.wheels.Mounting.rim(stack).copyWithCount(stack.getCount()), com.reiko.cars.wheels.Mounting.tireOf(stack).copyWithCount(stack.getCount()));
        }
        return part == null || !part.takesParts() ? Stream.of(stack)
                : Stream.concat(Stream.of(stack), CustomPartItem.fitted(stack, 0).inside().fitted().stream().map(CustomPartItem::stack));
    }

    /** The same for a blueprint of anything: a car, or a trailer. */
    @Nullable
    public static Workpiece workFor(Blueprint blueprint, Player player) {
        return !blueprint.isTrailer() ? carFor(blueprint, player) : player.level().getEntitiesOfClass(CustomTrailer.class, player.getBoundingBox().inflate(NEARBY),
                trailer -> isFor(blueprint, trailer) && trailer.canManage(player)).stream()
                .max(Comparator.comparingInt(trailer -> of(blueprint, trailer, List.of()).fitted())).orElse(null);
    }

    /** The car near {@code player} that they're building to {@code blueprint}: of theirs or nobody's on its frame, the one that's furthest along. Or null. */
    @Nullable
    public static CustomCar carFor(Blueprint blueprint, Player player) {
        return player.level().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(NEARBY),
                car -> isFor(blueprint, car) && car.canManage(player)).stream()
                .max(Comparator.comparingInt(car -> of(blueprint, car, List.of()).fitted())).orElse(null);
    }

    /** Whether what's fitted will do: the same part, made as well or better. */
    private static boolean satisfies(@Nullable Fitted fitted, Fitted wanted) {
        return fitted != null && fitted.part().listed().equals(wanted.part().listed()) && fitted.grade().ordinal() >= wanted.grade().ordinal();
    }

    /** The same, with what's still to be made at the top. */
    public ShoppingList unfinishedFirst() {
        return new ShoppingList(lines.stream().sorted(Comparator.comparing(line -> line.missing() == 0)).toList());
    }

    public int needed() {
        return lines.stream().mapToInt(Line::needed).sum();
    }

    public int fitted() {
        return lines.stream().mapToInt(Line::fitted).sum();
    }

    public int missing() {
        return lines.stream().mapToInt(Line::missing).sum();
    }

    /** What the Parts Bench takes to make everything that's still missing, all told: the most of anything first. */
    public List<SizedIngredient> materials(List<RecipeHolder<PartRecipe>> recipes) {
        List<SizedIngredient> out = new ArrayList<>();
        for (Line line : lines) {
            if (line.design != null && line.missing() > 0) { // (cut out of tube on a Frame Table)
                out.add(new SizedIngredient(Ingredient.of(FrameTableBlockEntity.tube(line.design.metal)), FrameKind.of(line.design).test().tubing));
                continue;
            }
            if (line.own != null && line.missing() > 0) {
                out.add(new SizedIngredient(Ingredient.of(FrameTableBlockEntity.tube(line.own.metal)), TrailerFrame.of(line.own).test().tubing));
                continue;
            }
            int index = line.missing() == 0 ? -1 : line.recipeIndex(recipes);
            if (index < 0) {
                continue;
            }
            PartRecipe recipe = recipes.get(index).value();
            int times = Math.ceilDiv(line.missing(), Math.max(1, recipe.result(line.grade).getCount()));
            for (SizedIngredient material : recipe.materials(line.grade)) {
                int at = 0;
                while (at < out.size() && !Objects.equals(out.get(at).ingredient(), material.ingredient())) {
                    at++;
                }
                int count = material.count() * times;
                if (at == out.size()) {
                    out.add(new SizedIngredient(material.ingredient(), count));
                } else {
                    out.set(at, new SizedIngredient(material.ingredient(), out.get(at).count() + count));
                }
            }
        }
        out.sort(Comparator.comparingInt(SizedIngredient::count).reversed());
        return out;
    }
}
