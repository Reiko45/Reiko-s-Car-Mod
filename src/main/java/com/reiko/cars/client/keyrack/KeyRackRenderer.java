package com.reiko.cars.client.keyrack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.keyrack.KeyRackBlock;
import com.reiko.cars.keyrack.KeyRackBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

/** The keys on a key rack, each in its car's color, hanging from its hook; and what the one that's being looked at is for. */
public final class KeyRackRenderer implements BlockEntityRenderer<KeyRackBlockEntity> {
    /** How big a key is on the board, in blocks. */
    private static final float SIZE = 0.21F;

    private final Font font;

    public KeyRackRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(KeyRackBlockEntity rack, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(rack.getBlockState().getBlock() instanceof KeyRackBlock)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        int looked = minecraft.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(rack.getBlockPos()) ? KeyRackBlock.hook(rack.getBlockState(), rack.getBlockPos(), hit.getLocation()) : -1;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-rack.getBlockState().getValue(KeyRackBlock.FACING).toYRot()));
        // From here on: x to the right as somebody facing it has it, y up, and z out of the wall toward them.
        for (int hook = 0; hook < KeyRackBlockEntity.HOOKS; hook++) {
            ItemStack key = rack.keys().get(hook);
            if (key.isEmpty()) {
                continue;
            }
            float x = (float) (KeyRackBlock.FIRST_X + hook % KeyRackBlock.ACROSS * KeyRackBlock.NEXT_X) / 16.0F - 0.5F;
            float y = 0.5F - (float) (KeyRackBlock.FIRST_Y + hook / KeyRackBlock.ACROSS * KeyRackBlock.NEXT_Y) / 16.0F;
            pose.pushPose();
            pose.translate(x, y, -0.37F);
            pose.mulPose(Axis.ZP.rotationDegrees((hook * 37 % 9 - 4) * 1.6F)); // (none of them hangs quite straight)
            com.reiko.cars.key.KeyWork work = com.reiko.cars.key.KeyWork.of(key);
            if (work != null) {
                com.reiko.cars.client.key.KeyItemRenderer.hung(key, work, pose, buffers, light, overlay);
                pose.popPose();
                continue;
            }
            pose.translate(0.0F, -SIZE * 0.36F, 0.0F);
            pose.mulPose(Axis.ZP.rotationDegrees(-45.0F));
            pose.scale(SIZE, SIZE, SIZE);
            minecraft.getItemRenderer().renderStatic(key, ItemDisplayContext.FIXED, light, overlay, pose, buffers, rack.getLevel(), hook);
            pose.popPose();
        }
        if (looked >= 0 && !rack.keys().get(looked).isEmpty() && !minecraft.options.hideGui) {
            Component name = rack.keys().get(looked).getHoverName();
            pose.pushPose();
            pose.translate(0.0F, 0.56F, -0.3F);
            pose.scale(0.0095F, -0.0095F, -0.0095F); // (what's behind the letters goes behind them)
            font.drawInBatch(name, -font.width(name) / 2.0F, 0.0F, 0xFFFFFFFF, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0xB0101010, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
        pose.popPose();
    }

    /** (From across the garage a key's a dot.) */
    @Override
    public int getViewDistance() {
        return 24;
    }
}
