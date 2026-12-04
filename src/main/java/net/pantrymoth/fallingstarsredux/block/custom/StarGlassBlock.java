package net.pantrymoth.fallingstarsredux.block.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLEnvironment;
import net.pantrymoth.fallingstarsredux.block.entity.ModBlockEntities;
import net.pantrymoth.fallingstarsredux.entity.custom.StarGlassBeamEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StarGlassBlock extends TransparentBlock implements EntityBlock {
    public StarGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        boolean shiftDown = FMLEnvironment.dist.isClient() && Screen.hasShiftDown();
        if (shiftDown) {
            tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.star_glass").withStyle(ChatFormatting.GRAY));
        } else {
            tooltipComponents.add(Component.translatable("tooltip.fallingstarsredux.hold_shift").withStyle(ChatFormatting.GOLD));
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarGlassBeamEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (!level.isClientSide() || blockEntityType != ModBlockEntities.STAR_GLASS_BEAM.get()) {
            return null;
        }
        return (lvl, pos, st, blockEntity) -> {
            if (blockEntity instanceof StarGlassBeamEntity beamEntity) {
                beamEntity.clientTick();
            }
        };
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
