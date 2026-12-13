package dev.architectury.registry.client.gui.fabric;

import dev.architectury.registry.client.gui.MenuScreenRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MenuScreenRegistryImpl {
   public static <H extends AbstractContainerMenu, S extends Screen & MenuAccess<H>> void registerScreenFactory(
      MenuType<? extends H> type, MenuScreenRegistry.ScreenFactory<H, S> factory
   ) {
      MenuScreens.register(type, factory::create);
   }
}
