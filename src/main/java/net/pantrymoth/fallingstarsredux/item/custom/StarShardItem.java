package net.pantrymoth.fallingstarsredux.item.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.pantrymoth.fallingstarsredux.item.ModItems;
import net.pantrymoth.fallingstarsredux.sound.ModSounds;

public class StarShardItem extends Item {
    public StarShardItem(Properties pProperties) {
        super(pProperties);
    }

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
        if (pPlayer.experienceLevel >= 3) {
            Inventory inventory = pPlayer.getInventory();
            pPlayer.startUsingItem(pHand);
            if (pLevel.isClientSide()) {
                pLevel.playSound(pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(),
                        ModSounds.STAR_SHARD_USE.get(), SoundSource.NEUTRAL, 0.5f, 1f);
            }

        } else {
            if (pLevel.isClientSide()) {
                pLevel.playSound(pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(),
                        ModSounds.CHARGE_FAIL.get(), SoundSource.NEUTRAL, 1f, 0.8F);

            }
        }
        return InteractionResultHolder.fail(itemstack);
    }


    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pEntityLiving) {

        ItemStack itemstack = super.finishUsingItem(pStack, pLevel, pEntityLiving);

        ItemStack newItem = new ItemStack(ModItems.INFUSED_STAR_SHARD.get());

        int countReturn = pStack.getCount();

        itemstack.setCount(countReturn-1);

        if((pEntityLiving instanceof Player player)){
            player.getCooldowns().addCooldown(this, 30);
            pLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.STAR_SHARD_CHARGE.get(), SoundSource.NEUTRAL, 1f, 1f);
            if (!player.getInventory().add(newItem)) {
                player.drop(newItem, false);
                player.experienceLevel = player.experienceLevel-3;
                return itemstack;
            } else {
                player.drop(newItem, false);
                player.experienceLevel = player.experienceLevel-3;
                return itemstack;
            }
        }
            return newItem;

    }
    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        super.onStopUsing(stack, entity, count);
        if (entity.level().isClientSide()) {entity.sendSystemMessage(Component.literal("canceled early"));
        }
    }
}