package com.terraformersmc.cinderscapes.biome;

import com.google.common.collect.ImmutableMap;
import com.terraformersmc.terraform.biomeremapper.api.BiomeRemapperApi;

public class CinderscapesBiomeRemappings implements BiomeRemapperApi {
   public void init() {
      this.register("cinderscapes", 2970, ImmutableMap.builder().put("cinderscapes:quartz_canyon", "cinderscapes:quartz_cavern").build());
   }
}
