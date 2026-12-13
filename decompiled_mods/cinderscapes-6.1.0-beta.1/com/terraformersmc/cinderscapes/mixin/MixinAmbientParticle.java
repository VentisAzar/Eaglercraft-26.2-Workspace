package com.terraformersmc.cinderscapes.mixin;

import com.terraformersmc.cinderscapes.Cinderscapes;
import com.terraformersmc.cinderscapes.config.CinderscapesConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.attribute.AmbientParticle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(AmbientParticle.class)
public class MixinAmbientParticle {
   @Shadow
   @Mutable
   @Final
   private float probability;
   @Unique
   private static final float ASH_PARTICLE_LIMIT = 0.125F;

   @Inject(method = "<init>", at = @At("TAIL"), locals = LocalCapture.NO_CAPTURE)
   private void cinderscapes$configurableAshParticle(ParticleOptions particle, float probability, CallbackInfo ci) {
      if (CinderscapesConfig.INSTANCE.limitAshParticles && probability > 0.125F) {
         Cinderscapes.LOGGER.info("Limiting ash particle probability from {} to {}", probability, 0.125F);
         this.probability = 0.125F;
      }
   }
}
