package net.pantrymoth.fallingstarsredux.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.pantrymoth.fallingstarsredux.block.entity.ModBlockEntities;

public class StarGlassBeamEntity extends BlockEntity {
    public StarGlassBeamEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_GLASS_BEAM.get(), pos, state);
    }
}
