package net.pantrymoth.fallingstarsredux.block.custom;

import net.minecraft.core.BlockPos;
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
}
