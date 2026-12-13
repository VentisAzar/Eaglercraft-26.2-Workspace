package io.github.steveplays28.noisium;

import io.github.steveplays28.noisium.config.NoisiumConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Noisium {
   public static final String MOD_ID = "noisium";
   public static final String MOD_NAME = "Noisium";
   public static final Logger LOGGER = LoggerFactory.getLogger("noisium");

   public static void initialize() {
      LOGGER.info("Loading {}.", "Noisium");
      NoisiumConfig.loadFromResource(LOGGER);
      LOGGER.info(
         "Noisium config: noiseChunkGenerator={}, generationShapeConfig={}, chunkSection={}, chainedBlockSource={}, useGuiGraphics={}",
         new Object[]{
            NoisiumConfig.get().noiseChunkGenerator,
            NoisiumConfig.get().generationShapeConfig,
            NoisiumConfig.get().chunkSection,
            NoisiumConfig.get().chainedBlockSource,
            NoisiumConfig.get().useGuiGraphics
         }
      );
   }
}
