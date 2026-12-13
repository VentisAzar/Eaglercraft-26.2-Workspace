package dev.worldgen.tectonic.config;

import dev.worldgen.tectonic.config.object.HeightLimits;
import dev.worldgen.tectonic.config.object.NoiseState;
import org.apache.logging.log4j.util.TriConsumer;

public interface ConfigPresets {
   ConfigState DEFAULT = new ConfigState(
      1,
      ConfigState.General.DEFAULT,
      ConfigState.GlobalTerrain.DEFAULT,
      ConfigState.Continents.DEFAULT,
      ConfigState.Islands.DEFAULT,
      ConfigState.Oceans.DEFAULT,
      ConfigState.Biomes.DEFAULT,
      ConfigState.Caves.DEFAULT,
      ConfigState.Experimental.DEFAULT
   );
   ConfigState LARGE_BIOMES = new ConfigState(
      1,
      ConfigState.General.DEFAULT,
      ConfigState.GlobalTerrain.DEFAULT,
      ConfigState.Continents.DEFAULT,
      ConfigState.Islands.DEFAULT,
      ConfigState.Oceans.DEFAULT,
      new ConfigState.Biomes(new NoiseState(0.06, 1.1, 0.0), new NoiseState(0.06, 1.1, 0.0)),
      ConfigState.Caves.DEFAULT,
      ConfigState.Experimental.DEFAULT
   );
   ConfigState DESERTED = new ConfigState(
      1,
      ConfigState.General.DEFAULT,
      ConfigState.GlobalTerrain.DEFAULT,
      ConfigState.Continents.DEFAULT,
      ConfigState.Islands.DEFAULT,
      ConfigState.Oceans.DEFAULT,
      new ConfigState.Biomes(new NoiseState(0.0, 0.0, 1.0), NoiseState.create()),
      ConfigState.Caves.DEFAULT,
      ConfigState.Experimental.DEFAULT
   );
   ConfigState FROZEN_WASTELAND = new ConfigState(
      1,
      ConfigState.General.DEFAULT,
      new ConfigState.GlobalTerrain(1.2, 0.5, new HeightLimits(-64, 448), true, false),
      new ConfigState.Continents(-0.8, 0.13, 0.25, 0.25, true, true, true, 0.0, true, false),
      ConfigState.Islands.DEFAULT,
      ConfigState.Oceans.DEFAULT,
      new ConfigState.Biomes(new NoiseState(0.0, 0.0, -0.69), new NoiseState(0.15, 0.1, -0.1)),
      ConfigState.Caves.DEFAULT,
      ConfigState.Experimental.DEFAULT
   );
   ConfigState OVERKILL = new ConfigState(
      1,
      new ConfigState.General(true, 512),
      new ConfigState.GlobalTerrain(2.5, 1.6, new HeightLimits(-64, 768), false, true),
      new ConfigState.Continents(-0.5, 0.1, 0.08, 0.2, false, false, false, 0.5, false, false),
      ConfigState.Islands.DEFAULT,
      ConfigState.Oceans.DEFAULT,
      new ConfigState.Biomes(new NoiseState(0.1, 1.1, 0.0), new NoiseState(0.1, 1.1, -0.2)),
      ConfigState.Caves.DEFAULT,
      new ConfigState.Experimental(true, true, false)
   );

   static void acceptPresets(TriConsumer<String, ConfigState, Integer> consumer) {
      consumer.accept("default", DEFAULT, 16777215);
      consumer.accept("large_biomes", LARGE_BIOMES, 8978329);
      consumer.accept("deserted", DESERTED, 14862966);
      consumer.accept("frozen_wasteland", FROZEN_WASTELAND, 12708607);
      consumer.accept("overkill", OVERKILL, 15363951);
   }
}
