package net.fabricmc.fabric.mixin.item;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.fabricmc.fabric.impl.item.DefaultItemComponentImpl;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentInitializers.PendingComponentBuilders;
import net.minecraft.core.component.DataComponentInitializers.PendingComponents;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(DataComponentInitializers.class)
public abstract class DataComponentInitializersMixin {
   @WrapMethod(method = "createInitializerForRegistry")
   private static <T> PendingComponents<T> captureLookup(
      Provider context, PendingComponentBuilders<T> elementBuilders, Operation<PendingComponents<T>> original
   ) {
      return ScopedValue.where(DefaultItemComponentImpl.LOOKUP_PROVIDER_SCOPED_VALUE, context)
         .call(() -> (PendingComponents)original.call(new Object[]{context, elementBuilders}));
   }
}
