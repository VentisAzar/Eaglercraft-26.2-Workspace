package dev.worldgen.lithostitched.mixin.client;

import dev.worldgen.lithostitched.duck.StructureAttributesHolder;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributeMap.Entry;
import net.minecraft.world.attribute.EnvironmentAttributeSystem.Builder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnvironmentAttributeSystem.class)
public class EnvironmentAttributeSystemMixin {
   @Inject(
      method = "addDefaultLayers",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;timelines()Lnet/minecraft/core/HolderSet;")
   )
   private static void applyStructureAttributes(Builder builder, Level level, CallbackInfo ci) {
      Registry<EnvironmentAttribute<?>> attributeRegistry = level.registryAccess().lookupOrThrow(Registries.ENVIRONMENT_ATTRIBUTE);

      for (Holder<EnvironmentAttribute<?>> holder : attributeRegistry.listElements().toList()) {
         if (((EnvironmentAttribute)holder.value()).isPositional()) {
            addLayer(builder, level, (EnvironmentAttribute)holder.value());
         }
      }
   }

   @Unique
   private static <Value> void addLayer(Builder builder, Level level, EnvironmentAttribute<Value> attribute) {
      if (level instanceof ClientLevel) {
         StructureAttributesHolder holder = StructureAttributesHolder.from(level);
         builder.addTimeBasedLayer(attribute, (result, cacheTickId) -> {
            float delta = Math.min((float)holder.getTicksSinceUpdated(), 40.0F) / 40.0F;
            if (delta < 0.999) {
               Entry<Value, ?> previousAttributeEntry = holder.getPreviousStructureAttributes().get(attribute);
               if (previousAttributeEntry != null) {
                  Value updatedValue = (Value)previousAttributeEntry.applyModifier(result);
                  result = attribute.type().stateChangeLerp().apply(1.0F - delta, result, updatedValue);
               }
            }

            Entry<Value, ?> attributeEntry = holder.getStructureAttributes().get(attribute);
            if (attributeEntry != null) {
               Value updatedValue = (Value)attributeEntry.applyModifier(result);
               result = attribute.type().stateChangeLerp().apply(delta, result, updatedValue);
            }

            return result;
         });
      }
   }
}
