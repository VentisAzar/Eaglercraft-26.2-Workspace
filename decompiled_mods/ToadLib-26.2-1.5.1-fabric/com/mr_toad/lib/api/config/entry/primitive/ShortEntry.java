package com.mr_toad.lib.api.config.entry.primitive;

import com.mojang.serialization.Codec;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryTypes;
import net.minecraft.util.Mth;

public class ShortEntry extends NumericEntry<Short, ShortEntry> {
   public ShortEntry(String name, short defaultValue) {
      super(name, defaultValue, Codec.SHORT, ConfigEntryTypes.SHORT);
   }

   public ShortEntry setStep(float step) {
      return (ShortEntry)super.setStep(Mth.floor(step));
   }

   public boolean inBounds(Short v, Short min, Short max) {
      return v >= min && v <= max;
   }

   public Short safeMin() {
      return (short)-1048;
   }

   public Short safeMax() {
      return (short)1048;
   }
}
