package net.pantrymoth.fallingstarsredux.entity.custom;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class StarEntity extends Entity {
    public StarEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }



    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {

    }


    public int getIcon() {
        return 0;
    }
}