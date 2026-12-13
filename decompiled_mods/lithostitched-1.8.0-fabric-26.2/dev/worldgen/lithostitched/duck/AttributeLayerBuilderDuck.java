package dev.worldgen.lithostitched.duck;

import dev.worldgen.lithostitched.worldgen.attribute.PositionalTimeBasedLayer;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem.Builder;

public interface AttributeLayerBuilderDuck {
   <Value> Builder addPositionalTimeBasedLayer(EnvironmentAttribute<Value> var1, PositionalTimeBasedLayer<Value> var2);
}
