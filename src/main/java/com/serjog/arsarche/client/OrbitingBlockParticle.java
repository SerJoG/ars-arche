package com.serjog.arsarche.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.BlockParticleOption;

/** A small chunk of a block circling a centre point (an asteroid ring around the Earth Jar). Client only. */
public class OrbitingBlockParticle extends TextureSheetParticle {
    private final double centerX, centerZ, radius, speed, baseY;
    private double angle;

    /** (x, y, z) is the centre; the velocity slots carry radius, angular speed (rad/tick) and start angle. */
    OrbitingBlockParticle(ClientLevel level, double x, double y, double z, double radius, double speed, double angle, BlockParticleOption options) {
        super(level, x, y, z);
        this.centerX = x; this.centerZ = z; this.baseY = y;
        this.radius = radius; this.speed = speed; this.angle = angle;
        setSprite(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(options.getState()));
        this.gravity = 0;
        this.hasPhysics = false;
        this.quadSize = 0.05f + random.nextFloat() * 0.04f;
        this.lifetime = 90 + random.nextInt(40);
        this.xd = this.yd = this.zd = 0;
        move();
        this.xo = this.x; this.yo = this.y; this.zo = this.z;
    }

    private void move() {
        setPos(centerX + Math.cos(angle) * radius, baseY + Math.sin(angle * 2) * 0.03, centerZ + Math.sin(angle) * radius);
    }

    @Override
    public void tick() {
        this.xo = this.x; this.yo = this.y; this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            remove();
            return;
        }
        angle += speed;
        move();
        // Fade out over the last 20 ticks.
        this.alpha = Math.min(1f, (lifetime - age) / 20f);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }

    public static class Provider implements ParticleProvider<BlockParticleOption> {
        @Override
        public Particle createParticle(BlockParticleOption options, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new OrbitingBlockParticle(level, x, y, z, xd, yd, zd, options);
        }
    }
}
