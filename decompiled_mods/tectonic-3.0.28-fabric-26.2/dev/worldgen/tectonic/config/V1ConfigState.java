package dev.worldgen.tectonic.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record V1ConfigState(boolean modEnabled, V1ConfigState.Features features, V1ConfigState.Experimental experimental) {
   public static final Codec<V1ConfigState> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.BOOL.fieldOf("mod_enabled").orElse(true).forGetter(V1ConfigState::modEnabled),
            V1ConfigState.Features.CODEC.fieldOf("features").orElse(V1ConfigState.Features.DEFAULT).forGetter(V1ConfigState::features),
            V1ConfigState.Experimental.CODEC.fieldOf("experimental").orElse(V1ConfigState.Experimental.DEFAULT).forGetter(V1ConfigState::experimental)
         )
         .apply(instance, V1ConfigState::new)
   );

   public V2ConfigState upgrade() {
      return new V2ConfigState(
         this.modEnabled,
         new V2ConfigState.Toggles(
            this.features.desertDunes, this.features.undergroundRivers, this.features.lavaRivers, this.features.deeperOceans, this.experimental.increasedHeight
         ),
         new V2ConfigState.Scales(
            this.experimental.terrainScale,
            this.experimental.horizontalMountainScale,
            this.features.deeperOceans ? -0.15 : -0.12,
            this.features.deeperOceans ? -0.45 : -0.22
         ),
         this.features.snowStartOffset
      );
   }

   private record Experimental(double horizontalMountainScale, boolean increasedHeight, double terrainScale) {
      public static final Codec<V1ConfigState.Experimental> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.DOUBLE.fieldOf("horizontal_mountain_scale").orElse(0.25).forGetter(V1ConfigState.Experimental::horizontalMountainScale),
               Codec.BOOL.fieldOf("increased_height").orElse(false).forGetter(V1ConfigState.Experimental::increasedHeight),
               Codec.DOUBLE.fieldOf("terrain_scale").orElse(1.125).forGetter(V1ConfigState.Experimental::terrainScale)
            )
            .apply(instance, V1ConfigState.Experimental::new)
      );
      public static final V1ConfigState.Experimental DEFAULT = new V1ConfigState.Experimental(0.25, false, 1.125);
   }

   public record Features(boolean deeperOceans, boolean desertDunes, boolean lavaRivers, int snowStartOffset, boolean undergroundRivers) {
      public static final Codec<V1ConfigState.Features> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.BOOL.fieldOf("deeper_oceans").orElse(true).forGetter(V1ConfigState.Features::deeperOceans),
               Codec.BOOL.fieldOf("desert_dunes").orElse(true).forGetter(V1ConfigState.Features::desertDunes),
               Codec.BOOL.fieldOf("lava_rivers").orElse(true).forGetter(V1ConfigState.Features::lavaRivers),
               Codec.INT.fieldOf("snow_start_offset").orElse(128).forGetter(V1ConfigState.Features::snowStartOffset),
               Codec.BOOL.fieldOf("underground_rivers").orElse(true).forGetter(V1ConfigState.Features::undergroundRivers)
            )
            .apply(instance, V1ConfigState.Features::new)
      );
      public static final V1ConfigState.Features DEFAULT = new V1ConfigState.Features(true, true, true, 128, true);
   }
}
