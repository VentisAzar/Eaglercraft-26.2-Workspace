package com.seibel.distanthorizons.common.commonMixins;

import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;

public abstract class AbstractDhMixinPlugin {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private boolean firstRun = false;
   private boolean isNeoforgeMixinFile;

   public boolean shouldApplyDhMixin(String targetClassName, String mixinClassName) {
      if (!this.shouldApplyDhMixinInnerLogic(targetClassName, mixinClassName)) {
         LOGGER.debug("Skip DH mixin [" + mixinClassName + "] -> [" + targetClassName + "] due to DH logic.");
         return false;
      } else {
         LOGGER.debug("Apply DH mixin [" + mixinClassName + "] -> [" + targetClassName + "]...");
         return true;
      }
   }

   private boolean shouldApplyDhMixinInnerLogic(String targetClassName, String mixinClassName) {
      if (mixinClassName.endsWith("MixinImmersivePortalsRenderStates")) {
         boolean immersivePortalsPresent = isClassPresent(
            "qouteall.imm_ptl.core.render.context_management.RenderStates", Thread.currentThread().getContextClassLoader()
         );
         if (!immersivePortalsPresent) {
            immersivePortalsPresent = isClassPresent(
               "com.qouteall.immersive_portals.render.context_management.RenderStates", Thread.currentThread().getContextClassLoader()
            );
         }

         return immersivePortalsPresent;
      } else {
         return !mixinClassName.endsWith("MixinIrisFrameBuffer") && !mixinClassName.endsWith("MixinOculusFrameBuffer")
            ? true
            : isClassPresent("net.irisshaders.iris.gl.framebuffer.GlFramebuffer", Thread.currentThread().getContextClassLoader());
      }
   }

   private static boolean isClassPresent(String className, ClassLoader loader) {
      String path = className.replace('.', '/') + ".class";
      return loader.getResource(path) != null;
   }

   public boolean isNeoforge() {
      if (!this.firstRun) {
         try {
            Class<?> cls = Class.forName("net.neoforged.fml.common.Mod");
            this.isNeoforgeMixinFile = true;
         } catch (ClassNotFoundException e) {
            this.isNeoforgeMixinFile = false;
         }
      }

      return this.isNeoforgeMixinFile;
   }
}
