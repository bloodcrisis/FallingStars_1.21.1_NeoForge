package net.pantrymoth.fallingstarsredux.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.FallingBlock;

public class StarrySandBlock extends FallingBlock {
    public static final MapCodec<StarrySandBlock> CODEC = simpleCodec(StarrySandBlock::new);

    public StarrySandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return CODEC;
    }
}
