package dev.isxander.controlify.utils;

import dev.isxander.controlify.mixins.feature.bind.GuiAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public final class MinecraftUtil {
   private static final Minecraft minecraft = Minecraft.getInstance();

   private MinecraftUtil() {
   }

   public static void setScreen(@Nullable Screen screen) {
      minecraft.gui.setScreen(screen);
   }

   public static void forceSetScreen(@Nullable Screen screen) {
      ((GuiAccessor)minecraft.gui).controlify$setScreenField(screen);
   }

   @Contract(pure = true)
   @Nullable
   public static Screen getScreen() {
      return minecraft.gui.screen();
   }

   @Contract(pure = true)
   @Nullable
   public static Overlay getOverlay() {
      return minecraft.gui.overlay();
   }

   public static void sendToast(Component title, Component message, boolean longer) {
      SystemToastId toastId = longer ? SystemToastId.UNSECURE_SERVER_WARNING : SystemToastId.PERIODIC_NOTIFICATION;
      SystemToast.add(minecraft.gui.toastManager(), toastId, title, message);
   }
}
