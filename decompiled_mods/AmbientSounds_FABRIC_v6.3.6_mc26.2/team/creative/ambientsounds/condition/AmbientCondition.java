package team.creative.ambientsounds.condition;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import team.creative.ambientsounds.engine.AmbientEngine;
import team.creative.ambientsounds.engine.AmbientEngineLoadException;
import team.creative.ambientsounds.entity.AmbientEntityCondition;
import team.creative.ambientsounds.environment.AmbientEnvironment;
import team.creative.ambientsounds.environment.BiomeEnvironment;
import team.creative.ambientsounds.region.AmbientRegion;
import team.creative.ambientsounds.sound.AmbientSoundProperties;
import team.creative.creativecore.common.util.type.list.Pair;

public class AmbientCondition extends AmbientSoundProperties {
   public Boolean always;
   public double volume = 1.0;
   @SerializedName("night")
   public double nightVolume = 1.0;
   @SerializedName("day")
   public double dayVolume = 1.0;
   public AmbientTime time;
   @SerializedName("biome-type")
   public String biomeType;
   public String[] biomes;
   protected transient BiomeCondition[] biomesCompiled;
   @SerializedName("bad-biomes")
   public String[] badBiomes;
   protected transient BiomeCondition[] badBiomesCompiled;
   public Boolean raining;
   @SerializedName("overall-raining")
   public Boolean overallRaining;
   public Boolean snowing;
   public Boolean storming;
   public AmbientCondition.AmbientMinMaxFadeCondition underwater;
   @SerializedName("relative-height")
   public AmbientCondition.AmbientMinMaxFadeSpecialCondition relativeHeight;
   @SerializedName("absolute-height")
   public AmbientCondition.AmbientMinMaxFadeCondition absoluteHeight;
   @SerializedName("min-height-relative")
   public AmbientCondition.AmbientMinMaxFadeCondition minHeightRelative;
   @SerializedName("max-height-relative")
   public AmbientCondition.AmbientMinMaxFadeCondition maxHeightRelative;
   @SerializedName("light")
   public AmbientCondition.AmbientMinMaxFadeCondition light;
   @SerializedName("block-light")
   public AmbientCondition.AmbientMinMaxFadeCondition blockLight;
   @SerializedName("sky-light")
   public AmbientCondition.AmbientMinMaxFadeCondition skyLight;
   public AmbientCondition.AmbientMinMaxFadeCondition air;
   public AmbientCondition.AmbientMinMaxFadeCondition temperature;
   public AmbientCondition.AmbientMinMaxFadeCondition sky;
   public String[] features;
   @SerializedName("bad-features")
   public String[] badFeatures;
   public AmbientCondition[] variants;
   public String[] regions;
   protected transient List<AmbientRegion> regionList;
   @SerializedName("bad-regions")
   public String[] badRegions;
   protected transient List<AmbientRegion> badRegionList;
   public AmbientEntityCondition entity;

   public String regionName() {
      return null;
   }

   @Override
   public void init(AmbientEngine engine) throws AmbientEngineLoadException {
      super.init(engine);
      this.volume = Mth.clamp(this.volume, 0.0, 1.0);
      this.nightVolume = Mth.clamp(this.nightVolume, 0.0, 1.0);
      this.dayVolume = Mth.clamp(this.dayVolume, 0.0, 1.0);
      if (this.variants != null) {
         for (int i = 0; i < this.variants.length; i++) {
            this.variants[i].init(engine);
         }
      }

      this.biomesCompiled = BiomeCondition.of(this.biomes);
      this.badBiomesCompiled = BiomeCondition.of(this.badBiomes);
      if (this.regions != null) {
         this.regionList = new ArrayList<>();

         for (String regionName : this.regions) {
            AmbientRegion region = engine.getRegion(regionName);
            if (region != null && !regionName.equals(this.regionName())) {
               this.regionList.add(region);
            }
         }
      }

      if (this.badRegions != null) {
         this.badRegionList = new ArrayList<>();

         for (String regionName : this.badRegions) {
            AmbientRegion region = engine.getRegion(regionName);
            if (region != null && !regionName.equals(this.regionName())) {
               this.badRegionList.add(region);
            }
         }
      }

      if (this.biomeType == null) {
         this.biomeType = engine.defaultBiomeType;
      }

      if (this.entity != null) {
         this.entity.init(engine);
      }
   }

