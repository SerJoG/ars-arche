package com.serjog.arsarche.element;

import java.util.List;
import java.util.function.Supplier;

import com.hollingsworth.arsnouveau.common.items.data.BlockFillContents;
import com.serjog.arsarche.ArsArcheConfig;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Stores one element's Source. Deliberately not an Ars ISourceTile, so Ars Source can never flow in or out.
 * A creative jar, like Ars's Creative Source Jar, is always full: it gives and accepts any amount.
 */
public class ElementJarBlock extends BaseEntityBlock {
    /** Fresh per jar, since the light depends on the element. */
    public static BlockBehaviour.Properties properties(Element element) {
        return BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(2.0f, 6.0f).noOcclusion()
                .lightLevel(state -> Math.max(element.jarBaseLight(), state.getValue(FILL) * element.light() / 11));
    }
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 11);

    public final Element element;
    public final boolean creative;
    final Supplier<BlockEntityType<ElementJarBlockEntity>> entityType;

    public ElementJarBlock(Element element, boolean creative, Supplier<BlockEntityType<ElementJarBlockEntity>> entityType, BlockBehaviour.Properties properties) {
        super(properties);
        this.element = element;
        this.creative = creative;
        this.entityType = entityType;
        registerDefaultState(defaultBlockState().setValue(FILL, creative ? 11 : 0));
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
        return creative ? defaultBlockState() : defaultBlockState().setValue(FILL, ElementJarBlockEntity.fillLevel(BlockFillContents.get(context.getItemInHand())));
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
        return element.jarShape();
    }

    /**
     * The element's idle particles around the jar, more often the fuller it is (none when empty). Minecraft only calls
     * this on the client, for blocks near the player, so it costs the server nothing.
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int fill = state.getValue(FILL);
        if (fill == 0 || random.nextInt(14) >= fill || !ArsArcheConfig.AMBIENT_JAR_PARTICLES.getAsBoolean()) return;
        element.ambient().spawn(element, level, pos, random);
    }

    // shortcut: the jar item always looks empty and the tooltip shows the %, register a client item property (like Ars's "source") if the look matters.
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (creative) {
            tooltip.add(Component.translatable("ars_arche.jar.creative"));
            return;
        }
        int percent = BlockFillContents.get(stack) * 100 / ElementJarBlockEntity.CAPACITY;
        tooltip.add(Component.translatable("ars_arche.jar.fullness", percent));
    }
}
