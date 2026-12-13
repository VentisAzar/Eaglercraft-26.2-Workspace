package com.terraformersmc.modmenu.api;

import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.NullScreenFactory;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public interface ModMenuApi {
   static Screen createModsScreen(Screen previous) {
      return new ModsScreen(previous);
   }

   static Component createModsButtonText() {
      return ModMenu.createModsButtonText(true);
   }

   default ConfigScreenFactory<?> getModConfigScreenFactory() {
      return new NullScreenFactory();
   }

   default UpdateChecker getUpdateChecker() {
      return null;
   }

   default Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
      return Map.of();
   }

   default Map<String, UpdateChecker> getProvidedUpdateCheckers() {
      return Map.of();
   }

   default void attachModpackBadges(Consumer<String> consumer) {
   }
}
