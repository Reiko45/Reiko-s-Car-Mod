package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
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
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.dash.CarDash;
import com.reiko.cars.dashboard.CarDashboard;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashFace;
import com.reiko.cars.dashboard.DashForm;
import com.reiko.cars.dashboard.DashIcons;
import com.reiko.cars.dashboard.DashMenu;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.DashPreset;
import com.reiko.cars.dashboard.DashShapes;
import com.reiko.cars.dashboard.DashWork;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.dashboard.Loom;
import com.reiko.cars.dashboard.Reading;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.dashboard.Warning;
import com.reiko.cars.glass.Tracing;
import com.reiko.cars.network.DashMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import com.reiko.cars.wiring.WiringWork;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3f;

/** Dashboards people have laid out themselves: drawing them, making them, and what everything on one does in a car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class DashboardGameTests {
    private static final String EMPTY = "empty";
    private static final CarType TYPE = CarType.SPORT_FRAME;

    private DashboardGameTests() {
    }

    private static CustomPart part(DashDesign design) {
        return CustomParts.get(DashDesign.PART).with(design);
    }

    private static <T> T any(T[] all, RandomSource random) {
        return all[random.nextInt(all.length)];
    }

    private static Build with(CarType type, DashDesign design) {
        return Examples.of(type).without(PartSlot.DASH_SCREEN).without(PartSlot.SWITCH_PANEL).without(PartSlot.GAUGES).with(PartSlot.DASHBOARD, Fitted.tight(part(design)));
    }

    private static CustomCar car(GameTestHelper helper, CarType type, DashDesign design) {
        CustomCar car = CustomCarGameTests.car(helper, type);
        car.setBuild(with(type, design));
        return car;
    }

    private static Thing at(Thing.Kind kind, int x, int y, int w, int h) {
        return Thing.fresh(kind, 0, 0).sized(w, h).at(x, y);
    }

    /** Something of kind {@code kind}, just as it comes, but for what's on it. */
    private static Thing some(Thing.Kind kind, RandomSource random) {
        Thing fresh = Thing.fresh(kind, 0, 0);
        fresh = fresh.sized(kind.leastWide + random.nextInt(kind.mostWide - kind.leastWide + 1), kind.leastTall + random.nextInt(kind.mostTall - kind.leastTall + 1));
        fresh = fresh.at(random.nextInt(DashDesign.WIDE - fresh.w() + 1), random.nextInt(DashDesign.TALL - fresh.h() + 1)).styled(random.nextInt(kind.styles));
        for (char color : kind.colors.toCharArray()) {
            fresh = fresh.colored(color, any(DashColor.values(), random));
        }
        return fresh;
    }

    /** One with anything at all on it, wherever there's room. */
    private static DashDesign any(RandomSource random) {
        DashDesign.Draft on = new DashDesign.Draft().form(any(DashForm.values(), random))
                .bent(any(DashDesign.Edge.values(), random), any(DashDesign.Lean.values(), random), any(DashDesign.Wrap.values(), random), any(DashDesign.Brow.values(), random))
                .clad(any(Finish.values(), random), any(DashColor.values(), random), any(Finish.values(), random), any(DashColor.values(), random), any(DashColor.values(), random))
                .named("MY DASH 2000 and more".substring(0, random.nextInt(20)));
        for (int i = 0; i < 90; i++) {
            Thing thing = some(any(Thing.Kind.values(), random), random);
            DashDesign so = on.done();
            if (so.things.size() < DashDesign.MOST && so.count(thing.kind()) < thing.kind().most && so.fits(thing) && so.things.stream().noneMatch(other -> other.hits(thing)) && so.code().length() < 900) {
                on.put(thing);
            }
        }
        return on.done();
    }

    // ---- drawing them ----

    /** What's been drawn comes back the same out of a code, a save and a packet, and nonsense isn't a dashboard. */
    @GameTest(template = EMPTY)
    public static void dashboardCodesComeBack(GameTestHelper helper) {
        RandomSource random = RandomSource.create(8L);
        for (int i = 0; i < 200; i++) {
            DashDesign design = any(random);
            check(helper, design.equals(DashDesign.of(design.code())), "the same: " + design + " by " + design.code());
            check(helper, design.equals(DashDesign.shared(design.share())) && design.share().startsWith("RKI1-"), "to a friend as well: " + design.share());
            check(helper, design.equals(design.draft().done()), "and drawn up again as it was");
            String text = design.share();
            int at = 5 + random.nextInt(text.length() - 5);
            String wrong = text.substring(0, at) + (text.charAt(at) == 'A' ? 'B' : 'A') + text.substring(at + 1);
            check(helper, DashDesign.shared(wrong) == null, "a letter wrong and it's not one: " + wrong);
            if (i < 30) {
                ItemStack stack = CustomPartItem.stack(Fitted.tight(part(design)).withColor(0x123456));
                var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
                ItemStack saved = ItemStack.CODEC.encodeStart(ops, stack).flatMap(tag -> ItemStack.CODEC.parse(ops, tag)).getOrThrow();
                check(helper, design.equals(CustomPartItem.of(saved).design()) && CustomPartItem.fitted(saved, 0).equals(CustomPartItem.fitted(stack, 0)), "it's kept, and so is its color");
                Build build = with(TYPE, design);
                RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
                Build.STREAM_CODEC.encode(buf, build);
                check(helper, Build.STREAM_CODEC.decode(buf).equals(build), "and told to everybody");
            }
        }
        for (String no : List.of("", "d", "d!!!!", "dAAAA", "d________", "bAAAAAAA", DashPreset.BLANK.design.code() + "AAAAAAAAAAAAAAAAAAAA")) {
            check(helper, DashDesign.of(no) == null, "not a dashboard: " + no);
        }
        check(helper, DashDesign.shared("RKD1-AAAA") == null && DashDesign.tidy("a much too long name for one").length() <= DashDesign.LONGEST_NAME, "nor's somebody else's code");
        helper.succeed();
    }

    /** All there are to start from can be made as they are; and what hangs over the edge, or is in the way of something else, can't. */
    @GameTest(template = EMPTY)
    public static void whatsLaidOutHasToFit(GameTestHelper helper) {
        for (DashPreset preset : DashPreset.values()) {
            DashDesign design = preset.design;
            check(helper, design.isWhole() && design.misplaced().isEmpty() && design.trouble() == null, preset + " is as it should be: " + (design.trouble() == null ? "" : design.trouble().getString()));
            check(helper, !design.materials().isEmpty() && design.code().length() < 700, preset + "'s made of something, and not too much to say");
        }
        Thing dial = at(Thing.Kind.DIAL, 90, 24, 20, 20);
        DashDesign.Draft on = new DashDesign.Draft().form(DashForm.STRAIGHT).put(dial);
        check(helper, on.done().isWhole(), "one dial's fine: " + on.done().trouble());
        check(helper, !new DashDesign.Draft().form(DashForm.STRAIGHT).put(dial.at(90, 0)).done().isWhole(), "not half off it");
        check(helper, !new DashDesign.Draft().form(DashForm.STRAIGHT).put(dial).put(at(Thing.Kind.SWITCH, 100, 30, 9, 12)).done().isWhole(), "nor under a switch");
        Thing panel = at(Thing.Kind.PANEL, 80, 22, 40, 24);
        check(helper, new DashDesign.Draft().form(DashForm.STRAIGHT).put(panel).put(dial).done().isWhole(), "but on a panel's where it belongs");
        helper.succeed();
    }

    /** Whatever's drawn, its shape is whole: nothing's nowhere, nothing's too big, and everything on it sticks out of its face. */
    @GameTest(template = EMPTY)
    public static void dashboardsHaveShapes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(4L);
        List<DashDesign> all = new ArrayList<>();
        for (DashPreset preset : DashPreset.values()) {
            all.add(preset.design);
        }
        for (int i = 0; i < 30; i++) {
            all.add(any(random));
        }
        for (DashDesign design : all) {
            PartMesh mesh = PartMesh.of(part(design).shape(), DashShapes.MODEL);
            check(helper, mesh.isMade(), "it's drawn by the game");
            for (int axis = 0; axis < 3; axis++) {
                check(helper, Float.isFinite(mesh.min[axis]) && Float.isFinite(mesh.max[axis]) && mesh.max[axis] - mesh.min[axis] > 1.0F && mesh.max[axis] - mesh.min[axis] < 48.0F,
                        design + " is " + mesh.min[axis] + " to " + mesh.max[axis] + " along " + axis);
            }
            DashMount mount = DashMount.alone(design, DashShapes.MODEL);
            check(helper, mount.plates.size() == design.things.size(), "a place for each thing");
            for (int i = 0; i < design.things.size(); i++) {
                DashFace.Plate plate = mount.plates.get(i);
                Thing thing = design.things.get(i);
                Vector3f out = plate.at(0.0F, 0.0F, 1.0F).sub(plate.at(0.0F, 0.0F, 0.0F));
                check(helper, out.z > 0.3F && plate.at(1.0F, 0.0F, 0.0F).sub(plate.at(-1.0F, 0.0F, 0.0F)).x > 0.0F, thing + " looks at whoever's behind it: " + out);
                Vector3f middle = plate.at(0.0F, 0.0F, 0.0F);
                check(helper, middle.x > mesh.min[0] && middle.x < mesh.max[0] && middle.y > mesh.min[1] && middle.y < mesh.max[1], thing + " is on it");
                if (DashMount.isForHands(thing)) {
                    int hit = mount.hit(plate.at(0.0F, 0.0F, 20.0F), out.negate(new Vector3f()).normalize());
                    check(helper, hit == i, "a hand finds " + thing + ", not " + hit);
                }
            }
        }
        helper.succeed();
    }

    // ---- making them ----

    /** What a hand does that wanders by {@code off} from the line. */
    private static byte[] saw(DashDesign design, float off) {
        Tracing tracing = DashWork.cutting(design);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; !tracing.isOver(); i++) {
            float[] at = tracing.target(0.0F);
            int input = Tracing.pack(at[0] + off * (float) Math.sin(i * 0.35), at[1] + off * (float) Math.cos(i * 0.27));
            tracing.step(input);
            out.write(input >> 8);
            out.write(input);
        }
        return out.toByteArray();
    }

    /** Every plug where it goes, with {@code wrong} tried where they don't first. */
    private static byte[] plugs(DashDesign design, int wrong) {
        Loom loom = new Loom(design);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int socket = 0; socket < loom.count(); socket++) {
            if (socket < wrong) {
                out.write(Loom.pack(loom.socket((socket + 1) % loom.count()), socket));
            }
            out.write(Loom.pack(loom.socket(socket), socket));
        }
        return out.toByteArray();
    }

    /** Any of them can be made well by somebody who's careful, comes out badly if they aren't, and always comes out the same. */
    @GameTest(template = EMPTY)
    public static void dashboardsWantCare(GameTestHelper helper) {
        java.util.Random random = new java.util.Random(12L);
        for (DashPreset preset : DashPreset.values()) {
            DashDesign design = preset.design;
            byte[] careful = saw(design, 0.004F);
            check(helper, careful.length <= (Tracing.LONGEST + Tracing.LEAD * 4) * 2, preset + " doesn't take forever: " + careful.length / 2);
            int best = DashWork.score(DashWork.cutting(design).after(careful, 9999), new Loom(design).after(plugs(design, 0)));
            check(helper, best >= 92, preset + " with care: " + best);
            int shaky = DashWork.score(DashWork.cutting(design).after(saw(design, 0.05F), 9999), new Loom(design).after(plugs(design, 0)));
            check(helper, shaky < best - 12, preset + " with a shaky hand: " + shaky);
            check(helper, DashWork.score(DashWork.cutting(design).after(new byte[0], 9999), new Loom(design).after(new byte[0])) <= 30, preset + " with nothing done");
            byte[] nonsense = new byte[careful.length];
            random.nextBytes(nonsense);
            check(helper, DashWork.score(DashWork.cutting(design).after(nonsense, 9999), new Loom(design).after(nonsense)) < 50, preset + " with just anything");
            Loom loom = new Loom(design);
            check(helper, (loom.count() == 0) == (design.wired() == 0) && loom.count() <= Loom.MOST, preset + " has its wires: " + loom.count());
            if (loom.count() > 0) {
                Loom burned = new Loom(design).after(plugs(design, 2));
                check(helper, new Loom(design).after(plugs(design, 0)).score() == 100 && burned.isOver() && burned.sparks() == 2 && burned.score() < 70, preset + "'s wires: " + burned.score());
                for (int a = 0; a < loom.count(); a++) {
                    for (int b = 0; b < a; b++) {
                        check(helper, !loom.wire(a).equals(loom.wire(b)), preset + ": no two wires are the same: " + loom.wire(a));
                    }
                }
            }
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, DashDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    private static DashMenu bench(GameTestHelper helper, ServerPlayer player) {
        BlockPos at = new BlockPos(3, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.DASH_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        DashMenu menu = DashMenu.create(6, player, helper.absolutePos(at));
        player.containerMenu = menu;
        return menu;
    }

    private static DashMakingPayload does(int action) {
        return DashMakingPayload.of(action);
    }

    /** From a drawing to a dashboard with a name on it: paid for, given back if it's thought better of, and gone once it's been cut. */
    @GameTest(template = EMPTY)
    public static void makesDashboards(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            DashDesign design = DashPreset.ROADSTER.design.draft().named("Mine").done();
            DashMenu menu = bench(helper, player);
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            DashDesign off = new DashDesign.Draft().form(DashForm.STRAIGHT).put(at(Thing.Kind.DIAL, 90, 0, 20, 20)).done();
            check(helper, menu.canMake(design) && !menu.canMake(off), "nor with a dial half off it");
            menu.act(player, DashMakingPayload.start(design, true));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, does(DashMakingPayload.STOP));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, does(DashMakingPayload.USED));
            menu.act(player, does(DashMakingPayload.STOP));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been cut is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = saw(design, 0.0F);
            pay(player, design);
            menu.start(design, true);
            menu.done(trace, plugs(design, 0));
            check(helper, menu.times() == 1 && menu.result() < 60, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length / 2);
            menu.done(trace, plugs(design, 0));
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, made.getHoverName().getString().contains("Mine"), "and one of its own: " + made.getHoverName().getString());
            check(helper, menu.result() >= 90 && menu.times() == 2 && AdvancementGameTests.earned(player, "on_the_dash"), "as good as an apprentice makes them: " + menu.result());
            check(helper, !AdvancementGameTests.earned(player, "all_the_switches") && !AdvancementGameTests.earned(player, "need_to_know"), "with not that much on it");
            // One with a great deal on it.
            player.setGameMode(GameType.CREATIVE);
            DashDesign.Draft full = new DashDesign.Draft().form(DashForm.STRAIGHT);
            for (int i = 0; i < 12; i++) {
                full.put(at(Thing.Kind.SWITCH, 4 + i * 15, 38, 8, 10));
                if (i < 8) {
                    full.put(at(Thing.Kind.DIAL, 4 + i * 20, 22, 12, 12));
                }
            }
            check(helper, full.done().isWhole(), "there's room for it all: " + (full.done().trouble() == null ? "" : full.done().trouble().getString()));
            menu.start(full.done(), false);
            menu.done(new byte[0], new byte[0]);
            check(helper, AdvancementGameTests.earned(player, "all_the_switches") && AdvancementGameTests.earned(player, "need_to_know"), "that's a lot of switches");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- in a car ----

    /** Every car that takes a dashboard takes one of these, right where it'd have the other; and everything on it's inside the car. */
    @GameTest(template = EMPTY)
    public static void everyCarTakesOne(GameTestHelper helper) {
        int many = 0;
        for (CarType type : CustomCarGameTests.frames()) {
            FrameKind frame = FrameKind.of(type);
            Build example = Examples.of(type);
            if (!example.has(PartSlot.DASHBOARD)) {
                continue;
            }
            Build bare = example.without(PartSlot.DASH_SCREEN).without(PartSlot.SWITCH_PANEL).without(PartSlot.GAUGES);
            for (DashPreset preset : new DashPreset[] {DashPreset.COMMAND, DashPreset.NEON}) {
                Fitted dash = Fitted.tight(part(preset.design));
                Component no = Assembly.refusal(frame, bare.without(PartSlot.DASHBOARD), PartSlot.DASHBOARD, dash);
                if (no != null) {
                    continue; // (what's not a car has a dashboard all its own)
                }
                many++;
                CustomCar car = CustomCarGameTests.car(helper, type);
                car.setBuild(bare);
                Vec3 was = car.partPosition(PartSlot.DASHBOARD);
                car.setBuild(bare.with(PartSlot.DASHBOARD, dash));
                DashMount mount = car.ownDash().mount();
                check(helper, mount != null && mount.plates.size() == preset.design.things.size(), type + " has it all");
                check(helper, car.partPosition(PartSlot.DASHBOARD).distanceTo(was) < 0.45, type + "'s is where the other was: " + car.partPosition(PartSlot.DASHBOARD).subtract(was));
                for (int i = 0; i < mount.plates.size(); i++) {
                    Vec3 at = car.ownDash().position(i).subtract(car.position());
                    check(helper, Math.abs(at.x) < car.across() / 2.0 && at.y > 0.2 && at.y < car.tall() && Math.abs(at.z) < car.length() / 2.0, type + "'s " + preset.design.things.get(i) + " is in the car: " + at);
                }
                car.discard();
            }
        }
        check(helper, many >= 30, "that's most of them: " + many);
        helper.succeed();
    }

    /** Whoever's in the driver's seat can point at every switch, and in the glovebox go nine things, which stay there; and fall out if there's no more glovebox. */
    @GameTest(template = EMPTY)
    public static void gloveboxesHoldThings(GameTestHelper helper) {
        CustomCar car = car(helper, CarType.VAN_FRAME, DashPreset.TRAIL_BOSS.design);
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            car.setOwner(player);
            CarDashboard dash = car.ownDash();
            DashDesign design = dash.design();
            int box = design.things.indexOf(design.first(Thing.Kind.GLOVEBOX));
            dash.touch(player, box);
            check(helper, !(player.containerMenu instanceof ChestMenu), "not from outside");
            check(helper, player.startRiding(car, true), "in they get");
            Vec3 eye = player.getEyePosition();
            for (int i = 0; i < design.things.size(); i++) {
                if (DashMount.isForHands(design.things.get(i))) {
                    Vec3 way = dash.position(i).subtract(eye);
                    int hit = dash.mount().hit(car.spot().toModel(eye).toVector3f(), car.spot().turn(way).toVector3f().normalize());
                    check(helper, hit == i, "from the seat, " + design.things.get(i) + " is there to be pointed at, not " + hit);
                }
            }
            dash.touch(player, box);
            check(helper, player.containerMenu instanceof ChestMenu chest && chest.getContainer().getContainerSize() == CarDashboard.SLOTS && dash.isOpen(), "open");
            dash.glovebox().setItem(4, new ItemStack(Items.COOKIE, 7));
            player.closeContainer();
            check(helper, !dash.isOpen() && AdvancementGameTests.earned(player, "gloves_optional"), "and shut");
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CustomCar again = CustomCarGameTests.car(helper, CarType.VAN_FRAME);
            again.load(saved);
            check(helper, again.ownDash().glovebox().getItem(4).getCount() == 7, "it's still in there tomorrow");
            again.setBuild(again.build().with(PartSlot.DASHBOARD, Fitted.tight(CustomParts.get("dash_basic"))));
            check(helper, again.ownDash().glovebox().isEmpty() && !again.ownDash().hasGlovebox(), "with no glovebox, there's nothing in it");
            check(helper, helper.getLevel().getEntitiesOfClass(ItemEntity.class, again.getBoundingBox().inflate(3.0), each -> each.getItem().is(Items.COOKIE)).stream().mapToInt(each -> each.getItem().getCount()).sum() == 7, "it fell out");
            again.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What the heater blows gets to people by the vents: all of it with enough of them, on both sides; less through fewer, or with some shut. */
    @GameTest(template = EMPTY)
    public static void ventsShareOutTheHeat(GameTestHelper helper) {
        DashDesign.Draft none = new DashDesign.Draft().form(DashForm.STRAIGHT);
        Thing vent = at(Thing.Kind.VENT, 10, 24, 24, 12);
        DashDesign one = none.done().draft().put(vent).done();
        DashDesign both = one.draft().put(vent.at(158, 24)).done();
        DashDesign four = both.draft().put(vent.at(60, 24)).put(vent.at(108, 24)).done();
        check(helper, none.done().air(0) < one.air(0) && one.air(0) < both.air(0) && both.air(0) <= four.air(0), "the more the better: " + none.done().air(0) + ", " + one.air(0) + ", " + both.air(0) + ", " + four.air(0));
        check(helper, none.done().air(0) > 0.1F && four.air(0) >= 1.0F && four.air(0) <= 1.25F, "but never nothing, nor much more than all: " + four.air(0));
        CustomCar car = car(helper, TYPE, both);
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.startRiding(car, true);
            check(helper, car.ownDash().air() == both.air(0), "both open");
            car.ownDash().touch(player, 1);
            check(helper, car.ownDash().isShut(1) && !car.ownDash().isShut(0) && car.ownDash().air() < both.air(0), "one shut: " + car.ownDash().air());
            CustomCar again = CustomCarGameTests.car(helper, TYPE);
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.ownDash().isShut(1) && !again.ownDash().isShut(0), "and it stays shut");
            again.discard();
            car.ownDash().touch(player, 1);
            check(helper, !car.ownDash().isShut(1) && car.ownDash().air() == both.air(0), "and open again");
            car.setBuild(Examples.of(TYPE));
            check(helper, car.ownDash().air() == 1.0F && car.ownDash().design() == null, "one that came ready made blows as it always has");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Its numbered switches work what's wired up to them, with no switch panel in the car; and how many there are is how many can be wired. */
    @GameTest(template = EMPTY)
    public static void itsSwitchesAreWiredUp(GameTestHelper helper) {
        Examples.Wild each = Examples.dashed("long_way_home");
        CustomCar car = CustomCarGameTests.car(helper, each.type());
        car.setBuild(each.build());
        car.setWiring(each.wiring());
        check(helper, !car.build().has(PartSlot.SWITCH_PANEL) && Wiring.switches(car) == 4 && Wiring.has(car, Source.SWITCH_4) && !Wiring.has(car, Source.SWITCH_5), "four of them: " + Wiring.switches(car));
        check(helper, car.ownDash().switchFor(1) >= 0 && car.ownDash().design().things.get(car.ownDash().switchFor(1)).job() == Job.WIRE_2 && car.ownDash().switchFor(6) == DashMount.NONE, "each knows which it is");
        car.setBuild(each.build().with(PartSlot.DASHBOARD, Fitted.tight(part(DashPreset.ROADSTER.design))));
        check(helper, Wiring.switches(car) == 0 && !Wiring.has(car, Source.SWITCH_1), "with none of those on it, there's nothing to switch");
        car.setBuild(car.build().with(PartSlot.SWITCH_PANEL, Fitted.tight(CustomParts.get("switches_toggle"))));
        check(helper, Wiring.switches(car) > 0, "but a panel does as well");
        helper.succeed();
    }

    /** One with a screen in it has all that a dash screen does, and doesn't take another. */
    @GameTest(template = EMPTY)
    public static void screensComeBuiltIn(GameTestHelper helper) {
        CustomCar car = car(helper, TYPE, DashPreset.NEON.design);
        FrameKind frame = FrameKind.of(TYPE);
        check(helper, CarDash.hasScreen(car.build()) && car.dash() != null, "it has one");
        Fitted other = Fitted.tight(CustomParts.get("screen_touch"));
        check(helper, Assembly.refusal(frame, car.build(), PartSlot.DASH_SCREEN, other) != null, "one's enough");
        Build plain = with(TYPE, DashPreset.HOT_ROD.design);
        check(helper, !CarDash.hasScreen(plain) && Assembly.refusal(frame, plain, PartSlot.DASH_SCREEN, other) == null, "with none in it, there's room for one on it");
        Build both = plain.with(PartSlot.DASH_SCREEN, other).without(PartSlot.DASHBOARD);
        check(helper, Assembly.refusal(frame, both, PartSlot.DASHBOARD, Fitted.tight(part(DashPreset.NEON.design))) != null, "and the other way around");
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            car.setCharge(1.0F);
            check(helper, !car.dash().isOn(), "with nobody in it, it's dark");
            player.startRiding(car, true);
        });
        Runnable gone = () -> leave(helper, player);
        helper.runAfterDelay(4, () -> run(helper, gone, () -> {
            check(helper, car.dash().isOn(), "and then it isn't: " + car.hasCurrent() + ", " + car.isVehicle());
            gone.run();
            helper.succeed();
        }));
    }

    /** The three finished cars are whole, take every part they have, and everything they're wired up to works. */
    @GameTest(template = EMPTY)
    public static void theDashedCarsAreAllThere(GameTestHelper helper) {
        check(helper, Examples.dashed().size() == 3, "three of them");
        for (Examples.Wild each : Examples.dashed()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            Build put = Build.EMPTY;
            for (PartSlot slot : each.build().slots()) {
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + (no == null ? "" : no.getString()));
                put = put.with(slot, each.build().get(slot));
            }
            CustomCar car = CustomCarGameTests.car(helper, each.type());
            car.setBuild(each.build());
            check(helper, car.ownDash().design() != null && !car.ownDash().design().name.isEmpty(), each.id() + " has one of its own");
            for (Wiring wiring : car.build().has(PartSlot.FUSE_BOX) ? List.of(each.wiring(), WiringWork.suggest(car)) : List.<Wiring>of()) {
                car.setWiring(wiring);
                check(helper, wiring.circuits().size() <= Wiring.box(car), each.id() + " has room for it all");
                for (Circuit circuit : wiring.circuits()) {
                    int amps = Device.amps(car, circuit.devices());
                    check(helper, circuit.isLive() && Wiring.has(car, circuit.source()) && (circuit.devices() & ~Device.on(car)) == 0 && amps <= circuit.fuse() && circuit.fuse() <= circuit.rating(),
                            each.id() + ": " + circuit + " draws " + amps);
                }
            }
            car.discard();
        }
        helper.succeed();
    }

    // ---- words ----

    private static void words(Component said, List<String> keys) {
        if (said.getContents() instanceof TranslatableContents contents) {
            keys.add(contents.getKey());
            for (Object arg : contents.getArgs()) {
                if (arg instanceof Component inner) {
                    words(inner, keys);
                }
            }
        }
        said.getSiblings().forEach(each -> words(each, keys));
    }

    /** Everything there is to read has words, everything with a sign on it has that, and everything there is to use can be made. */
    @GameTest(template = EMPTY)
    public static void dashboardsHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.dash_bench", "container.reikocars.glovebox", "block.reikocars.dash_bench", "jei.reikocars.about.dash_bench", "jei.reikocars.about.dash_handmade"));
        for (DashPreset preset : DashPreset.values()) {
            words(preset.displayName(), keys);
            words(part(preset.design).displayName(), keys);
            PartText.stats(part(preset.design), Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (DashColor each : DashColor.values()) {
            words(each.displayName(), keys);
        }
        for (Finish each : Finish.values()) {
            words(each.displayName(), keys);
        }
        for (Reading each : Reading.values()) {
            words(each.displayName(), keys);
        }
        for (Warning each : Warning.values()) {
            words(each.displayName(), keys);
            check(helper, !DashIcons.boxes(each.icon()).isEmpty(), "a sign for " + each);
        }
        for (Job each : Job.values()) {
            words(each.displayName(), keys);
            check(helper, each.icon() == null || each.icon().length() <= 1 || !DashIcons.boxes(each.icon()).isEmpty(), "a sign for " + each);
        }
        for (DashForm each : DashForm.values()) {
            words(each.displayName(), keys);
        }
        for (DashDesign.Edge each : DashDesign.Edge.values()) {
            words(each.displayName(), keys);
        }
        for (DashDesign.Lean each : DashDesign.Lean.values()) {
            words(each.displayName(), keys);
        }
        for (DashDesign.Wrap each : DashDesign.Wrap.values()) {
            words(each.displayName(), keys);
        }
        for (DashDesign.Brow each : DashDesign.Brow.values()) {
            words(each.displayName(), keys);
        }
        for (Thing.Kind kind : Thing.Kind.values()) {
            words(kind.displayName(), keys);
            keys.add("dashboard.reikocars.kind." + kind.key() + ".hint");
            for (int i = 0; i < kind.styles && kind.styles > 1; i++) {
                keys.add("dashboard.reikocars.style." + kind.key() + "." + i);
            }
            for (char color : kind.colors.toCharArray()) {
                keys.add("dashboard.reikocars.color_of." + kind.key() + "." + color);
            }
        }
        for (String row : List.of("preset", "form", "edge", "lean", "wrap", "brow", "top", "face", "shows", "warns", "does", "made_of", "look", "size")) {
            keys.add("gui.reikocars.dash.row." + row);
            keys.add("gui.reikocars.dash.row." + row + ".hint");
        }
        for (String verdict : List.of("good", "shaky", "off", "gaps", "sparks")) {
            keys.add("gui.reikocars.dash.verdict." + verdict);
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        // (Those that are said shorter where there's no room are shorter.)
        for (String key : words.keySet()) {
            if (key.startsWith("dashboard.reikocars.") && key.endsWith(".short")) {
                String all = key.substring(0, key.length() - 6);
                check(helper, words.has(all) && words.get(key).getAsString().length() < words.get(all).getAsString().length(), key + " is short for " + all);
            }
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("dash_bench"));
        check(helper, recipe.isPresent() && recipe.get().value().getResultItem(helper.getLevel().registryAccess()).is(ModItems.DASH_BENCH.get()), "there's a recipe for the bench");
        check(helper, ModBlocks.DASH_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        check(helper, words.has("item.reikocars." + DashDesign.PART.toLowerCase(Locale.ROOT)), "and a name for what it makes");
        helper.succeed();
    }
}
