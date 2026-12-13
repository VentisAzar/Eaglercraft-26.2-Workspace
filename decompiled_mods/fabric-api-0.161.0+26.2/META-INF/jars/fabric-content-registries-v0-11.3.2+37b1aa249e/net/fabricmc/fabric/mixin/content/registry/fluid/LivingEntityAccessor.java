package net.fabricmc.fabric.mixin.content.registry.fluid;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
   @Invoker
   void callJumpOutOfFluid(double var1);

   @Invoker
   float callGetWaterSlowDown();
}
