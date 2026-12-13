package dev.architectury.hooks.fluid.fabric;

import dev.architectury.fluid.FluidStackTemplate;
import dev.architectury.fluid.fabric.FluidStackTemplateImpl;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.component.PatchedDataComponentMap;

public final class FluidStackTemplateHooksFabric {
   private FluidStackTemplateHooksFabric() {
   }

   public static FluidStackTemplate fromFabric(StorageView<FluidVariant> storageView) {
      return fromFabric((FluidVariant)storageView.getResource(), storageView.getAmount());
   }

   public static FluidStackTemplate fromFabric(FluidVariant variant, long amount) {
      return FluidStackTemplateImpl.fromValue
         .apply(new FluidStackTemplateImpl.Pair(variant.getFluid(), new PatchedDataComponentMap(variant.getComponents()), amount));
   }

   public static FluidVariant toFabric(FluidStackTemplate stack) {
      return ((FluidStackTemplateImpl.Pair)FluidStackTemplateImpl.toValue.apply(stack)).toVariant();
   }
}
