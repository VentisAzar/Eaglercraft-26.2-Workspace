package dev.worldgen.lithostitched.mixin.common.timeline;

import dev.worldgen.lithostitched.duck.AttributeLayerBuilderDuck;
import dev.worldgen.lithostitched.worldgen.attribute.PositionalTimeBasedLayer;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeLayer;
import net.minecraft.world.attribute.EnvironmentAttributeSystem.Builder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Builder.class)
public abstract class EnvironmentAttributeSystemBuilderMixin implements AttributeLayerBuilderDuck {
   @Shadow
   public abstract <Value> Builder addLayer(EnvironmentAttribute<Value> var1, EnvironmentAttributeLayer<Value> var2);

   @Override
   public <Value> Builder addPositionalTimeBasedLayer(EnvironmentAttribute<Value> attribute, PositionalTimeBasedLayer<Value> layer) {
      return this.addLayer(attribute, layer);
   }
}
