package net.fabricmc.fabric.api.client.rendering.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@FunctionalInterface
public interface LivingEntityRenderLayerRegistrationCallback {
   Event<LivingEntityRenderLayerRegistrationCallback> EVENT = EventFactory.createArrayBacked(
      LivingEntityRenderLayerRegistrationCallback.class, callbacks -> (entityType, entityRenderer, registrationHelper, context) -> {
         for (LivingEntityRenderLayerRegistrationCallback callback : callbacks) {
            callback.registerLayers(entityType, entityRenderer, registrationHelper, context);
         }
      }
   );

   void registerLayers(
      EntityType<? extends LivingEntity> var1,
      LivingEntityRenderer<?, ?, ?> var2,
      LivingEntityRenderLayerRegistrationCallback.RegistrationHelper var3,
      Context var4
   );

   @NonExtendable
   interface RegistrationHelper {
      <T extends EntityRenderState> void register(RenderLayer<T, ? extends EntityModel<T>> var1);
   }
}
