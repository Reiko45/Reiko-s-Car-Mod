package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Past;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.custom.Wrecks;
import com.reiko.cars.junkyard.WreckSitePiece;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Junkyards: the wrecks in them, what rust does, brushing it off, bringing a wreck back, and the places themselves. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class JunkyardGameTests {
    private static final String EMPTY = "empty";

    private JunkyardGameTests() {
    }

    private static List<CarType> frames() {
        return java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).toList();
    }

    /** Puts {@code wreck} down in the test's room. */
    private static CustomCar put(GameTestHelper helper, Wrecks.Wreck wreck) {
        CustomCar car = Wrecks.create(helper.getLevel(), wreck, helper.absoluteVec(new Vec3(4.5, 1.0, 1.5)), 0.0F);
        helper.getLevel().addFreshEntity(car);
        return car;
    }

    /** A wreck with everything on it, all of it {@code rust}. */
    private static CustomCar whole(GameTestHelper helper, CarType type, int rust) {
        Build build = Build.EMPTY;
        for (PartSlot slot : Examples.of(type).slots()) {
            build = build.with(slot, Examples.of(type).get(slot).withRust(rust));
        }
        return put(helper, new Wrecks.Wreck(type, build, rust, 0x7E3B2F, CarCondition.NEW, 0.5F, 0.1F));
    }

    private static ItemStack hold(ServerPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return stack;
    }

    /** Hundreds of wrecks: every one could have been a car, none will drive as it is, and none's too far gone to be one again. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyWreckCouldHaveBeenACar(GameTestHelper helper) {
        RandomSource random = RandomSource.create(42L);
        for (Wrecks.Kind kind : Wrecks.Kind.values()) {
            double parts = 0.0;
            double rust = 0.0;
            for (CarType type : frames()) {
                FrameKind frame = FrameKind.of(type);
                for (int i = 0; i < 25; i++) {
                    Wrecks.Wreck wreck = Wrecks.of(type, kind, random);
                    String name = kind.getSerializedName() + " " + type.id() + " " + i;
                    BuildStats stats = new BuildStats(frame, wreck.build());
                    check(helper, !stats.canRun() && stats.problems.size() >= 3, name + " needs work: " + stats.problems);
                    // Every part of it goes on again, in some order.
                    Build again = Build.EMPTY;
                    List<PartSlot> left = new ArrayList<>(wreck.build().slots());
                    for (int before = -1; !left.isEmpty() && left.size() != before; ) {
                        before = left.size();
                        for (PartSlot slot : List.copyOf(left)) {
                            if (Assembly.refusal(frame, again, slot, wreck.build().part(slot)) == null) {
                                again = again.with(slot, wreck.build().get(slot));
                                left.remove(slot);
                            }
                        }
                    }
                    check(helper, left.isEmpty(), name + " has what could never have been on it: " + left);
                    parts += wreck.build().slots().size() / (double) Examples.of(type).slots().size();
                    rust += wreck.build().rusty() / (double) Math.max(1, wreck.build().slots().size());
                    check(helper, wreck.build().slots().stream().allMatch(slot -> wreck.build().get(slot).isTight()), name + " is still bolted down");
                }
            }
            double each = frames().size() * 25;
            ReikoCars.LOGGER.info("Wrecks, {}: {}% of the parts are left, {}% of those are rusty", kind.getSerializedName(), Math.round(100 * parts / each),
                    Math.round(100 * rust / each));
            check(helper, kind == Wrecks.Kind.BARN ? parts / each > 0.75 : parts / each < 0.75 && parts / each > 0.25, "how much is left of a " + kind);
        }
        helper.succeed();
    }

    /** It's kept in the world, in the item it's picked up as, and in each part that comes off it. */
    @GameTest(template = EMPTY)
    public static void rustIsKept(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = put(helper, Wrecks.of(CarType.MIDSIZE_FRAME, Wrecks.Kind.JUNKYARD, RandomSource.create(7L)));
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CustomCar loaded = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
            loaded.load(saved);
            check(helper, loaded.build().equals(car.build()) && loaded.frameRust() == car.frameRust() && loaded.past() == Past.WRECK, "a wreck's saved as it is");
            loaded.discard();
            check(helper, car.rustLeft() > 3 && car.owner() == null, "it's rusty, and nobody's");
            ItemStack stack = Wrecks.stack(new Wrecks.Wreck(CarType.MIDSIZE_FRAME, car.build(), 2, 0x7E3B2F, car.condition(), 0.5F, 0.1F));
            check(helper, stack.get(ModDataComponents.RUST.get()) == 2 && stack.get(ModDataComponents.PAST.get()) == Past.WRECK, "and as an item");
            car.discard();

            Fitted rotten = new Fitted(CustomParts.get("exhaust_stock"), Grade.STOCK, 0, Fitted.PRIMER, Rust.ROTTEN);
            ItemStack part = CustomPartItem.stack(rotten);
            check(helper, CustomPartItem.rust(part) == Rust.ROTTEN && CustomPartItem.fitted(part, 0).equals(rotten), "a part keeps its rust off the car");
            check(helper, !ItemStack.isSameItemSameComponents(part, CustomPartItem.stack(rotten.withRust(Rust.CLEAN))), "and doesn't stack with clean ones");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Rust costs power and points, and brushing gets them back. */
    @GameTest(template = EMPTY)
    public static void rustMakesItWorse(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
        Build clean = Examples.of(CarType.MIDSIZE_FRAME);
        int last = Integer.MAX_VALUE;
        for (int rust = Rust.CLEAN; rust <= Rust.ROTTEN; rust++) {
            Build build = clean;
            for (PartSlot slot : clean.slots()) {
                build = build.with(slot, clean.get(slot).withRust(rust));
            }
            BuildStats stats = new BuildStats(frame, build);
            check(helper, stats.score < last && stats.canRun(), "level " + rust + " scores " + stats.score + ", less than " + last);
            last = stats.score;
        }
        helper.succeed();
    }

    /** Bolts stick and rotten parts crumble, now and then; clean ones never do. Stripping a wreck doesn't make it yours. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void strippingAWreck(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            for (int rust : new int[] {Rust.CLEAN, Rust.ROTTEN}) {
                int turns = 0;
                int bolts = 0;
                int off = 0;
                for (int round = 0; round < 40; round++) {
                    CustomCar car = whole(helper, CarType.MIDSIZE_FRAME, rust);
                    hold(player, new ItemStack(ModItems.CAR_WRENCH.get()));
                    bolts += PartSlot.EXHAUST.kind.bolts;
                    while (car.build().has(PartSlot.EXHAUST)) {
                        check(helper, Assembly.loosen(player, car, PartSlot.EXHAUST) && turns++ < 5000, "the exhaust comes off in the end");
                    }
                    off++;
                    check(helper, car.owner() == null, "it's still nobody's");
                    car.discard();
                }
                int scrap = player.getInventory().countItem(ModItems.SCRAP_METAL.get());
                int parts = player.getInventory().countItem(ModItems.customPart(Examples.of(CarType.MIDSIZE_FRAME).part(PartSlot.EXHAUST)));
                check(helper, scrap + parts == off, "every exhaust came off as itself or as scrap: " + scrap + " + " + parts);
                check(helper, rust == Rust.CLEAN ? turns == bolts + off && scrap == 0 : turns > (bolts + off) * 1.2 && scrap > 1 && scrap < off / 2,
                        "rust " + rust + ": " + turns + " turns for " + bolts + " bolts, " + scrap + " crumbled");
                player.getInventory().clearContent();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Brushed clean, put right and started: that's not a wreck any more, and it belongs to whoever did it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void restoringAWreck(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        other.setGameMode(GameType.SURVIVAL);
        CustomCar[] car = new CustomCar[1];
        run(helper, () -> leave(helper, player, other), () -> {
            car[0] = whole(helper, CarType.PICKUP_FRAME, Rust.RUSTY);
            ItemStack brush = hold(player, new ItemStack(ModItems.WIRE_BRUSH.get()));
            check(helper, Assembly.brush(player, car[0], brush, null), "the frame can be brushed");
            check(helper, player.getUUID().equals(car[0].owner()), "which makes it theirs");
            hold(other, new ItemStack(ModItems.WIRE_BRUSH.get()));
            check(helper, !Assembly.brush(other, car[0], other.getMainHandItem(), null), "and nobody else's");
            hold(player, new ItemStack(net.minecraft.world.item.Items.RED_DYE));
            check(helper, !Assembly.paint(player, car[0], player.getMainHandItem(), PartSlot.DOOR_FL, false), "paint won't stick to rust");
            // From the outside in: what's in the way of the rest comes off, is brushed on its own, and goes back on.
            int strokes = 0;
            hold(player, brush);
            for (PartSlot slot : car[0].build().slots()) {
                while (car[0].rust(slot) > Rust.CLEAN && Assembly.hidden(car[0].frame(), car[0].build(), slot) == null) {
                    if (brush.isEmpty()) {
                        brush = hold(player, new ItemStack(ModItems.WIRE_BRUSH.get()));
                    }
                    check(helper, Assembly.brush(player, car[0], brush, slot) && ++strokes < 1000, slot.id() + " brushes up");
                }
            }
            check(helper, car[0].past() == Past.WRECK && car[0].rustLeft() > 0, "what's under the hood can't be reached yet");
            while (car[0].frameRust() > Rust.CLEAN) {
                brush = hold(player, new ItemStack(ModItems.WIRE_BRUSH.get()));
                check(helper, Assembly.brush(player, car[0], brush, null), "the frame brushes up");
            }
            Build build = car[0].build();
            for (PartSlot slot : build.slots()) {
                build = build.with(slot, build.get(slot).withRust(Rust.CLEAN));
            }
            car[0].setBuild(build.without(PartSlot.BATTERY));
        });
        helper.startSequence()
                .thenIdle(25)
                .thenExecute(() -> run(helper, () -> leave(helper, player, other), () -> {
                    check(helper, car[0].past() == Past.WRECK, "not without a battery");
                    car[0].setBuild(car[0].build().with(PartSlot.BATTERY, Examples.of(CarType.PICKUP_FRAME).get(PartSlot.BATTERY)));
                    car[0].setCondition(car[0].condition().with(CarCondition.Part.TIRES, 0.2F));
                }))
                .thenIdle(25)
                .thenExecute(() -> run(helper, () -> leave(helper, player, other), () -> {
                    check(helper, car[0].past() == Past.WRECK, "nor on bald tires");
                    car[0].setCondition(car[0].condition().with(CarCondition.Part.TIRES, 0.9F));
                }))
                .thenIdle(25)
                .thenExecute(() -> {
                    Past past = car[0].past();
                    boolean told = done(player, "back_from_the_dead");
                    leave(helper, player, other);
                    check(helper, past == Past.RESTORED && told, "now it's restored: " + past);
                })
                .thenSucceed();
    }

    private static boolean done(ServerPlayer player, String advancement) {
        return player.getAdvancements().getOrStartProgress(player.server.getAdvancements().get(ReikoCars.id(advancement))).isDone();
    }

    /** A dealer gives less for rust, and more for a car that's been brought back; and a blueprint of a wreck is of the car it was. */
    @GameTest(template = EMPTY)
    public static void whatRustIsWorth(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            long last = Long.MAX_VALUE;
            for (int rust = Rust.CLEAN; rust <= Rust.ROTTEN; rust++) {
                CustomCar car = whole(helper, CarType.MIDSIZE_FRAME, rust);
                long worth = Worth.of(car).total();
                check(helper, worth > 0 && worth < last, "level " + rust + " is worth " + worth + ", less than " + last);
                last = worth;
                if (rust == Rust.CLEAN) {
                    car.setPast(Past.RESTORED);
                    check(helper, Worth.of(car).total() > worth * 1.1, "restored, it's worth more: " + Worth.of(car).total() + " to " + worth);
                }
                check(helper, Blueprint.of(car, "Tester").build().rusty() == 0, "a blueprint has no rust on it");
                car.discard();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** At a crafting table a brush cleans a part in one go, and wears out by it. */
    @GameTest(template = EMPTY)
    public static void brushingAtACraftingTable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Fitted rusty = new Fitted(CustomParts.get("engine_v8"), Grade.SPORT, 0, Fitted.PRIMER, Rust.RUSTY);
        ItemStack engine = CustomPartItem.stack(rusty);
        engine.set(ModDataComponents.PART_CONDITION.get(), 0.4F);
        ItemStack brush = new ItemStack(ModItems.WIRE_BRUSH.get());
        CraftingInput input = CraftingInput.of(2, 1, List.of(brush, engine));
        RecipeHolder<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElse(null);
        check(helper, recipe != null, "there's a recipe for it");
        ItemStack out = recipe.value().assemble(input, level.registryAccess());
        check(helper, CustomPartItem.fitted(out, 0).equals(rusty.withRust(Rust.CLEAN)) && out.get(ModDataComponents.PART_CONDITION.get()) == 0.4F,
                "it's clean, and otherwise as it was");
        ItemStack left = recipe.value().getRemainingItems(input).getFirst();
        check(helper, left.getDamageValue() == 2 * Rust.STROKES, "the brush is worn by " + left.getDamageValue());
        CraftingInput clean = CraftingInput.of(2, 1, List.of(brush, out));
        check(helper, level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, clean, level).isEmpty(), "a clean one needs no brushing");
        helper.succeed();
    }

    /** Parts melt down for scrap, and never for more iron than they were made of. */
    @GameTest(template = EMPTY)
    public static void scrap(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int melt = 0;
        for (CustomPart part : CustomParts.ALL) {
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(ModItems.customPart(part)));
            RecipeHolder<BlastingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, input, level).orElse(null);
            if (recipe != null) {
                ItemStack out = recipe.value().assemble(input, level.registryAccess());
                check(helper, out.is(ModItems.SCRAP_METAL.get()) && out.getCount() == 1, part.id() + " melts down to one scrap");
                check(helper, part.kind().isMetal(), part.id() + " is metal");
                melt++;
            }
        }
        check(helper, melt > 100, melt + " parts melt down");
        helper.succeed();
    }

    // ---- the places ----

    /** One of each place, facing every way, a chunk at a time as the world makes them. High up, with a floor to stand on. */
    private static void places(GameTestHelper helper, Wrecks.Kind kind, int up, java.util.function.BiConsumer<AABB, String> look) {
        ServerLevel level = helper.getLevel();
        BlockPos corner = helper.absolutePos(new BlockPos(0, up, 0));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            WreckSitePiece piece = new WreckSitePiece(kind, 1000L + facing.ordinal(), corner, facing);
            BoundingBox box = piece.getBoundingBox();
            BoundingBox around = box.inflatedBy(1);
            for (BlockPos pos : BlockPos.betweenClosed(around.minX(), box.minY() - 2, around.minZ(), around.maxX(), box.minY() - 2, around.maxZ())) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            // As it's saved and read again between one chunk and the next.
            WreckSitePiece read = new WreckSitePiece(piece.createTag(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext.fromLevel(level)));
            for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
                for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                    BoundingBox chunk = new BoundingBox(x << 4, level.getMinBuildHeight(), z << 4, (x << 4) + 15, level.getMaxBuildHeight(), (z << 4) + 15);
                    (((x + z) & 1) == 0 ? piece : read).postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(), chunk,
                            new ChunkPos(x, z), corner);
                }
            }
            AABB room = AABB.of(box).inflate(1.0);
            try {
                look.accept(room, kind.getSerializedName() + " facing " + facing);
            } finally {
                level.getEntities((Entity) null, room, entity -> !(entity instanceof ServerPlayer)).forEach(Entity::discard);
                for (BlockPos pos : BlockPos.betweenClosed(around.minX(), box.minY() - 2, around.minZ(), around.maxX(), around.maxY() + 1, around.maxZ())) {
                    if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                        chest.setLootTable(null);
                        chest.clearContent();
                    }
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
    }

    private static int count(GameTestHelper helper, AABB room, Block block) {
        return (int) BlockPos.betweenClosedStream(room).filter(pos -> helper.getLevel().getBlockState(pos).is(block)).count();
    }

    private static List<CustomCar> wrecks(GameTestHelper helper, AABB room) {
        List<CustomCar> wrecks = helper.getLevel().getEntitiesOfClass(CustomCar.class, room);
        for (CustomCar wreck : wrecks) {
            check(helper, wreck.past() == Past.WRECK && wreck.owner() == null, "it's a wreck, and nobody's");
            check(helper, helper.getLevel().noBlockCollision(wreck, wreck.getBoundingBox().deflate(0.1)), wreck.getName().getString() + " isn't stuck in anything at " + wreck.position());
            check(helper, wrecks.stream().noneMatch(one -> one != wreck && one.getBoundingBox().deflate(0.05).intersects(wreck.getBoundingBox())), "nor in another");
        }
        return wrecks;
    }

    @GameTest(template = EMPTY, timeoutTicks = 400, batch = "junkyards")
    public static void junkyardIsBuilt(GameTestHelper helper) {
        int[] all = new int[1];
        places(helper, Wrecks.Kind.JUNKYARD, 60, (room, name) -> {
            int wrecks = wrecks(helper, room).size();
            all[0] += wrecks;
            check(helper, wrecks >= 5 && wrecks <= 10, name + " has " + wrecks + " wrecks");
            check(helper, helper.getLevel().getEntitiesOfClass(Wolf.class, room).size() == 1, name + " has a dog");
            check(helper, count(helper, room, ModBlocks.PARTS_BENCH.get()) == 1 && count(helper, room, Blocks.CHEST) == 1, name + " has its office");
            check(helper, count(helper, room, ModBlocks.CRUSHED_CAR.get()) > 40 && count(helper, room, ModBlocks.CORRUGATED_FENCE.get()) > 100
                    && count(helper, room, ModBlocks.TIRE_STACK.get()) > 3 && count(helper, room, ModBlocks.SCRAP_HEAP.get()) > 3, name + " is full of junk");
            check(helper, count(helper, room, Blocks.SPRUCE_WALL_SIGN) == 2, name + " has its signs up");
            BlockPos.betweenClosedStream(room).filter(pos -> helper.getLevel().getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity)
                    .forEach(pos -> check(helper, ((net.minecraft.world.level.block.entity.SignBlockEntity) helper.getLevel().getBlockEntity(pos)).getFrontText()
                            .getMessage(1, false).getString().length() > 3, name + "'s sign says something"));
        });
        check(helper, all[0] >= 26, all[0] + " wrecks in four junkyards");
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200, batch = "junkyards")
    public static void barnsAndLoneWrecksAreBuilt(GameTestHelper helper) {
        places(helper, Wrecks.Kind.BARN, 120, (room, name) -> {
            List<CustomCar> wrecks = wrecks(helper, room);
            check(helper, wrecks.size() == 1 && wrecks.getFirst().build().has(PartSlot.ENGINE), name + " has one car, with its engine");
            check(helper, count(helper, room, Blocks.CHEST) == 1 && count(helper, room, Blocks.LADDER) == 5, name + " has its loft");
        });
        places(helper, Wrecks.Kind.ROADSIDE, 120, (room, name) -> check(helper, wrecks(helper, room).size() == 1, name + " has one wreck"));
        helper.succeed();
    }

    /** What's in the chests, and what a scrap heap has in it. */
    @GameTest(template = EMPTY)
    public static void junkyardLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 at = helper.absoluteVec(new Vec3(1.0, 1.0, 1.0));
        for (String name : new String[] {"chests/junkyard", "chests/old_barn"}) {
            LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ReikoCars.id(name)));
            int parts = 0;
            for (int i = 0; i < 40; i++) {
                List<ItemStack> loot = table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at).create(LootContextParamSets.CHEST), i);
                check(helper, !loot.isEmpty() && loot.size() <= 27, name + " isn't empty");
                parts += (int) loot.stream().filter(stack -> CustomPartItem.of(stack) != null).count();
            }
            check(helper, parts >= 20, name + " has parts in it: " + parts + " in 40");
        }
        int found = 0;
        int scrap = 0;
        for (int i = 0; i < 200; i++) {
            for (ItemStack stack : Block.getDrops(ModBlocks.SCRAP_HEAP.get().defaultBlockState(), level, BlockPos.containing(at), null)) {
                found += CustomPartItem.of(stack) != null ? 1 : 0;
                scrap += stack.is(ModItems.SCRAP_METAL.get()) ? stack.getCount() : 0;
            }
        }
        check(helper, found > 10 && found < 120 && scrap > 100, "200 scrap heaps had " + found + " parts and " + scrap + " scrap in them");
        helper.succeed();
    }
}
