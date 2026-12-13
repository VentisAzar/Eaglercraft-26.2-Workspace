package me.shedaniel.clothconfig2.fabric;

import com.mojang.blaze3d.systems.RenderSystem;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.example.ExampleConfig;
import me.shedaniel.clothconfig2.ClothConfigDemo;
import me.shedaniel.clothconfig2.api.Modifier;

public class ClothConfigModMenuDemo implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return screen -> RenderSystem.isOnRenderThread() && Modifier.current().hasShift()
         ? AutoConfigClient.getConfigScreen(ExampleConfig.class, screen).get()
         : ClothConfigDemo.getConfigBuilderWithDemo().setParentScreen(screen).build();
   }
}
