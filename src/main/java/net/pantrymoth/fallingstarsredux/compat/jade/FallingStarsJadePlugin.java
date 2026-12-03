package net.pantrymoth.fallingstarsredux.compat.jade;

import net.pantrymoth.fallingstarsredux.block.custom.StarstoneBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class FallingStarsJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(StarstoneComponentProvider.INSTANCE, StarstoneBlock.class);
    }
}
