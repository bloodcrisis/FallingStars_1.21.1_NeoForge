package net.pantrymoth.fallingstarsredux.entity.client.sound;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;

public class StarSoundInstance extends AbstractTickableSoundInstance {
    private final StarEntity star;

    public StarSoundInstance(StarEntity star, SoundEvent soundEvent) {
        super(soundEvent, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.star = star;
        this.looping = false; // Each play finishes naturally while the next one overlaps it
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.x = star.getX();
        this.y = star.getY();
        this.z = star.getZ();
    }

    @Override
    public void tick() {
        if (this.star != null && !this.star.isRemoved() && this.star.isAlive()) {
            this.x = this.star.getX();
            this.y = this.star.getY();
            this.z = this.star.getZ();
        }
    }
}
