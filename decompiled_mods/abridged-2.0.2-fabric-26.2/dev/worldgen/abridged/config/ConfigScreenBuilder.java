package dev.worldgen.abridged.config;

import dev.worldgen.abridged.Abridged;
import dev.worldgen.apollib.client.gui.ApollibConfigScreen;
import net.minecraft.client.gui.screens.Screen;

public class ConfigScreenBuilder {
   public static Screen build(Screen parent) {
      return new ApollibConfigScreen(
         "abridged",
         parent,
         Abridged.CONFIG,
         helper -> {
            ConfigState state = (ConfigState)helper.screen().modifiedState;
            helper.doubleSlider("frequency", 0.0F, 1.0F, 0.05F, value -> state.frequency = value.floatValue(), (float)state.frequency)
               .withTooltip(0.8)
               .addBig();
            helper.booleanButton("directly_sample_heightmap", value -> state.directlySampleHeightmap = value, state.directlySampleHeightmap)
               .withTooltip(false)
               .addBig();
         }
      );
   }
}
