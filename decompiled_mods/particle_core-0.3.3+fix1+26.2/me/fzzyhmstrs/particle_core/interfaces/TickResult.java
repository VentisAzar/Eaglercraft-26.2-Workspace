package me.fzzyhmstrs.particle_core.interfaces;

import java.util.Collection;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;

public record TickResult(boolean failure, Particle particle) {
   public record Results(Collection<TickResult> results, ParticleGroup<?> originalCollection) {
   }
}
