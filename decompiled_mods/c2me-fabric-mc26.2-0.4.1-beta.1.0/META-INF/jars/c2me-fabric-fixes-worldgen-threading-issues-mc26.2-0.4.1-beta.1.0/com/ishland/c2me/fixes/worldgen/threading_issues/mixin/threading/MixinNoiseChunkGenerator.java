package com.ishland.c2me.fixes.worldgen.threading_issues.mixin.threading;

import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class MixinNoiseChunkGenerator extends ChunkGenerator {
   public MixinNoiseChunkGenerator(BiomeSource biomeSource) {
      super(biomeSource);
   }
}
