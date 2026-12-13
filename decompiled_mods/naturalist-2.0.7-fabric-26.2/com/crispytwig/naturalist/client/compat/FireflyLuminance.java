package com.crispytwig.naturalist.client.compat;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.world.entity.animal.firefly.Firefly;
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance.Type;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.NonNull;

public final class FireflyLuminance implements EntityLuminance {
   public static final FireflyLuminance INSTANCE = new FireflyLuminance();
   public static final Type TYPE = Type.registerSimple(Naturalist.location("firefly"), INSTANCE);

   private FireflyLuminance() {
   }

   public @NonNull Type type() {
      return TYPE;
   }

   public @Range(from = 0L, to = 15L) int getLuminance(@NonNull ItemLightSourceManager itemLightSourceManager, @NonNull Entity entity) {
      return entity instanceof Firefly firefly ? firefly.getGlowLuminance() : 0;
   }
}
