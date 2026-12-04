package net.pantrymoth.fallingstarsredux.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;
import net.pantrymoth.fallingstarsredux.block.ModBlocks;
import net.pantrymoth.fallingstarsredux.item.ModItems;

import java.util.List;

@JeiPlugin
public class FallingStarsJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(
                new ItemStack(ModItems.STAR_SHARD.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.fallingstarsredux.star_shard.info")
        );

        registration.addIngredientInfo(
                new ItemStack(ModItems.STAR_DUST.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.fallingstarsredux.star_dust.info")
        );

        registration.addIngredientInfo(
                new ItemStack(ModItems.INFUSED_STAR_SHARD.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.fallingstarsredux.infused_star_shard.info")
        );

        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModBlocks.STAR_GLASS.get()),
                        new ItemStack(ModBlocks.STARSTONE.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.fallingstarsredux.star_glass.info")
        );
    }
}
