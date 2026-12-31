package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringUtil;

/**
 * A custom car drawn on paper: its frame, every part and how well it's to be made, and its paint. It's drawn from a finished car,
 * or read from a {@link #code}: a line of text to send to a friend, on this server or on another.
 *
 * @param build what goes on it, always with its bolts tight: a plan doesn't come loose
 * @param color the frame's paint
 */
public record Blueprint(String name, String author, @org.jetbrains.annotations.Nullable CarType frame, Build build, int color, Livery livery, @org.jetbrains.annotations.Nullable TrailerType trailer) {
    public static final int LONGEST_NAME = 40;
    /** The longest code there can be. (A car with everything on it takes about 1000 letters.) */
    public static final int LONGEST_CODE = 12_000;
    /** What a code starts with: the mod, and which way it's written. */
    private static final String MARK = "RCM1-";
    private static final int BIGGEST = 256 * 1024;

    /** What it's all on: a car's frame, or a trailer's. */
    private record Frame(@org.jetbrains.annotations.Nullable CarType car, @org.jetbrains.annotations.Nullable TrailerType trailer) {
        static final Codec<Frame> CODEC = Codec.STRING.comapFlatMap(id -> Stream.concat(Arrays.stream(CarType.values()).filter(type -> type.isCustom() && type.id().equals(id)).map(type -> new Frame(type, null)),
                        Arrays.stream(TrailerType.values()).filter(type -> type.isCustom() && type.id().equals(id)).map(type -> new Frame(null, type)))
                .findFirst().map(DataResult::success).orElseGet(() -> DataResult.error(() -> "No custom car's frame called " + id)), Frame::id);
        static final StreamCodec<ByteBuf, Frame> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Frame::of, Frame::number);

        String id() {
            return trailer != null ? trailer.id() : car.id();
        }

        /** (Trailers come after all of the cars.) */
        static Frame of(int number) {
            int cars = CarType.values().length;
            return number >= 0 && number < cars ? new Frame(CarType.values()[number], null) : new Frame(null, TrailerType.values()[Math.floorMod(number - cars, TrailerType.values().length)]);
        }

