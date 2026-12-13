package com.ishland.c2me.opts.scheduling.mixin;

import com.ishland.c2me.base.common.ModuleMixinPlugin;
import com.ishland.c2me.opts.scheduling.common.Config;

public class MixinPlugin extends ModuleMixinPlugin {
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (super.shouldApplyMixin(targetClassName, mixinClassName)) {
         if (mixinClassName.startsWith("com.ishland.c2me.opts.scheduling.mixin.idle_tasks.autosave.disable_vanilla_mid_tick_autosave.")) {
            return Config.autoSaveMode != Config.AutoSaveMode.VANILLA;
         } else if (mixinClassName.startsWith("com.ishland.c2me.opts.scheduling.mixin.idle_tasks.autosave.enhanced_autosave.")) {
            return Config.autoSaveMode == Config.AutoSaveMode.ENHANCED;
         } else {
            return mixinClassName.startsWith("com.ishland.c2me.opts.scheduling.mixin.mid_tick_chunk_tasks.") ? Config.midTickChunkTasksInterval > 0L : true;
         }
      } else {
         return false;
      }
   }
}
