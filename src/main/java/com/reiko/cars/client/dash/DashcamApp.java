package com.reiko.cars.client.dash;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gps.GpsMath;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** What the dashcam sees now, a button to keep the last half minute of it, and everything that's been kept, to look at again. */
final class DashcamApp extends App {
    private static final float ROW = 16.0F;

    private List<Path> files = List.of();
    private float scroll;
    /** One that's about to be thrown out, if it's tapped again. */
    @Nullable
    private Path going;
    @Nullable
    private Clip clip;
    @Nullable
    private CompletableFuture<Clip> reading;

    /** Looks again at what's been kept. */
    void look() {
        try (Stream<Path> all = Files.isDirectory(Dashcam.folder()) ? Files.list(Dashcam.folder()) : Stream.empty()) {
            files = all.filter(file -> file.getFileName().toString().endsWith(".gif")).sorted(Comparator.comparing((Path file) -> file.getFileName().toString()).reversed()).limit(200).toList();
        } catch (IOException e) {
            files = List.of();
        }
    }

    @Override
    void opened(CustomCar car) {
        going = null;
        look();
    }

    @Override
    void tick(CustomCar car, boolean shown) {
        if (reading != null && reading.isDone()) {
            Clip read = reading.join();
            reading = null;
            if (read == null) {
                DashClient.say(Icon.CAMERA, Component.translatable("dash.reikocars.camera.not_read"));
            } else {
                shut();
                clip = read;
            }
        }
        if (!shown && clip != null) {
            shut();
        }
    }

    private void shut() {
        if (clip != null) {
            clip.close();
            clip = null;
        }
    }

    void play(Path file) {
        if (reading == null) {
            reading = CompletableFuture.supplyAsync(() -> Clip.read(file), Util.ioPool());
        }
    }

    boolean isPlaying() {
        return clip != null;
    }

    List<Path> files() {
        return files;
    }

