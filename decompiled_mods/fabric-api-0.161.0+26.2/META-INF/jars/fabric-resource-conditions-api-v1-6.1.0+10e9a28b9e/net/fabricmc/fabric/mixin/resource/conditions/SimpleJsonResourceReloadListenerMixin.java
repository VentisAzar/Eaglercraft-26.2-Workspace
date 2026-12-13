package net.fabricmc.fabric.mixin.resource.conditions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.impl.resource.conditions.ResourceConditionsImpl;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleJsonResourceReloadListener.class)
public class SimpleJsonResourceReloadListenerMixin {
   @Unique
   private static final Object SKIP_DATA_MARKER = new Object();

   @WrapOperation(
      method = "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"
      )
   )
   private static DataResult<?> applyResourceConditions(
      Codec<?> instance,
      DynamicOps<JsonElement> dynamicOps,
      Object object,
      Operation<DataResult<?>> original,
      @Local(argsOnly = true) FileToIdConverter resourceFinder,
      @Local(name = "entry") Entry<Identifier, Resource> entry
   ) {
      JsonElement resourceData = (JsonElement)object;
      RegistryInfoLookup registryInfo = null;
      if (dynamicOps instanceof RegistryOpsAccessor registryOps) {
         registryInfo = registryOps.getRegistryInfoGetter();
      }

      if (resourceData.isJsonObject()) {
         JsonObject obj = resourceData.getAsJsonObject();
         String dataType = resourceFinder.prefix();
         if (!ResourceConditionsImpl.applyResourceConditions(obj, dataType, entry.getKey(), registryInfo)) {
            return DataResult.success(SKIP_DATA_MARKER);
         }
      }

      return (DataResult<?>)original.call(new Object[]{instance, dynamicOps, object});
   }

   @Inject(method = "lambda$scanDirectory$0", at = @At("HEAD"), cancellable = true)
   private static void skipData(Map<?, ?> map, Identifier identifier, Object object, CallbackInfo ci) {
      if (object == SKIP_DATA_MARKER) {
         ci.cancel();
      }
   }
}
