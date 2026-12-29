package com.reiko.cars.client.dash;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.dash.CarDash;
import com.reiko.cars.dash.CarPhones;
import com.reiko.cars.gps.GpsMath;
import com.reiko.cars.network.ContactsPayload;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.network.PhonePayload;
import com.reiko.cars.network.PhoneTextPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** The phone: who's out there in a car with a screen, ringing them, and what's said once they answer. */
final class PhoneApp extends App {
    private static final float ROW = 20.0F;
    private static final int LINES = 6;

    private record Line(String who, Component text, boolean own) {
    }

    private PhonePayload call = nothing(false);
    private List<ContactsPayload.Contact> contacts = List.of();
    private List<CarDash.Recent> recents = List.of();
    private final List<Line> lines = new ArrayList<>();
    private boolean recent;
    /** In a call, looking for somebody else to bring in; and looking for something to say. */
    private boolean adding;
    private boolean phrases;
    private float scroll;

    private static PhonePayload nothing(boolean aloud) {
        return new PhonePayload(-1, PhonePayload.NOTHING, 0L, aloud, List.of());
    }

    // ---- news ----

    void receive(PhonePayload payload) {
        if (payload.state() == PhonePayload.NOTHING) {
            lines.clear();
            adding = false;
            phrases = false;
        } else if (call.state() == PhonePayload.NOTHING) {
            scroll = 0.0F;
        }
        if (payload.state() == PhonePayload.TALKING && call.state() == PhonePayload.RINGING) {
            DashClient.show(DashClient.Page.PHONE);
        }
        call = payload;
    }

    void receive(PhoneTextPayload payload) {
        lines.add(new Line(payload.who(), payload.text(), payload.own()));
        while (lines.size() > LINES) {
            lines.removeFirst();
        }
        if (!payload.own() && DashClient.page() != DashClient.Page.PHONE) {
            DashClient.say(Icon.TALK, Component.translatable("dash.reikocars.phone.says", payload.who(), payload.text()));
        }
    }

    void receive(ContactsPayload payload) {
        contacts = payload.contacts();
        recents = payload.recents();
    }

    /** They've got out, or in another car. */
    void reset() {
        call = nothing(call.aloud());
        contacts = List.of();
        recents = List.of();
        lines.clear();
        adding = false;
        phrases = false;
    }

    int state() {
        return call.state();
    }

    boolean isRinging() {
        return call.state() == PhonePayload.RINGING;
    }

    void answer() {
        DashClient.send(new DashPayload(DashPayload.ANSWER));
    }

    private static void hangUp() {
        DashClient.send(new DashPayload(DashPayload.HANG_UP));
    }

    /** Who's calling, or in the call. */
    Component who() {
        StringBuilder names = new StringBuilder();
        for (PhonePayload.Party party : call.parties()) {
            if (party.talking() || call.state() == PhonePayload.CALLING) {
                names.append(names.isEmpty() ? "" : ", ").append(party.name());
            }
        }
        return Component.literal(names.toString());
    }

    /** A line about it for the first page. */
    Component summary(CustomCar car) {
        return switch (call.state()) {
            case PhonePayload.CALLING -> Component.translatable("dash.reikocars.phone.calling", who());
            case PhonePayload.TALKING -> Component.translatable("dash.reikocars.phone.in_call", who());
            default -> Component.translatable(car.dash().isQuiet() ? "dash.reikocars.phone.quiet_on" : "dash.reikocars.phone.nobody");
        };
    }

    @Override
    void opened(CustomCar car) {
        scroll = 0.0F;
        DashClient.send(new DashPayload(DashPayload.CONTACTS));
    }

    @Override
    void tick(CustomCar car, boolean shown) {
        if (shown && car.tickCount % 40 == 0) {
            DashClient.send(new DashPayload(DashPayload.CONTACTS));
        }
    }

    @Override
    void scroll(float by) {
        scroll -= Math.signum(by);
    }

    @Override
    void drag(float x, float y) {
        scroll -= y / ROW;
    }

    // ---- drawing it ----

    @Override
    void draw(Canvas canvas, Room room, CustomCar car) {
        if (call.state() == PhonePayload.NOTHING || adding) {
            people(canvas, room, car);
        } else {
            talk(canvas, room, car);
        }
    }

    private static int solid(int color) {
        return 0xFF000000 | color;
    }

