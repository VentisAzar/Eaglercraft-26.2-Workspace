package com.seibel.distanthorizons.common.util;

import com.mojang.blaze3d.platform.InputConstants;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiDebugRendering;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiRendererMode;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftClientWrapper;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import net.minecraft.client.Minecraft;

public class DebugKeybindHandler {
   private static final IMinecraftClientWrapper MC_CLIENT = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
   private static final int KEY_F6 = 295;
   private static final int KEY_F7 = 296;
   private static final int KEY_F8 = 297;
   private static final int[] DEBUG_KEYS = new int[]{295, 296, 297};
   private static final boolean[] wasDebugKeyDown = new boolean[DEBUG_KEYS.length];

   public static void onKeyPressed(int keyCode) {
      if (Config.Client.Advanced.Debugging.enableDebugKeybindings.get()) {
         if (keyCode == 295) {
            Config.Client.Advanced.Debugging.rendererMode.set(EDhApiRendererMode.next(Config.Client.Advanced.Debugging.rendererMode.get()));
            MC_CLIENT.sendChatMessage("F6: Set rendering to " + Config.Client.Advanced.Debugging.rendererMode.get());
         } else if (keyCode == 296) {
            Config.Client.Advanced.Debugging.lodOnlyMode.set(!Config.Client.Advanced.Debugging.lodOnlyMode.get());
            MC_CLIENT.sendChatMessage("F7: Set LOD only mode to " + Config.Client.Advanced.Debugging.lodOnlyMode.get());
         } else if (keyCode == 297) {
            Config.Client.Advanced.Debugging.debugRenderingColors.set(EDhApiDebugRendering.next(Config.Client.Advanced.Debugging.debugRenderingColors.get()));
            MC_CLIENT.sendChatMessage("F8: Set debug mode to " + Config.Client.Advanced.Debugging.debugRenderingColors.get());
         }
      }
   }

   public static void checkDebugKeysEachTick() {
      if (Config.Client.Advanced.Debugging.enableDebugKeybindings.get()) {
         boolean screenOpen = isScreenOpen();

         for (int i = 0; i < DEBUG_KEYS.length; i++) {
            boolean isDown = !screenOpen && isKeyDown(DEBUG_KEYS[i]);
            if (isDown && !wasDebugKeyDown[i]) {
               onKeyPressed(DEBUG_KEYS[i]);
            }

            wasDebugKeyDown[i] = isDown;
         }
      }
   }

   private static boolean isScreenOpen() {
      return Minecraft.getInstance().gui.screen() != null;
   }

   private static boolean isKeyDown(int keyCode) {
      return InputConstants.isKeyDown(MinecraftClientWrapper.INSTANCE.getGlfwWindowId(), keyCode);
   }
}
