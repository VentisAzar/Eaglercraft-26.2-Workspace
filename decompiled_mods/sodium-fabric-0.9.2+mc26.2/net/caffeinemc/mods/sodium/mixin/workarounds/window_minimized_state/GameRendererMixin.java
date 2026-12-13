package net.caffeinemc.mods.sodium.mixin.workarounds.window_minimized_state;

import com.mojang.blaze3d.platform.Window;
import java.nio.IntBuffer;
import net.caffeinemc.mods.sodium.client.compatibility.workarounds.Workarounds;
import net.minecraft.client.renderer.GameRenderer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
   @Unique
   private final boolean sodium$redirectWindowMinimizedState = Workarounds.isWorkaroundEnabled(
      Workarounds.Reference.INTEL_FRAMEBUFFER_BLIT_CRASH_WHEN_UNFOCUSED
   );

   @Redirect(method = "extractWindow", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;isMinimized()Z"))
   private boolean redirectWindowMinimized(Window window) {
      if (!this.sodium$redirectWindowMinimizedState) {
         return window.isMinimized();
      }

      MemoryStack stack = MemoryStack.stackPush();

      boolean var5;
      try {
         IntBuffer width = stack.callocInt(1);
         IntBuffer height = stack.callocInt(1);
         GLFW.glfwGetFramebufferSize(window.handle(), width, height);
         var5 = width.get(0) == 0 || height.get(0) == 0;
      } catch (Throwable var7) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }
         }

         throw var7;
      }

      if (stack != null) {
         stack.close();
      }

      return var5;
   }
}
