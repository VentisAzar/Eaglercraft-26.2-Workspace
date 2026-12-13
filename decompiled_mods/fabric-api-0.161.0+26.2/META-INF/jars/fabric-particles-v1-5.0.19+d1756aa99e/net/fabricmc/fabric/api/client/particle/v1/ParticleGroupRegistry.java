package net.fabricmc.fabric.api.client.particle.v1;

import java.util.Locale;
import java.util.function.Function;
import net.fabricmc.fabric.impl.client.particle.ParticleGroupRegistryImpl;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class ParticleGroupRegistry {
   public static void register(ParticleRenderType renderType, Function<ParticleEngine, ParticleGroup<?>> function) {
      ParticleGroupRegistryImpl.INSTANCE.register(renderType, function);
   }

   public static void registerOrdering(ParticleRenderType first, Identifier second) {
      registerOrdering(getId(first), second);
   }

   public static void registerOrdering(ParticleRenderType first, ParticleRenderType second) {
      registerOrdering(getId(first), getId(second));
   }

   public static void registerOrdering(Identifier first, ParticleRenderType second) {
      registerOrdering(first, getId(second));
   }

   public static void registerOrdering(Identifier first, Identifier second) {
      ParticleGroupRegistryImpl.INSTANCE.registerOrdering(first, second);
   }

   public static @Nullable ParticleRenderType getParticleRenderType(Identifier id) {
      return ParticleGroupRegistryImpl.INSTANCE.getParticleRenderType(id);
   }

   public static Identifier getId(ParticleRenderType renderType) {
      return renderType != ParticleRenderType.SINGLE_QUADS
            && renderType != ParticleRenderType.NO_RENDER
            && renderType != ParticleRenderType.ELDER_GUARDIANS
            && renderType != ParticleRenderType.ITEM_PICKUP
         ? Identifier.parse(renderType.name())
         : Identifier.withDefaultNamespace(renderType.name().toLowerCase(Locale.ROOT));
   }

   private ParticleGroupRegistry() {
   }
}
