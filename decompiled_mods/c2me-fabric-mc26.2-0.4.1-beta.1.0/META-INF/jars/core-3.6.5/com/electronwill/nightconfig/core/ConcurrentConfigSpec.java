package com.electronwill.nightconfig.core;

public class ConcurrentConfigSpec extends ConfigSpec {
   public ConcurrentConfigSpec() {
      super(Config.inMemoryUniversalConcurrent());
   }
}
