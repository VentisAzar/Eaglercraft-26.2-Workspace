package com.terraformersmc.cinderscapes.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.BoundedDiscrete;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.CollapsibleObject;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Excluded;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.RequiresRestart;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Tooltip;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

@Config(name = "cinderscapes")
public final class CinderscapesConfig implements ConfigData {
   @Excluded
   public static CinderscapesConfig INSTANCE = (CinderscapesConfig)AutoConfig.getConfigHolder(CinderscapesConfig.class).getConfig();
   @CollapsibleObject
   public CinderscapesConfig.BiomeOptions biomes = new CinderscapesConfig.BiomeOptions();
   public boolean enableAshFall = true;
   public boolean easterEggs = false;
   public boolean limitAshParticles = false;
   @Tooltip
   @BoundedDiscrete(max = 15L)
   public int polypiteLuminance = 4;

   public static void init() {
   }

   static {
      AutoConfig.register(CinderscapesConfig.class, GsonConfigSerializer::new);
   }

   public static class BiomeOptions {
      @RequiresRestart
      public boolean enableAshyShoals = true;
      @RequiresRestart
      public boolean enableBlackstoneShales = true;
      @RequiresRestart
      public boolean enableLuminousGrove = true;
      @RequiresRestart
      public boolean enableQuartzCavern = true;
   }
}
