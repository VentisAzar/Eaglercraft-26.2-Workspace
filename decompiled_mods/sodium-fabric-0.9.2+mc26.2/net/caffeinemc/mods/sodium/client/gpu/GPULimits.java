package net.caffeinemc.mods.sodium.client.gpu;

import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;

public class GPULimits {
   public static int getSubTexelPrecisionBits() {
      return Util.getPlatform() == OS.OSX ? 4 : 8;
   }
}
