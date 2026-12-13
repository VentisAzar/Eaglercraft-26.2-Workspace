package com.ishland.c2me.notickvd;

import com.ishland.c2me.base.common.ModuleMixinPlugin;
import com.ishland.c2me.notickvd.common.Config;

public class MixinPlugin extends ModuleMixinPlugin {
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (!super.shouldApplyMixin(targetClassName, mixinClassName)) {
         return false;
      } else {
         return mixinClassName.startsWith("com.ishland.c2me.notickvd.mixin.ext_render_distance.") ? Config.enableExtRenderDistanceProtocol : true;
      }
   }
}
