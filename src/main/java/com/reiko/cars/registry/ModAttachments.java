package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.climate.WinterSnow;
import com.reiko.cars.guide.FirstBuild;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** What the mod keeps with things that aren't its own. */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ReikoCars.MODID);

    /** With a chunk: where winter's snow fell on it (see {@link com.reiko.cars.climate.Seasons}). */
    public static final Supplier<AttachmentType<WinterSnow>> WINTER_SNOW = ATTACHMENTS.register("winter_snow",
            () -> AttachmentType.builder(() -> WinterSnow.NONE).serialize(WinterSnow.CODEC, snow -> !snow.isNone()).build());

    /** With a player: the car they're being shown how to build (see {@link com.reiko.cars.guide.FirstBuilds}). Nobody else is told. */
    public static final Supplier<AttachmentType<FirstBuild>> FIRST_BUILD = ATTACHMENTS.register("first_build",
            () -> AttachmentType.builder(() -> FirstBuild.NONE).serialize(FirstBuild.CODEC, guide -> !guide.equals(FirstBuild.NONE)).copyOnDeath()
                    .sync((holder, to) -> holder == to, FirstBuild.STREAM_CODEC).build());

    private ModAttachments() {
    }
}
