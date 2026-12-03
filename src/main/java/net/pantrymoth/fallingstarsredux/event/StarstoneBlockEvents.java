package net.pantrymoth.fallingstarsredux.event;

import net.pantrymoth.fallingstarsredux.damage.ModDamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

@EventBusSubscriber(modid = "fallingstarsredux")
public class StarstoneBlockEvents {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getSource().is(ModDamageTypes.STARLIGHT)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        if (event.getEntity().getLastDamageSource() != null
                && event.getEntity().getLastDamageSource().is(ModDamageTypes.STARLIGHT)) {
            event.setCanceled(true);
        }
    }
}