    /** A car, in its own color. */
    private static void face(Canvas canvas, float x, float y, float radius, int color) {
        Strokes.circle(canvas.graphics, x, y, radius, 0xFF2D3846);
        canvas.icon(Icon.CAR, x, y, radius * 1.5F, Strokes.mix(solid(color), 0xFFFFFFFF, 0.15F));
    }

    private void people(Canvas canvas, Room room, CustomCar car) {
        float x = room.x() + 4.0F;
        float wide = room.w() - 8.0F;
        float y = room.y() + 4.0F;
        if (adding) {
            canvas.round(Icon.BACK, x + 8.0F, y + 7.0F, 8.0F, Canvas.CARD, Canvas.WHITE, () -> adding = false);
            canvas.text(Component.translatable("dash.reikocars.phone.add_who"), x + 22.0F, y + 3.5F, 1.0F, Canvas.WHITE);
        } else {
            float w = (wide - 40.0F) / 2.0F;
            canvas.button(Component.translatable("dash.reikocars.phone.tab.cars"), x, y, w, 14.0F, !recent ? 0xFF23508F : Canvas.CARD, Canvas.WHITE, () -> {
                recent = false;
                scroll = 0.0F;
            });
            canvas.button(Component.translatable("dash.reikocars.phone.tab.recent"), x + w + 2.0F, y, w, 14.0F, recent ? 0xFF23508F : Canvas.CARD, Canvas.WHITE, () -> {
                recent = true;
                scroll = 0.0F;
            });
            boolean quiet = car.dash().isQuiet();
            canvas.box(x + wide - 35.0F, y, 35.0F, 14.0F, 4.0F, quiet ? 0xFF7E2A2A : Canvas.CARD);
            canvas.icon(Icon.BELL, x + wide - 25.0F, y + 7.0F, 10.0F, quiet ? Canvas.WHITE : Canvas.GREEN);
            canvas.text(Component.translatable("dash.reikocars.phone.bell_" + (quiet ? "off" : "on")), x + wide - 18.0F, y + 4.0F, 0.8F, Canvas.WHITE);
            canvas.tappable(x + wide - 35.0F, y, 35.0F, 14.0F, () -> DashClient.send(new DashPayload(DashPayload.QUIET, quiet ? 0 : 1)));
        }
        y += 18.0F;
        int rows = (int) ((room.bottom() - y) / ROW);
        boolean calls = recent && !adding;
        int count = calls ? recents.size() : contacts.size();
        scroll = Mth.clamp(scroll, 0.0F, Math.max(0, count - rows));
        if (count == 0) {
            canvas.lines(Component.translatable("dash.reikocars.phone.none." + (calls ? "recent" : "cars")), room.x() + 14.0F, y + 16.0F, room.w() - 28.0F, 0.95F, Canvas.GRAY, 6, true);
        }
        for (int i = 0; i < rows && i + (int) scroll < count; i++) {
            float ry = y + i * ROW;
            float mid = ry + (ROW - 2.0F) / 2.0F;
            if (calls) {
                CarDash.Recent one = recents.get(i + (int) scroll);
                canvas.row(x, ry, wide, ROW - 2.0F, false, () -> dial(one.car()));
                boolean missed = one.way() == CarDash.Recent.Way.MISSED;
                canvas.icon(missed ? Icon.HANG_UP : Icon.PHONE, x + 10.0F, mid, 11.0F, missed ? Canvas.RED : one.way() == CarDash.Recent.Way.IN ? Canvas.BLUE : Canvas.GREEN);
                canvas.fit(Component.literal(one.name()), x + 20.0F, ry + 2.5F, wide - 80.0F, 0.95F, missed ? 0xFFFF9A94 : Canvas.WHITE);
                canvas.text(Component.translatable("dash.reikocars.phone.way." + one.way().name().toLowerCase(java.util.Locale.ROOT)), x + 20.0F, ry + 11.0F, 0.7F, Canvas.GRAY);
                canvas.right(ago(car.level().getGameTime() - one.time()), x + wide - 5.0F, mid - 3.0F, 0.8F, Canvas.GRAY);
                continue;
            }
            ContactsPayload.Contact one = contacts.get(i + (int) scroll);
            canvas.row(x, ry, wide, ROW - 2.0F, false, one.busy() ? null : () -> dial(one.car()));
            face(canvas, x + 11.0F, mid, 7.5F, one.color());
            canvas.fit(Component.literal(one.name()), x + 23.0F, ry + 2.5F, wide - 76.0F, 0.95F, Canvas.WHITE);
            canvas.fit(one.what(), x + 23.0F, ry + 11.0F, wide - 76.0F, 0.7F, Canvas.GRAY);
            canvas.right(one.busy() ? Component.translatable("dash.reikocars.phone.is_busy") : one.away() < 0 ? Component.translatable("dash.reikocars.phone.far") : Component.literal(DashClient.distance(one.away())),
                    x + wide - 23.0F, mid - 3.0F, 0.8F, Canvas.GRAY);
            canvas.round(adding ? Icon.ADD_CALL : Icon.PHONE, x + wide - 11.0F, mid, 7.0F, one.busy() ? Canvas.RAISED : 0xFF1F8A48, one.busy() ? Canvas.DIM : Canvas.WHITE, one.busy() ? null : () -> dial(one.car()));
        }
    }

