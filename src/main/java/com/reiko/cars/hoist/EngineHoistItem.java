package com.reiko.cars.hoist;

import com.reiko.cars.registry.ModEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** An Engine Hoist, folded up: use it on the ground to stand it there. */
public final class EngineHoistItem extends Item {
    public EngineHoistItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        EngineHoist hoist = ModEntities.ENGINE_HOIST.get().create(level);
        if (hoist == null || player == null || context.getClickedFace() == net.minecraft.core.Direction.DOWN) {
            return InteractionResult.FAIL;
        }
        Vec3 at = context.getClickLocation();
        hoist.moveTo(at.x, at.y, at.z, player.getYRot(), 0.0F);
        if (!level.noCollision(hoist, hoist.getBoundingBox())) {
            if (level.isClientSide) {
                player.displayClientMessage(Component.translatable("car.reikocars.no_room_to_place"), true);
            }
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            EngineHoist.put(level, hoist, player);
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.reikocars.engine_hoist.desc").withStyle(ChatFormatting.GRAY));
    }
}
