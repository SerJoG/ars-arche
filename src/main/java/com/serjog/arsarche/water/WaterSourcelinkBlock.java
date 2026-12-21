package com.serjog.arsarche.water;

import com.mojang.serialization.MapCodec;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public class WaterSourcelinkBlock extends BaseEntityBlock {
    public static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .sound(SoundType.STONE).strength(2.0f, 6.0f).mapColor(MapColor.WATER).noOcclusion();
    private static final MapCodec<WaterSourcelinkBlock> CODEC = simpleCodec(WaterSourcelinkBlock::new);

    public WaterSourcelinkBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterSourcelinkBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ArsArche.WATER_SOURCELINK_ENTITY.get(), WaterSourcelinkBlockEntity::serverTick);
    }
}
