package com.reiko.cars.client.guide;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.GpsClient;
import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.guide.BuildSteps;
import com.reiko.cars.guide.BuildSteps.Task;
import com.reiko.cars.guide.FirstBuild;
import com.reiko.cars.guide.FirstBuilds;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * What to do next in a build the player's being walked through: on a panel at the top left, with how far along they are, what it takes and why it
 * matters; and in the world, with the part's own ghost where it goes, and an arrow over whatever it's about.
 */
public final class FirstBuildHud {
    private static final int WIDTH = 164;
    private static final int GOLD = 0xFFFFC83D;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GRAY = 0xFFB4BEC9;
    private static final int GREEN = 0xFF6BE37A;
    private static final int RED = 0xFFFF8A7A;
    /** How many different things it lists before "and so many more". */
    private static final int MOST = 6;
    /** How often it looks again, in ticks. */
    private static final int EVERY = 4;

    @Nullable
    private static BuildSteps.Now now;
    @Nullable
    private static CustomCar car;
    @Nullable
    private static BlockPos bench;
    /** What's to be found yet, to make what's to be made now. */
    private static List<SizedIngredient> lacking = List.of();
    private static int ticks;
    /** When the step last changed, for the panel to say so. */
    private static long changed;

    private FirstBuildHud() {
    }

