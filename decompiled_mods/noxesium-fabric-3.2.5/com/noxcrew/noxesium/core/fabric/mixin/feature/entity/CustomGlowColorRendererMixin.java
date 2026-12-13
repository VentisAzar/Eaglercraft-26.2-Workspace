package com.noxcrew.noxesium.core.fabric.mixin.feature.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import java.awt.Color;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class CustomGlowColorRendererMixin {
   @Shadow
   @Override
   public abstract boolean equals(Object var1);

   @ModifyReturnValue(method = "getTeamColor", at = @At("RETURN"))
   public int injectChangeColorValue(int original) {
      Entity entity = (Entity)this;
      Optional<Color> component = entity.noxesium$getOptionalComponent(CommonEntityComponentTypes.GLOW_COLOR);
      return component.map(Color::getRGB).orElse(original);
   }
}
