package com.ishland.c2me.opts.worldgen.general.mixin.random_instances;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource.LegacyPositionalRandomFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LegacyPositionalRandomFactory.class)
public abstract class MixinAtomicSimpleRandomFactory implements PositionalRandomFactory {
   @Shadow
   @Final
   private long seed;

   @Overwrite
   public RandomSource at(int x, int y, int z) {
      long l = Mth.getSeed(x, y, z);
      long m = l ^ this.seed;
      return new SingleThreadedRandomSource(m);
   }

   @Overwrite
   public RandomSource fromHashOf(String string) {
      int i = string.hashCode();
      return new SingleThreadedRandomSource(i ^ this.seed);
   }
}
