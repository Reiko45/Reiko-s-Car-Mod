package com.reiko.cars.composite;

import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** A few molds and light parts, made as well as can be, for the creative menu. */
public final class Samples {
    public static final Composite HYBRID = Composite.CARBON.withCloth(Fiber.HYBRID, Weave.TWILL, false).withCoat(DyeColor.RED, false);
    public static final Composite FORGED = Composite.CARBON.withCloth(Fiber.CARBON, Weave.CHOPPED, false);
    public static final Composite CUBES = Composite.CARBON.withCloth(Fiber.CARBON, Weave.HONEYCOMB, false).withLayers(Fiber.CARBON, 4, true);
    public static final Composite ARAMID = Composite.CARBON.withCloth(Fiber.ARAMID, Weave.PLAIN, true).withLayers(Fiber.ARAMID, 5, false);
    public static final Composite SPREAD = Composite.CARBON.withCloth(Fiber.CARBON, Weave.SPREAD, true).withCoat(DyeColor.BLUE, false);

    private Samples() {
    }

    /** {@code part} made of {@code composite}. */
    public static ItemStack part(String part, Composite composite) {
        return CustomPartItem.stack(Fitted.tight(CustomParts.get(part)).withComposite(composite).withBolts(0));
    }

    public static List<ItemStack> all() {
        List<ItemStack> out = new ArrayList<>();
        for (String part : new String[] {"hood_flat", "bumper_front_smooth", "door_plain", "fenders_smooth"}) {
            out.add(Mold.off(Fitted.tight(CustomParts.get(part)), 100).stack());
        }
        out.add(part("hood_scoop", Composite.CARBON));
        out.add(part("spoiler_ducktail", FORGED));
        out.add(part("hood_vented", HYBRID));
        out.add(part("spoiler_box", CUBES));
        return out;
    }
}
