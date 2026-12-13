package net.fabricmc.fabric.impl.menu.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.impl.menu.Networking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ClientNetworking implements ClientModInitializer {
   private static final Logger LOGGER = LoggerFactory.getLogger("fabric-menu-api-v1/client");

   public void onInitializeClient() {
      ClientPlayNetworking.registerGlobalReceiver(Networking.OpenScreenPayload.ID, (payload, context) -> this.openScreen(payload));
   }

   private <D> void openScreen(Networking.OpenScreenPayload<D> payload) {
      Identifier typeId = payload.identifier();
      int syncId = payload.containerId();
      Component title = payload.title();
      MenuType<?> type = (MenuType<?>)BuiltInRegistries.MENU.getValue(typeId);
      if (type == null || payload.data() == null) {
         LOGGER.warn("Unknown menu ID: {}", typeId);
      } else if (!(type instanceof ExtendedMenuType)) {
         LOGGER.warn("Received extended opening packet for non-extended menu {}", typeId);
      } else {
         ScreenConstructor screenFactory = MenuScreens.getConstructor(type);
         if (screenFactory != null) {
            Minecraft client = Minecraft.getInstance();
            Player player = client.player;
            Screen screen = screenFactory.create(((ExtendedMenuType)type).create(syncId, player.getInventory(), payload.data()), player.getInventory(), title);
            player.containerMenu = ((MenuAccess)screen).getMenu();
            client.gui.setScreen(screen);
         } else {
            LOGGER.warn("Screen not registered for menu {}!", typeId);
         }
      }
   }
}
