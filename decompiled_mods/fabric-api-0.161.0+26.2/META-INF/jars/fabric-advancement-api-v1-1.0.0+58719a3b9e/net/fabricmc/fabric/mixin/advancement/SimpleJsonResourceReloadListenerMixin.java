package net.fabricmc.fabric.mixin.advancement;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.impl.advancement.AdvancementSourceTracker;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class SimpleJsonResourceReloadListenerMixin {
   @ModifyExpressionValue(
      method = "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resources/FileToIdConverter;fileToId(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/resources/Identifier;"
      )
   )
   private static Identifier fillSourceMap(
      Identifier id,
      ResourceManager manager,
      FileToIdConverter lister,
      DynamicOps<JsonElement> ops,
      Codec<?> codec,
      Map<Identifier, ?> result,
      @Local(name = "entry") Entry<Identifier, Resource> entry
   ) {
      String dirName = lister.prefix();
      if (Registries.ADVANCEMENT.identifier().getPath().equals(dirName)) {
         AdvancementSourceTracker.put(result, id, AdvancementSourceTracker.determineSource(entry.getValue()));
      }

      return id;
   }

   @WrapMethod(
      method = "scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V"
   )
   private static void discardSourcesOnFailure(
      ResourceManager manager, FileToIdConverter lister, DynamicOps<JsonElement> ops, Codec<?> codec, Map<Identifier, ?> result, Operation<Void> original
   ) {
      try {
         original.call(new Object[]{manager, lister, ops, codec, result});
      } catch (Throwable t) {
         AdvancementSourceTracker.remove(result);
         throw t;
      }
   }
}
