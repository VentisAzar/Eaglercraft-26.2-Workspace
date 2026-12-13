package com.ishland.c2me.opts.worldgen.vanilla.mixin.the_end_biome_cache;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(TheEndBiomeSource.class)
public abstract class MixinTheEndBiomeSource {
   @Shadow
   @Final
   private Holder<Biome> highlands;
   @Shadow
   @Final
   private Holder<Biome> midlands;
   @Shadow
   @Final
   private Holder<Biome> islands;
   @Shadow
   @Final
   private Holder<Biome> barrens;
   @Shadow
   @Final
   private Holder<Biome> end;
   private final ThreadLocal<Long2ObjectLinkedOpenHashMap<Holder<Biome>>> cache = ThreadLocal.withInitial(Long2ObjectLinkedOpenHashMap::new);
   private final int cacheCapacity = 1024;

   private Holder<Biome> getBiomeForNoiseGenVanilla(int x, int y, int z, Sampler noise) {
      int i = QuartPos.toBlock(x);
      int j = QuartPos.toBlock(y);
      int k = QuartPos.toBlock(z);
      int l = SectionPos.blockToSectionCoord(i);
      int m = SectionPos.blockToSectionCoord(k);
      if ((long)l * l + (long)m * m <= 4096L) {
         return this.end;
      } else {
         int n = (SectionPos.blockToSectionCoord(i) * 2 + 1) * 8;
         int o = (SectionPos.blockToSectionCoord(k) * 2 + 1) * 8;
         double d = noise.erosion().compute(new SinglePointContext(n, j, o));
         if (d > 0.25) {
            return this.highlands;
         } else if (d >= -0.0625) {
            return this.midlands;
         } else {
            return d < -0.21875 ? this.islands : this.barrens;
         }
      }
   }

   @Overwrite
   public Holder<Biome> getNoiseBiome(int biomeX, int biomeY, int biomeZ, Sampler multiNoiseSampler) {
      long key = ChunkPos.pack(biomeX, biomeZ);
      Long2ObjectLinkedOpenHashMap<Holder<Biome>> cacheThreadLocal = this.cache.get();
      Holder<Biome> biome = (Holder<Biome>)cacheThreadLocal.get(key);
      if (biome != null) {
         return biome;
      }

      Holder<Biome> gennedBiome = this.getBiomeForNoiseGenVanilla(biomeX, biomeY, biomeZ, multiNoiseSampler);
      cacheThreadLocal.put(key, gennedBiome);
      if (cacheThreadLocal.size() > 1024) {
         for (int i = 0; i < 64; i++) {
            cacheThreadLocal.removeFirst();
         }
      }

      return gennedBiome;
   }
}
