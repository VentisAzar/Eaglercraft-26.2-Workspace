package com.geckolib.mixin.client;

import com.geckolib.renderer.GeoArmorRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = EntityRenderer.class, priority = 5000)
public class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
   @WrapMethod(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;")
   public S geckolib$captureDataForArmorLayer(T entity, float partialTick, Operation<S> original) {
      S renderState = (S)original.call(new Object[]{entity, partialTick});
      if (renderState instanceof HumanoidRenderState && this instanceof LivingEntityRenderer livingRenderer) {
         for (Object layer : livingRenderer.layers) {
            if (layer instanceof HumanoidArmorLayer armorLayer) {
               GeoArmorRenderer.captureRenderStates(
                  geckolib$castRenderState(renderState),
                  (LivingEntity)entity,
                  partialTick,
                  (renderState2, slot) -> armorLayer.getArmorModel(renderState2, slot),
                  slot -> geckolib$castRenderState(
                     (EntityRenderState)(slot == EquipmentSlot.HEAD ? renderState : (EntityRenderState)original.call(new Object[]{entity, partialTick}))
                  )
               );
               break;
            }
         }
      }

      return renderState;
   }

   @Unique
   private static <R extends HumanoidRenderState> R geckolib$castRenderState(EntityRenderState renderState) {
      return (R)renderState;
   }
}
