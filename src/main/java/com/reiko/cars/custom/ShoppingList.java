package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
     * @param grade the least it's to be made to: a better one will do
     */
    public record Line(@Nullable CustomPart part, CarType frame, Grade grade, int needed, int fitted, int carried) {
        /** How many are neither on the car nor in the player's pockets. */
        public int missing() {
            return Math.max(0, needed - fitted - carried);
        }

        public PartKind.Group group() {
            return part == null ? PartKind.Group.FRAMES : part.group();
        }

        public ItemStack stack() {
            return part == null ? new ItemStack(ModItems.car(frame)) : CustomPartItem.withGrade(CustomPartItem.fresh(part), grade);
        }

        public Component name() {
            return stack().getHoverName();
        }

        /** Which of {@code recipes} makes it, or -1 if a data pack's taken that away. */
        public int recipeIndex(List<RecipeHolder<PartRecipe>> recipes) {
            for (int i = 0; i < recipes.size(); i++) {
                ItemStack made = recipes.get(i).value().result(Grade.STOCK);
                if (part == null ? made.is(ModItems.car(frame)) : CustomPartItem.of(made) == part) {
                    return i;
                }
            }
            return -1;
        }
    }

    /**
     * What {@code blueprint} takes.
     *
     * @param on      a car that's being built to it, or null
     * @param carried what the player has on them
     */
    public static ShoppingList of(Blueprint blueprint, @Nullable CustomCar on, List<ItemStack> carried) {
        boolean started = on != null && on.carType() == blueprint.frame();
        List<Line> lines = new ArrayList<>();
        lines.add(new Line(null, blueprint.frame(), Grade.STOCK, 1, started ? 1 : 0, started ? 0
                : (int) carried.stream().filter(stack -> stack.getItem() instanceof CarItem car && car.carType() == blueprint.frame()).count()));
        CarType rear = blueprint.build().work().form().rear();
        if (rear != null) { // it's half of another one
            lines.add(new Line(null, rear, Grade.STOCK, 1, started && on.frame().rearType == rear ? 1 : 0, started && on.frame().rearType == rear ? 0
                    : (int) carried.stream().filter(stack -> stack.getItem() instanceof CarItem car && car.carType() == rear).count()));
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
            return Stream.of(com.reiko.cars.wheels.Mounting.rim(stack), com.reiko.cars.wheels.Mounting.tireOf(stack));
        }
        return part == null || !part.takesParts() ? Stream.of(stack)
                : Stream.concat(Stream.of(stack), CustomPartItem.fitted(stack, 0).inside().fitted().stream().map(CustomPartItem::stack));
    }

    /** The car near {@code player} that they're building to {@code blueprint}: of theirs or nobody's on its frame, the one that's furthest along. Or null. */
    @Nullable
    public static CustomCar carFor(Blueprint blueprint, Player player) {
        return player.level().getEntitiesOfClass(CustomCar.class, player.getBoundingBox().inflate(NEARBY),
                car -> car.carType() == blueprint.frame() && car.canManage(player)).stream()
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
