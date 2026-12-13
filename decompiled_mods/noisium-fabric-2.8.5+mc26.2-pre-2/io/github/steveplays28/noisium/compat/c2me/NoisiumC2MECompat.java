package io.github.steveplays28.noisium.compat.c2me;

import io.github.steveplays28.noisium.util.ModUtil;
import org.spongepowered.asm.mixin.transformer.ClassInfo;

public final class NoisiumC2MECompat {
   public static final String C2ME_MOD_ID = "c2me";

   public static boolean isC2MELoaded() {
      return !ModUtil.isModPresent("c2me") ? false : ClassInfo.forName("com.ishland.c2me.opts.accel.opencl.mixin.deobf.MixinNoiseChunkGenerator") != null;
   }
}
