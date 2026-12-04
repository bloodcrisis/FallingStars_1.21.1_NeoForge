package net.pantrymoth.fallingstarsredux.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

public class StarrySandBlock extends FallingBlock {
    public static final MapCodec<StarrySandBlock> CODEC = simpleCodec(StarrySandBlock::new);
    private static final int LIGHT_LEVEL = 4;

    public StarrySandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this)) {
            this.placeAdjacentLights(level, pos);
        }
    }

    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaceableState, FallingBlockEntity fallingBlock) {
        super.onLand(level, pos, state, replaceableState, fallingBlock);
        if (!level.isClientSide()) {
            this.placeAdjacentLights(level, pos);
        }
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
        if (!level.isClientSide() && neighborState.isAir()) {
            level.scheduleTick(pos, this, 1);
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
        if (!level.isClientSide() && level.isLoaded(neighborPos) && level.getBlockState(neighborPos).isAir()) {
            level.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);
        if (level.getBlockState(pos).is(this)) {
            this.placeAdjacentLights(level, pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide() && !newState.is(this)) {
            this.removeAdjacentLights(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private void placeAdjacentLights(Level level, BlockPos centerPos) {
        BlockState lightState = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, LIGHT_LEVEL);

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = centerPos.relative(direction);
            if (level.isLoaded(neighborPos) && level.getBlockState(neighborPos).isAir()) {
                level.setBlock(neighborPos, lightState, Block.UPDATE_CLIENTS);
            }
        }
    }

    private void removeAdjacentLights(Level level, BlockPos centerPos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = centerPos.relative(direction);
            if (!level.isLoaded(neighborPos)) {
                continue;
            }
            BlockState neighborState = level.getBlockState(neighborPos);

            if (neighborState.is(Blocks.LIGHT) && neighborState.getValue(LightBlock.LEVEL) == LIGHT_LEVEL) {
                if (!this.hasOtherStarrySandNeighbor(level, neighborPos, centerPos)) {
                    level.setBlock(neighborPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private boolean hasOtherStarrySandNeighbor(Level level, BlockPos lightPos, BlockPos ignoredPos) {
        for (Direction dir : Direction.values()) {
            BlockPos checkPos = lightPos.relative(dir);
            if (!checkPos.equals(ignoredPos) && level.isLoaded(checkPos) && level.getBlockState(checkPos).getBlock() instanceof StarrySandBlock) {
                return true;
            }
        }
        return false;
    }
}
