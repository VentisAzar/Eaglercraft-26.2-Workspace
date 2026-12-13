package com.ishland.c2me.opts.worldgen.vanilla;

import com.ishland.c2me.base.common.ModuleMixinPlugin;
import com.ishland.c2me.opts.worldgen.vanilla.common.Config;

public class MixinPlugin extends ModuleMixinPlugin {
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      if (!super.shouldApplyMixin(targetClassName, mixinClassName)) {
         return false;
      } else if (mixinClassName.startsWith("com.ishland.c2me.opts.worldgen.vanilla.mixin.aquifer.")) {
         return Config.optimizeAquifer;
      } else if (mixinClassName.startsWith("com.ishland.c2me.opts.worldgen.vanilla.mixin.the_end_biome_cache.")) {
         return Config.useEndBiomeCache;
      } else {
         return mixinClassName.startsWith("com.ishland.c2me.opts.worldgen.vanilla.mixin.structure_weight_sampler.")
            ? Config.optimizeStructureWeightSampler
            : true;
      }
   }
}
