package com.reiko.cars.client.dash;

import com.reiko.cars.car.FuelType;
import com.reiko.cars.client.GpsClient;
import com.reiko.cars.client.RadioPlayer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.radio.CarRadio;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** What comes up first: the time, how the car is, where it's going, and what's playing. */
final class HomeApp extends App {
    @Override
    void draw(Canvas canvas, Room room, CustomCar car) {
        boolean tall = canvas.isTall();
        float gap = 4.0F;
        float half = (room.w() - gap * 3.0F) / 2.0F;
        float x = room.x() + gap;
        float y = room.y() + gap;
        float top = tall ? 74.0F : 58.0F;
        float each = (room.h() - gap * (tall ? 5.0F : 4.0F) - top) / (tall ? 3.0F : 2.0F);

        // The time.
        canvas.box(x, y, half, top, 5.0F, Canvas.CARD);
        canvas.middle(Component.literal(DashClient.clock(car.level())), x + half / 2.0F, y + top / 2.0F - 19.0F, half - 8.0F, 2.8F, Canvas.WHITE);
        canvas.middle(Component.translatable("dash.reikocars.home.day", car.level().getDayTime() / 24000L + 1L), x + half / 2.0F, y + top / 2.0F + 6.0F, half - 8.0F, 0.9F, Canvas.GRAY);
        canvas.middle(com.reiko.cars.climate.Air.describe(car.climate().air()), x + half / 2.0F, y + top / 2.0F + 16.0F, half - 8.0F, 0.9F, Canvas.GRAY);

        // The car.
        float cx = x + half + gap;
        canvas.box(cx, y, half, top, 5.0F, Canvas.CARD);
        canvas.fit(car.getDisplayName(), cx + 6.0F, y + 6.0F, half - 22.0F, 1.0F, Canvas.WHITE);
        canvas.icon(car.isLocked() ? Icon.LOCK : Icon.UNLOCK, cx + half - 10.0F, y + 10.0F, 11.0F, car.isLocked() ? Canvas.GREEN : Canvas.GRAY);
        boolean electric = car.fuelType() == FuelType.ELECTRIC;
        float fuel = Mth.clamp(car.fuelFraction(), 0.0F, 1.0F);
        canvas.text(Component.translatable("dash.reikocars.home." + (electric ? "charge" : "fuel")), cx + 6.0F, y + 20.0F, 0.8F, Canvas.GRAY);
        canvas.right(Component.literal(Math.round(fuel * 100.0F) + "%"), cx + half - 6.0F, y + 20.0F, 0.8F, Canvas.GRAY);
        canvas.bar(cx + 6.0F, y + 29.0F, half - 12.0F, 5.0F, fuel, fuel < 0.15F ? Canvas.RED : fuel < 0.3F ? Canvas.AMBER : electric ? Canvas.BLUE : Canvas.GREEN);
        Component state = Component.translatable("dash.reikocars.home." + (car.alarmOn() ? "alarm" : car.build().has(PartSlot.ALARM) ? "has_alarm" : "no_alarm"));
        canvas.text(Component.translatable("dash.reikocars.home.driven", DashClient.distance(car.odometer())), cx + 6.0F, y + 39.0F, 0.8F, Canvas.GRAY);
        canvas.fit(state, cx + 6.0F, y + 48.0F, half - 12.0F, 0.8F, car.alarmOn() ? Canvas.RED : Canvas.DIM);

        // Where to.
        y += top + gap;
        float wide = room.w() - gap * 2.0F;
        canvas.row(x, y, wide, each, false, () -> DashClient.show(DashClient.Page.MAP));
        GpsClient.Destination going = GpsClient.destination();
        float mid = y + each / 2.0F;
        if (going == null) {
            canvas.icon(Icon.MAP, x + 15.0F, mid, 15.0F, Canvas.BLUE);
            canvas.text(Component.translatable("dash.reikocars.home.where_to"), x + 29.0F, mid - 4.0F, 1.0F, Canvas.WHITE);
        } else {
            MapApp.Guide guide = DashClient.MAP.guide(car);
            MapApp.arrow(canvas, x + 15.0F, mid, 18.0F, guide.degrees(), Canvas.BLUE);
            canvas.fit(guide.text(), x + 30.0F, mid - 9.5F, wide - 36.0F, 1.0F, Canvas.WHITE);
            canvas.fit(Component.translatable("dash.reikocars.home.to", going.name(), DashClient.distance(guide.left())), x + 30.0F, mid + 2.0F, wide - 36.0F, 0.85F, Canvas.GRAY);
        }

        // What's playing.
        y += each + gap;
        mid = y + each / 2.0F;
        canvas.row(x, y, wide, each, false, () -> DashClient.show(DashClient.Page.MUSIC));
        boolean on = CarRadio.on(car.radioState());
        canvas.icon(Icon.MUSIC, x + 15.0F, mid, 15.0F, on ? Canvas.AMBER : Canvas.DIM);
        Component title = RadioPlayer.trackTitle(car);
        canvas.fit(title != null ? title : MusicApp.source(car), x + 29.0F, title != null ? mid - 9.5F : mid - 4.0F, wide - 74.0F, 1.0F, on ? Canvas.WHITE : Canvas.GRAY);
        if (title != null) {
            canvas.fit(MusicApp.source(car), x + 29.0F, mid + 2.0F, wide - 74.0F, 0.85F, Canvas.GRAY);
        }
        canvas.round(on ? Icon.PAUSE : Icon.PLAY, x + wide - 32.0F, mid, 9.0F, Canvas.RAISED, Canvas.WHITE, () -> MusicApp.playOrPause(car));
        canvas.round(Icon.NEXT, x + wide - 12.0F, mid, 8.0F, Canvas.RAISED, Canvas.WHITE, () -> MusicApp.skip(car, 1));

        if (tall) { // (there's room for the phone too)
            y += each + gap;
            mid = y + each / 2.0F;
            canvas.row(x, y, wide, each, false, () -> DashClient.show(DashClient.Page.PHONE));
            canvas.icon(Icon.PHONE, x + 15.0F, mid, 15.0F, Canvas.GREEN);
            canvas.fit(DashClient.PHONE.summary(car), x + 29.0F, mid - 4.0F, wide - 36.0F, 1.0F, Canvas.WHITE);
        }
    }
}
