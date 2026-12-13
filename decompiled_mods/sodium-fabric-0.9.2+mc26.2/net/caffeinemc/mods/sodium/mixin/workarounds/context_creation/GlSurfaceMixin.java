package net.caffeinemc.mods.sodium.mixin.workarounds.context_creation;

import com.mojang.blaze3d.opengl.GlSurface;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.caffeinemc.mods.sodium.client.compatibility.checks.ModuleScanner;
import net.caffeinemc.mods.sodium.client.compatibility.checks.PostLaunchChecks;
import net.caffeinemc.mods.sodium.client.compatibility.environment.GlContextInfo;
import net.caffeinemc.mods.sodium.client.platform.NativeWindowHandle;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;
import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.opengl.WGL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlSurface.class)
public class GlSurfaceMixin {
   @Unique
   private static final Logger LOGGER = LoggerFactory.getLogger("Sodium-GlSurface");
   @Unique
   private static long wglPrevContext;
   @Unique
   private static boolean hasDonePostLaunchChecks = false;

   @Unique
   private static void doChecksOnce() {
      if (!hasDonePostLaunchChecks) {
         hasDonePostLaunchChecks = true;
         LOGGER.info(String.valueOf(Thread.currentThread()));
         NativeWindowHandle handle = () -> {
            Window window = Minecraft.getInstance().getWindow();
            return GLFWNativeWin32.glfwGetWin32Window(window.handle());
         };
         if (RenderSystem.getDevice().getDeviceInfo().backendName().contains("OpenGL")) {
            GlContextInfo context = GlContextInfo.create();
            LOGGER.info("OpenGL Vendor: {}", context.vendor());
            LOGGER.info("OpenGL Renderer: {}", context.renderer());
            LOGGER.info("OpenGL Version: {}", context.version());
            PostLaunchChecks.onContextInitialized(handle, context);
         }

         ModuleScanner.checkModules(handle);
      }
   }

   @Inject(method = "present", at = @At("RETURN"))
   private static void preSwapBuffers(CallbackInfo ci) {
      doChecksOnce();
      if (Util.getPlatform() == OS.WINDOWS && RenderSystem.getDevice().getDeviceInfo().backendName().contains("OpenGL")) {
         if (wglPrevContext == 0L) {
            wglPrevContext = WGL.wglGetCurrentContext(null);
         } else {
            long currentWglContext = WGL.wglGetCurrentContext(null);
            if (wglPrevContext != currentWglContext) {
               wglPrevContext = currentWglContext;
               LOGGER.warn("The OpenGL context appears to have been suddenly replaced! Something has likely just injected into the game process.");
               ModuleScanner.checkModules(() -> GLFWNativeWin32.glfwGetWin32Window(Minecraft.getInstance().getWindow().handle()));
            }
         }
      }
   }
}
