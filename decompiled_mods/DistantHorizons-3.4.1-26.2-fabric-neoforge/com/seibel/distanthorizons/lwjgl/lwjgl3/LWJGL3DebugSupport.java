package com.seibel.distanthorizons.lwjgl.lwjgl3;

import com.seibel.distanthorizons.lwjgl.EDebugExtension;
import com.seibel.distanthorizons.lwjgl.IDebugMessageHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.AMDDebugOutput;
import org.lwjgl.opengl.ARBDebugOutput;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL43C;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.GLDebugMessageAMDCallback;
import org.lwjgl.opengl.GLDebugMessageARBCallback;
import org.lwjgl.opengl.GLDebugMessageCallback;
import org.lwjgl.opengl.KHRDebug;

final class LWJGL3DebugSupport {
   private static final Logger LOGGER = LogManager.getLogger("DistantHorizons/LWJGL3Debug");
   private GLDebugMessageCallback debugCallback;
   private GLDebugMessageARBCallback debugCallbackARB;
   private GLDebugMessageAMDCallback debugCallbackAMD;

   int setupDebugCallback(IDebugMessageHandler handler) {
      GLCapabilities caps = GL.getCapabilities();
      if (caps.OpenGL43) {
         LOGGER.info("Using OpenGL 4.3 for debug output");
         this.debugCallback = GLDebugMessageCallback.create(
            (source, type, id, severity, length, message, userParam) -> handler.handle(
               source, type, id, severity, GLDebugMessageCallback.getMessage(length, message), EDebugExtension.GL43
            )
         );
         GL43C.glDebugMessageControl(4352, 4352, 37190, (int[])null, true);
         GL43C.glDebugMessageControl(4352, 4352, 37191, (int[])null, false);
         GL43C.glDebugMessageControl(4352, 4352, 37192, (int[])null, false);
         GL43C.glDebugMessageControl(4352, 4352, 33387, (int[])null, false);
         GL43C.glDebugMessageCallback(this.debugCallback, 0L);
         if ((GL43C.glGetInteger(33310) & 2) == 0) {
            LOGGER.warn("Non-debug context may not produce debug output");
            GL43C.glEnable(37600);
            return 2;
         } else {
            return 1;
         }
      } else if (caps.GL_KHR_debug) {
         LOGGER.info("Using KHR_debug for debug output");
         this.debugCallback = GLDebugMessageCallback.create(
            (source, type, id, severity, length, message, userParam) -> handler.handle(
               source, type, id, severity, GLDebugMessageCallback.getMessage(length, message), EDebugExtension.KHR_DEBUG
            )
         );
         KHRDebug.glDebugMessageControl(4352, 4352, 37190, (int[])null, true);
         KHRDebug.glDebugMessageControl(4352, 4352, 37191, (int[])null, false);
         KHRDebug.glDebugMessageControl(4352, 4352, 37192, (int[])null, false);
         KHRDebug.glDebugMessageControl(4352, 4352, 33387, (int[])null, false);
         KHRDebug.glDebugMessageCallback(this.debugCallback, 0L);
         if (caps.OpenGL30 && (GL43C.glGetInteger(33310) & 2) == 0) {
            LOGGER.warn("Non-debug context may not produce debug output");
            GL43C.glEnable(37600);
            return 2;
         } else {
            return 1;
         }
      } else if (caps.GL_ARB_debug_output) {
         LOGGER.info("Using ARB_debug_output for debug output");
         this.debugCallbackARB = GLDebugMessageARBCallback.create(
            (source, type, id, severity, length, message, userParam) -> handler.handle(
               source, type, id, severity, GLDebugMessageARBCallback.getMessage(length, message), EDebugExtension.ARB_DEBUG_OUTPUT
            )
         );
         ARBDebugOutput.glDebugMessageControlARB(4352, 4352, 37190, (int[])null, true);
         ARBDebugOutput.glDebugMessageControlARB(4352, 4352, 37191, (int[])null, false);
         ARBDebugOutput.glDebugMessageControlARB(4352, 4352, 37192, (int[])null, false);
         ARBDebugOutput.glDebugMessageCallbackARB(this.debugCallbackARB, 0L);
         return 1;
      } else if (caps.GL_AMD_debug_output) {
         LOGGER.info("Using AMD_debug_output for debug output");
         this.debugCallbackAMD = GLDebugMessageAMDCallback.create(
            (id, category, severity, length, message, userParam) -> handler.handle(
               category, 0, id, severity, GLDebugMessageAMDCallback.getMessage(length, message), EDebugExtension.AMD_DEBUG_OUTPUT
            )
         );
         AMDDebugOutput.glDebugMessageEnableAMD(0, 37190, (int[])null, true);
         AMDDebugOutput.glDebugMessageEnableAMD(0, 37191, (int[])null, false);
         AMDDebugOutput.glDebugMessageEnableAMD(0, 37192, (int[])null, false);
         AMDDebugOutput.glDebugMessageCallbackAMD(this.debugCallbackAMD, 0L);
         return 1;
      } else {
         LOGGER.info("No debug output implementation available");
         return 0;
      }
   }

   void disableDebugCallback() {
      GLCapabilities caps = GL.getCapabilities();
      if (caps.OpenGL43) {
         GL43C.glDebugMessageCallback(null, 0L);
      } else if (caps.GL_KHR_debug) {
         KHRDebug.glDebugMessageCallback(null, 0L);
         if (caps.OpenGL30 && (GL43C.glGetInteger(33310) & 2) == 0) {
            GL43C.glDisable(37600);
         }
      } else if (caps.GL_ARB_debug_output) {
         ARBDebugOutput.glDebugMessageCallbackARB(null, 0L);
      } else if (caps.GL_AMD_debug_output) {
         AMDDebugOutput.glDebugMessageCallbackAMD(null, 0L);
      }

      if (this.debugCallback != null) {
         this.debugCallback.free();
         this.debugCallback = null;
      }

      if (this.debugCallbackARB != null) {
         this.debugCallbackARB.free();
         this.debugCallbackARB = null;
      }

      if (this.debugCallbackAMD != null) {
         this.debugCallbackAMD.free();
         this.debugCallbackAMD = null;
      }
   }
}
