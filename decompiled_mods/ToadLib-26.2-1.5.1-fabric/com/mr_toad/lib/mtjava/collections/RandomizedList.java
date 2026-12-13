package com.mr_toad.lib.mtjava.collections;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.util.RandomSource;

public class RandomizedList<T> extends ArrayList<T> {
   private final RandomSource randomSource = RandomSource.create();

   public RandomizedList(int initialCapacity) {
      super(initialCapacity);
   }

   public RandomizedList() {
   }

   public RandomizedList(Collection<? extends T> c) {
      super(c);
   }

   public Optional<T> getRandom() {
      return this.size() > 0 ? Optional.of(this.get(this.randomSource.nextInt(this.size()))) : Optional.empty();
   }

   public Optional<T> removeRandom() {
      return this.size() > 0 ? Optional.of(this.remove(this.randomSource.nextInt(this.size()))) : Optional.empty();
   }
}