    private void dial(java.util.UUID car) {
        adding = false;
        DashClient.send(new DashPayload(DashPayload.CALL, car));
    }

    static Component ago(long ticks) {
        long minutes = ticks / 1200L;
        return minutes < 1L ? Component.translatable("gui.reikocars.fob.just_now") : minutes < 60L ? Component.translatable("gui.reikocars.fob.minutes_ago", minutes)
                : Component.translatable("gui.reikocars.fob.hours_ago", minutes / 60L);
    }

    /** In a call, or waiting for somebody to answer. */
    private void talk(Canvas canvas, Room room, CustomCar car) {
        boolean talking = call.state() == PhonePayload.TALKING;
        float x = room.x() + 4.0F;
        float wide = room.w() - 8.0F;
        float y = room.y() + 4.0F;
        // Who, one next to the other.
        int count = Math.max(1, call.parties().size());
        float w = (wide - 3.0F * (count - 1)) / count;
        for (int i = 0; i < call.parties().size(); i++) {
            PhonePayload.Party party = call.parties().get(i);
            float px = x + i * (w + 3.0F);
            canvas.box(px, y, w, 26.0F, 5.0F, party.talking() ? 0xFF17422B : Canvas.CARD);
            face(canvas, px + 13.0F, y + 13.0F, 9.0F, party.color());
            canvas.fit(Component.literal(party.name()), px + 26.0F, y + 4.5F, w - 29.0F, 1.0F, Canvas.WHITE);
            canvas.fit(party.talking() ? party.what() : Component.translatable("dash.reikocars.phone.ringing"), px + 26.0F, y + 15.5F, w - 29.0F, 0.75F, Canvas.GRAY);
        }
        y += 29.0F;
        float buttons = room.bottom() - 13.0F;
        float bottom = buttons - 13.0F;
        if (phrases && talking) {
            int across = canvas.isTall() ? 2 : 2;
            float bw = (wide - 3.0F * (across - 1)) / across;
            float bh = Math.min(20.0F, (bottom - y) / (CarPhones.PHRASES / across) - 2.0F);
            for (int i = 0; i < CarPhones.PHRASES; i++) {
                int say = i;
                canvas.button(Component.translatable("dash.reikocars.phone.say." + i), x + i % across * (bw + 3.0F), y + i / across * (bh + 2.0F), bw, bh, Canvas.RAISED, Canvas.WHITE, () -> {
                    DashClient.send(new DashPayload(DashPayload.SAY, say));
                    phrases = false;
                });
            }
        } else if (lines.isEmpty()) {
            Component line = !talking ? Component.translatable("dash.reikocars.phone.waiting")
                    : Component.translatable(call.aloud() ? "dash.reikocars.phone.how_aloud" : "dash.reikocars.phone.how", Minecraft.getInstance().options.keyChat.getTranslatedKeyMessage());
            canvas.lines(line, x + 10.0F, y + 8.0F, wide - 20.0F, 0.9F, Canvas.GRAY, 5, true);
        } else {
            // What's been said, the last of it at the bottom.
            float at = bottom - 2.0F;
            for (int i = lines.size() - 1; i >= 0; i--) {
                Line line = lines.get(i);
                Component text = line.own ? line.text : Component.literal(line.who + ": ").append(line.text);
                int rows = Math.min(2, canvas.font.split(text, Math.round((wide - 34.0F) / 0.9F)).size());
                float high = rows * 9.0F + 5.0F;
                at -= high + 2.0F;
                if (at < y) {
                    break;
                }
                float tw = Math.min(wide - 26.0F, rows > 1 ? wide - 26.0F : canvas.width(text, 0.9F) + 8.0F);
                float tx = line.own ? x + wide - tw : x;
                canvas.box(tx, at, tw, high, 5.0F, line.own ? 0xFF23508F : Canvas.RAISED);
                canvas.lines(text, tx + 4.0F, at + 3.5F, wide - 34.0F, 0.9F, Canvas.WHITE, 2, false);
            }
        }
        // What can be done about it.
        float step = 24.0F;
        float left = room.x() + room.w() / 2.0F - step * 2.0F;
        if (talking) {
            canvas.round(Icon.TALK, left, buttons, 9.5F, phrases ? Canvas.BLUE : Canvas.RAISED, Canvas.WHITE, () -> phrases = !phrases);
            canvas.round(Icon.PIN, left + step, buttons, 9.5F, Canvas.RAISED, Canvas.WHITE, () -> MapApp.send("", car.position()));
            boolean full = call.parties().size() >= CarPhones.MOST - 1;
            canvas.round(Icon.ADD_CALL, left + step * 2.0F, buttons, 9.5F, Canvas.RAISED, full ? Canvas.DIM : Canvas.WHITE, full ? null : () -> {
                adding = true;
                scroll = 0.0F;
                DashClient.send(new DashPayload(DashPayload.CONTACTS));
            });
            // Whether what they type goes to everybody, as ever, or only to the call.
            canvas.round(Icon.SOUND, left + step * 3.0F, buttons, 9.5F, call.aloud() ? 0xFF8A6417 : Canvas.RAISED, Canvas.WHITE, () -> {
                DashClient.send(new DashPayload(DashPayload.CHAT, call.aloud() ? 0 : 1));
                DashClient.say(Icon.SOUND, Component.translatable("dash.reikocars.phone.chat_" + (call.aloud() ? "here" : "aloud")));
                call = new PhonePayload(call.carId(), call.state(), call.since(), !call.aloud(), call.parties());
            });
            canvas.text(Component.literal(GpsMath.duration(Math.max(0L, car.level().getGameTime() - call.since()) / 20.0)), x + 2.0F, buttons - 3.5F, 0.95F, Canvas.GREEN);
        }
        canvas.round(Icon.HANG_UP, talking ? left + step * 4.0F : room.x() + room.w() / 2.0F, buttons, 10.5F, 0xFFC93A34, Canvas.WHITE, PhoneApp::hangUp);
    }

