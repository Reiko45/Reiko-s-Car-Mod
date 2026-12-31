package com.reiko.cars.guide;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.network.FirstBuildPayload;
import com.reiko.cars.registry.ModAttachments;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The server's side of walking a player through a build: which car it is, and when it's done. */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class FirstBuilds {
    /** How often it looks, in ticks. */
    private static final int EVERY = 10;
    /** How far the car has to have got before its place is told again, in blocks. */
    private static final double MOVED = 4.0;

    private FirstBuilds() {
    }

    private static void set(ServerPlayer player, FirstBuild guide) {
        if (!guide.equals(FirstBuild.of(player))) {
            player.setData(ModAttachments.FIRST_BUILD, guide);
        }
    }

    /** Walks {@code player} through building {@code plan}, instead of whatever they were building. */
    public static void start(ServerPlayer player, Blueprint plan) {
        if (plan.build().isEmpty() || plan.isTrailer()) {
            return;
        }
        set(player, new FirstBuild(plan, null, null, false, FirstBuild.of(player).built()));
        look(player);
    }

    public static void handle(ServerPlayer player, FirstBuildPayload payload) {
        FirstBuild guide = FirstBuild.of(player);
        switch (payload.action()) {
            case FirstBuildPayload.START -> {
                Blueprint plan = Blueprint.read(payload.code()).blueprint();
                if (plan != null && !plan.isTrailer()) {
                    start(player, plan);
                }
            }
            case FirstBuildPayload.STOP -> set(player, new FirstBuild(null, null, null, false, guide.built()));
            case FirstBuildPayload.HIDE -> set(player, guide.withHidden(true));
            case FirstBuildPayload.SHOW -> set(player, guide.withHidden(false));
            case FirstBuildPayload.MAKE -> make(player, guide);
            default -> {
            }
        }
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % EVERY == 0 && FirstBuild.of(player).isOn()) {
            look(player);
        }
    }

    /** Sees how they're getting on. */
    public static void look(ServerPlayer player) {
        FirstBuild guide = FirstBuild.of(player);
        CustomCar car = BuildSteps.car(player, guide);
        if (car == null) {
            // Where it was, there's nothing any more: then it's been picked up, sold or blown up, and there's another frame to put down.
            if (guide.at() != null && guide.at().dimension().equals(player.level().dimension()) && guide.at().pos().closerToCenterThan(player.position(), 24.0)
                    && player.serverLevel().areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(guide.at().pos()))) {
                set(player, guide.withCar(null, null));
            }
            return;
        }
        if (!car.getUUID().equals(guide.car()) || guide.at() == null || !guide.at().dimension().equals(car.level().dimension()) || !guide.at().pos().closerToCenterThan(car.position(), MOVED)) {
            guide = guide.withCar(car.getUUID(), GlobalPos.of(car.level().dimension(), car.blockPosition()));
            set(player, guide);
        }
        if (BuildSteps.now(player, guide, car) == null) {
            finish(player, guide, car);
        }
    }

    private static void finish(ServerPlayer player, FirstBuild guide, CustomCar car) {
        set(player, new FirstBuild(null, null, null, false, guide.built() + 1));
        CarAdvancements.award(player, "first_build");
        player.displayClientMessage(Component.translatable("first_build.reikocars.done", car.kindName()).withStyle(ChatFormatting.GREEN), false);
        for (String next : List.of("tune", "look", "plan")) {
            player.displayClientMessage(Component.translatable("first_build.reikocars.next." + next).withStyle(ChatFormatting.GRAY), false);
        }
        player.level().playSound(null, car.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.0F);
        player.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, car.getX(), car.getY() + 1.2, car.getZ(), 30, 1.2, 0.5, 1.2, 0.0);
    }

    /** At the bench: makes whatever the step they're at is short of, as far as what they're carrying goes. */
    public static void make(ServerPlayer player, FirstBuild guide) {
        if (!(player.containerMenu instanceof PartsBenchMenu menu) || !menu.stillValid(player)) {
            return;
        }
        BuildSteps.Now now = BuildSteps.now(player, guide, BuildSteps.car(player, guide));
        if (now == null || now.task() != BuildSteps.Task.MAKE && now.task() != BuildSteps.Task.FRAME) {
            return;
        }
        for (BuildSteps.Need need : now.needs()) {
            int recipe = recipe(menu.recipes(), need, guide.plan());
            for (int i = need.have(); recipe >= 0 && i < need.needed(); i++) {
                if (!menu.clickMenuButton(player, PartsBenchMenu.button(recipe, grade(guide.plan(), need), false))) {
                    break;
                }
            }
        }
    }

    /** What to make {@code need} to. */
    public static Grade grade(Blueprint plan, BuildSteps.Need need) {
        CustomPart part = CustomPartItem.of(need.stack());
        return part == null ? Grade.STOCK : BuildSteps.grade(plan.build(), part);
    }

    /** Which of {@code recipes} makes {@code need}, or -1. */
    public static int recipe(List<RecipeHolder<PartRecipe>> recipes, BuildSteps.Need need, Blueprint plan) {
        CustomPart part = CustomPartItem.of(need.stack());
        for (ShoppingList.Line line : ShoppingList.of(plan, null, List.of()).lines()) {
            if (part == null ? line.isFrame() : part.listed().equals(line.part())) {
                return line.recipeIndex(recipes);
            }
        }
        return -1;
    }
}
