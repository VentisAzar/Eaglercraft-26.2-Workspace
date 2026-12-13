package me.fzzyhmstrs.particle_core.mixins;

import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ParticleGroup.class)
public interface ParticleGroupAccessor {
   @Invoker
   void callTickParticle(Particle var1);

   @Accessor
   Queue<? extends Particle> getParticles();
}
