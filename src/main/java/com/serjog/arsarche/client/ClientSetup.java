package com.serjog.arsarche.client;

import com.serjog.arsarche.ArsArche;
import com.serjog.arsarche.element.Elements;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** Client-only registrations. */
@EventBusSubscriber(modid = ArsArche.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ArsArche.ORBITING_BLOCK.get(), new OrbitingBlockParticle.Provider());
    }

    // Darkness Sourcelink: the ring turns one way, the core the other way, faster.
    private static final SpinningPartsRenderer.Part[] DARKNESS_SPIN = {
            new SpinningPartsRenderer.Part("darkness_sourcelink_ring", 2f), new SpinningPartsRenderer.Part("darkness_sourcelink_core", -3f)};

    @SubscribeEvent
    static void registerModels(ModelEvent.RegisterAdditional event) {
        for (SpinningPartsRenderer.Part part : DARKNESS_SPIN) event.register(part.model());
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Elements.DARKNESS_SOURCELINK.entity().get(), ctx -> new SpinningPartsRenderer<>(DARKNESS_SPIN));
    }

    private ClientSetup() {}
}
