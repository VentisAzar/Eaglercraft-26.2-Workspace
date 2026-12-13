package com.mr_toad.lib.api.config.entry.primitive;

import com.mojang.serialization.Codec;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryTypes;
import net.minecraft.util.Mth;

public class IntEntry extends NumericEntry<Integer, IntEntry> {
   public IntEntry(String name, int defaultValue) {
      super(name, defaultValue, Codec.INT, ConfigEntryTypes.INT);
   }

   public IntEntry setStep(float step) {
      return (IntEntry)super.setStep(Mth.floor(step));
   }

   public boolean inBounds(Integer v, Integer min, Integer max) {
      return v >= min && v <= max;
   }

   public Integer safeMin() {
      return -1048;
   }

   public Integer safeMax() {
      return 1048;
   }
}
