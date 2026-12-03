package net.pantrymoth.fallingstarsredux.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pantrymoth.fallingstarsredux.FallingStarsRedux;

import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS=
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, FallingStarsRedux.MOD_ID);

    public static final Supplier<SoundEvent> STAR_SHARD_USE = registerSoundEvent("star_shard_use");
    public static final Supplier<SoundEvent> STAR_SHARD_CHARGE = registerSoundEvent("star_shard_charge");
    public static final Supplier<SoundEvent> CHARGE_FAIL = registerSoundEvent("charge_fail");
    public static final Supplier<SoundEvent> STAR = registerSoundEvent("star");
    public static final Supplier<SoundEvent> STAR_PICKED_UP = registerSoundEvent("star_picked_up");
    public static final Supplier<SoundEvent> STAR_FALL = registerSoundEvent("star_fall");
    public static final Supplier<SoundEvent> STAR_BREAK = registerSoundEvent("star_break");
    public static final Supplier<SoundEvent> STARLIGHT = registerSoundEvent("starlight");
    public static final Supplier<SoundEvent> STAR_DAMAGE = registerSoundEvent("star_damage");

    private static Supplier<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(FallingStarsRedux.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
