package net.fabricmc.fabric.mixin.client.particle;

import java.util.List;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParticleEngine.class)
public interface ParticleEngineAccessor {
   @Accessor("RENDER_ORDER")
   static List<ParticleRenderType> getParticleRenderTypes() {
      throw new IllegalStateException();
   }
}
