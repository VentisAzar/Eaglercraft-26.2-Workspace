package dev.isxander.controlify.utils;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public interface InitialScreenRegistryDuck {
   void controlify$registerInitialScreen(Function<Runnable, Screen> screenFactory);

   static InitialScreenRegistryDuck get() {
      return (InitialScreenRegistryDuck)Minecraft.getInstance().gui;
   }

   static void registerInitialScreen(Function<Runnable, Screen> screenFactory) {
      get().controlify$registerInitialScreen(screenFactory);
   }
}
