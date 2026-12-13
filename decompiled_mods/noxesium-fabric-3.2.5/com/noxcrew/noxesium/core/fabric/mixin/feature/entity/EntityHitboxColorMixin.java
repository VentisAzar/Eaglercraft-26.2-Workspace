package com.noxcrew.noxesium.core.fabric.mixin.feature.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import java.awt.Color;
import java.util.Optional;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxColorMixin {
   @WrapOperation(method = "showHitboxes", at = @At(value = "INVOKE", target = "Lnet/minecraft/gizmos/GizmoStyle;stroke(I)Lnet/minecraft/gizmos/GizmoStyle;"))
   public GizmoStyle redirectRenderHitbox(int base, Operation<GizmoStyle> original, @Local(argsOnly = true) Entity entity) {
      Optional<Color> optionalColor = entity.noxesium$getOptionalComponent(CommonEntityComponentTypes.HITBOX_COLOR);
      if (optionalColor.isPresent()) {
         Color color = optionalColor.get();
         return (GizmoStyle)original.call(new Object[]{ARGB.color(color.getRed(), color.getGreen(), color.getBlue())});
      } else {
         return (GizmoStyle)original.call(new Object[]{base});
      }
   }
}
