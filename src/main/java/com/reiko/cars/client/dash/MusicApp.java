package com.reiko.cars.client.dash;

import com.mojang.math.Axis;
import com.reiko.cars.client.RadioPlayer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.dash.CarDash;
import com.reiko.cars.gps.GpsMath;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.radio.RadioStation;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import org.jetbrains.annotations.Nullable;

/** Music: the radio's stations, the disc in its slot, and up to twelve songs copied off discs, to play one after another. */
final class MusicApp extends App {
    private static final float ROW = 16.0F;
    private static final int[] STATIONS = {0xFFE0489B, 0xFF4BB7D8, 0xFFD98A3A};

    private float scroll;
    /** A song that's about to be rubbed out, if it's tapped again. */
    private int going = -1;

    /** What it's coming from: "Neon FM 88.1", the disc in the slot, or their songs. */
    static Component source(CustomCar car) {
        int state = car.radioState();
        if (!CarRadio.on(state)) {
            return Component.translatable("dash.reikocars.music.off");
        }
        int source = CarRadio.source(state);
        return source < CarRadio.DISC ? RadioStation.values()[source].displayName().copy().append(" " + RadioStation.values()[source].frequency())
                : car.dash().isPlaying() ? Component.translatable("dash.reikocars.music.song_of", car.dash().at() + 1, car.dash().songs().size())
                : Component.translatable("dash.reikocars.music.disc");
    }

    private static void press(int button) {
        DashClient.send(new DashPayload(DashPayload.RADIO, button));
    }

    static void playOrPause(CustomCar car) {
        boolean on = CarRadio.on(car.radioState());
        if (on && car.dash().isPlaying()) {
            DashClient.send(new DashPayload(DashPayload.STOP));
        } else if (!on && CarRadio.source(car.radioState()) == CarRadio.DISC && car.dash().slot().isEmpty() && !car.dash().songs().isEmpty()) {
            DashClient.send(new DashPayload(DashPayload.PLAY, car.dash().at()));
        } else {
            press(CarRadio.BUTTON_POWER);
        }
    }

    /** The next song, or the next station. */
    static void skip(CustomCar car, int by) {
        int source = CarRadio.source(car.radioState());
        if (source == CarRadio.DISC) {
            DashClient.send(new DashPayload(DashPayload.SKIP, by));
        } else {
            press(CarRadio.BUTTON_SOURCE + Math.floorMod(source + by, CarRadio.DISC));
        }
    }

    @Override
    void opened(CustomCar car) {
        going = -1;
    }

    @Override
    void scroll(float by) {
        scroll -= Math.signum(by);
    }

    @Override
    void drag(float x, float y) {
        scroll -= y / ROW;
    }

    @Override
    void draw(Canvas canvas, Room room, CustomCar car) {
        boolean tall = canvas.isTall();
        float now = tall ? room.w() - 8.0F : 108.0F;
        playing(canvas, room.x() + 4.0F, room.y() + 4.0F, now, tall ? 116.0F : room.h() - 8.0F, car);
        if (tall) {
            list(canvas, room.x() + 4.0F, room.y() + 124.0F, room.w() - 8.0F, room.bottom() - room.y() - 126.0F, car);
        } else {
            list(canvas, room.x() + now + 8.0F, room.y() + 4.0F, room.w() - now - 12.0F, room.h() - 6.0F, car);
        }
    }

