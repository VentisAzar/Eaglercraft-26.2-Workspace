package com.geckolib.mixin.common;

import com.geckolib.GeckoLibConstants;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.network.HashedPatchMap;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.HashedStack.ActualItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ActualItem.class)
public class HashedStackMixin {
   @WrapOperation(
      method = "matches",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/HashedPatchMap;matches(Lnet/minecraft/core/component/DataComponentPatch;Lnet/minecraft/network/HashedPatchMap$HashGenerator;)Z"
      )
   )
   public boolean geckolib$allowLazyStackIdParity(HashedPatchMap patchMap, DataComponentPatch componentPatch, HashGenerator hasher, Operation<Boolean> original) {
      if (!(Boolean)original.call(new Object[]{patchMap, componentPatch, hasher})) {
         return false;
      }

      DataComponentType<Long> componentType = GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get();
      int remoteStackHashedId = patchMap.addedComponents().getOrDefault(componentType, Integer.MIN_VALUE);
      int localStackHashedId = Optional.ofNullable((Long)componentPatch.get(DataComponentMap.EMPTY, componentType))
         .map(value -> (Integer)hasher.apply(new TypedDataComponent(componentType, value)))
         .orElse(Integer.MIN_VALUE);
      return remoteStackHashedId == localStackHashedId;
   }
}
