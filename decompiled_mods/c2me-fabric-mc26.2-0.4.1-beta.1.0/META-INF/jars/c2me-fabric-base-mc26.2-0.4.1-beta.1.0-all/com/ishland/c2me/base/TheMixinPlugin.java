package com.ishland.c2me.base;

import com.ishland.c2me.base.common.ModuleMixinPlugin;

public final class TheMixinPlugin extends ModuleMixinPlugin {
   @Override
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (!super.shouldApplyMixin(targetClassName, mixinClassName)) {
         return false;
      } else {
         return mixinClassName.startsWith("com.ishland.c2me.base.mixin.util.log4j2shutdownhookisnomore.")
            ? ModuleEntryPoint.disableLoggingShutdownHook
            : !mixinClassName.startsWith("com.ishland.c2me.base.mixin.exp_warning.");
      }
   }
}
