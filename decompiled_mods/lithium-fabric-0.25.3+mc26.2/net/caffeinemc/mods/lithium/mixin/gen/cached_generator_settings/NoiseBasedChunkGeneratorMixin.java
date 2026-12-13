package net.caffeinemc.mods.lithium.mixin.gen.cached_generator_settings;

import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseBasedChunkGeneratorMixin {
   @Shadow
   @Final
   private Holder<NoiseGeneratorSettings> settings;
   private int cachedSeaLevel = Integer.MIN_VALUE;

   @Overwrite
   public int getSeaLevel() {
      if (this.cachedSeaLevel == Integer.MIN_VALUE) {
         this.cachedSeaLevel = ((NoiseGeneratorSettings)this.settings.value()).seaLevel();
      }

      return this.cachedSeaLevel;
   }
}
