package biomesoplenty.config;

import glitchcore.config.Config;
import glitchcore.util.Environment;

public class GameplayConfig extends Config {
   public GameplayConfig() {
      super(Environment.getConfigPath().resolve("biomesoplenty/gameplay.toml"));
   }

   public void load() {
   }
}
