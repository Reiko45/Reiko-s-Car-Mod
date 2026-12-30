package com.reiko.cars.emergency;

import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.registry.ModItems;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A case with everything in it that makes a custom car a police car, a fire engine, an ambulance, a tow truck or a workshop: opened in the hand, for its parts to be bolted on. */
public final class KitItem extends Item {
    /** Each case, and what's in it: what goes on most cars there are. (Its picture and its recipe are made by tools/custom/kits.py.) */
    public enum Kit {
        POLICE("lightbar_patrol siren_electronic bumper_front_push radar_gun graphics_police"),
        FIRE("lightbar_rotators siren_growler pumper_skid gun_deck graphics_fire"),
        AMBULANCE("lightbar_vee siren_two_tone rescue_first_aid bumper_rear_chevron graphics_rescue"),
        TOW("lightbar_tow tow_wheel_lift bumper_rear_chevron graphics_tow"),
        /** (Not for work, this one: for getting away from it.) */
        EXPEDITION("roofext_tent snorkel_ram cans_rear water_tank_shower drawers_slide"),
        WORKSHOP("rear_service crane_electric partsdrawer_cabinet workbench_fold shoppower_compressor graphics_mechanic");

        private final List<String> parts;

        Kit(String parts) {
            this.parts = Arrays.asList(parts.split(" "));
        }

        /** Its item's name. */
        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT) + "_kit";
        }

        /** What's in it, as items. */
        public List<ItemStack> contents() {
            return parts.stream().map(id -> new ItemStack(ModItems.customPart(CustomParts.get(id)))).toList();
        }
    }

    public final Kit kit;

    public KitItem(Kit kit, Properties properties) {
        super(properties);
        this.kit = kit;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide) {
            held.consume(1, player);
            for (ItemStack part : kit.contents()) {
                if (!player.getInventory().add(part)) {
                    player.drop(part, false);
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.CHEST_OPEN, SoundSource.PLAYERS, 0.6F, 1.35F);
            player.awardStat(Stats.ITEM_USED.get(this));
            player.displayClientMessage(Component.translatable("duty.reikocars.kit_opened", getName(held)), true);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.reikocars." + kit.id() + ".about").withStyle(ChatFormatting.GRAY));
        for (ItemStack part : kit.contents()) {
            tooltip.add(Component.literal(" ").append(part.getHoverName()).withStyle(ChatFormatting.DARK_AQUA));
        }
        tooltip.add(Component.translatable("duty.reikocars.kit_hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
