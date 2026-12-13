package me.shedaniel.clothconfig2.fabric;

import com.mojang.blaze3d.systems.RenderSystem;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.example.ExampleConfig;
import me.shedaniel.clothconfig2.ClothConfigDemo;
import me.shedaniel.clothconfig2.api.Modifier;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.screens.Screen;

public class ClothConfigCatalogueDemo {
   public static Screen createConfigScreen(Screen currentScreen, ModContainer container) {
      return RenderSystem.isOnRenderThread() && Modifier.current().hasShift()
         ? AutoConfigClient.getConfigScreen(ExampleConfig.class, currentScreen).get()
         : ClothConfigDemo.getConfigBuilderWithDemo().setParentScreen(currentScreen).build();
   }
}
