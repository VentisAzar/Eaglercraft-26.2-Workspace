package team.creative.ambientsounds.environment.pocket;

import java.util.HashMap;
import team.creative.ambientsounds.engine.AmbientEngine;
import team.creative.ambientsounds.environment.feature.AmbientFeature;
import team.creative.creativecore.common.util.type.map.HashMapDouble;

public class AirPocket {
   public final HashMapDouble<String> features = new HashMapDouble();
   public final double averageLight;
   public final double averageBlockLight;
   public final double averageSkyLight;
   public final double air;
   public final double sky;

   public AirPocket() {
      this.averageLight = 15.0;
      this.averageBlockLight = 15.0;
      this.averageSkyLight = 15.0;
      this.air = 1.0;
      this.sky = 1.0;
   }

   public AirPocket(
      AmbientEngine engine,
      HashMap<String, BlockDistribution> distribution,
      double averageLight,
      double averageBlockLight,
      double averageSkyLight,
      double air,
      int sky
   ) {
      this.averageLight = averageLight;
      this.averageBlockLight = averageBlockLight;
      this.averageSkyLight = averageSkyLight;
      if (air < engine.airMin) {
         this.air = 0.0;
      } else if (air > engine.airMax) {
         this.air = 1.0;
      } else {
         this.air = (air - engine.airMin) / (engine.airMax - engine.airMin);
      }

      if (sky < engine.skyMinCount) {
         this.sky = 0.0;
      } else if (sky > engine.skyMaxCount) {
         this.sky = 1.0;
      } else {
         this.sky = (double)(sky - engine.skyMinCount) / (engine.skyMaxCount - engine.skyMinCount);
      }

      for (AmbientFeature feature : engine.features.values()) {
         double volume = feature.volume(distribution);
         if (volume > 0.0) {
            this.features.put(feature.name, volume);
         }
      }
   }

   public double volume(String[] features) {
      double volume = 0.0;

      for (int i = 0; i < features.length; i++) {
         volume = Math.max(volume, (Double)this.features.getOrDefault(features[i], 0.0));
      }

      return volume;
   }
}
