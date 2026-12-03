package net.pantrymoth.fallingstarsredux.compat.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.pantrymoth.fallingstarsredux.block.custom.StarstoneBlock;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum StarstoneComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("fallingstarsredux", "starstone_charges");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (StarstoneBlock.areChargesDisabled()) {
            return;
        }

        if (accessor.getBlockState().hasProperty(StarstoneBlock.CHARGES)) {
            int max = StarstoneBlock.getConfiguredMaxCharges();
            int current = Math.min(accessor.getBlockState().getValue(StarstoneBlock.CHARGES), max);
            tooltip.add(Component.literal(current + "/" + max + " charges"));
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
