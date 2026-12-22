package com.serjog.arsarche.element;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.NotNull;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractEffect;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.api.util.SpellUtil;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAOE;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentPierce;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;

/** Glyph: turns its element's targeted source blocks into Source for nearby jars of that element; a block is drained on its last use. */
public class EffectSiphon extends AbstractEffect {
    // Ars's constructor asks for schools and augment texts before our fields are set, so the element is looked up by registry name.
    private static final Map<ResourceLocation, Element> ELEMENTS = new HashMap<>();

    /** Registry name ars_arche:glyph_&lt;element&gt;_siphon. */
    public EffectSiphon(Element element) {
        super(remember(element), element.name() + " Siphon");
    }

    private static ResourceLocation remember(Element element) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "glyph_" + element.id() + "_siphon");
        ELEMENTS.put(id, element);
        return id;
    }

    public Element element() {
        return ELEMENTS.get(getRegistryName());
    }

    @Override
    public void onResolveBlock(BlockHitResult ray, Level level, @NotNull LivingEntity shooter, SpellStats stats, SpellContext context, SpellResolver resolver) {
        if (!(level instanceof ServerLevel server)) return;
        Set<BlockPos> targets = new LinkedHashSet<>();
        for (BlockPos p : SpellUtil.calcAOEBlocks(shooter, ray.getBlockPos(), ray, stats)) {
            // Spells pass through fluids and hit the block behind, so also check the fluid on the hit face.
            if (resultFor(level.getBlockState(p)) != null) targets.add(p.immutable());
            else if (resultFor(level.getBlockState(p.relative(ray.getDirection()))) != null) targets.add(p.relative(ray.getDirection()));
        }
        for (BlockPos p : targets) siphon(server, p);
    }

    /** This glyph's siphon result for a block, or null if it can't siphon it (other element, flowing fluid, no entry). */
    public SiphonResult resultFor(BlockState state) {
        SiphonResult result = state.getBlockHolder().getData(SiphonResult.DATA_MAP);
        if (result == null || !result.element().equals(element().id())) return null;
        return state.getFluidState().isEmpty() || state.getFluidState().isSource() ? result : null;
    }

    /**
     * Turns one block at pos into Source for jars near it; on its last use (siphon_result data map) the block becomes
     * the result block and pops its drop. Yields less than a sourcelink over time, which keeps the block and needs no mana. A use only
     * counts if a jar took some. Returns how much was given.
     */
    public int siphon(ServerLevel level, BlockPos pos) {
        SiphonResult result = resultFor(level.getBlockState(pos));
        if (result == null) return 0;
        int given = ElementJarBlockEntity.fillNearbyJars(level, pos, element(), ElementSourcelinkBlockEntity.JAR_RANGE, element().config().siphonPerUse().getAsInt());
        if (given == 0) return 0;

        // shortcut: a count stays if the block is removed some other way (e.g. a bucket), so a new one there starts used; clear counts on block change if that matters.
        LevelChunk chunk = level.getChunkAt(pos);
        Map<Long, Integer> uses = chunk.getData(ArsArche.SIPHON_USES);
        int used = uses.merge(pos.asLong(), 1, Integer::sum);
        if (used >= result.uses()) {
            uses.remove(pos.asLong());
            level.setBlockAndUpdate(pos, result.result().defaultBlockState());
            if (!result.drop().isEmpty()) Block.popResource(level, pos, result.drop().copy());
        }
        chunk.setUnsaved(true);
        element().burst(level, pos);
        return given;
    }

    @Override
    protected int getDefaultManaCost() {
        return 15;
    }

    @Override
    protected @NotNull Set<AbstractAugment> getCompatibleAugments() {
        return augmentSetOf(AugmentAOE.INSTANCE, AugmentPierce.INSTANCE);
    }

    @Override
    public void addAugmentDescriptions(Map<AbstractAugment, String> map) {
        super.addAugmentDescriptions(map);
        map.put(AugmentAOE.INSTANCE, "Siphons a wider area of " + element().sourceBlock() + ".");
        map.put(AugmentPierce.INSTANCE, "Siphons deeper into the " + element().sourceBlock() + ".");
    }

    @Override
    public Set<SpellSchool> getSchools() {
        return setOf(element().school());
    }

    @Override
    public String getBookDescription() {
        return "Turns still " + element().sourceBlock() + " into " + element().name() + " Source for nearby " + element().name() + " Jars. Each "
                + element().sourceBlock() + " block lasts a few uses. Flowing "
                + element().sourceBlock() + " and other fluids give nothing, and nothing is used without a jar in range.";
    }
}
