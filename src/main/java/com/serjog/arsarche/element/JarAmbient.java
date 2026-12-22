package com.serjog.arsarche.element;

import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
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
