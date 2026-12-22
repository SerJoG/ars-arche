package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.serjog.arsarche.ArsArche;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Each element's idle particles around its jar. Called from the jar's animateTick, so only on the client near a player. */
public enum JarAmbient {
    /** Rings of glow rippling outward at a bobbing height. */
    WAVES {
        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            double y = pos.getY() + 0.35 + 0.15 * Math.sin(level.getGameTime() * 0.15);
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI * 2 / 12;
                level.addParticle(GlowParticleData.createData(element.color(), 0.12f, 0.7f, 24),
                        pos.getX() + 0.5 + Math.cos(a) * 0.45, y, pos.getZ() + 0.5 + Math.sin(a) * 0.45,
                        Math.cos(a) * 0.025, 0, Math.sin(a) * 0.025);
            }
        }
    },
    /** Small flames and embers rising around the jar, with the odd lava pop. */
    FLAMES {
        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            double a = random.nextDouble() * Math.PI * 2;
            level.addParticle(random.nextBoolean() ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME,
                    pos.getX() + 0.5 + Math.cos(a) * 0.4, pos.getY() + 0.1 + random.nextDouble() * 0.6, pos.getZ() + 0.5 + Math.sin(a) * 0.4,
                    0, 0.01 + random.nextDouble() * 0.02, 0);
            if (random.nextInt(8) == 0) {
                level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 0, 0, 0);
            }
        }
    },
    /** White sparkles drifting slowly around the jar, with a faint glow in the element colour. */
    SPARKLES {
        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            double a = random.nextDouble() * Math.PI * 2, r = 0.35 + random.nextDouble() * 0.3;
            double x = pos.getX() + 0.5 + Math.cos(a) * r, y = pos.getY() + 0.2 + random.nextDouble() * 0.7, z = pos.getZ() + 0.5 + Math.sin(a) * r;
            level.addParticle(ParticleTypes.END_ROD, x, y, z, (random.nextDouble() - 0.5) * 0.01, 0.005 + random.nextDouble() * 0.01, (random.nextDouble() - 0.5) * 0.01);
            level.addParticle(GlowParticleData.createData(element.color(), 0.1f, 0.5f, 30), x, y, z, 0, 0.01, 0);
        }
    },
    /** Sculk souls and charge pops drifting up around the jar. */
    SOULS {
        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            double a = random.nextDouble() * Math.PI * 2, r = 0.35 + random.nextDouble() * 0.25;
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.SCULK_SOUL : ParticleTypes.SCULK_CHARGE_POP,
                    pos.getX() + 0.5 + Math.cos(a) * r, pos.getY() + 0.1 + random.nextDouble() * 0.7, pos.getZ() + 0.5 + Math.sin(a) * r,
                    0, 0.01 + random.nextDouble() * 0.02, 0);
        }
    },
    /** Small jagged lightning bolts arcing from the coil's sphere down to the air beside the jar, with sparks where they land. */
    SPARKS {
        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(2) != 0) return; // a bolt every other spawn, so they flicker rather than blur
            double a = random.nextDouble() * Math.PI * 2, r = 0.55 + random.nextDouble() * 0.35;
            double x = pos.getX() + 0.5, y = pos.getY() + 0.94, z = pos.getZ() + 0.5;
            double tx = x + Math.cos(a) * r, ty = pos.getY() + 0.1 + random.nextDouble() * 0.5, tz = z + Math.sin(a) * r;
            int segments = 5;
            for (int s = 1; s <= segments; s++) {
                // Each joint lies on the straight line plus a sideways kink; the last one lands on the target.
                double kink = s == segments ? 0 : 0.12;
                double nx = x + (tx - x) / (segments - s + 1) + (random.nextDouble() - 0.5) * kink;
                double ny = y + (ty - y) / (segments - s + 1) + (random.nextDouble() - 0.5) * kink * 0.5;
                double nz = z + (tz - z) / (segments - s + 1) + (random.nextDouble() - 0.5) * kink;
                for (int i = 0; i < 4; i++) {
                    double t = i / 4.0;
                    double px = x + (nx - x) * t, py = y + (ny - y) * t, pz = z + (nz - z) * t;
                    level.addParticle(GlowParticleData.createData(new ParticleColor(255, 255, 255), 0.05f, 1f, 10), px, py, pz, 0, 0, 0);
                    level.addParticle(GlowParticleData.createData(element.color(), 0.12f, 0.7f, 12), px, py, pz, 0, 0, 0);
                }
                x = nx; y = ny; z = nz;
            }
            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, tx, ty, tz, (random.nextDouble() - 0.5) * 0.3, random.nextDouble() * 0.2, (random.nextDouble() - 0.5) * 0.3);
            }
        }
    },
    /** A breeze whirling around the jar: pale motes spiralling up, with the odd little gust. */
    GUSTS {
        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            double a = random.nextDouble() * Math.PI * 2, r = 0.5;
            double x = pos.getX() + 0.5 + Math.cos(a) * r, y = pos.getY() + 0.1 + random.nextDouble() * 0.6, z = pos.getZ() + 0.5 + Math.sin(a) * r;
            // Tangential push, so the motes circle the jar while rising.
            level.addParticle(GlowParticleData.createData(element.color(), 0.1f, 0.6f, 30), x, y, z, -Math.sin(a) * 0.04, 0.015, Math.cos(a) * 0.04);
            if (random.nextInt(12) == 0) level.addParticle(ParticleTypes.SMALL_GUST, x, y, z, 0, 0, 0);
        }
    },
    /** Dirt and stone chunks orbiting the jar like an asteroid ring. */
    ORBIT {
        private static final BlockState[] CHUNKS = {Blocks.DIRT.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(),
                Blocks.GRAVEL.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState()};

        @Override
        void spawn(Element element, Level level, BlockPos pos, RandomSource random) {
            BlockState chunk = CHUNKS[random.nextInt(CHUNKS.length)];
            // Speed in radians per tick, radius and start angle travel in the velocity slots (see OrbitingBlockParticle).
            level.addParticle(new BlockParticleOption(ArsArche.ORBITING_BLOCK.get(), chunk),
                    pos.getX() + 0.5, pos.getY() + 0.25 + random.nextDouble() * 0.5, pos.getZ() + 0.5,
                    Mth.nextDouble(random, 0.55, 0.75), Mth.nextDouble(random, 0.04, 0.08), random.nextDouble() * Math.PI * 2);
        }
    };

    abstract void spawn(Element element, Level level, BlockPos pos, RandomSource random);
}
