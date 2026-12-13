package dev.worldgen.abridged.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.apollib.codec.ApollibCodecs;
import dev.worldgen.apollib.config.ApollibCopyable;

public class ConfigState implements ApollibCopyable<ConfigState> {
   private static final String HEIGHTMAP_COMMENT = "Directly samples the heightmap when checking for a valid bridge configuration. The approximation is vastly more efficient and increases successful bridge placements, but may break under strange circumstances (e.g. while using Tectonic or the Amplified world type).";
   public static final Codec<ConfigState> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            ApollibCodecs.commented(Codec.doubleRange(0.0, 1.0), "frequency", "The chance of a bridge placing is a valid position is found.")
               .orElse(0.8)
               .forGetter(state -> state.frequency),
            ApollibCodecs.commented(
                  Codec.BOOL,
                  "directly_sample_heightmap",
                  "Directly samples the heightmap when checking for a valid bridge configuration. The approximation is vastly more efficient and increases successful bridge placements, but may break under strange circumstances (e.g. while using Tectonic or the Amplified world type)."
               )
               .orElse(false)
               .forGetter(state -> state.directlySampleHeightmap)
         )
         .apply(instance, ConfigState::new)
   );
   public static final ConfigState DEFAULT_STATE = new ConfigState(0.8F, false);
   public double frequency;
   public boolean directlySampleHeightmap;

   public ConfigState(double frequency, boolean directlySampleHeightmap) {
      this.frequency = frequency;
      this.directlySampleHeightmap = directlySampleHeightmap;
   }

   public ConfigState copy() {
      return new ConfigState(this.frequency, this.directlySampleHeightmap);
   }
}
