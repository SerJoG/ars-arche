package com.serjog.arsarche.element;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Stores one element's Source. Deliberately not an Ars ISourceTile, so Ars Source can never flow in or out. */
public class ElementJarBlock extends BaseEntityBlock {
    public static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .sound(SoundType.STONE).strength(2.0f, 6.0f).noOcclusion();
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 11);
    // Same shape as Ars Nouveau's Source Jar, whose model the jars reuse.
    private static final VoxelShape SHAPE = Stream.of(
            Block.box(4, 13, 4, 12, 14, 12),
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(3, 2, 3, 13, 13, 13),
            Block.box(3, 14, 3, 13, 16, 13)
    ).reduce((a, b) -> Shapes.join(a, b, BooleanOp.OR)).get();

    public final Element element;
    final Supplier<BlockEntityType<ElementJarBlockEntity>> entityType;

    public ElementJarBlock(Element element, Supplier<BlockEntityType<ElementJarBlockEntity>> entityType, BlockBehaviour.Properties properties) {
        super(properties);
        this.element = element;
        this.entityType = entityType;
        registerDefaultState(defaultBlockState().setValue(FILL, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this); // Built with an element, not from properties alone.
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FILL, ElementJarBlockEntity.fillLevel(BlockFillContents.get(context.getItemInHand())));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElementJarBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    // shortcut: the jar item always looks empty and the tooltip shows the %, register a client item property (like Ars's "source") if the look matters.
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int percent = BlockFillContents.get(stack) * 100 / ElementJarBlockEntity.CAPACITY;
        tooltip.add(Component.translatable("ars_arche.jar.fullness", percent));
    }
}
