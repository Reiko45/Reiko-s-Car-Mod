package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringUtil;

/**
 * Who made a part by hand, in a machine shop, and how well (see {@link com.reiko.cars.machining}).
 *
 * @param maker the name stamped in it, or "" if its maker left it blank
 * @param shop  the name of their shop, stamped under that, or ""
 */
public record Craft(Workmanship level, String maker, String shop) {
    /** What comes off the Parts Bench: nobody's in particular. */
    public static final Craft NONE = new Craft(Workmanship.SOUND, "", "");
    public static final int LONGEST = 24;

    public static final Codec<Craft> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Workmanship.CODEC.optionalFieldOf("level", Workmanship.SOUND).forGetter(Craft::level),
            Codec.STRING.optionalFieldOf("maker", "").forGetter(Craft::maker),
            Codec.STRING.optionalFieldOf("shop", "").forGetter(Craft::shop)
    ).apply(instance, Craft::new));

    public static final StreamCodec<ByteBuf, Craft> STREAM_CODEC = StreamCodec.composite(
            Workmanship.STREAM_CODEC, Craft::level,
            ByteBufCodecs.STRING_UTF8, Craft::maker,
            ByteBufCodecs.STRING_UTF8, Craft::shop,
            Craft::new);

    public Craft {
        maker = tidy(maker);
        shop = maker.isEmpty() ? "" : tidy(shop);
    }

    /** What of {@code text} there's room to stamp. */
    public static String tidy(String text) {
        String clean = StringUtil.filterText(text).strip();
        return clean.length() > LONGEST ? clean.substring(0, LONGEST).strip() : clean;
    }

    public boolean isSigned() {
        return !maker.isEmpty();
    }

    /** "Made by Gwen, Reiko Speed Shop"; only for one that's signed. */
    public Component signature() {
        return shop.isEmpty() ? Component.translatable("craft.reikocars.made_by", maker) : Component.translatable("craft.reikocars.made_by_at", maker, shop);
    }

    /** {@code name}, with how well it's made before it, if that's worth a word: "Fine V8 Block". */
    public Component on(Component name) {
        return level == Workmanship.SOUND ? name : Component.translatable("item.reikocars.graded", level.displayName().copy().withStyle(level.style), name);
    }

    /** How many parts of {@code build} each maker's name is on, those in its engine too: whoever made the most first. */
    public static Map<String, Integer> makers(Build build) {
        Map<String, Integer> count = new LinkedHashMap<>();
        for (Fitted fitted : build.fitted()) {
            for (Fitted part : fitted.parts()) {
                if (part.craft().isSigned()) {
                    count.merge(part.craft().maker(), 1, Integer::sum);
                }
            }
        }
        return count.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    /** "12 parts made by Gwen", for whoever made the most of {@code build}, and a line for everyone else's; none if nothing's signed. */
    public static java.util.List<Component> lines(Build build) {
        Map<String, Integer> makers = makers(build);
        if (makers.isEmpty()) {
            return java.util.List.of();
        }
        java.util.List<Component> out = new java.util.ArrayList<>();
        Map.Entry<String, Integer> most = makers.entrySet().iterator().next();
        out.add(Component.translatable(most.getValue() == 1 ? "craft.reikocars.part_by" : "craft.reikocars.parts_by", most.getValue(), most.getKey())
                .withStyle(ChatFormatting.YELLOW));
        int others = makers.values().stream().mapToInt(Integer::intValue).sum() - most.getValue();
        if (others > 0) {
            out.add(Component.translatable("craft.reikocars.parts_by_others", others).withStyle(ChatFormatting.YELLOW));
        }
        return out;
    }
}
