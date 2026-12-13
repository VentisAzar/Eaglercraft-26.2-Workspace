package com.mr_toad.lib.api.config.entry.primitive;

import com.mojang.serialization.Codec;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryTypes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class ByteEntry extends NumericEntry<Byte, ByteEntry> {
   public ByteEntry(String name, byte defaultValue) {
      super(name, defaultValue, Codec.BYTE, ConfigEntryTypes.BYTE);
   }

   public ByteEntry setStep(float step) {
      return (ByteEntry)super.setStep(Mth.floor(step));
   }

   public boolean inBounds(Byte v, Byte min, Byte max) {
      return v >= min && v <= max;
   }

   public Byte safeMin() {
      return (byte)-128;
   }

   public Byte safeMax() {
      return (byte)127;
   }
}
