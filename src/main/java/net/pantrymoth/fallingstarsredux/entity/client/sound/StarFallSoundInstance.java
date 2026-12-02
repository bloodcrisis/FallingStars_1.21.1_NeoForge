package net.pantrymoth.fallingstarsredux.entity.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.pantrymoth.fallingstarsredux.entity.custom.StarEntity;

public class StarFallSoundInstance extends AbstractTickableSoundInstance {
    private static final double OFFSET_DISTANCE = 4.0;
    private final StarEntity star;

    public StarFallSoundInstance(StarEntity star, SoundEvent soundEvent) {
        super(soundEvent, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.star = star;
        this.looping = false;
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.updatePosition();
    }

    @Override
    public void tick() {
        // Stop early if the star is removed/discarded before the audio finishes
        if (this.star.isRemoved()) {
            this.stop();
            return;
        }
        this.updatePosition();
    }

    private void updatePosition() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        Vec3 playerEyePos = player.getEyePosition();
        Vec3 starPos = this.star.position();
        Vec3 toStar = starPos.subtract(playerEyePos);

        // Normalize direction and place the sound 4 blocks away toward the star
        Vec3 direction = toStar.lengthSqr() > 1.0E-6 ? toStar.normalize() : new Vec3(0, 1, 0);
        Vec3 soundPos = playerEyePos.add(direction.scale(OFFSET_DISTANCE));

        this.x = soundPos.x;
        this.y = soundPos.y;
        this.z = soundPos.z;
    }
}
