package dev.worldgen.tectonic.mixin;

import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DimensionType.class)
public interface DimensionTypeAccessor {
   @Accessor("minY")
   @Mutable
   void setMinY(int var1);

   @Accessor("height")
   @Mutable
   void setHeight(int var1);

   @Accessor("logicalHeight")
   @Mutable
   void setLogicalHeight(int var1);
}
