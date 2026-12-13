package com.ishland.c2me.opts.chunkio.common;

import com.ishland.c2me.base.common.config.ConfigSystem.ConfigAccessor;
import com.ishland.c2me.base.common.config.ConfigSystem.LongChecks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Config {
   static final Logger LOGGER = LoggerFactory.getLogger("C2ME Opts/ChunkIO Config");
   public static final long chunkDataCacheSoftLimit = new ConfigAccessor()
      .key("ioSystem.chunkDataCacheSoftLimit")
      .comment("Soft limit for io worker nbt cache")
      .getLong(8192L, 8192L, new LongChecks[]{LongChecks.POSITIVE_VALUES_ONLY});
   public static final long chunkDataCacheLimit = new ConfigAccessor()
      .key("ioSystem.chunkDataCacheLimit")
      .comment("Hard limit for io worker nbt cache")
      .getLong(32678L, 32678L, new LongChecks[]{LongChecks.POSITIVE_VALUES_ONLY});

   public static void init() {
   }
}
