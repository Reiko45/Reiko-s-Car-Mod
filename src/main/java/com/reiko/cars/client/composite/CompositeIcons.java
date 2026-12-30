package com.reiko.cars.client.composite;

import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

/** What's drawn over things in an inventory, so they can be told apart: what a mold's for, and what a light part's woven like. */
public final class CompositeIcons {
    private CompositeIcons() {
    }

    public static void register(RegisterItemDecorationsEvent event) {
        event.register(ModItems.PANEL_MOLD.get(), CompositeIcons::mold);
        for (CustomPart part : CustomParts.ALL) {
            event.register(ModItems.customPart(part), CompositeIcons::weave);
        }
    }

    /** What comes out of it, small: orange while there's nothing in it. */
    private static boolean mold(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        Mold mold = Mold.of(stack);
        if (mold == null) {
            return false;
        }
        Mold.Layup layup = mold.layup();
        Fitted part = layup == null ? Fitted.tight(mold.part()).withShape(mold.shape()).withColor(0xFFC07A) : mold.cast(layup.composite(), layup.paint());
        graphics.pose().pushPose();
        graphics.pose().translate(x + 2.5F, y + 0.5F, 100.0F);
        graphics.pose().scale(0.69F, 0.69F, 1.0F);
        graphics.renderItem(CustomPartItem.stack(part), 0, 0);
        graphics.pose().popPose();
        if (layup != null && !layup.baked() && net.minecraft.client.Minecraft.getInstance().level != null && layup.left(net.minecraft.client.Minecraft.getInstance().level.getGameTime()) > 0L) {
            // (A drop of resin: it's still wet.)
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 260.0F);
            graphics.fill(x + 13, y + 1, x + 14, y + 2, 0xFF6B4410);
            graphics.fill(x + 12, y + 2, x + 15, y + 6, 0xFF6B4410);
            graphics.fill(x + 13, y + 2, x + 14, y + 5, 0xFFF0B84A);
            graphics.pose().popPose();
        }
        return true;
    }

    /** A bit of its weave, in the corner. */
    private static boolean weave(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        Composite composite = stack.get(ModDataComponents.COMPOSITE.get());
        if (composite == null) {
            return false;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        graphics.fill(x, y + 9, x + 7, y + 16, 0xFF1B1D21);
        graphics.blit(ClothTexture.piece(composite.look()), x + 1, y + 10, 5, 5, 0.0F, 0.0F, 10, 10, ClothTexture.SIZE, ClothTexture.SIZE);
        graphics.pose().popPose();
        return true;
    }
}
