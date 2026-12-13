package com.crispytwig.naturalist.client.compat;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.entity.EntityLightSourceManager.OnRegister;
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;

public class LambDynamicLightsCompat implements DynamicLightsInitializer {
   public void onInitializeDynamicLights(DynamicLightsContext context) {
      context.entityLightSourceManager()
         .onRegisterEvent()
         .register(
            Naturalist.location("firefly"),
            (OnRegister)registerContext -> registerContext.register(NaturalistEntityTypes.FIREFLY.get(), new EntityLuminance[]{FireflyLuminance.INSTANCE})
         );
   }
}