   public AmbientSelection value(AmbientEnvironment env) {
      if (env.muted) {
         return null;
      }

      if (this.always != null) {
         return this.always ? new AmbientSelection(this) : null;
      }

      if (this.volume <= 0.0) {
         return null;
      }

      if (env.night ? !(this.nightVolume <= 0.0) : !(this.dayVolume <= 0.0)) {
         if (this.raining != null && this.raining != env.raining) {
            return null;
         }

         if (this.overallRaining != null && this.overallRaining != env.isRainAudibleAtSurface()) {
            return null;
         }

         if (this.snowing != null && this.snowing != env.snowing) {
            return null;
         }

         if (this.storming != null && env.thundering != this.storming) {
            return null;
         }

         if (this.badFeatures != null && env.terrain.airPocket.volume(this.badFeatures) > 0.0) {
            return null;
         }

         AmbientSelection selection = new AmbientSelection(this);
         selection.mulCondition(env.night ? this.nightVolume : this.dayVolume);
         if (this.time != null) {
            double value = this.time.value(env);
            if (value <= 0.0) {
               return null;
            }

            selection.mulCondition(value);
         }

         if (this.badRegionList != null) {
            for (AmbientRegion region : this.badRegionList) {
               if (region.isActive()) {
                  return null;
               }
            }
         }

         if (this.regionList != null) {
            AmbientVolume highest = null;

            for (AmbientRegion region : this.regionList) {
               AmbientSelection subSelection = region.value(env);
               if (subSelection != null && (highest == null || subSelection.volume() > highest.volume())) {
                  highest = subSelection;
               }

               if (highest != null && highest.volume() == 1.0) {
                  break;
               }
            }

            if (highest == null) {
               return null;
            }

            selection.mulVolume(highest);
         }

         if (this.biomes != null || this.badBiomes != null) {
            AmbientVolume highest = null;

            for (Pair<BiomeEnvironment.BiomeArea, AmbientVolume> pair : env.biome) {
               if (this.biomes == null || ((BiomeEnvironment.BiomeArea)pair.key).checkBiome(this.biomesCompiled)) {
                  if (this.badBiomes != null && ((BiomeEnvironment.BiomeArea)pair.key).checkBiome(this.badBiomesCompiled)) {
                     return null;
                  }

                  if (this.biomes != null) {
                     AmbientVolume volume = ((AmbientVolume)pair.value).copy();
                     volume.mulVolume(env.biomeTypeVolumes.getOrDefault(this.biomeType, AmbientVolume.MAX));
                     if (highest == null || highest.volume() < volume.volume()) {
                        highest = volume;
                     }

                     if (highest != null && highest.volume() == 1.0) {
                        break;
                     }
                  }
               }
            }

            if (highest == null && this.biomes != null) {
               return null;
            }

            if (highest != null) {
               selection.mulVolume(highest);
            }
         }

         if (this.overallRaining != null && this.overallRaining) {
            selection.mulCondition(env.rainSurfaceVolume);
         }

         if (this.underwater != null) {
            double volume = this.underwater.volume(env.underwater);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.relativeHeight != null) {
            double volume = this.relativeHeight.volume(env.relativeMinHeight, env.relativeHeight, env.relativeMaxHeight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.minHeightRelative != null) {
            double volume = this.minHeightRelative.volume(env.relativeMinHeight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.maxHeightRelative != null) {
            double volume = this.maxHeightRelative.volume(env.relativeMaxHeight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.absoluteHeight != null) {
            double volume = this.absoluteHeight.volume(env.absoluteHeight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.light != null) {
            double volume = this.light.volume(env.terrain.airPocket.averageLight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.blockLight != null) {
            double volume = this.blockLight.volume(env.terrain.airPocket.averageBlockLight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.skyLight != null) {
            double volume = this.skyLight.volume(env.terrain.airPocket.averageSkyLight);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.air != null) {
            double volume = this.air.volume(env.terrain.airPocket.air);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.sky != null) {
            double volume = this.sky.volume(env.terrain.airPocket.sky);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.features != null) {
            double volume = env.terrain.airPocket.volume(this.features);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.temperature != null) {
            double volume = this.temperature.volume(env.temperature);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.entity != null) {
            double volume = this.entity.value(env);
            if (volume <= 0.0) {
               return null;
            }

            selection.mulCondition(volume);
         }

         if (this.variants != null) {
            AmbientSelection bestCondition = null;

            for (AmbientCondition condition : this.variants) {
               AmbientSelection subSelection = condition.value(env);
               if (subSelection != null && (bestCondition == null || bestCondition.volume() < subSelection.volume())) {
                  bestCondition = subSelection;
               }
            }

            if (bestCondition == null) {
               return null;
            }

            selection.subSelection = bestCondition;
         }

         return selection;
      } else {
         return null;
      }
   }

   public static class AmbientMinMaxCondition {
      public Double min;
      public Double max;

      public boolean is(double value) {
         return this.min != null && value < this.min ? false : this.max == null || !(value > this.max);
      }

      public double randomValue() {
         if (this.max == null) {
            return this.min == null ? 0.0 : this.min;
         }

         if (this.min == null) {
            this.min = 0.0;
         }

         double distance = this.max - this.min;
         return Math.random() * distance + this.min;
      }
   }

   public static class AmbientMinMaxFadeCondition extends AmbientCondition.AmbientMinMaxCondition {
      public Double fade;

      public double volume(double value) {
         if (!this.is(value)) {
            return 0.0;
         }

         if (this.fade == null) {
            return 1.0;
         }

         double volume = 1.0;
         if (this.min != null) {
            volume = Mth.clamp(Math.abs(value - this.min) / this.fade, 0.0, 1.0);
         }

         if (this.max != null) {
            volume = Math.min(volume, Mth.clamp(Math.abs(value - this.max) / this.fade, 0.0, 1.0));
         }

         return volume;
      }
   }

   public static class AmbientMinMaxFadeSpecialCondition extends AmbientCondition.AmbientMinMaxFadeCondition {
      public double volume(double min, double value, double max) {
         if (this.fade == null) {
            return this.is(value) ? 1.0 : 0.0;
         }

         double volume = this.volume(value);
         return volume == 1.0 ? volume : Math.max(this.volume(min), this.volume(max));
      }
   }
}
