package com.serjog.arsarche.element;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;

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

public class ElementSourcelinkBlock extends BaseEntityBlock {
    public static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .sound(SoundType.STONE).strength(2.0f, 6.0f).noOcclusion();

    public final Element element;
    final Supplier<BlockEntityType<ElementSourcelinkBlockEntity>> entityType;

    public ElementSourcelinkBlock(Element element, Supplier<BlockEntityType<ElementSourcelinkBlockEntity>> entityType, BlockBehaviour.Properties properties) {
        super(properties);
        this.element = element;
        this.entityType = entityType;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this); // Built with an element, not from properties alone.
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElementSourcelinkBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, entityType.get(), ElementSourcelinkBlockEntity::serverTick);
    }
}
