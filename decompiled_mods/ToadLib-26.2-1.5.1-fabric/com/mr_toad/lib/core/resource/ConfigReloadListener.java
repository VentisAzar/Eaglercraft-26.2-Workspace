package com.mr_toad.lib.core.resource;

import com.mr_toad.lib.api.config.ToadConfigs;
import com.mr_toad.lib.core.ToadLib;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ConfigReloadListener extends SimplePreparableReloadListener<Void> {
   protected @NonNull Void prepare(@NotNull ResourceManager manager, @NotNull ProfilerFiller profilerFiller) {
      if (ToadLib.printDebug()) {
         ToadLib.LOGGER.debug("--ToadConfigs reload--");
      }

      return null;
   }

   protected void apply(@NonNull Void v, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
      ToadConfigs.getConfigs().forEach((id, cfg) -> cfg.save());
   }
}
