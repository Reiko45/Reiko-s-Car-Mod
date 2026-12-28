package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Building a custom car by hand: putting parts on it, tightening their bolts with a wrench, taking them off and painting them.
 * The rules about what goes where are here for both sides; what changes the car runs on the server.
 */
public final class Assembly {
    private Assembly() {
    }

    // ---- the rules ----

    /** Why {@code part} can't go in {@code slot} of {@code build} as it stands, or null if it can. */
    @Nullable
    public static Component refusal(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        if (slot.kind != part.kind() || !frame.has(slot)) {
            return Component.translatable("custom.reikocars.no_place", part.displayName());
        }
        if (build.has(slot)) {
            return Component.translatable("custom.reikocars.taken", frame.slotName(slot), build.part(slot).displayName());
        }
        for (PartSlot need : slot.needs()) {
            if (!build.has(need)) {
                return Component.translatable("custom.reikocars.needs_first", frame.slotName(need));
            }
        }
        PartSlot way = inTheWay(frame, build, slot);
        if (way != null) {
            return Component.translatable("custom.reikocars.in_the_way", frame.slotName(way));
        }
        switch (slot) {
            case ENGINE -> {
                if (part.stat("size") > frame.bay) {
                    return Component.translatable("custom.reikocars.too_big", (int) part.stat("size"), frame.bay);
                }
            }
            case BOOST, INTAKE, IGNITION, EXHAUST, ALTERNATOR -> {
                if (build.part(PartSlot.ENGINE).stat("fuel") == 2.0F) {
                    return Component.translatable("custom.reikocars.not_electric", part.displayName());
                }
            }
            case ROOF -> {
                if (build.part(PartSlot.WINDSHIELD).isLowWindshield() && !part.isOpenRoof()) {
                    return Component.translatable("custom.reikocars.low_windshield");
                }
            }
            case ROOF_EXTRA -> {
                if (!build.isCovered()) {
                    return Component.translatable("custom.reikocars.no_roof");
                }
            }
            case HOOD -> {
                float over = tooTall(frame, build, part);
                if (over > 0.0F) {
                    return Component.translatable("custom.reikocars.wont_clear", part.displayName());
                }
            }
            default -> {
            }
        }
        return null;
    }

    /** What has to come off before {@code slot} can be reached, or null. An engine behind the seats isn't under the hood. */
    @Nullable
    private static PartSlot inTheWay(FrameKind frame, Build build, PartSlot slot) {
        for (PartSlot way : slot.blockedBy()) {
            if (build.has(way) && !(way == PartSlot.HOOD && (frame.rearEngine || build.has(PartSlot.HOOD, "hood_cutout")))) {
                return way;
            }
        }
        return null;
    }

    /** How far (in pixels) the engine and what's on top of it stick up through {@code hood}; 0 or less if it shuts. */
    static float tooTall(FrameKind frame, Build build, CustomPart hood) {
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (engine == null || frame.rearEngine) {
            return 0.0F;
        }
        FrameKind.Place at = frame.places("engine").getFirst();
        CustomPart intake = build.part(PartSlot.INTAKE);
        float top = at.y() + FrameKind.engine(engine).top() + (build.has(PartSlot.BOOST, "supercharger_roots") ? 3.2F : 0.0F)
                + (intake == null ? 0.0F : intake.stat("high"));
        return top - (frame.hoodAt(at.z()) - 0.4F + hood.stat("room"));
    }

