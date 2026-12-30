package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.care.Care;
import com.reiko.cars.care.Care.Product;
import com.reiko.cars.care.Detailing;
import com.reiko.cars.care.Detailing.Does;
import com.reiko.cars.care.Detailing.Job;
import com.reiko.cars.care.Skin;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wash.Dirt;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.ToDoubleFunction;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Clay, polish, wax and ceramic coating: where the paint is on each car, what each does to it by hand, and what a cared-for car's like to live with. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CareGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private CareGameTests() {
    }

    // ---------------------------------------------------------------- help

    /** A clean {@code type} in the yard, with a roof over it: nothing sticks to a wet car. */
    private static CarEntity clean(GameTestHelper helper, CarType type) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 7, 4, 9, 7, 20)) {
            helper.setBlock(pos, Blocks.STONE);
        }
        CarEntity car = vehicle(helper, type, 4.5, 12.0);
        if (car instanceof CustomCar custom) {
            custom.setBuild(Examples.of(type));
        }
        car.setDirt(0.0F);
        return car;
    }

    private static void aim(ServerPlayer player, CarEntity car, int patch) {
        Skin skin = Skin.of(car);
        PartPicker.Spot spot = PartPicker.Spot.of(car);
        Vec3 at = spot.toWorld(skin.at(patch));
        Vec3 out = skin.out(patch);
        Vec3 side = Math.abs(out.y) > 0.7 ? new Vec3(skin.at(patch)[0] < 0.0F ? -1.0 : 1.0, 0.0, 0.0) : new Vec3(out.x, 0.0, out.z);
        Vec3 eye = at.add(spot.turned(side.x, 0.0, side.z).normalize().scale(1.4)).add(0.0, Math.abs(out.y) > 0.7 ? 1.3 : 0.5, 0.0);
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
    }

    private static String job(ServerPlayer player) {
        Job job = Detailing.job(player, player.getMainHandItem());
        return job == null ? " (nothing to do)" : " (" + job.patch() + " " + job.does() + ", " + (job.no() == null ? "fine" : job.no().getString()) + ")";
    }

    /** Holds the use key on {@code patch} until {@code done}, looking to and fro if they {@code rub}; whether it did get done. */
    private static boolean hold(ServerPlayer player, CarEntity car, int patch, ItemStack tool, int ticks, boolean rub, BooleanSupplier done) {
        aim(player, car, patch);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        tool.use(player.level(), player, InteractionHand.MAIN_HAND);
        float yaw = player.getYRot();
        for (int i = 0; player.isUsingItem() && i < ticks && !done.getAsBoolean(); i++) {
            player.setYRot(yaw + (rub ? i % 2 == 0 ? 1.4F : -1.4F : 0.0F));
            tool.getItem().onUseTick(player.level(), player, tool, 72000 - i);
        }
        player.stopUsingItem();
        return done.getAsBoolean();
    }

    /** Goes over the whole of {@code car} with {@code tool}, from patch to patch, until {@code enough} is as much as it can be on each. */
    private static void over(GameTestHelper helper, ServerPlayer player, CarEntity car, Item tool, java.util.function.IntPredicate enough) {
        ItemStack one = new ItemStack(tool);
        for (int i = 0; i < Skin.PATCHES; i++) {
            int patch = i;
            if (Skin.of(car).has(patch) && !enough.test(patch)) {
                check(helper, hold(player, car, patch, one, 400, true, () -> enough.test(patch)), tool + " does for patch " + patch + job(player) + ": " + car.care());
            }
        }
        check(helper, !one.isEmpty(), "one's enough for a car: " + one.getDamageValue() + " of " + one.getMaxDamage());
    }

    /** {@code car} as if it had all been done, as well as can be. */
    private static Care perfect(CarEntity car, Product product) {
        Care.Edit to = Care.NONE.edit().of(Skin.of(car).count());
        for (int i = 0; i < Skin.PATCHES; i++) {
            if (Skin.of(car).has(i)) {
                to.clay(i, 1.0F).gloss(i, 1.0F).coat(i, product, 1.0F);
            }
        }
        return to.done();
    }

    private static float sum(CarEntity car, ToDoubleFunction<Integer> what) {
        double out = 0.0;
        for (int i = 0; i < Skin.PATCHES; i++) {
            out += Skin.of(car).has(i) ? what.applyAsDouble(i) : 0.0;
        }
        return (float) (out / Skin.of(car).count());
    }

    /** Waits, as far as what's on {@code car} is concerned. */
    private static void wait(CarEntity car, int ticks) {
        Care.Edit to = car.care().edit();
        for (int i = 0; i < Skin.PATCHES; i++) {
            to = car.care().film(i) > 0.0F ? to.put(i, car.level().getGameTime() - ticks) : to;
        }
        car.setCare(to.done());
    }

    private static String why(ServerPlayer player, CarEntity car, int patch, Does does) {
        Job job = Detailing.job(player, car, patch, does);
        return job.no() == null ? "" : ((TranslatableContents) job.no().getContents()).getKey().replace("care.reikocars.no.", "");
    }

    private static int first(CarEntity car) {
        int patch = 0;
        while (!Skin.of(car).has(patch)) {
            patch++;
        }
        return patch;
    }

    // ---------------------------------------------------------------- the tests

    /** Every car and motorcycle has paint to look after on both sides, on its body and in reach; machines and trailers have none. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyCarHasPaintToLookAfter(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        int with = 0;
        for (CarType type : CarType.values()) {
            CarEntity car = vehicle(helper, type, 4.0, 4.0);
            if (car instanceof CustomCar custom) {
                custom.setBuild(Examples.of(type));
            }
            Skin skin = Skin.of(car);
            if (skin != null) {
                with++;
                int left = 0;
                int right = 0;
                for (int i = 0; i < Skin.PATCHES; i++) {
                    if (skin.has(i)) {
                        float[] at = skin.at(i);
                        left += skin.out(i).x < -0.5 || at[0] < -2.0F ? 1 : 0;
                        right += skin.out(i).x > 0.5 || at[0] > 2.0F ? 1 : 0;
                        double reach = car.length() * 16.0;
                        if (Math.abs(at[0]) > 40.0F || Math.abs(at[2]) > reach || at[1] < 0.0F || at[1] > 60.0F || Math.abs(skin.out(i).length() - 1.0) > 0.02 || skin.gap(i) < 5.0F
                                || skin.under(i, i, at[0], at[1], at[2]) < 1.0F) {
                            wrong.add(type + " " + i + " at " + at[0] + ", " + at[1] + ", " + at[2]);
                        }
                    }
                }
                if (skin.count() < 6 || left < 2 || right < 2) {
                    wrong.add(type + " has " + skin.count() + ", " + left + " on the left and " + right + " on the right");
                }
            } else if (!type.isMachine() && !type.isCustom() && type != CarType.ROAD_PAVER) {
                wrong.add(type + " has none");
            }
            car.discard();
        }
        check(helper, wrong.isEmpty(), wrong.size() + " wrong: " + wrong.stream().limit(12).toList());
        check(helper, with > 40 && with < CarType.values().length, with + " of " + CarType.values().length + " have paint");
        helper.succeed();
    }

    /** How a car's been looked after is saved and sent whole; a car nobody's touched has nothing to save; and nonsense is nothing. */
    @GameTest(template = EMPTY)
    public static void careSavesAndIsSent(GameTestHelper helper) {
        RandomSource random = RandomSource.create(8);
        for (int n = 0; n < 40; n++) {
            Care.Edit to = Care.NONE.edit().of(Skin.PATCHES);
            for (int i = 0; i < Skin.PATCHES; i++) {
                to.clay(i, random.nextFloat()).gloss(i, random.nextFloat()).film(i, random.nextBoolean() ? Product.WAX : Product.CERAMIC, random.nextFloat())
                        .coat(i, random.nextBoolean() ? Product.WAX : Product.CERAMIC, random.nextFloat()).put(i, random.nextInt(1_000_000));
            }
            Care care = to.done();
            ByteBuf buffer = Unpooled.buffer();
            Care.STREAM_CODEC.encode(buffer, care);
            check(helper, Care.CODEC.encodeStart(NbtOps.INSTANCE, care).flatMap(tag -> Care.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(care), "saved");
            check(helper, Care.STREAM_CODEC.decode(buffer).equals(care) && Care.from(care.bytes()).equals(care), "sent");
        }
        Care one = Care.NONE.edit().of(20).clay(3, 0.5F).film(3, Product.CERAMIC, 0.75F).put(3, 100_000L).done();
        near(helper, one.clay(3), 0.5, "clay");
        near(helper, one.film(3), 0.75, "coating");
        check(helper, one.filmOf(3) == Product.CERAMIC && one.coatOf(3) == null && one.age(3, 100_400L) == 400 && one.gloss(3) == 0.0F && one.clay(4) == 0.0F, "each thing's where it was put");
        check(helper, one.edit().bare(3).done().isNone() && one.edit().clay(3, 9.0F).done().clay(3) == 1.0F && one.edit().clay(3, -1.0F).done().clay(3) == 0.0F, "and stays in bounds");
        check(helper, Care.NONE.bytes().length == 0 && Care.from(new byte[0]) == Care.NONE && Care.from(new byte[] {1, 2, 3}).isNone(), "nothing's nothing");
        near(helper, Care.NONE.worth(), 1.0, "and worth nothing");
        check(helper, Care.NONE.keepsOff() == 0.0F && Care.NONE.shine() == 0.0F && Care.NONE.coated() == null, "an untouched car's as it always was");
        helper.succeed();
    }

    /** Clay, polish, coat, wait and wipe, over the whole of a car, by hand: how it's done, what it takes, and what comes of it. */
    @GameTest(template = YARD, timeoutTicks = 400)
    public static void aCarIsDetailedByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarEntity car = clean(helper, CarType.SEDAN);
            Skin skin = Skin.of(car);
            int patch = first(car);
            check(helper, Detailing.job(player, new ItemStack(Items.STICK)) == null, "a stick does nothing");
            // It has to be clean first.
            car.setDirt(0.5F);
            check(helper, why(player, car, patch, Does.CLAY).equals("dirty") && why(player, car, patch, Does.COAT).equals("dirty"), "grit would only be rubbed in");
            check(helper, !hold(player, car, patch, new ItemStack(ModItems.CLAY_BAR.get()), 40, true, () -> !car.care().isNone()), "so nothing comes of it");
            car.setDirt(0.0F);
            // Clay, all over; not by holding still.
            check(helper, !hold(player, car, patch, new ItemStack(ModItems.CLAY_BAR.get()), 60, false, () -> !car.care().isNone()), "it's the rubbing that does it");
            ItemStack bar = new ItemStack(ModItems.CLAY_BAR.get());
            check(helper, hold(player, car, patch, bar, 200, true, () -> car.care().clay(patch) >= 1.0F), "clayed: " + car.care().clay(patch) + job(player));
            check(helper, bar.getDamageValue() > 0, "and the bar wears");
            over(helper, player, car, ModItems.CLAY_BAR.get(), i -> car.care().clay(i) >= 0.99F);
            check(helper, car.care().clayed() >= 0.99F && earned(player, "smooth_operator") && car.care().shine() == 0.0F, "all of it: " + car.care());
            check(helper, why(player, car, patch, Does.CLAY).equals("clayed"), "there's no more grit in it");
            // Polish: that takes compound.
            check(helper, why(player, car, patch, Does.POLISH).equals("no_compound"), "it takes compound");
            player.getInventory().setItem(20, new ItemStack(ModItems.POLISHING_COMPOUND.get(), 40));
            over(helper, player, car, ModItems.CAR_POLISHER.get(), i -> car.care().gloss(i) >= 0.99F);
            int left = player.getInventory().getItem(20).getCount();
            check(helper, car.care().shine() >= 0.99F && earned(player, "see_yourself_in_it") && left < 40 && left > 0, "a mirror, for " + (40 - left) + " compound");
            // Coating: on, wait, off.
            over(helper, player, car, ModItems.CERAMIC_COATING.get(), i -> car.care().film(i) >= 0.99F);
            check(helper, car.care().drying() >= 0.99F && car.care().coated() == null && car.care().keepsOff() == 0.0F, "it does nothing till it's wiped off");
            check(helper, why(player, car, patch, Does.CLAY).equals("wipe_first") && why(player, car, patch, Does.WAX).equals("wipe_first") && why(player, car, patch, Does.COAT).equals("enough"), "one thing at a time");
            wait(car, Product.CERAMIC.ready() + 40);
            over(helper, player, car, ModItems.MICROFIBER_CLOTH.get(), i -> car.care().film(i) <= 0.0F);
            float good = car.care().covered(Product.CERAMIC);
            check(helper, good >= 0.93F && car.care().coated() == Product.CERAMIC && car.care().drying() == 0.0F, "hard as glass: " + good);
            check(helper, earned(player, "water_off_a_duck") && earned(player, "hard_as_glass") && !earned(player, "wax_on_wax_off"), "well done");
            check(helper, car.log().book().lines().stream().filter(line -> line.kind() == Logbook.Kind.PAINT).count() == 2, "it's in the logbook: " + car.log().book().lines());
            check(helper, why(player, car, patch, Does.COAT).equals("coated_already") && why(player, car, patch, Does.WAX).equals("coated_already") && why(player, car, patch, Does.WIPE).equals("nothing_on"), "and that's all there is to do");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Skipping steps isn't stopped, it just doesn't come out as well; and it matters when it's wiped off. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void shortCutsShow(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = clean(helper, CarType.HATCHBACK);
            int patch = first(car);
            // Polished with the grit still in it, it never gets all the way.
            hold(player, car, patch, new ItemStack(ModItems.CAR_POLISHER.get()), 300, true, () -> false);
            check(helper, Math.abs(car.care().gloss(patch) - 0.6F) < 0.02F && why(player, car, patch, Does.POLISH).equals("clay_first"), "only so far: " + car.care().gloss(patch));
            PaintFinish plain = PaintFinish.STANDARD;
            Care care = Care.NONE.edit().of(40).clay(1, 1.0F).clay(2, 1.0F).gloss(2, 1.0F).done();
            near(helper, Detailing.quality(care, plain, 0, Product.CERAMIC), 0.2, "coating on rough paint");
            near(helper, Detailing.quality(care, plain, 1, Product.CERAMIC), 0.6, "on smooth");
            near(helper, Detailing.quality(care, plain, 2, Product.CERAMIC), 1.0, "and on a mirror");
            near(helper, Detailing.quality(care, PaintFinish.MATTE, 1, Product.CERAMIC), 1.0, "matte paint doesn't want a mirror");
            near(helper, Detailing.quality(care, plain, 0, Product.WAX), 0.65, "wax is easier to please");
            // Too soon, in time and too late, on three patches that are as good as can be.
            float[] came = new float[3];
            int[] waits = {0, Product.CERAMIC.ready() + 20, Product.CERAMIC.late() + 100};
            for (int i = 0; i < 3; i++) {
                car.setCare(perfect(car, Product.CERAMIC).edit().coat(patch, Product.CERAMIC, 0.0F).film(patch, Product.CERAMIC, 1.0F).put(patch, car.level().getGameTime() - waits[i]).done());
                check(helper, hold(player, car, patch, new ItemStack(ModItems.MICROFIBER_CLOTH.get()), 400, true, () -> car.care().film(patch) <= 0.0F), "wiped off" + job(player));
                came[i] = car.care().coat(patch);
            }
            check(helper, came[1] >= 0.97F && came[0] < 0.6F && came[2] < 0.7F && came[2] > came[0], "soon " + came[0] + ", in time " + came[1] + ", late " + came[2]);
            // Wax minds only being too soon, and comes off under a polisher again.
            car.setCare(perfect(car, Product.WAX).edit().coat(patch, Product.WAX, 0.0F).film(patch, Product.WAX, 1.0F).put(patch, car.level().getGameTime() - 20_000L).done());
            hold(player, car, patch, new ItemStack(ModItems.MICROFIBER_CLOTH.get()), 400, true, () -> car.care().film(patch) <= 0.0F);
            check(helper, car.care().coat(patch) >= 0.97F && car.care().coatOf(patch) == Product.WAX, "wax can wait: " + car.care().coat(patch));
            check(helper, why(player, car, patch, Does.COAT).equals("waxed_over"), "coating won't stick to wax");
            check(helper, hold(player, car, patch, new ItemStack(ModItems.CAR_POLISHER.get()), 200, true, () -> car.care().coatOf(patch) == null), "a polisher has it off");
            check(helper, why(player, car, patch, Does.COAT).isEmpty(), "and then it does");
            // A polisher that's left standing burns it.
            car.setCare(perfect(car, Product.WAX).edit().bare(patch).clay(patch, 1.0F).gloss(patch, 0.5F).done());
            check(helper, hold(player, car, patch, new ItemStack(ModItems.CAR_POLISHER.get()), 120, false, () -> car.care().gloss(patch) < 0.4F), "burned: " + car.care().gloss(patch));
            check(helper, !player.isPassenger() && !car.isVehicle(), "nobody's got in by accident");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Matte paint isn't to be polished or waxed, plating shines by itself, and there's nothing to do to a wet car, somebody else's, or one with somebody in it. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void someThingsAreLeftAlone(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer owner = join(helper);
        run(helper, () -> leave(helper, player, owner), () -> {
            CarEntity car = clean(helper, CarType.SEDAN);
            int patch = first(car);
            car.setColor(Paint.of(0x203040, PaintFinish.MATTE, null));
            check(helper, why(player, car, patch, Does.POLISH).equals("matte") && why(player, car, patch, Does.WAX).equals("matte_wax"), "matte stays matte");
            check(helper, why(player, car, patch, Does.CLAY).isEmpty() && why(player, car, patch, Does.COAT).isEmpty(), "but it can be clayed and coated");
            car.setColor(0x203040);
            for (int i = 0; i < Skin.PATCHES; i++) {
                check(helper, !Skin.of(car).has(i) || why(player, car, i, Does.POLISH).isEmpty(), "gloss can be polished");
            }
            check(helper, owner.startRiding(car, true) && why(player, car, patch, Does.POLISH).equals("moving"), "not with somebody in it");
            owner.stopRiding();
            check(helper, why(player, car, -1, Does.WAX).equals("point"), "and only on the paint");
            for (Item tool : List.of(ModItems.CLAY_BAR.get(), ModItems.CAR_POLISHER.get(), ModItems.CAR_WAX.get(), ModItems.CERAMIC_COATING.get(), ModItems.MICROFIBER_CLOTH.get())) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
                car.interact(player, InteractionHand.MAIN_HAND);
                check(helper, !player.isPassenger(), "a click with " + tool + " isn't for the door");
            }
            car.discard();
            // On a custom car each part has paint of its own.
            CustomCar custom = (CustomCar) clean(helper, CarType.CRUISER_FRAME);
            Skin skin = Skin.of(custom);
            int panel = -1;
            for (int i = 0; i < Skin.PATCHES && panel < 0; i++) {
                panel = skin.has(i) && skin.slot(i) != null && Platable.takes(custom.build().get(skin.slot(i)).part()) ? i : -1;
            }
            check(helper, panel >= 0, "one of its parts could be plated");
            PartSlot slot = skin.slot(panel);
            custom.setBuild(custom.build().with(slot, custom.build().get(slot).withPlating(Plating.POLISHED.withMetal(Plating.Metal.CHROME, Plating.Sheen.MIRROR, 95))));
            check(helper, Skin.of(custom).slot(panel) == slot && why(player, custom, panel, Does.POLISH).equals("plated") && why(player, custom, panel, Does.WAX).isEmpty(), "chrome isn't polished, only waxed");
        });
        leave(helper, player, owner);
        helper.succeed();
    }

    /** A coated car gets dirty slower and washes cleaner, it's worth more, it keeps all that when it's picked up, and it wears off by the week. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void aCaredForCarStaysClean(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            for (BlockPos pos : BlockPos.betweenClosed(0, 0, 4, 9, 0, 20)) {
                helper.setBlock(pos, Blocks.MUD);
            }
            CarEntity car = clean(helper, CarType.SEDAN);
            car.setOnGround(true);
            float[] dirt = new float[3];
            float[] washed = new float[3];
            for (int i = 0; i < 3; i++) {
                car.setCare(i == 0 ? Care.NONE : perfect(car, i == 1 ? Product.WAX : Product.CERAMIC));
                car.setDirt(0.0F);
                car.tickCount = 7;
                Dirt.tick(car, 40.0, true);
                dirt[i] = car.dirt();
                car.setDirt(1.0F);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
                car.interact(player, InteractionHand.MAIN_HAND);
                washed[i] = 1.0F - car.dirt();
            }
            near(helper, dirt[1], dirt[0] * (1.0 - Product.WAX.keeps), "wax keeps some of it off");
            near(helper, dirt[2], dirt[0] * (1.0 - Product.CERAMIC.keeps), "and ceramic coating most of it");
            near(helper, washed[0], Dirt.BUCKET_WASH, "a bucket does what it did");
            check(helper, washed[2] > washed[1] && washed[1] > washed[0], "and more on a car it runs off");
            // Worth.
            Care coated = perfect(car, Product.CERAMIC);
            near(helper, coated.worth(), 1.0 + CarsConfig.get(CarsConfig.DETAILED_BONUS), "all of it, for the best there is");
            CustomCar custom = (CustomCar) vehicle(helper, CarType.CRUISER_FRAME, 4.5, 26.0);
            custom.setBuild(Examples.of(CarType.CRUISER_FRAME));
            Worth plain = Worth.of(custom);
            custom.setCare(perfect(custom, Product.CERAMIC));
            check(helper, plain.care() == 0L && Worth.of(custom).care() > 0L && Worth.of(custom).total() == plain.total() + Worth.of(custom).care(), "a shine sells: " + Worth.of(custom));
            custom.discard();
            // Picked up, it's all still there.
            car.setCare(coated);
            ItemStack item = car.toItem();
            check(helper, coated.equals(item.get(ModDataComponents.CARE.get())), "the item keeps it");
            List<net.minecraft.network.chat.Component> tooltip = new ArrayList<>();
            Detailing.addTo(tooltip, item);
            check(helper, tooltip.size() == 2, "and says so: " + tooltip);
            net.minecraft.nbt.CompoundTag tag = car.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            CarEntity again = vehicle(helper, CarType.SEDAN, 4.5, 26.0);
            again.load(tag);
            check(helper, coated.equals(again.care()), "and so does the world");
            again.discard();
            // It wears off, and only that.
            Care worn = Detailing.worn(coated, 5, 2);
            near(helper, worn.covered(Product.CERAMIC), 0.98, "so much of it's gone");
            check(helper, worn.shine() == coated.shine() && worn.clayed() == coated.clayed(), "but the paint's as good as it was");
            check(helper, Detailing.worn(worn, 0, 100).coated() == null && Detailing.worn(worn, 100, 0).equals(worn), "until it's all gone");
            car.setCare(perfect(car, Product.WAX));
            int ticks = 0;
            for (; car.care().covered(Product.WAX) > 0.5F && ticks < 4_000_000; ticks += 100) {
                car.tickCount += 100 - (car.tickCount + car.getId()) % 100;
                Detailing.tick(car);
            }
            double days = ticks / 24_000.0;
            check(helper, days > CarsConfig.get(CarsConfig.WAX_DAYS) * 0.25 && days < CarsConfig.get(CarsConfig.WAX_DAYS) * 0.85, "half of its wax is gone in " + days + " days");
            check(helper, car.care().shine() >= 0.99F, "with the shine still on");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** New paint has had nothing done to it: a whole car's, one panel's, or a part that's been swapped. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void newPaintStartsAgain(GameTestHelper helper) {
        CarEntity car = clean(helper, CarType.SEDAN);
        car.setCare(perfect(car, Product.WAX));
        car.setColor(car.color());
        check(helper, car.care().shine() >= 0.99F, "the same color's no new paint");
        car.setColor(0x44AA22);
        check(helper, car.care().isNone(), "but another is: " + car.care());
        car.setCare(perfect(car, Product.WAX));
        int patch = first(car);
        float[] at = Skin.of(car).at(patch);
        Detailing.repainted(car, at[0], at[1], at[2], 9.0F);
        check(helper, car.care().gloss(patch) == 0.0F && car.care().shine() > 0.5F, "one panel, and the rest's as it was: " + car.care().shine());
        car.discard();
        CustomCar custom = (CustomCar) clean(helper, CarType.CRUISER_FRAME);
        Skin skin = Skin.of(custom);
        PartSlot slot = null;
        for (int i = 0; i < Skin.PATCHES && slot == null; i++) {
            slot = skin.has(i) ? skin.slot(i) : null;
        }
        PartSlot panel = slot;
        custom.setCare(perfect(custom, Product.CERAMIC));
        Build build = custom.build();
        custom.setBuild(build.with(PartSlot.ENGINE, build.get(PartSlot.ENGINE).withBolts(1)));
        check(helper, custom.care().shine() >= 0.99F, "a loose bolt is nothing to do with its paint");
        Fitted was = custom.build().get(panel);
        custom.setBuild(custom.build().with(panel, was.withColor(Paint.of(Paint.rgb(was.color()) ^ 0x3F3F3F, PaintFinish.STANDARD, null))));
        float on = sum(custom, i -> Skin.of(custom).slot(i) == panel ? custom.care().gloss(i) : 0.0F);
        float off = sum(custom, i -> Skin.of(custom).slot(i) != panel ? 1.0F - custom.care().gloss(i) : 0.0F);
        check(helper, on == 0.0F && off < 0.01F, panel + "'s new paint, and nothing else is: " + on + ", " + off);
        custom.discard();
        helper.succeed();
    }

    /** All five can be made, and whatever's said of them has words. */
    @GameTest(template = EMPTY)
    public static void careToolsHaveRecipesAndWords(GameTestHelper helper) {
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        for (var each : Map.of("clay_bar", ModItems.CLAY_BAR, "car_polisher", ModItems.CAR_POLISHER, "car_wax", ModItems.CAR_WAX, "ceramic_coating", ModItems.CERAMIC_COATING, "microfiber_cloth", ModItems.MICROFIBER_CLOTH).entrySet()) {
            var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id(each.getKey()));
            check(helper, recipe.isPresent() && recipe.get().value().getResultItem(helper.getLevel().registryAccess()).is(each.getValue().get()), "there's a recipe for " + each.getKey());
            check(helper, lang.has("item.reikocars." + each.getKey()) && lang.has("item.reikocars." + each.getKey() + ".use1") && lang.has("item.reikocars." + each.getKey() + ".use2")
                    && lang.has("jei.reikocars.about." + each.getKey()), "and words for it");
        }
        for (Product product : Product.values()) {
            check(helper, lang.has("care.reikocars." + product.id()) && lang.has("care.reikocars.line." + product.id()) && product.ready() < product.late(), product + " has words, and time enough");
        }
        for (String step : List.of("clayed", "polished", "waxed", "coated")) {
            check(helper, lang.has("care.reikocars.done." + step) && (step.equals("clayed") || lang.has("log.reikocars." + step)), "so does being " + step);
        }
        helper.succeed();
    }
}
