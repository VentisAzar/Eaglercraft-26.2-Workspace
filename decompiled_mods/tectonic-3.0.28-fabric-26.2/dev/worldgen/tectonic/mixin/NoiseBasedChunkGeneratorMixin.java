package dev.worldgen.tectonic.mixin;

import com.google.common.base.Suppliers;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.config.ConfigState;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.Aquifer.FluidPicker;
import net.minecraft.world.level.levelgen.Aquifer.FluidStatus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseBasedChunkGeneratorMixin {
   @Shadow
   @Final
   @Mutable
   private Supplier<FluidPicker> globalFluidPicker;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void tectonic$fixLavaLevel(BiomeSource source, Holder<NoiseGeneratorSettings> settings, CallbackInfo ci) {
      if (((ConfigState)Tectonic.CONFIG.getState()).enabled() && settings.unwrapKey().map(key -> key.identifier().getPath().equals("overworld")).orElse(false)) {
         this.globalFluidPicker = Suppliers.memoize(() -> {
            int lavaLevel = ((ConfigState)Tectonic.CONFIG.getState()).globalTerrain.heightLimits.minY + 10;
            FluidStatus lavaStatus = new FluidStatus(lavaLevel, Blocks.LAVA.defaultBlockState());
            int seaLevel = ((NoiseGeneratorSettings)settings.value()).seaLevel();
            FluidStatus seaStatus = new FluidStatus(seaLevel, ((NoiseGeneratorSettings)settings.value()).defaultFluid());
            FluidStatus disabledStatus = new FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());
            return (x, y, z) -> {
               if (SharedConstants.DEBUG_DISABLE_FLUID_GENERATION) {
                  return disabledStatus;
               } else {
                  return y < Math.min(lavaLevel, seaLevel) ? lavaStatus : seaStatus;
               }
            };
         });
      }
   }
}
