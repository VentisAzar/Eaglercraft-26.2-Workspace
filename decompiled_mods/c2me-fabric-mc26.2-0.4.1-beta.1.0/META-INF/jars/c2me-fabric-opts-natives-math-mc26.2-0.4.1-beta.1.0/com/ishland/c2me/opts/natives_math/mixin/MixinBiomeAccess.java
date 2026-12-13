package com.ishland.c2me.opts.natives_math.mixin;

import com.ishland.c2me.opts.natives_math.common.Bindings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeManager.NoiseBiomeSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BiomeManager.class)
public class MixinBiomeAccess {
   @Shadow
   @Final
   private long biomeZoomSeed;
   @Shadow
   @Final
   private NoiseBiomeSource noiseBiomeSource;

   @Overwrite
   public Holder<Biome> getBiome(BlockPos pos) {
      int mask = Bindings.c2me_natives_biome_access_sample(this.biomeZoomSeed, pos.getX(), pos.getY(), pos.getZ());
      return this.noiseBiomeSource
         .getNoiseBiome(
            (pos.getX() - 2 >> 2) + ((mask & 4) != 0 ? 1 : 0),
            (pos.getY() - 2 >> 2) + ((mask & 2) != 0 ? 1 : 0),
            (pos.getZ() - 2 >> 2) + ((mask & 1) != 0 ? 1 : 0)
         );
   }
}
