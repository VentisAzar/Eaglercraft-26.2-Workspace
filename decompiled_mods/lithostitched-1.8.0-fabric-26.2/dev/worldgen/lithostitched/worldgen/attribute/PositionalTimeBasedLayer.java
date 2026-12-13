package dev.worldgen.lithostitched.worldgen.attribute;

import net.minecraft.world.attribute.SpatialAttributeInterpolator;
import net.minecraft.world.attribute.EnvironmentAttributeLayer.Positional;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface PositionalTimeBasedLayer<Value> extends Positional<Value> {
   Value applyPositionalTimeBased(Value var1, int var2, Vec3 var3, @Nullable SpatialAttributeInterpolator var4);

   default Value applyPositional(Value baseValue, Vec3 pos, @Nullable SpatialAttributeInterpolator biomeInterpolator) {
      throw new IllegalStateException();
   }
}
