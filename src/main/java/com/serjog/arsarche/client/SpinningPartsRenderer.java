package com.serjog.arsarche.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.serjog.arsarche.ArsArche;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Draws a block's spinning parts around its vertical centre line: each part is its own model
 * (models/block/&lt;block&gt;_&lt;part&gt;, made by tools/assets/gen_model.py) turning at its own speed in degrees per tick.
 */
public class SpinningPartsRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    public record Part(ModelResourceLocation model, float degreesPerTick) {
        public Part(String model, float degreesPerTick) {
            this(ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(ArsArche.MODID, "block/" + model)), degreesPerTick);
        }
    }

    private final Part[] parts;

    public SpinningPartsRenderer(Part... parts) {
        this.parts = parts;
    }

    @Override
    public void render(T entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float ticks = entity.getLevel().getGameTime() % 72000 + partialTick;
        Minecraft mc = Minecraft.getInstance();
        for (Part part : parts) {
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(ticks * part.degreesPerTick()));
            pose.translate(-0.5, 0, -0.5);
            mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(RenderType.cutout()), entity.getBlockState(),
                    mc.getModelManager().getModel(part.model()), 1, 1, 1, light, overlay, ModelData.EMPTY, RenderType.cutout());
            pose.popPose();
        }
    }
}
