package net.fabricmc.fabric.api.datagen.v1;

import net.minecraft.core.RegistrySetBuilder;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface DataGeneratorEntrypoint {
   void onInitializeDataGenerator(FabricDataGenerator var1);

   default @Nullable String getEffectiveModId() {
      return null;
   }

   default void buildRegistry(RegistrySetBuilder registryBuilder) {
   }

   default void addJsonKeySortOrders(JsonKeySortOrderCallback callback) {
   }
}
