package net.pantrymoth.fallingstarsredux.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.pantrymoth.fallingstarsredux.block.custom.StarrySandBlock;
import net.pantrymoth.fallingstarsredux.block.entity.ModBlockEntities;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class StarGlassBeamEntity extends BlockEntity {
    public static final Set<StarGlassBeamEntity> CLIENT_BEAMS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private int cachedLightBelow = -1;
    private boolean wasMovingPistonBelow = false;

    public StarGlassBeamEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_GLASS_BEAM.get(), pos, state);
    }

    public void clientTick() {
        Level currentLevel = this.level;
        if (currentLevel == null || !currentLevel.isClientSide()) {
            return;
        }

        BlockPos belowPos = this.worldPosition.below();
        if (!currentLevel.isLoaded(belowPos)) {
            return;
        }

        BlockState belowState = currentLevel.getBlockState(belowPos);
        boolean isMovingPiston = belowState.is(Blocks.MOVING_PISTON);

        if (isMovingPiston || this.wasMovingPistonBelow) {
            this.refreshLightBelow();
        }

        this.wasMovingPistonBelow = isMovingPiston;
    }

    public int getCachedLightBelow() {
        if (this.cachedLightBelow < 0) {
            this.refreshLightBelow();
        }
        return Math.max(0, this.cachedLightBelow);
    }

    public void refreshLightBelow() {
        Level currentLevel = this.level;
        if (currentLevel == null) {
            this.cachedLightBelow = -1;
            return;
        }
        BlockPos belowPos = this.worldPosition.below();
        if (!currentLevel.isLoaded(belowPos)) {
            this.cachedLightBelow = 0;
            return;
        }
        BlockState belowState = currentLevel.getBlockState(belowPos);
        if (belowState.isAir()) {
            this.cachedLightBelow = 0;
            return;
        }

        if (belowState.is(Blocks.MOVING_PISTON) && currentLevel.getBlockEntity(belowPos) instanceof PistonMovingBlockEntity movingPiston) {
            BlockState movedState = movingPiston.getMovedState();
            int movedLight = movedState.getLightEmission(currentLevel, belowPos);
            if (movedLight <= 0 && movedState.getBlock() instanceof StarrySandBlock) {
                movedLight = 4;
            }
            this.cachedLightBelow = Math.max(0, movedLight);
            return;
        }

        int lightBelow = belowState.getLightEmission(currentLevel, belowPos);
        if (lightBelow <= 0 && belowState.getBlock() instanceof StarrySandBlock) {
            lightBelow = 4;
        }
        this.cachedLightBelow = Math.max(0, lightBelow);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level != null && level.isClientSide()) {
            this.refreshLightBelow();
            CLIENT_BEAMS.add(this);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && this.level.isClientSide()) {
            this.refreshLightBelow();
            CLIENT_BEAMS.add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        CLIENT_BEAMS.remove(this);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        CLIENT_BEAMS.remove(this);
    }
}
