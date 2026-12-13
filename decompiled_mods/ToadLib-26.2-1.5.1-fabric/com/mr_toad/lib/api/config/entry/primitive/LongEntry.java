package com.mr_toad.lib.api.config.entry.primitive;

import com.mojang.serialization.Codec;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryTypes;
import net.minecraft.util.Mth;

public class LongEntry extends NumericEntry<Long, LongEntry> {
   public LongEntry(String name, long defaultValue) {
      super(name, defaultValue, Codec.LONG, ConfigEntryTypes.LONG);
   }

   public LongEntry setStep(float step) {
      return (LongEntry)super.setStep(Mth.floor(step));
   }

   public boolean inBounds(Long v, Long min, Long max) {
      return v >= min && v <= max;
   }

   public Long safeMin() {
      return Long.MIN_VALUE;
   }

   public Long safeMax() {
      return Long.MAX_VALUE;
   }
}