    /** Why what's in {@code slot} can't come off, or null if it can. */
    @Nullable
    public static Component stuck(FrameKind frame, Build build, PartSlot slot) {
        for (PartSlot other : slot.holds()) {
            if (build.has(other)) {
                return Component.translatable("custom.reikocars.take_off_first", frame.slotName(other));
            }
        }
        PartSlot way = inTheWay(frame, build, slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", frame.slotName(way));
    }

    /**
     * Which slot {@code part} goes in, for someone at {@code from} looking along {@code way} (in the model's pixels): of the ones
     * it can go in, the nearest to where they're looking, and to them; if it can't go in any, an empty one, or any, to say why not.
     */
    @Nullable
    public static PartSlot slotFor(Layout layout, CustomPart part, Vec3 from, Vec3 way) {
        PartSlot best = null;
        double bestScore = Double.MAX_VALUE;
        for (PartSlot slot : PartSlot.of(part.kind())) {
            float[] middle = layout.middle(slot, part);
            if (!layout.frame.has(slot)) {
                continue;
            }
            double score = 0.0;
            if (middle != null) {
                Vec3 to = new Vec3(middle[0], middle[1], middle[2]).subtract(from);
                double along = Math.max(0.0, to.dot(way));
                score = to.distanceTo(way.scale(along)) + 0.25 * along;
            }
            score += (layout.build.has(slot) ? 2000.0 : refusal(layout.frame, layout.build, slot, part) != null ? 1000.0 : 0.0);
            if (score < bestScore) {
                bestScore = score;
                best = slot;
            }
        }
        return best;
    }

    // ---- doing it, on the server ----

    /** Does what a player's client says they did (one of {@link CustomCarActionPayload}'s actions) to {@code slot}, or to the frame. */
    public static void act(Player player, CustomCar car, int action, @Nullable PartSlot slot) {
        double reach = player.blockInteractionRange() + car.carType().length / 2.0 + 1.5;
        if (car.isRemoved() || player.distanceToSqr(car) > reach * reach) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        switch (action) {
            case CustomCarActionPayload.FIT -> {
                if (slot != null) {
                    fit(player, car, held, slot);
                }
            }
            case CustomCarActionPayload.TIGHTEN -> {
                if (slot != null && WrenchItem.isWrench(held)) {
                    tighten(player, car, slot);
                }
            }
            case CustomCarActionPayload.LOOSEN -> {
                if (slot != null && WrenchItem.isWrench(held)) {
                    loosen(player, car, slot);
                }
            }
            case CustomCarActionPayload.PAINT -> paint(player, car, held, slot, false);
            case CustomCarActionPayload.PAINT_ALL -> paint(player, car, held, null, true);
            case CustomCarActionPayload.BRUSH -> brush(player, car, held, slot);
            default -> {
            }
        }
    }

    /** Whether {@code player} may work on {@code car} right now; tells them why not. */
    private static boolean mayWork(Player player, CustomCar car) {
        Component no = !car.canManage(player) ? Component.translatable("car.reikocars.not_yours", car.ownerName())
                : car.isMoving() || car.isPassenger() ? Component.translatable("custom.reikocars.moving") : null;
        if (no != null) {
            say(player, no);
        }
        return no == null;
    }

    /** Whoever first puts some work into a wreck has it for their own (stripping it doesn't count). */
    private static void claim(Player player, CustomCar car) {
        if (car.owner() == null && car.past() == Past.WRECK) {
            car.setOwner(player);
            player.displayClientMessage(Component.translatable("custom.reikocars.claimed", car.kindName()), false);
        }
    }

    private static void say(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    private static void sound(CustomCar car, PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Puts the part in {@code held} on the car, using it up: finger tight, or done up tight in creative. */
    public static boolean fit(Player player, CustomCar car, ItemStack held, PartSlot slot) {
        CustomPart part = CustomPartItem.of(held);
        if (part == null || !mayWork(player, car)) {
            return false;
        }
        Component no = refusal(car.frame(), car.build(), slot, part);
        if (no != null) {
            say(player, no);
            return false;
        }
        claim(player, car);
        boolean creative = player.hasInfiniteMaterials();
        Fitted fitted = CustomPartItem.fitted(held, creative ? part.kind().bolts : 0);
        car.setBuild(car.build().with(slot, fitted));
        settle(car, slot, held);
        held.consume(1, player);
        sound(car, slot, SoundEvents.ARMOR_EQUIP_IRON.value(), 0.8F, 0.9F);
        if (!creative && part.kind().bolts > 0) {
            say(player, Component.translatable("custom.reikocars.fitted", part.displayName(), part.kind().bolts));
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer builder) {
            com.reiko.cars.advancement.CarAdvancements.award(builder, "first_part");
        }
        return true;
    }

    /** Brings what a part has in it (its wear, a tank's fuel, a battery's charge) to the car it's gone on. */
    private static void settle(CustomCar car, PartSlot slot, ItemStack stack) {
        float worn = stack.getOrDefault(ModDataComponents.PART_CONDITION.get(), 1.0F);
        CarCondition condition = car.condition();
        switch (slot.kind) {
            case ENGINE -> {
                condition = condition.with(Part.ENGINE, worn);
                if (worn >= 1.0F) {
                    condition = condition.with(Part.OIL, 1.0F);
                }
            }
            case TIRE -> condition = condition.with(Part.TIRES, share(car, PartSlot.TIRES, condition.tires(), worn));
            case BRAKE -> condition = condition.with(Part.BRAKES, share(car, PartSlot.BRAKES, condition.brakes(), worn));
            case TANK -> car.setFuel(stack.getOrDefault(ModDataComponents.FUEL.get(), 0.0));
            case BATTERY -> car.setCharge(stack.getOrDefault(ModDataComponents.CHARGE.get(), 1.0F));
            case NITROUS -> car.setNitrous(stack.getOrDefault(ModDataComponents.NITROUS.get(), 1.0F));
            // New glass and new lamps: nothing's cracked in them yet.
            case WINDSHIELD -> condition = condition.withDamage(condition.damage().withWindow(CarDamage.WINDSHIELD, CarDamage.WHOLE));
            case REAR -> condition = condition.withDamage(condition.damage().withWindow(CarDamage.BACK_WINDOW, CarDamage.WHOLE));
            case DOOR -> condition = condition.withDamage(condition.damage().withWindow(
                    slot == PartSlot.DOOR_FL || slot == PartSlot.DOOR_RL ? CarDamage.LEFT_WINDOW : CarDamage.RIGHT_WINDOW, CarDamage.WHOLE));
            case HEADLIGHTS -> condition = condition.withDamage(condition.damage().withLight(CarDamage.FRONT_LEFT, false)
                    .withLight(CarDamage.FRONT_RIGHT, false));
            case TAILLIGHTS -> condition = condition.withDamage(condition.damage().withLight(CarDamage.REAR_LEFT, false)
                    .withLight(CarDamage.REAR_RIGHT, false));
            default -> {
            }
        }
        car.setCondition(condition);
    }

    /** How worn a set is, with one more on it that's {@code worn}. */
    private static float share(CustomCar car, List<PartSlot> set, float before, float worn) {
        int on = (int) set.stream().filter(car.build()::has).count();
        return (before * (on - 1) + worn) / Math.max(1, on);
    }

    /** What's in {@code slot} as an item, with its wear and whatever's in it. */
    static ItemStack asItem(CustomCar car, PartSlot slot) {
        ItemStack stack = CustomPartItem.stack(car.build().get(slot));
        CarCondition condition = car.condition();
        float worn = switch (slot.kind) {
            case ENGINE -> condition.engine();
            case TIRE -> condition.tires();
            case BRAKE -> condition.brakes();
            default -> 1.0F;
        };
        if (worn < 0.995F) {
            stack.set(ModDataComponents.PART_CONDITION.get(), Math.round(worn * 100.0F) / 100.0F);
        }
        switch (slot.kind) {
            case TANK -> {
                if (car.fuel() >= 1.0) {
                    stack.set(ModDataComponents.FUEL.get(), car.fuel());
                }
            }
            case BATTERY -> {
                if (car.charge() < 0.995F) {
                    stack.set(ModDataComponents.CHARGE.get(), car.charge());
                }
            }
            case NITROUS -> {
                if (car.nitrous() < 0.995F) {
                    stack.set(ModDataComponents.NITROUS.get(), car.nitrous());
                }
            }
            default -> {
            }
        }
        return stack;
    }

    /** Turns one of {@code slot}'s bolts. */
    public static boolean tighten(Player player, CustomCar car, PartSlot slot) {
        Fitted fitted = car.build().get(slot);
        if (fitted == null || fitted.isTight() || !mayWork(player, car)) {
            return false;
        }
        claim(player, car);
        Fitted turned = fitted.withBolts(player.hasInfiniteMaterials() ? slot.kind.bolts : fitted.bolts() + 1);
        car.setBuild(car.build().with(slot, turned));
        sound(car, slot, SoundEvents.CHAIN_STEP, 0.9F, 1.3F + 0.08F * turned.bolts());
        if (turned.isTight()) {
            sound(car, slot, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 0.7F, 1.5F);
            if (car.stats().canRun() && player instanceof net.minecraft.server.level.ServerPlayer builder) {
                switch (car.past()) {
                    case NEW -> com.reiko.cars.advancement.CarAdvancements.award(builder, "built_by_hand");
                    case RESTORED -> com.reiko.cars.advancement.CarAdvancements.reach(builder, "restored_points", car.stats().score);
                    default -> { // somebody else built a wreck
                    }
                }
                com.reiko.cars.advancement.CarAdvancements.reach(builder, "class_points", car.stats().score);
                if (car.stats().letter().equals("F")) {
                    com.reiko.cars.advancement.CarAdvancements.award(builder, "rust_bucket");
                }
                say(player, Component.translatable("custom.reikocars.ready"));
            }
        }
        return true;
    }

    /** Undoes one of {@code slot}'s bolts; with none left to undo, takes the part off. */
    public static boolean loosen(Player player, CustomCar car, PartSlot slot) {
        Fitted fitted = car.build().get(slot);
        if (fitted == null || !mayWork(player, car)) {
            return false;
        }
        Component no = slot == PartSlot.SEATS && car.isVehicle() ? Component.translatable("custom.reikocars.everyone_out") : stuck(car.frame(), car.build(), slot);
        if (no != null) {
            say(player, no);
            return false;
        }
        if (fitted.bolts() > 0 && !player.hasInfiniteMaterials()) {
            if (car.getRandom().nextFloat() < Rust.seized(fitted.rust())) {
                sound(car, slot, SoundEvents.CHAIN_HIT, 0.9F, 0.5F);
                say(player, Component.translatable("custom.reikocars.seized"));
                return true;
            }
            car.setBuild(car.build().with(slot, fitted.withBolts(fitted.bolts() - 1)));
            sound(car, slot, SoundEvents.CHAIN_STEP, 0.9F, 1.0F + 0.08F * fitted.bolts());
            return true;
        }
        if (car.past() == Past.WRECK && player instanceof net.minecraft.server.level.ServerPlayer picker) {
            com.reiko.cars.advancement.CarAdvancements.award(picker, "strip");
        }
        boolean crumbled = fitted.part().kind().isMetal() && !player.hasInfiniteMaterials() && car.getRandom().nextFloat() < Rust.crumbles(fitted.rust());
        for (ItemStack stack : takeOff(car, slot)) {
            if (crumbled && CustomPartItem.of(stack) == fitted.part()) {
                stack = new ItemStack(com.reiko.cars.registry.ModItems.SCRAP_METAL.get());
                say(player, Component.translatable("custom.reikocars.crumbled", fitted.part().displayName()));
                sound(car, slot, SoundEvents.ITEM_BREAK, 0.8F, 0.7F);
            }
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        car.level().playSound(null, car.getX(), car.getY() + 0.6, car.getZ(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8F, 0.7F);
        return true;
    }

    /** Takes what's in {@code slot} off the car, and a rim's tire with it, for something else to do with. */
    static List<ItemStack> takeOff(CustomCar car, PartSlot slot) {
        List<ItemStack> out = new ArrayList<>();
        if (slot.kind == PartKind.RIM && car.build().has(PartSlot.TIRES.get(slot.corner()))) {
            out.addAll(takeOff(car, PartSlot.TIRES.get(slot.corner())));
        }
        out.add(asItem(car, slot));
        car.setBuild(car.build().without(slot));
        // What's left of a set is what it was; with none left, there's nothing worn.
        CarCondition condition = car.condition();
        if (slot == PartSlot.ENGINE) {
            condition = condition.with(Part.ENGINE, 1.0F).with(Part.OIL, 1.0F);
            car.setHeat(CustomCar.COLD);
        } else if (slot.kind == PartKind.TIRE && PartSlot.TIRES.stream().noneMatch(car.build()::has)) {
            condition = condition.with(Part.TIRES, 1.0F);
        } else if (slot.kind == PartKind.BRAKE && PartSlot.BRAKES.stream().noneMatch(car.build()::has)) {
            condition = condition.with(Part.BRAKES, 1.0F);
        }
        car.setCondition(condition);
        return out;
    }

    /** {@code slot}'s part comes off the car on the road, and anything on it with it: bounced away as items. */
    static void fallOff(CustomCar car, PartSlot slot) {
        Vec3 at = car.partPosition(slot);
        for (PartSlot other : slot.holds()) {
            if (car.build().has(other)) {
                fallOff(car, other);
            }
        }
        for (ItemStack stack : takeOff(car, slot)) {
            ItemEntity item = new ItemEntity(car.level(), at.x, at.y + 0.2, at.z, stack);
            Vec3 way = car.forward().scale(car.roadSpeed() * 0.4).add(at.subtract(car.position()).multiply(0.12, 0.0, 0.12));
            item.setDeltaMovement(way.x, 0.25, way.z);
            item.setPickUpDelay(20);
            car.level().addFreshEntity(item);
        }
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.7F, 1.4F);
    }

    /** Paints {@code slot}'s part (the frame, if it's null), or {@code all} of the car, with the dye in {@code held}. */
    public static boolean paint(Player player, CustomCar car, ItemStack held, @Nullable PartSlot slot, boolean all) {
        if (!(held.getItem() instanceof DyeItem dye) || !mayWork(player, car)) {
            return false;
        }
        int color = dye.getDyeColor().getTextureDiffuseColor() & 0xFFFFFF;
        Build before = car.build();
        Build after = before;
        if (all) {
            after = before.painted(color);
        } else if (slot != null) {
            Fitted fitted = before.get(slot);
            if (fitted == null || !takesPaint(car.layout(), slot)) {
                say(player, Component.translatable("custom.reikocars.no_paint"));
                return false;
            }
            if (fitted.rust() > Rust.CLEAN) {
                say(player, Component.translatable("custom.reikocars.paint_flakes"));
                return false;
            }
            after = before.with(slot, fitted.withColor(color));
        }
        boolean frame = slot == null && car.frameRust() == Rust.CLEAN;
        if (after.equals(before) && (!frame || car.color() == color)) {
            if (slot == null && car.rustLeft() > 0) {
                say(player, Component.translatable("custom.reikocars.paint_flakes"));
            }
            return false; // it's that color already
        }
        claim(player, car);
        car.setBuild(after);
        if (frame) {
            car.setColor(color);
        }
        held.consume(1, player);
        car.level().playSound(null, car.getX(), car.getY() + 0.6, car.getZ(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    /** One stroke of the wire brush in {@code held} on what's in {@code slot}, or on the frame if that's null. */
    public static boolean brush(Player player, CustomCar car, ItemStack held, @Nullable PartSlot slot) {
        if (!(held.getItem() instanceof WireBrushItem) || car.rust(slot) == Rust.CLEAN || !mayWork(player, car)) {
            return false;
        }
        Component no = hidden(car.frame(), car.build(), slot);
        if (no != null) {
            say(player, no);
            return false;
        }
        claim(player, car);
        Vec3 at = slot == null ? car.position().add(0.0, 0.4, 0.0) : car.partPosition(slot);
        boolean metal = slot == null || slot.kind.isMetal();
        boolean came = car.brush(slot, player.hasInfiniteMaterials());
        car.level().playSound(null, at.x, at.y, at.z, metal ? SoundEvents.BRUSH_GRAVEL : SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.9F,
                metal ? 1.5F : 1.1F);
        if (car.level() instanceof net.minecraft.server.level.ServerLevel level) {
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(0.55F, 0.3F, 0.16F), 0.8F), at.x, at.y + 0.1, at.z,
                    came ? 14 : 5, 0.25, 0.15, 0.25, 0.0);
        }
        held.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        if (came && car.rust(slot) == Rust.CLEAN) {
            car.level().playSound(null, at.x, at.y, at.z, SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.8F, 1.5F);
            if (car.rustLeft() == 0) {
                say(player, Component.translatable("custom.reikocars.no_rust_left"));
            }
        }
        return true;
    }

    /** Why a brush can't get at what's in {@code slot}, or null if it can. */
    @Nullable
    public static Component hidden(FrameKind frame, Build build, @Nullable PartSlot slot) {
        PartSlot way = slot == null ? null : inTheWay(frame, build, slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", way.displayName());
    }

    /** Whether any of what's in {@code slot} is painted, rather than bare metal, chrome or glass. */
    public static boolean takesPaint(Layout layout, PartSlot slot) {
        return layout.pieces.stream().anyMatch(piece -> piece.slot == slot && piece.mesh.painted);
    }
}
