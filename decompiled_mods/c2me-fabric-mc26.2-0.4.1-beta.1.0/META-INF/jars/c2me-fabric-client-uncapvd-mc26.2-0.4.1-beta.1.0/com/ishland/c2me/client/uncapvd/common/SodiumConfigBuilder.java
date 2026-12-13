package com.ishland.c2me.client.uncapvd.common;

import com.ishland.c2me.client.uncapvd.ModuleEntryPoint;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.resources.Identifier;

public class SodiumConfigBuilder implements ConfigEntryPoint {
   public void registerConfigLate(ConfigBuilder builder) {
      if (ModuleEntryPoint.enabled) {
         Identifier renderDistance = Identifier.fromNamespaceAndPath("sodium", "general.render_distance");
         builder.registerOwnModOptions()
            .registerOptionOverlay(renderDistance, builder.createIntegerOption(renderDistance).setRange(2, Config.maxViewDistance, 1));
      }
   }
}
