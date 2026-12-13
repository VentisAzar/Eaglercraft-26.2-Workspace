package dev.worldgen.tectonic.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.apollib.codec.ApollibCodecs;
import dev.worldgen.apollib.config.ApollibCopyable;
import dev.worldgen.tectonic.config.object.HeightLimits;
import dev.worldgen.tectonic.config.object.NoiseState;

public class ConfigState implements ApollibCopyable<ConfigState> {
   public static ConfigState DEFAULT_STATE = new ConfigState(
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
   public static final int MINOR_VERSION = 1;
   public static final Codec<ConfigState> BASE_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.INT.fieldOf("minor_version").orElse(0).forGetter(state -> 1),
            ConfigState.General.CODEC.fieldOf("general").forGetter(state -> state.general),
            ConfigState.GlobalTerrain.CODEC.fieldOf("global_terrain").orElse(ConfigState.GlobalTerrain.DEFAULT).forGetter(state -> state.globalTerrain),
            ConfigState.Continents.CODEC.fieldOf("continents").orElse(ConfigState.Continents.DEFAULT).forGetter(state -> state.continents),
            ConfigState.Islands.CODEC.fieldOf("islands").orElse(ConfigState.Islands.DEFAULT).forGetter(state -> state.islands),
            ConfigState.Oceans.CODEC.fieldOf("oceans").orElse(ConfigState.Oceans.DEFAULT).forGetter(state -> state.oceans),
            ConfigState.Biomes.CODEC.fieldOf("biomes").orElse(ConfigState.Biomes.DEFAULT).forGetter(state -> state.biomes),
            ConfigState.Caves.CODEC.fieldOf("caves").orElse(ConfigState.Caves.DEFAULT).forGetter(state -> state.caves),
            ConfigState.Experimental.CODEC.fieldOf("experimental").orElse(ConfigState.Experimental.DEFAULT).forGetter(state -> state.experimental)
         )
         .apply(instance, ConfigState::create)
   );
   public static final Codec<ConfigState> CODEC = Codec.withAlternative(BASE_CODEC, V2ConfigState.CODEC, V2ConfigState::upgrade);
   public ConfigState.General general;
   public ConfigState.GlobalTerrain globalTerrain;
   public ConfigState.Continents continents;
   public ConfigState.Islands islands;
   public ConfigState.Oceans oceans;
   public ConfigState.Biomes biomes;
   public ConfigState.Caves caves;
   public ConfigState.Experimental experimental;

   public static ConfigState create(
      int minorVersion,
      ConfigState.General general,
      ConfigState.GlobalTerrain globalTerrain,
      ConfigState.Continents continents,
      ConfigState.Islands islands,
      ConfigState.Oceans oceans,
      ConfigState.Biomes biomes,
      ConfigState.Caves caves,
      ConfigState.Experimental experimental
   ) {
      return new ConfigState(minorVersion, general, globalTerrain, continents, islands, oceans, biomes, caves, experimental);
   }

   public ConfigState(
      int minorVersion,
      ConfigState.General general,
      ConfigState.GlobalTerrain globalTerrain,
      ConfigState.Continents continents,
      ConfigState.Islands islands,
      ConfigState.Oceans oceans,
      ConfigState.Biomes biomes,
      ConfigState.Caves caves,
      ConfigState.Experimental experimental
   ) {
      this.general = general;
      this.globalTerrain = globalTerrain;
      this.continents = continents;
      this.islands = islands;
      this.oceans = oceans;
      this.biomes = biomes;
      this.caves = caves;
      this.experimental = experimental;
      if (minorVersion < 1 && this.globalTerrain.ultrasmooth) {
         this.globalTerrain.heightLimits = HeightLimits.INCREASED_HEIGHT;
      }
   }

   public boolean enabled() {
      return this.general.modEnabled;
   }

   public double getValue(String option) {
      return switch (option) {
         case "vertical_scale" -> this.globalTerrain.verticalScale;
         case "elevation_boost" -> this.globalTerrain.elevationBoost;
         case "min_y" -> this.globalTerrain.heightLimits.minY;
         case "max_y" -> this.globalTerrain.heightLimits.maxY;
         case "lava_tunnels" -> this.globalTerrain.lavaTunnels ? 1.0 : 0.0;
         case "ocean_offset" -> this.continents.oceanOffset;
         case "alternate_erosion_scale" -> this.continents.erosionScale * 4.0;
         case "underground_rivers" -> this.continents.undergroundRivers ? -1.0 : 0.0;
         case "flat_terrain_skew" -> this.continents.flatTerrainSkew;
         case "rolling_hills" -> this.continents.rollingHills ? 1.0 : 0.0;
         case "jungle_pillars" -> this.continents.junglePillars ? 1.0 : 0.0;
         case "ocean_depth" -> this.oceans.oceanDepth;
         case "deep_ocean_depth" -> this.oceans.deepOceanDepth;
         case "depth_cutoff_start" -> this.caves.depthCutoffStart;
         case "depth_cutoff_size" -> this.caves.depthCutoffSize;
         case "cheese_enabled" -> this.caves.cheeseEnabled ? 1.0 : 0.0;
         case "cheese_additive" -> this.caves.cheeseAdditive;
         case "noodle_enabled" -> this.caves.noodleEnabled ? 1.0 : 0.0;
         case "noodle_additive" -> this.caves.noodleAdditive;
         default -> 0.0;
      };
   }

   public NoiseState getNoiseState(String option) {
      return switch (option) {
         case "continents" -> new NoiseState(this.continents.continentsScale, 1.0, 0.0, this.experimental.alternateErosionScaling);
         case "island" -> this.islands.noise;
         case "erosion" -> new NoiseState(this.continents.erosionScale, 1.0, 0.0, this.experimental.alternateErosionScaling);
         case "ridge" -> new NoiseState(this.continents.ridgeScale, 1.0, 0.0);
         case "temperature" -> this.biomes.temperature;
         case "vegetation" -> this.biomes.vegetation;
         default -> throw new IllegalArgumentException("Unknown noise state option");
      };
   }

   public boolean test(String key) {
      return switch (key) {
         case "disable_islands" -> !this.islands.enabled && this.continents.oceanOffset < -0.49;
         case "increased_height" -> this.globalTerrain.heightLimits.maxY > 320;
         case "ultrasmooth" -> this.globalTerrain.ultrasmooth;
         case "remove_frozen_ocean_ice" -> this.oceans.removeFrozenOceanIce;
         case "river_lanterns" -> this.continents.riverLanterns;
         case "river_ice" -> this.continents.riverIce;
         case "ore_fix" -> this.caves.oreFix;
         case "no_carvers" -> !this.caves.carversEnabled;
         case "improved_jungle_pillars" -> this.experimental.improvedJunglePillars;
         default -> false;
      };
   }

   public ConfigState copy() {
      return new ConfigState(
         1,
         new ConfigState.General(this.general.modEnabled, this.general.snowStartOffset),
         new ConfigState.GlobalTerrain(
            this.globalTerrain.verticalScale,
            this.globalTerrain.elevationBoost,
            this.globalTerrain.heightLimits.copy(),
            this.globalTerrain.lavaTunnels,
            this.globalTerrain.ultrasmooth
         ),
         new ConfigState.Continents(
            this.continents.oceanOffset,
            this.continents.continentsScale,
            this.continents.erosionScale,
            this.continents.ridgeScale,
            this.continents.undergroundRivers,
            this.continents.riverLanterns,
            this.continents.riverIce,
            this.continents.flatTerrainSkew,
            this.continents.rollingHills,
            this.continents.junglePillars
         ),
         new ConfigState.Islands(this.islands.enabled, this.islands.noise.copy()),
         new ConfigState.Oceans(this.oceans.oceanDepth, this.oceans.deepOceanDepth, this.oceans.monumentOffset, this.oceans.removeFrozenOceanIce),
         new ConfigState.Biomes(this.biomes.temperature.copy(), this.biomes.vegetation.copy()),
         new ConfigState.Caves(
            this.caves.depthCutoffStart,
            this.caves.depthCutoffSize,
            this.caves.cheeseEnabled,
            this.caves.cheeseAdditive,
            this.caves.noodleEnabled,
            this.caves.noodleAdditive,
            this.caves.spaghettiEnabled,
            this.caves.carversEnabled,
            this.caves.oreFix
         ),
         new ConfigState.Experimental(
            this.experimental.alternateErosionScaling, this.experimental.alternateContinentsScaling, this.experimental.improvedJunglePillars
         )
      );
   }

   public static class Biomes {
      public static final ConfigState.Biomes DEFAULT = new ConfigState.Biomes(NoiseState.create(), NoiseState.create());
      public static final Codec<ConfigState.Biomes> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               NoiseState.legacyCodec("temperature").orElse(NoiseState.create()).forGetter(biomes -> biomes.temperature),
               NoiseState.legacyCodec("vegetation").orElse(NoiseState.create()).forGetter(biomes -> biomes.vegetation)
            )
            .apply(instance, ConfigState.Biomes::new)
      );
      public NoiseState temperature;
      public NoiseState vegetation;

      public Biomes(NoiseState temperature, NoiseState vegetation) {
         this.temperature = temperature.copy();
         this.vegetation = vegetation.copy();
      }
   }

   public static class Caves {
      public static final double DEPTH_CUTOFF_START = 0.1;
      public static final double DEPTH_CUTOFF_SIZE = 0.1;
      public static final boolean CHEESE_ENABLED = true;
      public static final double CHEESE_ADDITIVE = 0.27;
      public static final boolean NOODLE_ENABLED = true;
      public static final double NOODLE_ADDITIVE = -0.075;
      public static final boolean SPAGHETTI_ENABLED = true;
      public static final boolean CARVERS_ENABLED = true;
      public static final boolean ORE_FIX = false;
      public static final ConfigState.Caves DEFAULT = new ConfigState.Caves(0.1, 0.1, true, 0.27, true, -0.075, true, true, false);
      public static final Codec<ConfigState.Caves> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "depth_cutoff_start",
                     "The depth noise value that caves stop generating. 0.1 cuts off caves ~12 blocks below the surface, 0.5 cuts off caves ~64 blocks below the surface."
                  )
                  .orElse(0.1)
                  .forGetter(caves -> caves.depthCutoffStart),
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "depth_cutoff_size",
                     "The distance in depth between the start and end of the depth cutoff. 0.1 means caves close over ~12 blocks, 0.0 means caves cut off at the `depth_cutoff_start` value immediately."
                  )
                  .orElse(0.1)
                  .forGetter(caves -> caves.depthCutoffSize),
               ApollibCodecs.commented(Codec.BOOL, "cheese_enabled", "The standard expansive, large cheese-shaped caves.")
                  .orElse(true)
                  .forGetter(caves -> caves.cheeseEnabled),
               ApollibCodecs.commented(Codec.DOUBLE, "cheese_additive", "Density added to cheese caves. Lower values = bigger cheese caves.")
                  .orElse(0.27)
                  .forGetter(caves -> caves.cheeseAdditive),
               ApollibCodecs.commented(Codec.BOOL, "noodle_enabled", "The narrow, claustrophobic noodle-shaped caves.")
                  .orElse(true)
                  .forGetter(caves -> caves.noodleEnabled),
               ApollibCodecs.commented(Codec.DOUBLE, "noodle_additive", "Density added to noodle caves. Lower values = bigger noodle caves.")
                  .orElse(-0.075)
                  .forGetter(caves -> caves.noodleAdditive),
               ApollibCodecs.commented(Codec.BOOL, "spaghetti_enabled", "The tunneling, medium sized spaghetti-shaped caves.")
                  .orElse(true)
                  .forGetter(caves -> caves.spaghettiEnabled),
               ApollibCodecs.commented(Codec.BOOL, "carvers_enabled", "Whether old caves/ravines should generate. Game restart required!")
                  .orElse(true)
                  .forGetter(caves -> caves.carversEnabled),
               ApollibCodecs.commented(Codec.BOOL, "ore_fix", "Alters ore generation to generate at more acceptable levels when min_y is lowered.")
                  .orElse(false)
                  .forGetter(caves -> caves.oreFix)
            )
            .apply(instance, ConfigState.Caves::new)
      );
      public double depthCutoffStart;
      public double depthCutoffSize;
      public boolean cheeseEnabled;
      public double cheeseAdditive;
      public boolean noodleEnabled;
      public double noodleAdditive;
      public boolean spaghettiEnabled;
      public boolean carversEnabled;
      public boolean oreFix;

      public Caves(
         double depthCutoffStart,
         double depthCutoffSize,
         boolean cheeseEnabled,
         double cheeseAdditive,
         boolean noodleEnabled,
         double noodleAdditive,
         boolean spaghettiEnabled,
         boolean carversEnabled,
         boolean oreFix
      ) {
         this.depthCutoffStart = depthCutoffStart;
         this.depthCutoffSize = depthCutoffSize;
         this.cheeseEnabled = cheeseEnabled;
         this.cheeseAdditive = cheeseAdditive;
         this.noodleEnabled = noodleEnabled;
         this.noodleAdditive = noodleAdditive;
         this.spaghettiEnabled = spaghettiEnabled;
         this.carversEnabled = carversEnabled;
         this.oreFix = oreFix;
      }
   }

   public static class Continents {
      public static final double OCEAN_OFFSET = -0.8;
      public static final double CONTINENTS_SCALE = 0.13;
      public static final double EROSION_SCALE = 0.25;
      public static final double RIDGE_SCALE = 0.25;
      public static final boolean UNDERGROUND_RIVERS = true;
      public static final boolean RIVER_LANTERNS = true;
      public static final boolean RIVER_ICE = false;
      public static final double FLAT_TERRAIN_SKEW = 0.1;
      public static final boolean ROLLING_HILLS = true;
      public static final boolean JUNGLE_PILLARS = true;
      public static final ConfigState.Continents DEFAULT = new ConfigState.Continents(-0.8, 0.13, 0.25, 0.25, true, true, false, 0.1, true, true);
      public static final Codec<ConfigState.Continents> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "ocean_offset",
                     "Skews terrain towards or away from oceans. Lower values = more oceans. Above -0.45, deep oceans will not spawn! Above -0.2, oceans will not spawn!"
                  )
                  .orElse(-0.8)
                  .forGetter(continents -> continents.oceanOffset),
               ApollibCodecs.commented(
                     Codec.DOUBLE, "continents_scale", "Horizontally scales continents. Lower values = larger continents and oceans between them."
                  )
                  .orElse(0.13)
                  .forGetter(continents -> continents.continentsScale),
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "erosion_scale",
                     "Horizontally scales erosion, primarily impacting mountains. Lower values = thicker mountain ranges and terrain between them."
                  )
                  .orElse(0.25)
                  .forGetter(continents -> continents.erosionScale),
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "ridge_scale",
                     "Horizontally scales the ridge noise, primarily impacting rivers and terrain around them like plateaus. Lower values = wider rivers and terrain between them."
                  )
                  .orElse(0.25)
                  .forGetter(continents -> continents.ridgeScale),
               ApollibCodecs.commented(
                     Codec.BOOL, "underground_rivers", "Rivers that reach mountain ranges continue underground, allowing smoother boat exploration."
                  )
                  .orElse(true)
                  .forGetter(continents -> continents.undergroundRivers),
               ApollibCodecs.commented(Codec.BOOL, "river_lanterns", "Underground rivers will rarely generate with hanging lanterns.")
                  .orElse(true)
                  .forGetter(continents -> continents.riverLanterns),
               ApollibCodecs.commented(Codec.BOOL, "river_ice", "Underground rivers under snowy biomes will generate with ice.")
                  .orElse(false)
                  .forGetter(continents -> continents.riverIce),
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "flat_terrain_skew",
                     "The threshold where plateau terrain becomes flatter terrain. Positive numbers favor flat terrain and negative numbers favor plateau terrain."
                  )
                  .orElse(0.1)
                  .forGetter(continents -> continents.flatTerrainSkew),
               ApollibCodecs.commented(Codec.BOOL, "rolling_hills", "Some Plains biomes generate very smooth, hilly terrain.")
                  .orElse(true)
                  .forGetter(continents -> continents.rollingHills),
               ApollibCodecs.commented(Codec.BOOL, "jungle_pillars", "Some jungles generate massive pillars that can extend upwards of a hundred blocks tall.")
                  .orElse(true)
                  .forGetter(continents -> continents.junglePillars)
            )
            .apply(instance, ConfigState.Continents::new)
      );
      public double oceanOffset;
      public double continentsScale;
      public double erosionScale;
      public double ridgeScale;
      public boolean undergroundRivers;
      public boolean riverLanterns;
      public boolean riverIce;
      public double flatTerrainSkew;
      public boolean rollingHills;
      public boolean junglePillars;

      public Continents(
         double oceanOffset,
         double continentsScale,
         double erosionScale,
         double ridgeScale,
         boolean undergroundRivers,
         boolean riverLanterns,
         boolean riverIce,
         double flatTerrainSkew,
         boolean rollingHills,
         boolean junglePillars
      ) {
         this.oceanOffset = oceanOffset;
         this.continentsScale = continentsScale;
         this.erosionScale = erosionScale;
         this.ridgeScale = ridgeScale;
         this.undergroundRivers = undergroundRivers;
         this.riverLanterns = riverLanterns;
         this.riverIce = riverIce;
         this.flatTerrainSkew = flatTerrainSkew;
         this.rollingHills = rollingHills;
         this.junglePillars = junglePillars;
      }
   }

   public static class Experimental {
      public static final boolean ALTERNATE_EROSION_SCALING = false;
      public static final boolean ALTERNATE_CONTINENTS_SCALING = false;
      public static final boolean IMPROVED_JUNGLE_PILLARS = false;
      public static final ConfigState.Experimental DEFAULT = new ConfigState.Experimental(false, false, false);
      public static final Codec<ConfigState.Experimental> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.BOOL.fieldOf("alternate_erosion_scaling").orElse(false).forGetter(e -> e.alternateErosionScaling),
               Codec.BOOL.fieldOf("alternate_continents_scaling").orElse(false).forGetter(e -> e.alternateContinentsScaling),
               Codec.BOOL.fieldOf("improved_jungle_pillars").orElse(false).forGetter(e -> e.improvedJunglePillars)
            )
            .apply(i, ConfigState.Experimental::new)
      );
      public boolean alternateErosionScaling;
      public boolean alternateContinentsScaling;
      public boolean improvedJunglePillars;

      public Experimental(boolean alternateErosionScaling, boolean alternateContinentsScaling, boolean improvedJunglePillars) {
         this.alternateErosionScaling = alternateErosionScaling;
         this.alternateContinentsScaling = alternateContinentsScaling;
         this.improvedJunglePillars = improvedJunglePillars;
      }
   }

   public static class General {
      public static final boolean MOD_ENABLED = true;
      public static final int SNOW_START_OFFSET = 128;
      public static final ConfigState.General DEFAULT = new ConfigState.General(true, 128);
      public static final Codec<ConfigState.General> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ApollibCodecs.commented(Codec.BOOL, "mod_enabled", "When disabled, the mod lays dormant and does nothing. Game restart required!")
                  .forGetter(general -> general.modEnabled),
               ApollibCodecs.commented(Codec.INT, "snow_start_offset", "Offsets the y-level snow in cold biomes like Taigas starts at.")
                  .orElse(128)
                  .forGetter(general -> general.snowStartOffset)
            )
            .apply(instance, ConfigState.General::new)
      );
      public boolean modEnabled;
      public int snowStartOffset;

      public General(boolean modEnabled, int snowStartOffset) {
         this.modEnabled = modEnabled;
         this.snowStartOffset = snowStartOffset;
      }
   }

   public static class GlobalTerrain {
      public static final double VERTICAL_SCALE = 1.125;
      public static final double ELEVATION_BOOST = 0.0;
      public static final HeightLimits HEIGHT_LIMITS = HeightLimits.DEFAULT;
      public static final boolean LAVA_TUNNELS = true;
      public static final boolean ULTRASMOOTH = false;
      public static final ConfigState.GlobalTerrain DEFAULT = new ConfigState.GlobalTerrain(1.125, 0.0, HEIGHT_LIMITS, true, false);
      public static final Codec<ConfigState.GlobalTerrain> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "vertical_scale",
                     "Vertically stretches terrain above sea level. Doubling this value will double the surface's height at a given point from sea level."
                  )
                  .orElse(1.125)
                  .forGetter(globalTerrain -> globalTerrain.verticalScale),
               ApollibCodecs.commented(
                     Codec.DOUBLE,
                     "elevation_boost",
                     "Increases the effects of Vertical Scale on mountainous terrain. This will increase the scale of mountains and plateaus faster than lowlands."
                  )
                  .orElse(0.0)
                  .forGetter(globalTerrain -> globalTerrain.elevationBoost),
               HeightLimits.FULL_CODEC.orElse(HEIGHT_LIMITS).forGetter(globalTerrain -> globalTerrain.heightLimits),
               ApollibCodecs.commented(Codec.BOOL, "lava_tunnels", "Rare, deep underground tunnels of lava sometimes generate at the bottom of the world.")
                  .orElse(true)
                  .forGetter(globalTerrain -> globalTerrain.lavaTunnels),
               ApollibCodecs.commented(
                     Codec.BOOL,
                     "ultrasmooth",
                     "Greatly smoothens out the terrain like Tectonic v2, removing staircasing artifacts at the cost of strange/broken generation in deep oceans and windswept biomes."
                  )
                  .orElse(false)
                  .forGetter(globalTerrain -> globalTerrain.ultrasmooth)
            )
            .apply(instance, ConfigState.GlobalTerrain::new)
      );
      public double verticalScale;
      public double elevationBoost;
      public HeightLimits heightLimits;
      public boolean lavaTunnels;
      public boolean ultrasmooth;

      public GlobalTerrain(double verticalScale, double elevationBoost, HeightLimits heightLimits, boolean lavaTunnels, boolean ultrasmooth) {
         this.verticalScale = verticalScale;
         this.elevationBoost = elevationBoost;
         this.heightLimits = heightLimits;
         this.lavaTunnels = lavaTunnels;
         this.ultrasmooth = ultrasmooth;
      }
   }

   public static class Islands {
      public static final boolean ENABLED = true;
      public static final NoiseState NOISE = new NoiseState(0.11, 1.0, 0.0);
      public static final ConfigState.Islands DEFAULT = new ConfigState.Islands(true, NOISE);
      public static final Codec<ConfigState.Islands> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.BOOL.fieldOf("enabled").orElse(true).forGetter(islands -> islands.enabled),
               NoiseState.legacyCodec("noise").orElse(new NoiseState(0.11, 1.0, 0.0)).forGetter(islands -> islands.noise)
            )
            .apply(instance, ConfigState.Islands::new)
      );
      public boolean enabled;
      public NoiseState noise;

      public Islands(boolean enabled, NoiseState noise) {
         this.enabled = enabled;
         this.noise = noise.copy();
      }
   }

   public static class Oceans {
      public static final double OCEAN_DEPTH = -0.22;
      public static final double DEEP_OCEAN_DEPTH = -0.45;
      public static final int MONUMENT_OFFSET = -30;
      public static final boolean REMOVE_FROZEN_OCEAN_ICE = false;
      public static final ConfigState.Oceans DEFAULT = new ConfigState.Oceans(-0.22, -0.45, -30, false);
      public static final Codec<ConfigState.Oceans> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               ApollibCodecs.commented(Codec.DOUBLE, "ocean_depth", "0 is at sea level, -0.5 is 64 blocks below sea level.")
                  .orElse(-0.22)
                  .forGetter(oceans -> oceans.oceanDepth),
               ApollibCodecs.commented(Codec.DOUBLE, "deep_ocean_depth", "0 is at sea level, -0.5 is 64 blocks below sea level.")
                  .orElse(-0.45)
                  .forGetter(oceans -> oceans.deepOceanDepth),
               ApollibCodecs.commented(Codec.INT, "monument_offset", "Offsets (vanilla) ocean monuments to adjust for deeper oceans.")
                  .orElse(-30)
                  .forGetter(oceans -> oceans.monumentOffset),
               ApollibCodecs.commented(
                     Codec.BOOL, "remove_frozen_ocean_ice", "Removes the surface ice from Frozen Oceans, making them as navigable as Deep Frozen Oceans."
                  )
                  .orElse(false)
                  .forGetter(oceans -> oceans.removeFrozenOceanIce)
            )
            .apply(instance, ConfigState.Oceans::new)
      );
      public double oceanDepth;
      public double deepOceanDepth;
      public int monumentOffset;
      public boolean removeFrozenOceanIce;

      public Oceans(double oceanDepth, double deepOceanDepth, int monumentOffset, boolean removeFrozenOceanIce) {
         this.oceanDepth = oceanDepth;
         this.deepOceanDepth = deepOceanDepth;
         this.monumentOffset = monumentOffset;
         this.removeFrozenOceanIce = removeFrozenOceanIce;
      }
   }
}
