package com.geckolib.platform;

import com.geckolib.GeckoLibConstants;
import com.geckolib.service.GeckoLibPlatform;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.core.registries.BuiltInRegistries;

public final class GeckoLibFabric implements GeckoLibPlatform {
   @Override
   public boolean isDevelopmentEnvironment() {
      return FabricLoader.getInstance().isDevelopmentEnvironment();
   }

   @Override
   public boolean isPhysicalClient() {
      return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
   }

   @Override
   public <T> Supplier<DataComponentType<T>> registerDataComponent(String id, UnaryOperator<Builder<T>> builder) {
      DataComponentType<T> componentType = (DataComponentType<T>)Registry.register(
         BuiltInRegistries.DATA_COMPONENT_TYPE, GeckoLibConstants.id(id).toString(), builder.apply(DataComponentType.builder()).build()
      );
      return () -> componentType;
   }
}
