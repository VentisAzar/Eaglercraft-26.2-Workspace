package me.fzzyhmstrs.particle_core.interfaces;

import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;

public interface ParticleCreator {
   <T extends ParticleOptions> Particle particle_core_createSafe(T var1, double var2, double var4, double var6, double var8, double var10, double var12);
}
