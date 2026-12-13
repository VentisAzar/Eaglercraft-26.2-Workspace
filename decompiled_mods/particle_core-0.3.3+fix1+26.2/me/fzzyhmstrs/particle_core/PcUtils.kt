package me.fzzyhmstrs.particle_core

import net.minecraft.util.RandomSource

public object PcUtils {
   internal final val random: RandomSource

   @JvmStatic
   fun {
      val var10000: RandomSource = RandomSource.createThreadLocalInstance()
      random = var10000
   }
}