    private void remove(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            ReikoCars.LOGGER.warn("Couldn't delete {}", file, e);
        }
        going = null;
        look();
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
        if (clip != null) {
            playback(canvas, room, clip);
            return;
        }
        boolean tall = canvas.isTall();
        float w = tall ? room.w() - 8.0F : 122.0F;
        float x = room.x() + 4.0F;
        float y = room.y() + 4.0F;
        float h = w * Dashcam.HIGH / Dashcam.WIDE;
        boolean has = car.build().has(PartSlot.DASHCAM);
        canvas.box(x - 1.0F, y - 1.0F, w + 2.0F, h + 2.0F, 3.0F, 0xFF05070A);
        if (has && Dashcam.isRecording()) {
            Dashcam.show(canvas, x, y, w, h);
            boolean blink = Util.getMillis() / 700L % 2L == 0L;
            canvas.box(x + 3.0F, y + 3.0F, 26.0F, 10.0F, 3.0F, 0x90000000);
            Strokes.circle(canvas.graphics, x + 8.0F, y + 8.0F, 2.5F, blink ? Canvas.RED : 0xFF6E2A28);
            canvas.text(Component.literal("REC"), x + 12.0F, y + 5.2F, 0.75F, Canvas.WHITE);
        } else {
            String why = !has ? "none" : CarsClientConfig.dashcamPictures() == 0 ? "turned_off" : Dashcam.canSee() ? "no_current" : "cant_see";
            canvas.lines(Component.translatable("dash.reikocars.camera." + why), x + 8.0F, y + h / 2.0F - 12.0F, w - 16.0F, 0.85F, Canvas.GRAY, 5, true);
        }
        y += h + 5.0F;
        if (has && Dashcam.isRecording()) {
            float held = Math.min(30.0F, Dashcam.seconds());
            canvas.button(Component.translatable("dash.reikocars.camera." + (Dashcam.isSaving() ? "saving" : "keep"), Math.round(held)), x, y, w, 17.0F, Dashcam.isSaving() ? Canvas.RAISED : 0xFF8E2C28, Canvas.WHITE,
                    Dashcam.isSaving() ? null : () -> Dashcam.save(false));
            y += 21.0F;
            canvas.lines(Component.translatable("dash.reikocars.camera." + (CarsClientConfig.dashcamSavesCrashes() ? "by_itself" : "by_hand")), x + 2.0F, y, w - 4.0F, 0.75F, Canvas.DIM, 3, true);
            y += 12.0F;
        }
        if (tall) {
            list(canvas, x, y + 2.0F, w, room.bottom() - y - 4.0F);
        } else {
            list(canvas, x + w + 4.0F, room.y() + 4.0F, room.w() - w - 12.0F, room.h() - 6.0F);
        }
    }

    private void list(Canvas canvas, float x, float y, float w, float h) {
        canvas.text(Component.translatable("dash.reikocars.camera.kept", files.size()), x + 2.0F, y + 1.0F, 0.85F, Canvas.GRAY);
        y += 11.0F;
        int rows = (int) ((h - 11.0F) / ROW);
        scroll = Mth.clamp(scroll, 0.0F, Math.max(0, files.size() - rows));
        for (int i = 0; i < rows && i + (int) scroll < files.size(); i++) {
            Path file = files.get(i + (int) scroll);
            float ry = y + i * ROW;
            float high = ROW - 2.0F;
            canvas.row(x, ry, w, high, false, () -> play(file));
            boolean crash = file.getFileName().toString().contains("_crash");
            canvas.icon(crash ? Icon.BELL : Icon.PLAY, x + 7.0F, ry + high / 2.0F, 8.0F, crash ? Canvas.RED : Canvas.WHITE);
            canvas.fit(Component.literal(Dashcam.when(file)), x + 13.0F, ry + 4.0F, w - 26.0F, 0.75F, Canvas.WHITE);
            canvas.icon(Icon.TRASH, x + w - 6.5F, ry + high / 2.0F, 8.5F, file.equals(going) ? Canvas.RED : 0xFF46525F);
            canvas.tappable(x + w - 13.0F, ry, 13.0F, high, () -> {
                if (file.equals(going)) {
                    remove(file);
                } else {
                    going = file;
                }
            });
        }
    }

    private void playback(Canvas canvas, Room room, Clip clip) {
        canvas.cover(room.x(), room.y(), room.w(), room.h());
        canvas.fill(room.x(), room.y(), room.w(), room.h(), 0xFF05070A);
        float w = Math.min(room.w(), (room.h() - 20.0F) * Dashcam.WIDE / Dashcam.HIGH);
        float h = w * Dashcam.HIGH / Dashcam.WIDE;
        float x = room.x() + (room.w() - w) / 2.0F;
        float y = room.y() + (room.h() - 20.0F - h) / 2.0F;
        clip.show(canvas, x, y, w, h);
        canvas.tappable(x, y, w, h, clip::playOrStop);
        float by = room.bottom() - 10.0F;
        canvas.round(Icon.BACK, room.x() + 12.0F, by, 8.0F, Canvas.CARD, Canvas.WHITE, this::shut);
        canvas.round(clip.isStopped() ? Icon.PLAY : Icon.PAUSE, room.x() + 32.0F, by, 8.0F, 0xFF23508F, Canvas.WHITE, clip::playOrStop);
        float bx = room.x() + 46.0F;
        float bw = room.w() - 46.0F - 52.0F;
        canvas.bar(bx, by - 2.0F, bw, 4.0F, clip.at() / clip.length(), Canvas.RED);
        canvas.tappable(bx, by - 8.0F, bw, 16.0F, (tx, ty) -> clip.to(tx / bw));
        canvas.right(Component.literal(GpsMath.duration(clip.at()) + " / " + GpsMath.duration(clip.length())), room.right() - 5.0F, by - 3.0F, 0.75F, Canvas.GRAY);
    }
}
