package com.reiko.cars.glass;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.WindowFitting;
import com.reiko.cars.glass.Glazing.Cut;
import com.reiko.cars.glass.Glazing.Pane;
import com.reiko.cars.network.GlazePayload;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Puts panes of glass in custom cars, and takes them out again. */
public final class Glazier {
    /** How far off a car can be worked on, in blocks, and what the server allows. */
    public static final double REACH = 5.0;
    private static final double MOST = 9.0;
    /** How many ticks it takes to cut a hole and put a pane in it; and to swap one for another, or take one out. */
    public static final int CUTTING = 36;
    public static final int SWAPPING = 16;

    private Glazier() {
    }

    public static Component say(String key, Object... with) {
        return Component.translatable("glass.reikocars.fit." + key, with);
    }

    /** Why {@code player} can't do anything to the windows of what's in {@code slot} of {@code car}; or null if they can. */
    @Nullable
    public static Component refusal(Player player, CustomCar car, PartSlot slot) {
        Component no = car.mayNot(player);
        if (no != null) {
            return no;
        }
        Opens opens = opens(slot);
        return car.isVehicle() ? Component.translatable("custom.reikocars.weld.everyone_out") : opens != null && car.openings().of(opens) > 0.02F ? say("shut_first") : null;
    }

    /** What moves what's in {@code slot}, if anything does. */
    @Nullable
    private static Opens opens(PartSlot slot) {
        int door = PartSlot.DOORS.indexOf(slot);
        return door >= 0 ? Opens.ALL[door] : switch (slot) {
            case ROOF -> Opens.TOP;
            case HOOD -> Opens.HOOD;
            case REAR_BODY, TRUNK_LID -> Opens.TRUNK;
            default -> null;
        };
    }

    /** {@code build} with {@code pane} where {@code spot} has it. */
    public static Build put(Build build, WindowFitting.Spot spot, Pane pane) {
        return put(build, spot.slot(), spot.against() == WindowFitting.Against.WINDOW ? GlazePayload.OWN : spot.against() == WindowFitting.Against.METAL ? GlazePayload.NEW : spot.which(),
                spot.cut() == null ? new Pane(pane.design(), pane.craft(), spot.flip()) : spot.cut().pane(), spot.cut());
    }

    private static Build put(Build build, PartSlot slot, int which, Pane pane, @Nullable Cut cut) {
        Fitted fitted = build.get(slot);
        Glazing glazing = glazing(fitted);
        glazing = which == GlazePayload.OWN ? glazing.withGlass(pane) : which == GlazePayload.NEW ? glazing.with(cut) : glazing.with(which, pane);
        return build.with(slot, fitted.withGlazing(glazing));
    }

    public static Glazing glazing(Fitted fitted) {
        return fitted.glazing() == null ? Glazing.NONE : fitted.glazing();
    }

    /** Does what somebody's client says they've done to a car's window. */
    public static void work(ServerPlayer player, CustomCar car, GlazePayload payload) {
        PartSlot slot = payload.partSlot();
        Fitted fitted = car.build().get(slot);
        ItemStack held = player.getItemInHand(payload.hand());
        if (car.isRemoved() || fitted == null || !car.frame().stock.isEmpty() || !Glazing.takes(fitted.part()) || !PaneItem.isForWindows(held)
                || player.getEyePosition().distanceTo(car.getBoundingBox().getCenter()) > MOST) {
            return;
        }
        Component no = refusal(player, car, slot);
        if (no != null) {
            player.displayClientMessage(no, true);
            return;
        }
        switch (payload.does()) {
            case GlazePayload.START -> sound(car, slot, held.is(ModItems.SUCTION_CUPS.get()) ? ModSounds.GLASS_SUCK.get() : payload.which() == GlazePayload.NEW ? ModSounds.GLASS_CUT.get() : ModSounds.GLASS_SLIDE.get(), 0.8F);
            case GlazePayload.PUT -> put(player, car, slot, payload, held);
            case GlazePayload.TAKE -> take(player, car, slot, payload.which(), held);
            default -> {
            }
        }
    }

    private static void sound(CustomCar car, PartSlot slot, SoundEvent sound, float volume) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, 0.95F + car.getRandom().nextFloat() * 0.1F);
    }

    private static boolean put(ServerPlayer player, CustomCar car, PartSlot slot, GlazePayload payload, ItemStack held) {
        PaneDesign design = PaneItem.of(held);
        Fitted fitted = car.build().get(slot);
        Glazing glazing = glazing(fitted);
        int which = payload.which();
        Cut cut = payload.cut().orElse(null);
        if (design == null || which >= glazing.cuts.size() || which != GlazePayload.OWN && cut == null) {
            return false;
        }
        Pane was = null;
        Pane now = new Pane(design, PaneItem.craft(held), cut != null && cut.pane().flip());
        if (which == GlazePayload.OWN) {
            was = glazing.glass;
        } else {
            // (What the client says goes only for where it is, and how much has been ground off it.)
            now = design.makes(cut.pane().design()) ? new Pane(cut.pane().design(), now.craft(), now.flip()) : now;
            if (which >= 0) {
                was = glazing.cuts.get(which).pane();
                cut = glazing.cuts.get(which);
                now = new Pane(now.design(), now.craft(), was.flip());
            }
            cut = cut.withPane(now);
            String no = WindowFitting.refusal(car.layout(), slot, cut, Math.max(which, -1));
            if (no != null) {
                player.displayClientMessage(say("no." + no), true);
                return false;
            }
        }
        if (now.equals(was)) {
            player.displayClientMessage(say("no.same"), true);
            return false;
        }
        car.setBuild(put(car.build(), slot, which, now, cut));
        held.consume(1, player);
        give(player, was);
        sound(car, slot, ModSounds.GLASS_SET.get(), 1.0F);
        player.displayClientMessage(say(which == GlazePayload.NEW ? "cut" : "put", now.design().displayName(), fitted.part().displayName()), true);
        CarAdvancements.award(player, which == GlazePayload.NEW ? "cut_window" : "new_glass");
        if (which == GlazePayload.NEW && now.design().opens && cut.side() == Glazing.Side.TOP) {
            CarAdvancements.award(player, "own_sunroof");
        }
        return true;
    }

    private static boolean take(ServerPlayer player, CustomCar car, PartSlot slot, int which, ItemStack held) {
        Fitted fitted = car.build().get(slot);
        Glazing glazing = glazing(fitted);
        if (!held.is(ModItems.SUCTION_CUPS.get()) || which >= glazing.cuts.size() || which < 0 && (which != GlazePayload.OWN || glazing.glass == null)) {
            return false;
        }
        Pane was = which < 0 ? glazing.glass : glazing.cuts.get(which).pane();
        glazing = which < 0 ? glazing.withGlass(null) : glazing.without(which);
        car.setBuild(car.build().with(slot, fitted.withGlazing(glazing.isPlain() ? null : glazing)));
        give(player, was);
        sound(car, slot, ModSounds.GLASS_OUT.get(), 1.0F);
        player.displayClientMessage(say(which < 0 ? "out_own" : "out", was.design().displayName()), true);
        return true;
    }

    private static void give(ServerPlayer player, @Nullable Pane pane) {
        if (pane != null) {
            player.getInventory().placeItemBackInInventory(PaneItem.stack(pane.design(), pane.craft()));
        }
    }
}
