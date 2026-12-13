package net.fabricmc.fabric.api.client.particle.v1;

import net.fabricmc.fabric.impl.client.particle.ParticleProviderRegistryImpl;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ParticleProviderRegistry {
   static ParticleProviderRegistry getInstance() {
      return ParticleProviderRegistryImpl.INSTANCE;
   }

   <T extends ParticleOptions> void register(ParticleType<T> var1, ParticleProvider<T> var2);

   <T extends ParticleOptions> void register(ParticleType<T> var1, ParticleProviderRegistry.PendingParticleProvider<T> var2);

   @FunctionalInterface
   interface PendingParticleProvider<T extends ParticleOptions> {
      ParticleProvider<T> create(FabricSpriteSet var1);
   }
}
