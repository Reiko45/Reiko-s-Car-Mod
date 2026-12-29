package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.climate.WinterSnow;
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

    private ModAttachments() {
    }
}