    /** What's next, or null if there's no build they're being shown (or it's as good as done). */
    @Nullable
    public static BuildSteps.Now now() {
        return now;
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || !FirstBuild.of(player).isOn()) {
            now = null;
            car = null;
            return;
        }
        if (++ticks % EVERY != 0) {
            return;
        }
        look(player);
    }

    /** Works out again where they've got to. */
    public static void look(LocalPlayer player) {
        FirstBuild guide = FirstBuild.of(player);
        BuildSteps.Now before = now;
        car = BuildSteps.car(player, guide);
        now = BuildSteps.now(player, guide, car);
        if (before == null || now == null || before.task() != now.task() || before.slot() != now.slot() || before.chapter() != now.chapter()) {
            changed = net.minecraft.Util.getMillis();
        }
        if (ticks % (EVERY * 5) == 0 || before == null || now != null && before.task() != now.task()) {
            net.minecraft.world.level.block.Block own = now != null && now.task() == Task.MOUNT_TIRE ? com.reiko.cars.registry.ModBlocks.TIRE_MACHINE.get() : now != null && (now.task() == Task.MAKE_OWN || now.task() == Task.FRAME) ? BuildSteps.madeAt(now.needs().getFirst().stack()) : null;
            bench = own == null ? BuildSteps.bench(player) : BuildSteps.bench(player, own);
        }
        lacking = now == null || now.task() != Task.MAKE && now.task() != Task.FRAME ? List.of() : lacking(player, guide, now);
    }

    /** What the player's short of, for what {@code now} has them make. */
    private static List<SizedIngredient> lacking(LocalPlayer player, FirstBuild guide, BuildSteps.Now now) {
        List<RecipeHolder<PartRecipe>> recipes = PartRecipe.sorted(player.level().getRecipeManager());
        List<SizedIngredient> all = new ArrayList<>();
        for (BuildSteps.Need need : now.needs()) {
            int recipe = need.met() ? -1 : FirstBuilds.recipe(recipes, need, guide.plan());
            if (recipe < 0) {
                continue;
            }
            for (SizedIngredient material : recipes.get(recipe).value().materials(FirstBuilds.grade(guide.plan(), need))) {
                int count = material.count() * (need.needed() - need.have());
                int at = 0;
                while (at < all.size() && !all.get(at).ingredient().equals(material.ingredient())) {
                    at++;
                }
                if (at == all.size()) {
                    all.add(new SizedIngredient(material.ingredient(), count));
                } else {
                    all.set(at, new SizedIngredient(material.ingredient(), all.get(at).count() + count));
                }
            }
        }
        List<SizedIngredient> out = new ArrayList<>();
        for (SizedIngredient material : all) {
            int have = player.getInventory().items.stream().filter(material.ingredient()).mapToInt(ItemStack::getCount).sum();
            if (have < material.count() && !player.hasInfiniteMaterials()) {
                out.add(new SizedIngredient(material.ingredient(), material.count() - have));
            }
        }
        return out;
    }

    /** Why a car needs a part of this sort, or null if nobody's written it down. */
    @Nullable
    public static Component why(PartKind kind) {
        String key = "part_why.reikocars." + kind.name().toLowerCase(Locale.ROOT);
        return I18n.exists(key) ? Component.translatable(key) : null;
    }

    // ---- the panel ----

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        BuildSteps.Now at = now;
        if (player == null || at == null || minecraft.options.hideGui || minecraft.screen != null || minecraft.getDebugOverlay().showDebugScreen() || FirstBuild.of(player).hidden()) {
            return;
        }
        Font font = minecraft.font;
        int x = 6;
        int y = GpsClient.XAERO ? Math.min(118, graphics.guiHeight() / 2 - 30) : 6; // (Xaero's map is in that corner)
        int inner = WIDTH - 12;
        List<FormattedCharSequence> what = font.split(line(player, at), inner);
        Component why = at.why() != null ? at.why() : at.part() != null ? why(at.part().part().kind()) : null;
        if (why == null && at.task() == Task.MAKE) {
            String about = "first_build.reikocars.chapter." + at.chapter().name().toLowerCase(Locale.ROOT) + ".about";
            why = I18n.exists(about) ? Component.translatable(about) : null;
        }
        List<FormattedCharSequence> because = why == null ? List.of() : font.split(why, inner);
        List<BuildSteps.Need> needs = at.task() == Task.FIT || at.task() == Task.TIGHTEN || at.task() == Task.MOUNT_TIRE && bench != null ? List.of() : at.needs();
        int rows = Math.min(MOST, needs.size());
        int lack = lacking.isEmpty() ? 0 : 22 + (lacking.size() - 1) / 6 * 18;
        int height = 33 + what.size() * 9 + (rows == 0 ? 0 : rows * 13 + 3 + (needs.size() > rows ? 10 : 0)) + (lack == 0 ? 0 : lack + 10) + (because.isEmpty() ? 0 : because.size() * 9 + 3);
        graphics.fill(x, y, x + WIDTH, y + height, 0xC0101216);
        float fresh = 1.0F - Math.min(1.0F, (net.minecraft.Util.getMillis() - changed) / 900.0F);
        if (fresh > 0.0F) {
            graphics.fill(x, y, x + WIDTH, y + height, (int) (fresh * 70.0F) << 24 | 0xFFC83D);
        }
        graphics.fill(x, y, x + 2, y + height, GOLD);
        Component title = FirstBuild.of(player).plan().title();
        String count = at.done() + "/" + at.of();
        graphics.drawString(font, HandTools.fit(font, title, inner - font.width(count) - 4), x + 7, y + 5, GOLD, false);
        graphics.drawString(font, count, x + WIDTH - 5 - font.width(count), y + 5, GRAY, false);
        graphics.fill(x + 7, y + 15, x + WIDTH - 5, y + 17, 0xFF39414B);
        graphics.fill(x + 7, y + 15, x + 7 + (inner * at.done() / Math.max(1, at.of())), y + 17, GREEN);
        y += 20;
        graphics.drawString(font, at.chapter().displayName(), x + 7, y, GRAY, false);
        y += 10;
        for (FormattedCharSequence line : what) {
            graphics.drawString(font, line, x + 7, y, WHITE, false);
            y += 9;
        }
        if (rows > 0) {
            y += 3;
            for (BuildSteps.Need need : needs.subList(0, rows)) {
                graphics.fill(x + 7, y, x + 19, y + 12, 0x38FFFFFF);
                item(graphics, need.stack(), x + 7, y);
                String have = need.have() + "/" + need.needed();
                graphics.drawString(font, HandTools.fit(font, need.stack().getHoverName(), inner - 18 - font.width(have)), x + 22, y + 2, need.met() ? GRAY : WHITE, false);
                graphics.drawString(font, have, x + WIDTH - 5 - font.width(have), y + 2, need.met() ? GREEN : GOLD, false);
                y += 13;
            }
            if (needs.size() > rows) {
                graphics.drawString(font, Component.translatable("first_build.reikocars.more", needs.size() - rows), x + 22, y, GRAY, false);
                y += 10;
            }
        }
        if (lack > 0) {
            graphics.drawString(font, Component.translatable("first_build.reikocars.lacking"), x + 7, y + 2, RED, false);
            y += 12;
            for (int i = 0; i < lacking.size(); i++) {
                ItemStack[] items = lacking.get(i).getItems();
                if (items.length > 0) {
                    ItemStack stack = items[(int) (net.minecraft.Util.getMillis() / 1200L % items.length)];
                    int ix = x + 7 + i % 6 * 25;
                    int iy = y + i / 6 * 18;
                    graphics.renderItem(stack, ix, iy);
                    graphics.renderItemDecorations(font, stack, ix, iy, String.valueOf(lacking.get(i).count()));
                }
            }
            y += lack - 2;
        }
        y += because.isEmpty() ? 0 : 3;
        for (FormattedCharSequence line : because) {
            graphics.drawString(font, line, x + 7, y, at.why() != null ? RED : GRAY, false);
            y += 9;
        }
    }

    private static void item(GuiGraphics graphics, ItemStack stack, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(0.75F, 0.75F, 0.75F);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
    }

    /** What to do, in words. */
    private static Component line(LocalPlayer player, BuildSteps.Now at) {
        Minecraft minecraft = Minecraft.getInstance();
        Component use = minecraft.options.keyUse.getTranslatedKeyMessage();
        Component sneak = minecraft.options.keyShift.getTranslatedKeyMessage();
        FirstBuild guide = FirstBuild.of(player);
        return switch (at.task()) {
            case BENCH -> Component.translatable(at.needs().getFirst().met() ? "first_build.reikocars.bench.put" : "first_build.reikocars.bench");
            case FRAME, MAKE -> Component.translatable("first_build.reikocars." + at.task().name().toLowerCase(Locale.ROOT)
                    + (BuildSteps.madeAt(at.needs().getFirst().stack()) != null ? ".own" : bench == null ? ".away" : ""));
            case PUT_DOWN, KEY -> at.task().line(use, sneak);
            case GO_BACK -> {
                if (guide.at() == null || !guide.at().dimension().equals(player.level().dimension())) {
                    yield Component.translatable("first_build.reikocars.go_back.elsewhere");
                }
                Vec3 to = guide.at().pos().getCenter().subtract(player.position());
                yield at.task().line((int) to.horizontalDistance(), Component.translatable("first_build.reikocars.way." + way(to)));
            }
            case MAKE_OWN -> at.task().line(BuildSteps.madeAt(at.needs().getFirst().stack()).getName());
            case WELD -> Component.translatable(car != null && car.build().work().tacked() > 0 ? "first_build.reikocars.weld.joints" : "first_build.reikocars.weld");
            case FIT -> at.task().line(at.part().part().displayName(), use);
            case STAND -> Component.translatable(at.needs().getFirst().met() ? "first_build.reikocars.stand.put" : "first_build.reikocars.stand", Engines.name(at.part()));
            case MOUNT, FIT_IN -> at.task().line(at.part().part().displayName(), use);
            case TIGHTEN_IN -> at.task().line(at.part().part().displayName(), use, at.part().bolts(), at.part().part().kind().bolts);
            case TAKE_OFF -> at.task().line(Engines.name(at.part()), use, sneak);
            case LET_IN -> at.task().line(use, at.needs().stream().filter(need -> need.stack().is(ModItems.BODY_SECTION.get())).mapToInt(BuildSteps.Need::needed).sum());
            case LOWER_ROOF -> at.task().line(use, car == null || guide.plan() == null ? 0 : com.reiko.cars.welding.Welding.centimeters(guide.plan().build().work().form().chop() - car.build().work().form().chop()));
            case TIGHTEN -> at.task().line(at.part().part().displayName(), use, at.part().bolts(), at.part().part().kind().bolts);
            case FUEL -> Component.translatable(car != null && car.isElectric() ? "first_build.reikocars.fuel.electric" : "first_build.reikocars.fuel", car == null ? "" : car.fuelType().displayName());
            case DRIVE -> at.task().line(BuildSteps.DRIVE, car == null ? 0 : (int) car.odometer());
            default -> at.task().line();
        };
    }

    /** Which way {@code to} is: one of eight. */
    private static String way(Vec3 to) {
        Direction main = Direction.getNearest(to.x, 0.0, to.z);
        double along = main.getAxis() == Direction.Axis.X ? Math.abs(to.x) : Math.abs(to.z);
        double across = main.getAxis() == Direction.Axis.X ? to.z : to.x;
        if (Math.abs(across) < along * 0.41) {
            return main.getName();
        }
        boolean isX = main.getAxis() == Direction.Axis.X;
        String north = (isX ? to.z : main.getStepZ()) < 0 ? "north" : "south";
        return north + ((isX ? main.getStepX() : to.x) < 0 ? "west" : "east");
    }

    // ---- in the world ----

    public static void drawMarks(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        BuildSteps.Now at = now;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || player == null || at == null || minecraft.options.hideGui || FirstBuild.of(player).hidden()) {
            return;
        }
        float time = minecraft.level.getGameTime() % 24000 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        switch (at.task()) {
            case FRAME, MAKE, MAKE_OWN, MOUNT_TIRE -> {
                if (bench != null) {
                    arrow(event, Vec3.atBottomCenterOf(bench).add(0.0, 1.35, 0.0), time, 0xFFC83D);
                }
            }
            case FIT, TIGHTEN -> {
                if (car == null || car.isRemoved() || at.slot() == null || at.part() == null) {
                    return;
                }
                if (at.task() == Task.FIT && !at.part().part().equals(CustomPartItem.of(player.getMainHandItem()))) { // (with it in hand, there's a ghost already)
                    float beat = 0.6F + 0.2F * (float) Math.sin(time * 0.2);
                    HandTools.ghost(event, car, at.slot(), at.part().withBolts(0), (int) (beat * 255.0F) << 24 | 0x8FD0FF);
                }
                Vec3 spot = middle(at.slot(), at);
                if (spot != null) {
                    arrow(event, spot.add(0.0, at.slot() == PartSlot.HOOD || at.slot() == PartSlot.ROOF ? 0.35 : 0.5, 0.0), time, at.task() == Task.FIT ? 0x8FD0FF : 0xFFB43C);
                }
            }
            case MOUNT, FIT_IN, TIGHTEN_IN, TAKE_OFF -> {
                if (!(minecraft.level.getBlockEntity(at.stand()) instanceof EngineStandBlockEntity stand)) {
                    return;
                }
                if (at.task() == Task.FIT_IN && stand.engine() != null && !at.part().part().equals(CustomPartItem.of(player.getMainHandItem()))) {
                    float beat = 0.6F + 0.2F * (float) Math.sin(time * 0.2);
                    HandTools.ghost(event, stand, at.slot(), at.part().withBolts(0), (int) (beat * 255.0F) << 24 | 0x8FD0FF);
                }
                arrow(event, Vec3.atBottomCenterOf(at.stand()).add(0.0, stand.engine() == null ? 1.25 : 1.75, 0.0), time, at.task() == Task.FIT_IN ? 0x8FD0FF : 0xFFB43C);
            }
            case MEND, KEY, FUEL, DRIVE -> {
                if (car != null && !car.isRemoved() && !car.hasPassenger(player)) {
                    arrow(event, car.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false)).add(0.0, car.tall() + 0.35, 0.0), time, 0xFFC83D);
                }
            }
            default -> {
            }
        }
    }

    /** The middle of the part that goes in {@code slot}, in the world. */
    @Nullable
    private static Vec3 middle(PartSlot slot, BuildSteps.Now at) {
        float[] pixels = car.layout().middle(slot, at.part().part());
        return pixels == null ? null : car.spot().toWorld(pixels);
    }

    /** An arrow pointing down at {@code at}, bobbing and turning; it's seen through whatever's in front of it, faintly. */
    private static void arrow(RenderLevelStageEvent event, Vec3 at, float time, int rgb) {
        Vec3 eye = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(at.x - eye.x, at.y - eye.y + 0.08 * Math.sin(time * 0.18), at.z - eye.z);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(time * 4.0F % 360.0F));
        float size = (float) Math.max(1.0, at.distanceTo(eye) / 7.0);
        pose.scale(size, size, size);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        PoseStack.Pose last = pose.last();
        float w = 0.12F;
        float h = 0.2F;
        for (int side = 0; side < 4; side++) {
            double from = Math.PI / 2 * side;
            float ax = (float) Math.cos(from) * w;
            float az = (float) Math.sin(from) * w;
            float bx = (float) Math.cos(from + Math.PI / 2) * w;
            float bz = (float) Math.sin(from + Math.PI / 2) * w;
            int argb = 0xF0000000 | shade(rgb, side % 2 == 0 ? 1.0F : 0.78F);
            quad(consumer, last, argb, 0, 0, 0, ax, h, az, bx, h, bz, bx, h, bz); // the point
            quad(consumer, last, 0xF0000000 | shade(rgb, 0.62F), 0, h, 0, ax, h, az, bx, h, bz, bx, h, bz);
            float k = 0.42F;
            quad(consumer, last, argb, ax * k, h, az * k, ax * k, h * 2, az * k, bx * k, h * 2, bz * k, bx * k, h, bz * k); // and its shaft
            quad(consumer, last, argb, 0, h * 2, 0, ax * k, h * 2, az * k, bx * k, h * 2, bz * k, bx * k, h * 2, bz * k);
        }
        buffers.endBatch(RenderType.debugQuads());
        pose.popPose();
    }

    private static int shade(int rgb, float by) {
        return (int) ((rgb >> 16 & 255) * by) << 16 | (int) ((rgb >> 8 & 255) * by) << 8 | (int) ((rgb & 255) * by);
    }

    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, int argb, float... at) {
        for (int i = 0; i < 12; i += 3) {
            consumer.addVertex(pose, at[i], at[i + 1], at[i + 2]).setColor(argb);
        }
    }
}
