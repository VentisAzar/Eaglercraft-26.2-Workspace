package com.terraformersmc.modmenu.event;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.gui.widget.ModMenuButtonWidget;
import com.terraformersmc.modmenu.util.UpdateCheckerUtil;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;

public class ModMenuEventHandler {
   private static KeyMapping MENU_KEY_MAPPING;

   public static void register() {
      MENU_KEY_MAPPING = KeyMappingHelper.registerKeyMapping(
         new KeyMapping("key.modmenu.open_menu", Type.KEYSYM, InputConstants.UNKNOWN.getValue(), Category.MISC)
      );
      ClientTickEvents.END_CLIENT_TICK.register(ModMenuEventHandler::onClientEndTick);
      ScreenEvents.AFTER_INIT.register(ModMenuEventHandler::afterScreenInit);
   }

   public static void afterScreenInit(Minecraft client, Screen screen, int scaledWidth, int scaledHeight) {
      if (screen instanceof TitleScreen) {
         afterTitleScreenInit(screen);
      }
   }

   private static void afterTitleScreenInit(Screen screen) {
      List<AbstractWidget> buttons = Screens.getWidgets(screen);
      if (ModMenuConfig.MODIFY_TITLE_SCREEN.getValue()) {
         int modsButtonIndex = -1;
         int spacing = 24;
         int buttonsY = screen.height / 4 + 48;

         for (int i = 0; i < buttons.size(); i++) {
            AbstractWidget widget = buttons.get(i);
            if (widget instanceof Button button) {
               if (ModMenuConfig.MODS_BUTTON_STYLE.getValue() == ModMenuConfig.TitleMenuButtonStyle.CLASSIC && button.visible) {
                  shiftButtons(button, modsButtonIndex == -1, 24);
                  if (modsButtonIndex == -1) {
                     buttonsY = button.getY();
                  }
               }

               if (buttonHasText(button, "menu.online")) {
                  if (ModMenuConfig.MODS_BUTTON_STYLE.getValue() == ModMenuConfig.TitleMenuButtonStyle.REPLACE_REALMS) {
                     buttons.set(
                        i,
                        new ModMenuButtonWidget(button.getX(), button.getY(), button.getWidth(), button.getHeight(), ModMenuApi.createModsButtonText(), screen)
                     );
                  } else {
                     if (ModMenuConfig.MODS_BUTTON_STYLE.getValue() == ModMenuConfig.TitleMenuButtonStyle.SHRINK) {
                        button.setWidth(98);
                     }

                     modsButtonIndex = i + 1;
                     if (button.visible) {
                        buttonsY = button.getY();
                     }
                  }
               }
            }
         }

         if (modsButtonIndex != -1) {
            if (ModMenuConfig.MODS_BUTTON_STYLE.getValue() == ModMenuConfig.TitleMenuButtonStyle.CLASSIC) {
               buttons.add(modsButtonIndex, new ModMenuButtonWidget(screen.width / 2 - 100, buttonsY + 24, 200, 20, ModMenuApi.createModsButtonText(), screen));
            } else if (ModMenuConfig.MODS_BUTTON_STYLE.getValue() == ModMenuConfig.TitleMenuButtonStyle.SHRINK) {
               buttons.add(modsButtonIndex, new ModMenuButtonWidget(screen.width / 2 + 2, buttonsY, 98, 20, ModMenuApi.createModsButtonText(), screen));
            }
         }
      }

      UpdateCheckerUtil.triggerV2RemovedToast();
   }

   private static void onClientEndTick(Minecraft client) {
      while (MENU_KEY_MAPPING.consumeClick()) {
         client.gui.setScreen(new ModsScreen(client.gui.screen()));
      }
   }

   public static boolean buttonHasText(LayoutElement widget, String... translationKeys) {
      if (!(widget instanceof Button button)) {
         return false;
      } else {
         Component text = button.getMessage();
         ComponentContents textContent = text.getContents();
         return textContent instanceof TranslatableContents
            && Arrays.stream(translationKeys).anyMatch(s -> ((TranslatableContents)textContent).getKey().equals(s));
      }
   }

   public static void shiftButtons(LayoutElement widget, boolean shiftUp, int spacing) {
      if (shiftUp) {
         widget.setY(widget.getY() - spacing / 2);
      } else if (!(widget instanceof AbstractWidget button && button.getMessage().equals(Component.translatable("title.credits")))) {
         widget.setY(widget.getY() + spacing / 2);
      }
   }
}
