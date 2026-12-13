package com.ishland.c2me.notickvd.common;

import com.ishland.c2me.base.common.GlobalExecutors;
import com.ishland.c2me.base.common.config.ModStatuses;
import com.ishland.c2me.base.common.config.ConfigSystem.ConfigAccessor;
import com.ishland.c2me.base.common.config.ConfigSystem.LongChecks;

public class Config {
   public static final int maxConcurrentChunkLoads = (int)new ConfigAccessor()
      .key("noTickViewDistance.maxConcurrentChunkLoads")
      .comment("No-tick view distance max concurrent chunk loads \n Lower this for a better latency and higher this for a faster loading")
      .getLong(
         GlobalExecutors.GLOBAL_EXECUTOR_PARALLELISM * 3L, GlobalExecutors.GLOBAL_EXECUTOR_PARALLELISM * 3L, new LongChecks[]{LongChecks.POSITIVE_VALUES_ONLY}
      );
   public static final boolean enableExtRenderDistanceProtocol = new ConfigAccessor()
      .key("noTickViewDistance.enableExtRenderDistanceProtocol")
      .comment(
         "Enable server-side support for extended render distance protocol (c2me:%s)\nThis allows requesting render distances higher than 127 chunks from the server\n\nRequires Fabric API (currently %s)\n"
            .formatted("ext_render_distance_v1", ModStatuses.fabric_networking_api_v1 ? "available" : "unavailable")
      )
      .getBoolean(true, false);
   public static final boolean ensureChunkCorrectness = new ConfigAccessor()
      .key("noTickViewDistance.ensureChunkCorrectness")
      .comment("Whether to ensure correct chunks within normal render distance \n This will send chunks twice increasing network load")
      .getBoolean(false, true);
   public static final long chunkSendingSpeedMultiplierPercentage = new ConfigAccessor()
      .key("noTickViewDistance.chunkSendingSpeedMultiplierPercentage")
      .comment(
         "Applies a multiplier *in percentage* to the target chunk sending rate from vanilla\nSetting this to 0 disables rate limiting\n\nDefaults to 200, which is 200%\n"
      )
      .getLong(200L, 100L, new LongChecks[]{LongChecks.NON_NEGATIVE_VALUE_ONLY});
   public static final int maxViewDistance = 65536;

   public static void init() {
   }
}
