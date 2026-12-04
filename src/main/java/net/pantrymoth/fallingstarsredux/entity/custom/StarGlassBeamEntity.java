package net.pantrymoth.fallingstarsredux.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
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

    public StarGlassBeamEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_GLASS_BEAM.get(), pos, state);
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