        int number() {
            return trailer != null ? CarType.values().length + trailer.ordinal() : car.ordinal();
        }
    }

    private static Blueprint read(String name, String author, Frame frame, Build build, int color, Livery livery) {
        return new Blueprint(name, author, frame.car, build, color, livery, frame.trailer);
    }

    private Frame on() {
        return new Frame(frame, trailer);
    }

    /** (Its bolts aren't written down: that keeps the code short.) */
    private static final Codec<Build> BUILD = Build.CODEC.xmap(Build::tightened, Build::untightened);

    public static final Codec<Blueprint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("name", "").forGetter(Blueprint::name),
            Codec.STRING.optionalFieldOf("author", "").forGetter(Blueprint::author),
            Frame.CODEC.fieldOf("frame").forGetter(Blueprint::on),
            BUILD.fieldOf("build").forGetter(Blueprint::build),
            Codec.INT.optionalFieldOf("color", Fitted.PRIMER).forGetter(Blueprint::color),
            Livery.CODEC.optionalFieldOf("livery", Livery.PLAIN).forGetter(Blueprint::livery)
    ).apply(instance, Blueprint::read));

    public static final StreamCodec<ByteBuf, Blueprint> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Blueprint::name,
            ByteBufCodecs.STRING_UTF8, Blueprint::author,
            Frame.STREAM_CODEC, Blueprint::on,
            Build.STREAM_CODEC, Blueprint::build,
            ByteBufCodecs.INT, Blueprint::color,
            Livery.STREAM_CODEC, Blueprint::livery,
            Blueprint::read);

    public Blueprint {
        name = tidy(name);
        author = tidy(author);
        // (Of the car as it should be, whoever makes its parts, or welds it.)
        build = build.tightened().clean().unworn().unsigned().withWork(build.work().form().half() == Metalwork.Half.WHOLE ? build.work().finished() : Metalwork.NONE);
        color = Paint.tidy(color);
    }

    /** One of a car. */
    public Blueprint(String name, String author, CarType frame, Build build, int color, Livery livery) {
        this(name, author, frame, build, color, livery, null);
    }

    /** Whether it's of a trailer, or something that goes behind a tractor. */
    public boolean isTrailer() {
        return trailer != null;
    }

    private static String tidy(String text) {
        String clean = StringUtil.filterText(text).strip();
        return clean.length() > LONGEST_NAME ? clean.substring(0, LONGEST_NAME).strip() : clean;
    }

    /** {@code car} as it stands, drawn by {@code author}. */
    public static Blueprint of(CustomCar car, String author) {
        return new Blueprint(car.getCustomName() == null ? "" : car.getCustomName().getString(), author, car.carType(), car.build(), car.color(), car.livery());
    }

    /** A trailer, the same way. */
    public static Blueprint of(CustomTrailer trailer, String author) {
        return new Blueprint(trailer.getCustomName() == null ? "" : trailer.getCustomName().getString(), author, null, trailer.build(), trailer.color(), Livery.PLAIN, trailer.trailerType());
    }

    public Blueprint named(String name) {
        return new Blueprint(name, author, frame, build, color, livery, trailer);
    }

    /** What it's called: its own name, or what sort of car it is. */
    public Component title() {
        return !name.isEmpty() ? Component.literal(name) : trailer != null ? CustomTrailer.kindName(trailer, build) : CustomCar.kindName(frame, build, Past.NEW);
    }

    /** What the frame it's on is called. */
    public Component frameName() {
        TrailerDesign own = build.work().form().trailer();
        return trailer == null ? com.reiko.cars.welding.Welding.frameName(frame, build) : own != null ? own.displayName() : Component.translatable("item.reikocars." + trailer.id());
    }

    /** What it can do, in words. */
    public List<Component> lines() {
        return trailer != null ? new TrailerStats(TrailerFrame.of(trailer, build), build).lines() : stats().lines();
    }

    /** What's been done to its metal, in words. */
    public List<Component> work() {
        TrailerDesign own = build.work().form().trailer();
        return trailer == null ? com.reiko.cars.welding.Welding.lines(frame, build) : own == null ? List.of() : com.reiko.cars.welding.Welding.lines(own, build);
    }

    /** What the car can do. (Not for a trailer: see {@link #lines}.) */
    public BuildStats stats() {
        return new BuildStats(FrameKind.of(frame), build);
    }

    // ---- sharing it ----

    /** All of it as a line of letters and digits, to paste somewhere: {@link #read} makes it a blueprint again. */
    public String code() {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION, true);
            try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(bytes, deflater))) {
                NbtIo.write((CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow(), out);
            } finally {
                deflater.end();
            }
            byte[] packed = bytes.toByteArray();
            byte[] all = Arrays.copyOf(packed, packed.length + 2);
            int check = check(packed, packed.length);
            all[packed.length] = (byte) (check >> 8);
            all[packed.length + 1] = (byte) check;
            return MARK + Base64.getUrlEncoder().withoutPadding().encodeToString(all);
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't write a blueprint's code", e);
        }
    }

    /** Two bytes that tell whether a code's been copied whole. */
    private static int check(byte[] bytes, int length) {
        CRC32 crc = new CRC32();
        crc.update(bytes, 0, length);
        return (int) crc.getValue() & 0xFFFF;
    }

    /**
     * A blueprint that came as a code.
     *
     * @param blueprint what it says, or null if it couldn't be read
     * @param problem   what's wrong with it, or null if it's fine
     */
    public record Reading(@org.jetbrains.annotations.Nullable Blueprint blueprint, @org.jetbrains.annotations.Nullable Component problem) {
        private static Reading failed(String why) {
            return new Reading(null, Component.translatable("blueprint.reikocars.code." + why));
        }
    }

    /** Reads what {@link #code} wrote, wherever it is in {@code text}. Parts this version of the mod hasn't got are left out, and it says so. */
    public static Reading read(String text) {
        int start = text.indexOf(MARK);
        if (start < 0) {
            return Reading.failed(text.isBlank() ? "empty" : "not_one");
        }
        // It may have been broken over lines on its way here.
        StringBuilder letters = new StringBuilder();
        for (int i = start + MARK.length(); i < text.length() && letters.length() <= LONGEST_CODE; i++) {
            char c = text.charAt(i);
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '-' || c == '_') {
                letters.append(c);
            } else if (c != '\n' && c != '\r') {
                break;
            }
        }
        try {
            byte[] all = Base64.getUrlDecoder().decode(letters.toString());
            int length = all.length - 2;
            if (length < 1 || letters.length() > LONGEST_CODE || check(all, length) != ((all[length] & 0xFF) << 8 | all[length + 1] & 0xFF)) {
                return Reading.failed("damaged");
            }
            CompoundTag tag;
            java.util.zip.Inflater inflater = new java.util.zip.Inflater(true);
            try (DataInputStream in = new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(all, 0, length), inflater))) {
                tag = NbtIo.read(in, NbtAccounter.create(BIGGEST));
            } finally {
                inflater.end();
            }
            Blueprint blueprint = CODEC.parse(NbtOps.INSTANCE, tag).resultOrPartial().orElse(null);
            if (blueprint == null || blueprint.build.isEmpty()) {
                return Reading.failed("newer");
            }
            int gone = tag.getCompound("build").size() - (tag.getCompound("build").contains(Build.METALWORK) ? 1 : 0) - blueprint.build.size();
            return new Reading(blueprint, gone <= 0 ? null : Component.translatable("blueprint.reikocars.code.missing", gone));
        } catch (IOException | RuntimeException e) {
            return Reading.failed("damaged"); // (NBT that's too big or too deep throws the second sort)
        }
    }
}
