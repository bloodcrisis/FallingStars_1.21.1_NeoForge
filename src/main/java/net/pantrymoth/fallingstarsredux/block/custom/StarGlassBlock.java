package net.pantrymoth.fallingstarsredux.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.pantrymoth.fallingstarsredux.entity.custom.StarGlassBeamEntity;
import org.jetbrains.annotations.Nullable;

public class StarGlassBlock extends TransparentBlock implements EntityBlock {
    public StarGlassBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarGlassBeamEntity(pos, state);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (direction == Direction.DOWN && level.isClientSide()) {
            if (level.getBlockEntity(pos) instanceof StarGlassBeamEntity beamEntity) {
                beamEntity.refreshLightBelow();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            BlockPos neighborPos,
            boolean movedByPiston
    ) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide() && neighborPos.equals(pos.below())) {
            if (level.getBlockEntity(pos) instanceof StarGlassBeamEntity beamEntity) {
                beamEntity.refreshLightBelow();
            }
        }
    }
}
