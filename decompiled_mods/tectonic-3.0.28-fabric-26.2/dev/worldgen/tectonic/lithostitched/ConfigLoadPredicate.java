package dev.worldgen.tectonic.lithostitched;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.worldgen.lithostitched.api.predicate.LoadPredicate;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.config.ConfigState;

public record ConfigLoadPredicate(String key) implements LoadPredicate {
   public static final MapCodec<ConfigLoadPredicate> CODEC = Codec.STRING.fieldOf("key").xmap(ConfigLoadPredicate::new, ConfigLoadPredicate::key);

   public boolean test() {
      return ((ConfigState)Tectonic.CONFIG.getState()).test(this.key);
   }

   public MapCodec<ConfigLoadPredicate> codec() {
      return CODEC;
   }
}
