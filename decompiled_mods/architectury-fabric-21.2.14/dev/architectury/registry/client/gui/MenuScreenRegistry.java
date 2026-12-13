package dev.architectury.registry.client.gui;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.registry.client.gui.fabric.MenuScreenRegistryImpl;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MenuScreenRegistry {
   @ExpectPlatform
   @Transformed
   public static <H extends AbstractContainerMenu, S extends Screen & MenuAccess<H>> void registerScreenFactory(
      MenuType<? extends H> type, MenuScreenRegistry.ScreenFactory<H, S> factory
   ) {
      MenuScreenRegistryImpl.registerScreenFactory(type, factory);
   }

   @FunctionalInterface
   public interface ScreenFactory<H extends AbstractContainerMenu, S extends Screen & MenuAccess<H>> {
      S create(H var1, Inventory var2, Component var3);
   }
}
