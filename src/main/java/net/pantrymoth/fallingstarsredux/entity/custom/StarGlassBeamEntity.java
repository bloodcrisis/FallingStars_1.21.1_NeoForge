package net.pantrymoth.fallingstarsredux.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.pantrymoth.fallingstarsredux.block.entity.ModBlockEntities;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class StarGlassBeamEntity extends BlockEntity {
    public static final Set<StarGlassBeamEntity> CLIENT_BEAMS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    public StarGlassBeamEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_GLASS_BEAM.get(), pos, state);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level != null && level.isClientSide()) {
            CLIENT_BEAMS.add(this);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && this.level.isClientSide()) {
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
