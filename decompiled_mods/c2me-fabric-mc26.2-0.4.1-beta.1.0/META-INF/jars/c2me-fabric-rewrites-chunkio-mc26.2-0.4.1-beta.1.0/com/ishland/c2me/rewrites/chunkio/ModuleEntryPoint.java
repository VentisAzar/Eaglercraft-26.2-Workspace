package com.ishland.c2me.rewrites.chunkio;

import com.ishland.c2me.base.common.config.ConfigSystem.ConfigAccessor;

public class ModuleEntryPoint {
   private static final boolean enabled = new ConfigAccessor()
      .key("ioSystem.replaceImpl")
      .comment("Whether to use the optimized implementation of IO system")
      .getBoolean(true, false);
}
