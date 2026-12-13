package com.ishland.c2me.opts.chunkio;

import com.ishland.c2me.base.common.ModuleMixinPlugin;

public class MixinPlugin extends ModuleMixinPlugin {
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return super.shouldApplyMixin(targetClassName, mixinClassName);
   }
}
