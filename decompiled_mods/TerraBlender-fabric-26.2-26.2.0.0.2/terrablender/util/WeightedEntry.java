package terrablender.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public interface WeightedEntry {
   Weight getWeight();

   static <T> WeightedEntry.Wrapper<T> wrap(T object, int i) {
      return new WeightedEntry.Wrapper<>(object, Weight.of(i));
   }

   record Wrapper<T>(T data, Weight weight) implements WeightedEntry {
      @Override
      public Weight getWeight() {
         return this.weight;
      }

      public static <E> Codec<WeightedEntry.Wrapper<E>> codec(Codec<E> codec) {
         return RecordCodecBuilder.create(
            instance -> instance.group(
                  codec.fieldOf("data").forGetter(WeightedEntry.Wrapper::data), Weight.CODEC.fieldOf("weight").forGetter(WeightedEntry.Wrapper::weight)
               )
               .apply(instance, WeightedEntry.Wrapper::new)
         );
      }
   }
}
