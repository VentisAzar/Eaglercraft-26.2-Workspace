package com.geckolib.service;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.world.entity.Entity;

public interface GeckoLibPlatform {
   boolean isDevelopmentEnvironment();

   boolean isPhysicalClient();

   default boolean isInSwimmableFluid(Entity entity) {
      return entity.isInWater();
   }

   <T> Supplier<DataComponentType<T>> registerDataComponent(String var1, UnaryOperator<Builder<T>> var2);
}
