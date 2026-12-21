package com.serjog.arsarche.client;

import com.serjog.arsarche.ArsArche;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** Client-only registrations. */
@EventBusSubscriber(modid = ArsArche.MODID, value = Dist.CLIENT)
public final class ClientSetup {
    @SubscribeEvent
    static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ArsArche.ORBITING_BLOCK.get(), new OrbitingBlockParticle.Provider());
    }

    private ClientSetup() {}
}
