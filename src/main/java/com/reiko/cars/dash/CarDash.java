package com.reiko.cars.dash;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.wiring.Device;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car's dash screen keeps: the songs that have been copied on to it, who's called, and whether it wants to be left alone. What's
 * drawn on it, and its map, are each player's own (client/dash); its phone is {@link CarPhones}.
 */
public final class CarDash {
    /** How many songs there's room for, and how many calls it remembers. */
    public static final int SONGS = 12;
    private static final int CALLS = 8;
    /** The quiet between one song and the next, in ticks. */
    private static final int PAUSE = 20;

    /** Somebody called it, or it called them. */
    public record Recent(UUID car, String name, Way way, long time) {
        public enum Way {
            OUT, IN, MISSED
        }
    }

    private final CustomCar car;
    private final List<Recent> recents = new ArrayList<>();
    // As last worked out from what's synced.
    @Nullable
    private CompoundTag from;
    private List<ItemStack> songs = List.of();

    public CarDash(CustomCar car) {
        this.car = car;
    }

    // ---- whether it's on ----

    /** The part of {@code build} that has a screen in it: one that's been put on the dashboard, or the dashboard itself, if it's one of somebody's own that has one. Null if there's none. */
    @Nullable
    public static CustomPart screen(com.reiko.cars.custom.Build build) {
        CustomPart screen = build.part(PartSlot.DASH_SCREEN);
        CustomPart dash = screen == null ? build.part(PartSlot.DASHBOARD) : null;
        return dash != null && dash.stat("screen") > 0.0F ? dash : screen;
    }

    public static boolean hasScreen(com.reiko.cars.custom.Build build) {
        return screen(build) != null;
    }

    /** Whether it has a screen, and that's lit: one that's plugged in is while there's somebody in the car or its engine's running; the rest go by the wiring. */
    public boolean isOn() {
        CustomPart screen = screen(car.build());
        return screen != null && lit(screen, Device.SCREEN);
    }

    /** Whether it has a dashcam, and that's on. */
    public boolean isRecording() {
        CustomPart camera = car.build().part(PartSlot.DASHCAM);
        return camera != null && lit(camera, Device.DASHCAM);
    }

    private boolean lit(CustomPart part, Device device) {
        return part.stat("socket") > 0.0F ? car.hasCurrent() && (car.isEngineRunning() || car.isVehicle()) : car.isPowered(device);
    }

    // ---- what's kept ----

    /** The songs on it, in order: a disc of each. */
    public List<ItemStack> songs() {
        CompoundTag now = car.dashTag();
        if (now != from) {
            from = now;
            List<ItemStack> read = new ArrayList<>();
            for (Tag each : now.getList("Songs", Tag.TAG_COMPOUND)) {
                ItemStack.parse(car.registryAccess(), each).filter(CarRadio::playable).ifPresent(read::add);
            }
            songs = List.copyOf(read);
        }
        return songs;
    }

    /** The disc in the radio's slot, for those who can only see the car. */
    public ItemStack slot() {
        return ItemStack.parseOptional(car.registryAccess(), car.dashTag().getCompound("Slot"));
    }

    /** Which of them is on, or was last. */
    public int at() {
        return songs().isEmpty() ? 0 : Math.floorMod(car.dashTag().getInt("At"), songs().size());
    }

    public boolean isShuffled() {
        return car.dashTag().getBoolean("Shuffle");
    }

    /** Whether what's playing comes from it, and not from the radio or the disc in its slot. */
    public boolean isPlaying() {
        return car.dashTag().getBoolean("Playing") && CarRadio.on(car.radioState()) && CarRadio.source(car.radioState()) == CarRadio.DISC;
    }

    /** Whether nobody can call it. */
    public boolean isQuiet() {
        return car.dashTag().getBoolean("Quiet");
    }

    private void change(java.util.function.Consumer<CompoundTag> how) {
        CompoundTag tag = car.dashTag().copy();
        how.accept(tag);
        car.setDashTag(tag);
    }

    private void setSongs(List<ItemStack> to) {
        ListTag list = new ListTag();
        to.forEach(song -> list.add(song.save(car.registryAccess())));
        change(tag -> tag.put("Songs", list));
    }

    public void setQuiet(boolean quiet) {
        change(tag -> tag.putBoolean("Quiet", quiet));
    }

    // ---- music ----

    /** What {@code disc} plays. */
    @Nullable
    public static JukeboxSong song(CustomCar car, ItemStack disc) {
        Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(car.registryAccess(), disc);
        return song.map(Holder::value).orElse(null);
    }

    /** Copies the disc in the radio's slot, or in {@code player}'s hand. They keep the disc. Says why not, if it can't. */
    @Nullable
    public Component copy(ServerPlayer player) {
        ItemStack disc = CarRadio.playable(car.radioDisc().getItem(0)) ? car.radioDisc().getItem(0) : player.getMainHandItem();
        if (!CarRadio.playable(disc) || song(car, disc) == null) {
            return Component.translatable("dash.reikocars.music.no_disc");
        }
        ItemStack one = new ItemStack(disc.getItem());
        one.set(DataComponents.JUKEBOX_PLAYABLE, disc.get(DataComponents.JUKEBOX_PLAYABLE));
        List<ItemStack> now = new ArrayList<>(songs());
        if (now.stream().anyMatch(song -> ItemStack.isSameItemSameComponents(song, one))) {
            return Component.translatable("dash.reikocars.music.got_it");
        }
        if (now.size() >= SONGS) {
            return Component.translatable("dash.reikocars.music.full", SONGS);
        }
        now.add(one);
        setSongs(now);
        if (now.size() >= 5) {
            CarAdvancements.award(player, "five_songs");
        }
        return null;
    }