    /** What's on, with the buttons under it. */
    private void playing(Canvas canvas, float x, float y, float w, float h, CustomCar car) {
        canvas.box(x, y, w, h, 5.0F, Canvas.CARD);
        int state = car.radioState();
        boolean on = CarRadio.on(state);
        int source = CarRadio.source(state);
        float mid = x + w / 2.0F;
        float art = 21.0F;
        ItemStack disc = car.radioDiscPlaying();
        if (source < CarRadio.DISC) {
            canvas.box(mid - art, y + 6.0F, art * 2.0F, art * 2.0F, 6.0F, on ? STATIONS[source] : 0xFF39434F);
            canvas.middle(Component.literal(RadioStation.values()[source].frequency()), mid, y + 6.0F + art - 7.0F, art * 2.0F - 4.0F, 1.7F, Canvas.WHITE);
        } else {
            Strokes.circle(canvas.graphics, mid, y + 6.0F + art, art, 0xFF10151B);
            if (disc.isEmpty()) {
                canvas.icon(Icon.DISC, mid, y + 6.0F + art, art * 1.8F, Canvas.DIM);
            } else {
                canvas.flush();
                canvas.graphics.pose().pushPose();
                canvas.graphics.pose().translate(mid, y + 6.0F + art, 0.0F);
                if (on) {
                    canvas.graphics.pose().mulPose(Axis.ZP.rotationDegrees(net.minecraft.Util.getMillis() % 7200L / 20.0F));
                }
                canvas.graphics.pose().scale(2.4F, 2.4F, 0.1F);
                canvas.graphics.pose().translate(-8.0F, -8.0F, -150.0F);
                canvas.graphics.renderItem(disc, 0, 0);
                canvas.graphics.pose().popPose();
                canvas.flush();
            }
        }
        Component title = RadioPlayer.trackTitle(car);
        float ty = y + art * 2.0F + 11.0F;
        Component by = title == null ? Component.empty() : source < CarRadio.DISC || artist(title).isEmpty() ? source(car) : Component.literal(artist(title));
        canvas.middle(title != null ? song(title) : source(car), mid, ty, w - 8.0F, 1.0F, on ? Canvas.WHITE : Canvas.GRAY);
        canvas.middle(by, mid, ty + 10.0F, w - 8.0F, 0.8F, Canvas.GRAY);

        // How far along it is.
        float[] far = far(car, disc, source, on);
        float py = ty + 21.0F;
        if (far != null) {
            canvas.text(Component.literal(GpsMath.duration(far[0])), x + 5.0F, py - 2.0F, 0.7F, Canvas.GRAY);
            canvas.right(Component.literal(GpsMath.duration(far[1])), x + w - 5.0F, py - 2.0F, 0.7F, Canvas.GRAY);
            canvas.bar(x + 23.0F, py - 0.5F, w - 46.0F, 2.5F, far[0] / far[1], Canvas.AMBER);
        }
        float row = y + h - 26.0F;
        CarDash dash = car.dash();
        canvas.round(Icon.PREVIOUS, mid - 21.0F, row, 7.5F, Canvas.RAISED, Canvas.WHITE, () -> skip(car, -1));
        canvas.round(on ? Icon.PAUSE : Icon.PLAY, mid, row, 9.5F, 0xFF23508F, Canvas.WHITE, () -> playOrPause(car));
        canvas.round(Icon.NEXT, mid + 21.0F, row, 7.5F, Canvas.RAISED, Canvas.WHITE, () -> skip(car, 1));
        canvas.icon(Icon.SHUFFLE, mid + 40.0F, row, 11.0F, dash.isShuffled() ? Canvas.AMBER : Canvas.DIM);
        canvas.tappable(mid + 32.0F, row - 8.0F, 16.0F, 16.0F, () -> DashClient.send(new DashPayload(DashPayload.SHUFFLE)));

        // How loud, and how much of that's bass.
        float vy = y + h - 9.0F;
        float each = w / 2.0F;
        knob(canvas, x + 3.0F, vy, each - 5.0F, Icon.SOUND, CarRadio.volume(state) / (float) CarRadio.MAX_VOLUME, CarRadio.BUTTON_QUIETER, CarRadio.BUTTON_LOUDER);
        knob(canvas, x + each + 2.0F, vy, each - 5.0F, null, CarRadio.bass(state) / 10.0F, CarRadio.BUTTON_LESS_BASS, CarRadio.BUTTON_MORE_BASS);
    }

    private static void knob(Canvas canvas, float x, float y, float w, @Nullable Icon icon, float share, int less, int more) {
        if (icon == null) {
            canvas.middle(Component.translatable("dash.reikocars.music.bass"), x + 4.5F, y - 2.0F, 16.0F, 0.5F, Canvas.GRAY);
        } else {
            canvas.icon(icon, x + 4.5F, y, 9.0F, Canvas.GRAY);
        }
        canvas.icon(Icon.MINUS, x + 14.0F, y, 7.0F, Canvas.WHITE);
        canvas.bar(x + 19.0F, y - 1.25F, w - 27.0F, 2.5F, share, Canvas.BLUE);
        canvas.icon(Icon.PLUS, x + w - 3.5F, y, 7.0F, Canvas.WHITE);
        float half = x + 18.0F + (w - 26.0F) / 2.0F;
        canvas.tappable(x, y - 6.0F, half - x, 12.0F, () -> press(less));
        canvas.tappable(half, y - 6.0F, x + w - half, 12.0F, () -> press(more));
    }

    /** How many seconds into what's playing it is, and of how many. */
    @Nullable
    private static float[] far(CustomCar car, ItemStack disc, int source, boolean on) {
        if (!on) {
            return null;
        }
        long now = car.level().getGameTime();
        if (source < CarRadio.DISC) {
            RadioStation.Slot slot = RadioStation.values()[source].at(now);
            return slot == null ? null : new float[] {(float) slot.offsetSeconds(), (float) RadioStation.values()[source].playlist().get(slot.track()).seconds()};
        }
        JukeboxSong song = disc.isEmpty() ? null : CarDash.song(car, disc);
        if (song == null) {
            return null;
        }
        float length = song.lengthInSeconds();
        float at = Math.max(0L, now - car.radioStart()) / 20.0F;
        return new float[] {car.dash().isPlaying() ? Math.min(at, length) : Math.min(length, at % (length + CarRadio.DISC_PAUSE_TICKS / 20.0F)), length};
    }

