package net.fabricmc.fabric.mixin.content.registry;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.fabricmc.fabric.impl.content.registry.FuelRegistryEventsContextImpl;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.entity.FuelValues.Builder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FuelValues.class)
public abstract class FuelValuesMixin {
   @WrapOperation(
      method = "vanillaBurnTimes(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/world/flag/FeatureFlagSet;I)Lnet/minecraft/world/level/block/entity/FuelValues;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/entity/FuelValues$Builder;remove(Lnet/minecraft/tags/TagKey;)Lnet/minecraft/world/level/block/entity/FuelValues$Builder;"
      ),
      allow = 1
   )
   private static Builder build(
      Builder builder,
      TagKey<Item> tag,
      Operation<Builder> operation,
      @Local(argsOnly = true) Provider registries,
      @Local(argsOnly = true) FeatureFlagSet features,
      @Local(argsOnly = true) int baseSmeltTime
   ) {
      FuelRegistryEventsContextImpl context = new FuelRegistryEventsContextImpl(registries, features, baseSmeltTime);
      ((FuelValueEvents.BuildCallback)FuelValueEvents.BUILD.invoker()).build(builder, context);
      operation.call(new Object[]{builder, tag});
      ((FuelValueEvents.ExclusionsCallback)FuelValueEvents.EXCLUSIONS.invoker()).buildExclusions(builder, context);
      return builder;
   }
}
