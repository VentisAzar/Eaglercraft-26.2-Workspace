package net.caffeinemc.mods.sodium.mixin.features.render.world.sky;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class LevelRendererMixin {
   @WrapOperation(
      method = "extractRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 0)
   )
   private boolean preRenderSky(LivingEntity instance, Holder<MobEffect> effect, Operation<Boolean> original) {
      return Minecraft.getInstance().gameRenderer.mainCamera().getFluidInCamera() != FogType.NONE
         ? true
         : (Boolean)original.call(new Object[]{instance, effect});
   }
}
