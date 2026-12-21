package com.serjog.arsarche.water;

import java.util.List;
import java.util.stream.Stream;

import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Stores Water Source. Deliberately not an Ars ISourceTile, so Ars Source can never flow in or out. */
public class WaterJarBlock extends BaseEntityBlock {
    public static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .sound(SoundType.STONE).strength(2.0f, 6.0f).mapColor(MapColor.WATER).noOcclusion();
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 11);
    private static final MapCodec<WaterJarBlock> CODEC = simpleCodec(WaterJarBlock::new);
    // Same shape as Ars Nouveau's Source Jar, whose model this jar reuses.
    private static final VoxelShape SHAPE = Stream.of(
            Block.box(4, 13, 4, 12, 14, 12),
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(3, 2, 3, 13, 13, 13),
            Block.box(3, 14, 3, 13, 16, 13)
    ).reduce((a, b) -> Shapes.join(a, b, BooleanOp.OR)).get();

    public WaterJarBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FILL, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FILL, WaterJarBlockEntity.fillLevel(BlockFillContents.get(context.getItemInHand())));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WaterJarBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    // shortcut: creative right-click fill/drain is the only way to fill the jar until a generator exists, remove it in #6 (Water glyph).
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player.isCreative() && level.getBlockEntity(pos) instanceof WaterJarBlockEntity jar) {
            jar.addWaterSource(player.isCrouching() ? -1000 : 1000);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    // shortcut: the jar item always looks empty and the tooltip shows the %, register a client item property (like Ars's "source") if the look matters.
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int percent = BlockFillContents.get(stack) * 100 / WaterJarBlockEntity.CAPACITY;
        tooltip.add(Component.translatable("ars_arche.water_jar.fullness", percent));
    }
}
