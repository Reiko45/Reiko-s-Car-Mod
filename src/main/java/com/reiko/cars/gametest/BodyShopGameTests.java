package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.BodyShop.Does;
import com.reiko.cars.bodyshop.BodyShop.Job;
import com.reiko.cars.bodyshop.HandWork;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.PanelWork.Finish;
import com.reiko.cars.bodyshop.PanelWork.Spot;
import com.reiko.cars.bodyshop.Panels;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Taking dents out by hand: where they are on each car, what each tool does to one, how good it comes out, and what that does for the car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class BodyShopGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private BodyShopGameTests() {
    }

    // ---------------------------------------------------------------- help

    private static CarEntity dented(GameTestHelper helper, CarType type, Zone zone, float dent, float body) {
        CarEntity car = vehicle(helper, type, 4.5, 12.0);
        if (car instanceof CustomCar custom) {
            custom.setBuild(Examples.of(type));
        }
        car.setCondition(new CarCondition(1.0F, 1.0F, 1.0F, 1.0F, body, CarDamage.NONE.withDent(zone, dent)));
        return car;
    }

    private static void aim(ServerPlayer player, CarEntity car, int spot) {
        Panels panels = Panels.of(car);
        Vec3 at = BodyShop.inWorld(car, panels, spot);
        Vec3 look = panels.out(spot);
        Vec3 eye = at.add(PartPicker.Spot.of(car).turned(look.x, 0.0, look.z).normalize().scale(1.6)).add(0.0, 0.5, 0.0);
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
    }

    private static String job(ServerPlayer player) {
        Job job = BodyShop.job(player, player.getMainHandItem());
        return job == null ? " (nothing to do)" : " (" + job.spot() + " " + job.does() + ", " + (job.no() == null ? "fine" : job.no().getString()) + ")";
    }

    /** Holds the use key on {@code spot} until {@code done}, looking to and fro if they {@code rub}; whether it did get done. */
    private static boolean hold(ServerPlayer player, CarEntity car, int spot, ItemStack tool, int ticks, boolean rub, BooleanSupplier done) {
        aim(player, car, spot);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        tool.use(player.level(), player, InteractionHand.MAIN_HAND);
        float yaw = player.getYRot();
        for (int i = 0; player.isUsingItem() && i < ticks && !done.getAsBoolean(); i++) {
            player.setYRot(yaw + (rub ? i % 2 == 0 ? 1.6F : -1.6F : 0.0F));
            tool.getItem().onUseTick(player.level(), player, tool, 72000 - i);
        }
        player.stopUsingItem();
        return done.getAsBoolean();
    }

    /** Hits {@code spot} just hard enough to leave the metal {@code left} in. */
    private static void hammer(ServerPlayer player, CarEntity car, int spot, float left, ItemStack hammer) {
        for (int i = 0; i < 4 && BodyShop.spot(car, spot).metal() - left > 0.001F; i++) {
            BodyShop.hit(player, car, spot, powerFor(BodyShop.spot(car, spot).metal() - left), hammer);
        }
    }

    private static float powerFor(float depth) {
        return Mth.sqrt(Math.min(BodyShop.HARDEST, depth) / BodyShop.HARDEST);
    }

    private static List<Integer> spots(CarEntity car, Zone zone) {
        List<Integer> out = new ArrayList<>();
        for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
            if (Panels.of(car).has(i) && !BodyShop.spot(car, i).isStraight()) {
                out.add(i);
            }
        }
        return out;
    }

    private static int deepest(CarEntity car, Zone zone) {
        return spots(car, zone).stream().max(java.util.Comparator.comparingDouble(i -> BodyShop.spot(car, i).metal())).orElseThrow();
    }

    // ---------------------------------------------------------------- the tests

    /** Every car that can be dented has places to mend on it, on its bodywork, and the worst of them is as deep as the crash made it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyCarHasSpotsToMend(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (CarType type : CarType.values()) {
            CarEntity car = vehicle(helper, type, 4.0, 4.0);
            if (car instanceof CustomCar custom) {
                custom.setBuild(Examples.of(type));
            }
            Panels panels = Panels.of(car);
            check(helper, panels != null || type.isLittle() || type.isMachine() || type == CarType.ROAD_PAVER, type.id() + " has panels");
            if (panels == null) {
                car.discard();
                continue;
            }
            for (Zone zone : Zone.values()) {
                int found = 0;
                for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                    float[] at = panels.has(i) ? panels.at(i) : null;
                    found += at == null ? 0 : 1;
                    if (at != null && (Math.abs(at[2]) > car.length() * 8.0F + 6.0F || Math.abs(at[0]) > 34.0F || at[1] < 1.0F || at[1] > 60.0F)) {
                        wrong.add(type.id() + " " + i + " is at " + at[0] + ", " + at[1] + ", " + at[2]);
                    }
                }
                // (An ambulance and a flatbed have nothing painted at the back, and a trike or a buggy hasn't much of anything.)
                if (found == 0 && zone != Zone.REAR && type != CarType.BUGGY_FRAME) {
                    wrong.add(type.id() + " has nothing on its " + zone);
                }
                for (float dent : new float[] {0.15F, 0.5F, 1.0F}) {
                    CarDamage damage = CarDamage.NONE.withDent(zone, dent);
                    float worst = 0.0F;
                    for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                        worst = Math.max(worst, PanelWork.at(damage, i, BodyShop.seed(car)).metal());
                    }
                    check(helper, Math.abs(worst - dent) < 1.0E-3F, type.id() + "'s " + zone + " is " + worst + " deep and not " + dent);
                    check(helper, Math.abs(damage.work().opened(zone, dent, BodyShop.seed(car)).worst(zone) - dent) < 1.0E-3F, "and still is once it's worked on");
                }
            }
            car.discard();
        }
        check(helper, wrong.isEmpty(), wrong.size() + " wrong: " + wrong.subList(0, Math.min(8, wrong.size())));
        helper.succeed();
    }

    /** What's been done is kept in a save and sent to players. */
    @GameTest(template = EMPTY)
    public static void bodyworkIsKept(GameTestHelper helper) {
        CarEntity car = vehicle(helper, CarType.SEDAN, 4.0, 4.0);
        PanelWork work = PanelWork.NONE.opened(Zone.LEFT, 0.5F, 7L).opened(Zone.REAR, 0.2F, 7L).with(PanelWork.first(Zone.LEFT) + 3, new Spot(-0.031F, 0.0F, 0.4F, Coat.BARE, 5))
                .with(PanelWork.first(Zone.REAR), new Spot(0.12F, 0.11F, 1.0F, Coat.PAINTED, 9)).wetUntil(123_456L);
        CarDamage damage = CarDamage.NONE.withDent(Zone.LEFT, 0.5F).withDent(Zone.REAR, 0.2F).withWork(Zone.LEFT, 0.5F, work).withWork(Zone.REAR, 0.2F, work);
        for (CarDamage each : List.of(damage, CarDamage.NONE, CarDamage.NONE.withDent(Zone.FRONT, 0.4F))) {
            var saved = CarDamage.CODEC.encodeStart(NbtOps.INSTANCE, each).getOrThrow();
            check(helper, CarDamage.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(each), "saved: " + saved);
            ByteBuf buffer = Unpooled.buffer();
            CarDamage.STREAM_CODEC.encode(buffer, each);
            check(helper, CarDamage.STREAM_CODEC.decode(buffer).equals(each) && !buffer.isReadable(), "sent: " + each);
        }
        car.setCondition(CarCondition.NEW.with(Part.BODY, 0.6F).withDamage(damage));
        CarEntity again = vehicle(helper, CarType.SEDAN, 4.0, 4.0);
        again.load(car.saveWithoutId(new CompoundTag()));
        check(helper, again.condition().damage().equals(damage), "loaded: " + again.condition().damage());
        Spot spot = again.condition().damage().work().get(PanelWork.first(Zone.LEFT) + 3);
        check(helper, Math.abs(spot.metal() + 0.031F) < 1.0E-4F && spot.blows() == 5 && spot.coat() == Coat.BARE, "a high spot stays high: " + spot);
        helper.succeed();
    }

    /** How hard it's hit is what counts: just right and it's flat, too hard and it stands out, too often and it's stretched. */
    @GameTest(template = YARD)
    public static void aHammerTakesAGoodHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarEntity car = dented(helper, CarType.SEDAN, Zone.LEFT, 0.3F, 0.7F);
            ItemStack hammer = ModItems.BODY_HAMMER.get().getDefaultInstance();
            int spot = deepest(car, Zone.LEFT);
            aim(player, car, spot);
            player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
            Job job = BodyShop.job(player, hammer);
            check(helper, job != null && job.can() && job.spot() == spot && job.does() == Does.HAMMER, "they're pointing at it, " + spot + ":" + job(player));
            float beside = BodyShop.spot(car, spot % 2 == 0 ? spot + 1 : spot - 1).metal();

            // Swung back by hand, as far as they say; but not without swinging it, or from across the street.
            check(helper, !HandWork.strike(player, car, spot, 0.5F), "not before it's been swung");
            hold(player, car, spot, hammer, 8, false, () -> false);
            check(helper, HandWork.strike(player, car, spot, powerFor(0.1F)), "a blow");
            check(helper, !HandWork.strike(player, car, spot, 0.5F), "not two at once");
            check(helper, Math.abs(BodyShop.spot(car, spot).metal() - 0.2F) < 2.0E-3F && hammer.getDamageValue() == 1, "a third of the way: " + BodyShop.spot(car, spot));
            check(helper, BodyShop.spot(car, spot % 2 == 0 ? spot + 1 : spot - 1).metal() <= beside, "the metal beside it comes too");
            float body = car.condition().body();
            check(helper, body > 0.7F, "and the car's better for it: " + body);
            BodyShop.hit(player, car, spot, powerFor(0.2F), hammer);
            Spot flat = BodyShop.spot(car, spot);
            check(helper, Math.abs(flat.metal()) < 2.0E-3F && flat.coat() == Coat.BARE && earned(player, "dead_flat"), "dead flat: " + flat);
            check(helper, car.condition().body() > body, "better still");
            check(helper, !BodyShop.hit(player, car, spot, 0.5F, hammer), "there's nothing more to hit");

            // Too hard, and back again.
            int other = deepest(car, Zone.LEFT);
            float in = BodyShop.spot(car, other).metal();
            BodyShop.hit(player, car, other, 1.0F, hammer);
            check(helper, Math.abs(BodyShop.spot(car, other).metal() - (in - BodyShop.HARDEST)) < 2.0E-3F, "out past flat: " + BodyShop.spot(car, other));
            BodyShop.hit(player, car, other, powerFor(BodyShop.HARDEST - in - 0.02F), hammer);
            check(helper, Math.abs(BodyShop.spot(car, other).metal() + 0.02F) < 2.0E-3F, "tapped back in: " + BodyShop.spot(car, other));
            for (int i = 0; i < 9; i++) {
                BodyShop.hit(player, car, other, 0.35F, hammer);
            }
            check(helper, BodyShop.spot(car, other).isStretched() && Math.abs(BodyShop.spot(car, other).metal()) > 0.03F, "hit too often: " + BodyShop.spot(car, other));
            car.discard();
            leave(helper, player);
            helper.succeed();
        });
    }

    /** The whole job, done well: hammered, filled, left to set, sanded and painted, and the car's as good as new. */
    @GameTest(template = YARD, timeoutTicks = 320)
    public static void aSideMendedByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CarEntity car = dented(helper, CarType.SEDAN, Zone.RIGHT, 0.35F, 0.8F);
        ItemStack filler = ModItems.BODY_FILLER.get().getDefaultInstance();
        ItemStack block = ModItems.SANDING_BLOCK.get().getDefaultInstance();
        ItemStack paint = ModItems.TOUCH_UP_PAINT.get().getDefaultInstance();
        List<Integer> spots = spots(car, Zone.RIGHT);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            check(helper, spots.size() >= 3, "spots: " + spots);
            for (int spot : spots) {
                hammer(player, car, spot, 0.05F, ModItems.BODY_HAMMER.get().getDefaultInstance());
                check(helper, hold(player, car, spot, filler, 60, false, () -> BodyShop.spot(car, spot).level() > 0.004F), "filled " + spot + ": " + BodyShop.spot(car, spot) + job(player));
                check(helper, !hold(player, car, spot, block, 5, true, () -> BodyShop.spot(car, spot).smooth() > 0.0F), "it has to set first");
            }
            check(helper, filler.getDamageValue() > 0, "that takes filler: " + filler.getDamageValue());
        });
        helper.runAfterDelay(215, () -> run(helper, () -> leave(helper, player), () -> {
            for (int spot : spots) {
                check(helper, hold(player, car, spot, block, 90, true, () -> BodyShop.spot(car, spot).smooth() >= 0.99F && BodyShop.spot(car, spot).level() < 0.01F),
                        "sanded " + spot + ": " + BodyShop.spot(car, spot) + job(player));
                Finish finish = BodyShop.spot(car, spot).finish();
                check(helper, finish == Finish.FLAWLESS, spot + " would be " + finish);
                hold(player, car, spot, paint, 21, false, () -> !car.condition().damage().work().isOpen(Zone.RIGHT) || BodyShop.spot(car, spot).coat() == Coat.PAINTED);
                check(helper, !car.condition().damage().work().isOpen(Zone.RIGHT) || BodyShop.spot(car, spot).coat() == Coat.PAINTED, "painted " + spot + ": " + BodyShop.spot(car, spot) + job(player));
            }
            check(helper, car.condition().damage().isNone() && car.condition().body() == 1.0F, "as good as new: " + car.condition());
            check(helper, paint.getDamageValue() == spots.size() && block.getDamageValue() > 0, "a coat a spot: " + paint.getDamageValue());
            check(helper, earned(player, "panel_beater") && earned(player, "show_quality") && !earned(player, "good_from_afar"), "and it counts");
            car.discard();
            leave(helper, player);
            helper.succeed();
        }));
    }

    /** Painted over without any care, a side stays rippled, and the car's body isn't mended; sanded off, it can be done again. */
    @GameTest(template = YARD)
    public static void badWorkShows(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarEntity car = dented(helper, CarType.PICKUP_TRUCK, Zone.FRONT, 0.4F, 0.6F);
            List<Integer> spots = spots(car, Zone.FRONT);
            ItemStack paint = ModItems.TOUCH_UP_PAINT.get().getDefaultInstance();
            check(helper, !hold(player, car, deepest(car, Zone.FRONT), paint, 30, false, () -> car.condition().damage().work().isOpen(Zone.FRONT)), "no painting over a hole");
            for (int spot : spots) {
                hammer(player, car, spot, 0.05F, ModItems.BODY_HAMMER.get().getDefaultInstance());
                hold(player, car, spot, paint, 21, false, () -> BodyShop.spot(car, spot).coat() == Coat.PAINTED);
                check(helper, BodyShop.spot(car, spot).coat() == Coat.PAINTED && BodyShop.spot(car, spot).finish() == Finish.ROUGH, "rough: " + BodyShop.spot(car, spot) + job(player));
            }
            CarDamage damage = car.condition().damage();
            check(helper, damage.work().isOpen(Zone.FRONT) && damage.front() > 0.03F && damage.front() < 0.1F, "it shows: " + damage);
            check(helper, car.condition().body() > 0.8F && car.condition().body() < 0.98F, "it's better, not new: " + car.condition().body());
            check(helper, earned(player, "panel_beater") && earned(player, "good_from_afar") && !earned(player, "show_quality"), "from a distance");
            int spot = spots.getFirst();
            ItemStack block = ModItems.SANDING_BLOCK.get().getDefaultInstance();
            check(helper, hold(player, car, spot, block, 30, true, () -> BodyShop.spot(car, spot).coat() == Coat.BARE), "sanded off again: " + BodyShop.spot(car, spot) + job(player));

            // Sprayed all over, what's bare is covered, as it is.
            check(helper, BodyShop.wantsPaint(car), "a bare patch wants paint");
            BodyShop.paintedOver(car);
            check(helper, !BodyShop.wantsPaint(car) && BodyShop.spot(car, spot).coat() == Coat.PAINTED && car.condition().damage().work().isOpen(Zone.FRONT), "painted over: " + BodyShop.spot(car, spot));

            // Body Panels do all of it at once.
            car.setCondition(car.condition().with(Part.BODY, 1.0F));
            check(helper, car.condition().damage().isNone(), "new panels: " + car.condition().damage());
            car.discard();
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Sanding keeps going only as long as the block does; held still, it digs. */
    @GameTest(template = EMPTY)
    public static void sandingTakesASteadyHand(GameTestHelper helper) {
        Spot proud = new Spot(0.08F, 0.1F, 0.0F, Coat.BARE, 2);
        Spot still = proud;
        Spot moving = proud;
        Spot slow = proud;
        for (int i = 0; i < 40; i++) {
            still = BodyShop.sanded(still, 0.0);
            moving = BodyShop.sanded(moving, 0.08);
            slow = BodyShop.sanded(slow, 0.015);
        }
        check(helper, moving.finish() == Finish.FLAWLESS, "kept moving, it comes out flat and smooth: " + moving);
        check(helper, still.smooth() == 0.0F && still.level() < -0.02F, "held still, it's a hole: " + still);
        check(helper, slow.smooth() < moving.smooth() && slow.smooth() > 0.1F, "going slowly takes longer: " + slow);
        // Thick filler's never good, however flat; and it cracks in the next crash, where a thin skim stays.
        Spot thick = new Spot(0.18F, 0.18F, 1.0F, Coat.PAINTED, 2);
        Spot thin = new Spot(0.03F, 0.03F, 1.0F, Coat.PAINTED, 2);
        check(helper, thick.finish() == Finish.FAIR && thin.finish() == Finish.FLAWLESS, "too thick is only " + thick.finish());
        PanelWork work = PanelWork.NONE.opened(Zone.LEFT, 0.1F, 3L);
        int first = PanelWork.first(Zone.LEFT);
        for (int i = first; i < first + PanelWork.count(Zone.LEFT); i++) {
            work = work.with(i, i % 2 == 0 ? thick : thin);
        }
        PanelWork after = work.afterHit(Zone.LEFT, 0.01F, 5L);
        check(helper, after.get(first).fill() == 0.0F && after.get(first).metal() > 0.15F, "it falls out: " + after.get(first));
        check(helper, after.get(first + 1).fill() > 0.0F && after.get(first + 1).coat() == Coat.PAINTED, "that stays: " + after.get(first + 1));
        helper.succeed();
    }

    /** Whose cars, what cars and when: and with a tool in hand nobody gets in by mistake. */
    @GameTest(template = YARD)
    public static void whatCantBeMendedByHand(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            ItemStack hammer = ModItems.BODY_HAMMER.get().getDefaultInstance();
            CarEntity car = dented(helper, CarType.SEDAN, Zone.LEFT, 0.4F, 0.7F);
            car.setOwner(owner);
            int spot = deepest(car, Zone.LEFT);
            check(helper, BodyShop.job(stranger, car, spot, Does.HAMMER).can(), "anyone can help with one that's open");
            car.setLocked(true);
            check(helper, !BodyShop.job(stranger, car, spot, Does.HAMMER).can() && BodyShop.job(owner, car, spot, Does.HAMMER).can(), "but not one that's locked");
            check(helper, !BodyShop.hit(stranger, car, spot, 0.5F, hammer) && car.condition().damage().work().isNone(), "and it isn't touched");
            car.setLocked(false);
            for (ServerPlayer player : List.of(owner, stranger)) {
                aim(player, car, spot);
                player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
                check(helper, !car.interact(player, InteractionHand.MAIN_HAND).consumesAction() && !car.interact(player, InteractionHand.OFF_HAND).consumesAction() && !player.isPassenger(),
                        "nobody gets in with a hammer");
            }
            check(helper, !BodyShop.job(owner, car, spot, Does.FILL).can() && !BodyShop.job(owner, car, spot, Does.PAINT).can(), "too deep for anything but a hammer");
            car.setCondition(car.condition().withDamage(car.condition().damage().withRoof(0.5F)));
            check(helper, !BodyShop.job(owner, car, spot, Does.HAMMER).can(), "a crushed roof wants panels");
            car.setCondition(CarCondition.NEW);
            check(helper, !BodyShop.job(owner, car, spot, Does.HAMMER).can(), "there's nothing wrong with a new one");
            car.discard();
            CarEntity bike = dented(helper, CarType.SPORT_BIKE, Zone.FRONT, 0.4F, 0.7F);
            check(helper, Panels.of(bike) == null && !BodyShop.job(owner, bike, -1, Does.HAMMER).can(), "nor on a motorcycle");
            leave(helper, owner, stranger);
            helper.succeed();
        });
    }

    /** A custom car's mended the same way, and hit again halfway through, it's only dented where it was hit. */
    @GameTest(template = YARD)
    public static void customCarsAndCrashes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarEntity car = dented(helper, CarType.MIDSIZE_FRAME, Zone.LEFT, 0.3F, 0.7F);
            car.setOwner(player);
            int spot = deepest(car, Zone.LEFT);
            aim(player, car, spot);
            ItemStack hammer = ModItems.BODY_HAMMER.get().getDefaultInstance();
            player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
            Job job = BodyShop.job(player, hammer);
            check(helper, job != null && job.can() && job.spot() == spot, "pointing at " + spot + job(player));
            for (int i : spots(car, Zone.LEFT)) {
                hammer(player, car, i, 0.0F, hammer);
            }
            check(helper, car.condition().damage().left() < 0.02F, "all flat: " + car.condition().damage());
            float body = car.condition().body();
            check(helper, body > 0.9F, "nearly there: " + body);
            car.crash(0.5, Mth.HALF_PI);
            CarDamage after = car.condition().damage();
            check(helper, after.work().isOpen(Zone.LEFT) && after.left() > 0.05F && car.condition().body() < body, "dented again: " + after);
            check(helper, spots(car, Zone.LEFT).stream().anyMatch(i -> BodyShop.spot(car, i).metal() < after.left() * 0.6F), "but not all over: " + after);
            car.discard();
            leave(helper, player);
            helper.succeed();
        });
    }
}
