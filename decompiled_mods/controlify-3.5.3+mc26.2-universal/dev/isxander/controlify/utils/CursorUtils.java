package dev.isxander.controlify.utils;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;

public final class CursorUtils {
   private CursorUtils() {
   }

   public static void setVisibility(Window window, boolean visible) {
      GLFW.glfwSetInputMode(window.handle(), 208897, visible ? 212993 : 212994);
   }

   public static void setPosition(Window window, float x, float y) {
      GLFW.glfwSetCursorPos(window.handle(), x, y);
   }
}
