package com.ishland.c2me.opts.worldgen.general.common.random_instances;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource.LegacyPositionalRandomFactory;

public class SimplifiedAtomicSimpleRandom extends LegacyRandomSource {
   private static final int INT_BITS = 48;
   private static final long SEED_MASK = 281474976710655L;
   private static final long MULTIPLIER = 25214903917L;
   private static final long INCREMENT = 11L;
   private long seed;

   public SimplifiedAtomicSimpleRandom(long seed) {
      super(0L);
      this.setSeed(seed);
   }

   public RandomSource fork() {
      return new SingleThreadedRandomSource(this.nextLong());
   }

   public PositionalRandomFactory forkPositional() {
      return new LegacyPositionalRandomFactory(this.nextLong());
   }

   public void setSeed(long l) {
      this.seed = (l ^ 25214903917L) & 281474976710655L;
   }

   public int next(int bits) {
      long l = this.seed * 25214903917L + 11L & 281474976710655L;
      this.seed = l;
      return (int)(l >> 48 - bits);
   }
}
