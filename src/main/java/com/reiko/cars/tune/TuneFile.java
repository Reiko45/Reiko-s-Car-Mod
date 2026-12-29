package com.reiko.cars.tune;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** A tune somebody's kept on their laptop, by the name they gave it: it goes in any computer, though it only suits the sort of engine it was made for. */
public record TuneFile(String name, EngineTune tune) {
    public static final int NAME_LENGTH = 24;
    /** How many fit on a laptop. */
    public static final int MOST = 8;

    public static final Codec<TuneFile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("name").forGetter(TuneFile::name),
            EngineTune.CODEC.fieldOf("tune").forGetter(TuneFile::tune)).apply(instance, TuneFile::new));
    public static final StreamCodec<ByteBuf, List<TuneFile>> LIST = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(NAME_LENGTH * 4), TuneFile::name,
            EngineTune.STREAM_CODEC, TuneFile::tune,
            TuneFile::new).apply(ByteBufCodecs.list(MOST));

    public TuneFile {
        name = name.length() > NAME_LENGTH ? name.substring(0, NAME_LENGTH) : name;
        tune = tune.asFile();
    }
}