    /** Everything there is to put on. */
    private void list(Canvas canvas, float x, float y, float w, float h, CustomCar car) {
        List<ItemStack> songs = car.dash().songs();
        ItemStack slot = car.dash().slot();
        int fixed = CarRadio.DISC + (slot.isEmpty() ? 0 : 1);
        int count = fixed + songs.size() + 1;
        int rows = (int) (h / ROW);
        scroll = Mth.clamp(scroll, 0.0F, Math.max(0, count - rows));
        int state = car.radioState();
        boolean on = CarRadio.on(state);
        for (int i = 0; i < rows && i + (int) scroll < count; i++) {
            int index = i + (int) scroll;
            float ry = y + i * ROW;
            float high = ROW - 2.0F;
            if (index < CarRadio.DISC) {
                RadioStation station = RadioStation.values()[index];
                boolean chosen = on && CarRadio.source(state) == index;
                canvas.row(x, ry, w, high, chosen, () -> press(CarRadio.BUTTON_SOURCE + index));
                Strokes.circle(canvas.graphics, x + 7.5F, ry + high / 2.0F, 4.0F, STATIONS[index]);
                canvas.fit(station.displayName(), x + 15.0F, ry + 3.5F, w - 42.0F, 0.9F, Canvas.WHITE);
                canvas.right(Component.literal(station.frequency()), x + w - 4.0F, ry + 4.0F, 0.8F, Canvas.GRAY);
            } else if (index < fixed) {
                boolean chosen = on && CarRadio.source(state) == CarRadio.DISC && !car.dash().isPlaying();
                canvas.row(x, ry, w, high, chosen, () -> {
                    if (car.dash().isPlaying()) {
                        DashClient.send(new DashPayload(DashPayload.STOP));
                    }
                    press(CarRadio.BUTTON_SOURCE + CarRadio.DISC);
                });
                canvas.icon(Icon.DISC, x + 7.5F, ry + high / 2.0F, 10.0F, Canvas.AMBER);
                canvas.fit(name(car, slot), x + 15.0F, ry + 3.5F, w - 18.0F, 0.9F, Canvas.WHITE);
            } else if (index < fixed + songs.size()) {
                int song = index - fixed;
                boolean chosen = car.dash().isPlaying() && car.dash().at() == song;
                canvas.row(x, ry, w, high, chosen, () -> {
                    going = -1;
                    DashClient.send(new DashPayload(DashPayload.PLAY, song));
                });
                canvas.middle(Component.literal(Integer.toString(song + 1)), x + 7.5F, ry + 4.0F, 12.0F, 0.8F, chosen ? Canvas.WHITE : Canvas.DIM);
                canvas.fit(name(car, songs.get(song)), x + 15.0F, ry + 3.5F, w - 30.0F, 0.9F, Canvas.WHITE);
                canvas.icon(Icon.TRASH, x + w - 7.0F, ry + high / 2.0F, 9.0F, going == song ? Canvas.RED : 0xFF46525F);
                canvas.tappable(x + w - 14.0F, ry, 14.0F, high, () -> {
                    if (going == song) {
                        DashClient.send(new DashPayload(DashPayload.ERASE, song));
                        going = -1;
                    } else {
                        going = song;
                    }
                });
            } else {
                canvas.row(x, ry, w, high, false, () -> DashClient.send(new DashPayload(DashPayload.COPY)));
                canvas.icon(Icon.PLUS, x + 7.5F, ry + high / 2.0F, 9.0F, Canvas.GREEN);
                canvas.fit(Component.translatable("dash.reikocars.music.copy", songs.size(), CarDash.SONGS), x + 15.0F, ry + 3.5F, w - 18.0F, 0.9F, Canvas.GREEN);
            }
        }
    }

    private static Component name(CustomCar car, ItemStack disc) {
        JukeboxSong song = CarDash.song(car, disc);
        return song == null ? disc.getHoverName() : song(song.description());
    }

    /** "Pigstep", out of "Lena Raine - Pigstep"; and who it's by. */
    static Component song(Component title) {
        String all = title.getString();
        int dash = all.indexOf(" - ");
        return dash < 0 ? title : Component.literal(all.substring(dash + 3));
    }

    private static String artist(Component title) {
        String all = title.getString();
        int dash = all.indexOf(" - ");
        return dash < 0 ? "" : all.substring(0, dash);
    }
}