    public void erase(int index) {
        List<ItemStack> now = new ArrayList<>(songs());
        if (index < 0 || index >= now.size()) {
            return;
        }
        int at = at();
        boolean on = index == at && isPlaying();
        now.remove(index);
        setSongs(now);
        change(tag -> tag.putInt("At", index < at ? at - 1 : at));
        if (on) {
            if (now.isEmpty()) {
                stop();
            } else {
                play(at());
            }
        }
    }

    /** Plays number {@code index}. */
    public void play(int index) {
        List<ItemStack> all = songs();
        if (all.isEmpty()) {
            return;
        }
        int at = Math.floorMod(index, all.size());
        change(tag -> {
            tag.putInt("At", at);
            tag.putBoolean("Playing", true);
        });
        int state = car.radioState();
        car.setRadioState(CarRadio.pack(true, CarRadio.DISC, CarRadio.volume(state), CarRadio.bass(state)));
        car.showDisc(all.get(at));
        car.restartRadio();
    }

    /** Back to whatever disc is in the slot, if there's one. */
    public void stop() {
        change(tag -> tag.putBoolean("Playing", false));
        car.showDisc(car.radioDisc().getItem(0));
        int state = car.radioState();
        car.setRadioState(CarRadio.pack(false, CarRadio.source(state), CarRadio.volume(state), CarRadio.bass(state)));
    }

    public void shuffle() {
        change(tag -> tag.putBoolean("Shuffle", !tag.getBoolean("Shuffle")));
    }

    /** On to the next one, or back to the one before. */
    public void skip(int by) {
        int count = songs().size();
        if (count == 0) {
            return;
        }
        int next = isShuffled() && count > 2 ? at() + 1 + car.getRandom().nextInt(count - 1) : at() + by;
        play(next);
    }

    // ---- every tick ----

    /** On the server. */
    public void tick() {
        if (car.tickCount % 10 == 0 && hasScreen(car.build()) && !ItemStack.matches(car.radioDisc().getItem(0), slot())) {
            Tag disc = car.radioDisc().getItem(0).saveOptional(car.registryAccess());
            change(tag -> tag.put("Slot", disc));
        }
        if (!car.dashTag().getBoolean("Playing")) {
            return;
        }
        List<ItemStack> all = songs();
        if (all.isEmpty() || !hasScreen(car.build()) || !ItemStack.isSameItemSameComponents(all.get(at()), car.radioDiscPlaying())) {
            // Somebody's put a disc in the slot, or the screen's gone: it's the radio's again.
            change(tag -> tag.putBoolean("Playing", false));
            car.showDisc(car.radioDisc().getItem(0));
            return;
        }
        if (all.size() > 1 && isPlaying() && car.tickCount % 5 == 0) {
            JukeboxSong song = song(car, all.get(at()));
            if (song == null || car.level().getGameTime() - car.radioStart() >= song.lengthInTicks() + PAUSE) {
                skip(1);
            }
        }
    }

    // ---- its phone's list of calls ----

    public List<Recent> recents() {
        return List.copyOf(recents);
    }

    void called(UUID other, String name, Recent.Way way) {
        recents.removeIf(recent -> recent.car().equals(other) && recent.way() == way);
        recents.addFirst(new Recent(other, name, way, car.level().getGameTime()));
        while (recents.size() > CALLS) {
            recents.removeLast();
        }
    }

    /** Everybody aboard. */
    public List<ServerPlayer> aboard() {
        List<ServerPlayer> out = new ArrayList<>();
        for (var rider : car.getPassengers()) {
            if (rider instanceof ServerPlayer player) {
                out.add(player);
            }
        }
        return out;
    }

    /** Whose car it is to somebody it calls: whoever's in it, the driver first. */
    public String callerName() {
        List<ServerPlayer> aboard = aboard();
        if (aboard.isEmpty()) {
            return car.ownerName();
        }
        StringBuilder names = new StringBuilder();
        for (Player player : aboard.subList(0, Math.min(2, aboard.size()))) {
            names.append(names.isEmpty() ? "" : ", ").append(player.getGameProfile().getName());
        }
        return names + (aboard.size() > 2 ? " +" + (aboard.size() - 2) : "");
    }

    // ---- saved ----

    /** What goes with the car when it's picked up. */
    public CompoundTag kept() {
        CompoundTag tag = car.dashTag().copy();
        tag.remove("Playing");
        tag.remove("Slot");
        return tag;
    }

    public void keep(CompoundTag tag) {
        tag.remove("Playing");
        car.setDashTag(tag);
    }

    public CompoundTag save() {
        CompoundTag tag = car.dashTag().copy();
        if (!recents.isEmpty()) {
            ListTag list = new ListTag();
            for (Recent recent : recents) {
                CompoundTag one = new CompoundTag();
                one.putUUID("Car", recent.car());
                one.putString("Name", recent.name());
                one.putInt("Way", recent.way().ordinal());
                one.putLong("Time", recent.time());
                list.add(one);
            }
            tag.put("Calls", list);
        }
        return tag;
    }

    /** After the radio's been loaded: if it was playing one of these, it still is. */
    public void load(CompoundTag tag) {
        recents.clear();
        for (Tag each : tag.getList("Calls", Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) each;
            if (one.hasUUID("Car")) {
                recents.add(new Recent(one.getUUID("Car"), one.getString("Name"), Recent.Way.values()[Math.floorMod(one.getInt("Way"), 3)], one.getLong("Time")));
            }
        }
        CompoundTag kept = tag.copy();
        kept.remove("Calls");
        car.setDashTag(kept);
        if (kept.getBoolean("Playing") && !songs().isEmpty()) {
            car.showDisc(songs().get(at()));
        }
    }
}
