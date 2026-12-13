package bl4ckscor3.mod.snowundertrees;

import com.google.common.collect.Lists;
import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import org.apache.commons.lang3.tuple.Pair;

public class Configuration {
   public static final ModConfigSpec CONFIG_SPEC;
   public static final Configuration CONFIG;
   public final BooleanValue enableBiomeFeature;
   public final BooleanValue enableWhenSnowing;
   public final ConfigValue<List<? extends String>> filteredBiomes;

   Configuration(Builder builder) {
      this.enableBiomeFeature = builder.comment("Set this to false to disable snow under trees when first generating chunks.")
         .define("enable_biome_feature", true);
      this.enableWhenSnowing = builder.comment("Set this to false to disable snow under trees when it's snowing.").define("enable_when_snowing", true);
      this.filteredBiomes = builder.comment(
            new String[]{
               "Add biome IDs here to exempt biomes from being affected by the mod (surrounded by \"\"). You can find the biome ID of the biome you're currently in on the F3 screen.",
               "For example, the biome ID of the plains biome looks like this: minecraft:plains"
            }
         )
         .defineList("filtered_biomes", Lists.newArrayList(), () -> "", e -> e instanceof String);
   }

   static {
      Pair<Configuration, ModConfigSpec> specPair = new Builder().configure(Configuration::new);
      CONFIG_SPEC = (ModConfigSpec)specPair.getRight();
      CONFIG = (Configuration)specPair.getLeft();
   }
}
