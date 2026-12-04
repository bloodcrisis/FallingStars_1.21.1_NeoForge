package net.pantrymoth.fallingstarsredux.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.pantrymoth.fallingstarsredux.item.ModItems;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;

import java.util.List;

public class StarShardItem extends Item {
    public StarShardItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        boolean shiftDown = FMLEnvironment.dist.isClient() && Screen.hasShiftDown();
        if (shiftDown) {
            tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.star_shard").withStyle(ChatFormatting.GRAY));
        } else {
            tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.hold_shift").withStyle(ChatFormatting.GOLD));
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack pStack, LivingEntity entity) {
        return 30;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);

        if (pPlayer.getAbilities().instabuild || pPlayer.experienceLevel >= 3) {
            pPlayer.startUsingItem(pHand);
            if (pLevel.isClientSide()) {
                pLevel.playSound(pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(),
                        ModSounds.STAR_SHARD_USE.get(), SoundSource.NEUTRAL, 0.5f, 1f);
            }
            return InteractionResultHolder.consume(itemstack);
        } else {
            if (pLevel.isClientSide()) {
                pLevel.playSound(pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(),
                        ModSounds.CHARGE_FAIL.get(), SoundSource.NEUTRAL, 1f, 0.8F);
            }
            return InteractionResultHolder.fail(itemstack);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pEntityLiving) {
        ItemStack itemstack = super.finishUsingItem(pStack, pLevel, pEntityLiving);
        ItemStack newItem = new ItemStack(ModItems.INFUSED_STAR_SHARD.get());

        if (pEntityLiving instanceof Player player) {
            itemstack.shrink(1);

            if (!player.getAbilities().instabuild) {
                player.giveExperienceLevels(-3);
            }

            player.getCooldowns().addCooldown(this, 30);
            pLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.STAR_SHARD_CHARGE.get(), SoundSource.NEUTRAL, 1f, 1f);

            if (!pLevel.isClientSide() && !player.getInventory().add(newItem)) {
                player.drop(newItem, false);
            }

            return itemstack;
        }

        return newItem;
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        super.onStopUsing(stack, entity, count);
    }
}