    /** Somebody's calling: over whatever else is on. */
    void ringing(Canvas canvas) {
        canvas.flush();
        canvas.cover(0.0F, 0.0F, canvas.wide, canvas.high);
        canvas.fill(0.0F, 0.0F, canvas.wide, canvas.high, 0xE80A0E13);
        float mid = canvas.wide / 2.0F;
        float y = canvas.high / 2.0F;
        float beat = (float) (net.minecraft.Util.getMillis() % 1200L) / 1200.0F;
        Strokes.ring(canvas.graphics, mid, y - 34.0F, 14.0F + beat * 14.0F, 1.5F, (int) ((1.0F - beat) * 160.0F) << 24 | 0x35C46A);
        face(canvas, mid, y - 34.0F, 14.0F, call.parties().isEmpty() ? 0x8899AA : call.parties().getFirst().color());
        canvas.middle(who(), mid, y - 12.0F, canvas.wide - 20.0F, 1.5F, Canvas.WHITE);
        canvas.middle(Component.translatable("dash.reikocars.phone.is_calling"), mid, y + 4.0F, canvas.wide - 20.0F, 1.0F, Canvas.GRAY);
        canvas.round(Icon.HANG_UP, mid - 38.0F, y + 33.0F, 15.0F, 0xFFC93A34, Canvas.WHITE, PhoneApp::hangUp);
        canvas.round(Icon.PHONE, mid + 38.0F, y + 33.0F, 15.0F, 0xFF1F9A4E, Canvas.WHITE, this::answer);
        canvas.middle(Component.translatable("dash.reikocars.phone.or_key", DashClient.KEY.getTranslatedKeyMessage()), mid, y + 54.0F, canvas.wide - 20.0F, 0.8F, Canvas.DIM);
    }
}
