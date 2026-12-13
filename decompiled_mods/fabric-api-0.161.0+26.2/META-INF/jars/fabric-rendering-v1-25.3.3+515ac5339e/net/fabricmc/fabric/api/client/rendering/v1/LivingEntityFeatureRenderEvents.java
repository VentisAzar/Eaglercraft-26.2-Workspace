package net.fabricmc.fabric.api.client.rendering.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public final class LivingEntityFeatureRenderEvents {
   public static final Event<LivingEntityFeatureRenderEvents.AllowCapeRender> ALLOW_CAPE_RENDER = EventFactory.createArrayBacked(
      LivingEntityFeatureRenderEvents.AllowCapeRender.class, listeners -> state -> {
         for (LivingEntityFeatureRenderEvents.AllowCapeRender listener : listeners) {
            if (!listener.allowCapeRender(state)) {
               return false;
            }
         }

         return true;
      }
   );

   private LivingEntityFeatureRenderEvents() {
   }

   @FunctionalInterface
   public interface AllowCapeRender {
      boolean allowCapeRender(AvatarRenderState var1);
   }
}
