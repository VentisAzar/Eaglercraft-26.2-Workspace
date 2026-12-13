package com.ishland.c2me.opts.dfc.mixin.equality;

import java.util.Objects;
import net.minecraft.world.level.levelgen.DensityFunctions.EndIslandDensityFunction;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EndIslandDensityFunction.class)
public class MixinDFTEndIslands {
   @Shadow
   @Final
   private SimplexNoise islandNoise;

   @Override
   public boolean equals(Object object) {
      if (this == object) {
         return true;
      } else if (object != null && this.getClass() == object.getClass()) {
         MixinDFTEndIslands that = (MixinDFTEndIslands)object;
         return Objects.equals(this.islandNoise, that.islandNoise);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.islandNoise);
   }
}
