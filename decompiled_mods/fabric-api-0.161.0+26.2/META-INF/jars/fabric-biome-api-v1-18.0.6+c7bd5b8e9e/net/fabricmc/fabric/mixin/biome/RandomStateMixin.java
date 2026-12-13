package net.fabricmc.fabric.mixin.biome;

import net.fabricmc.fabric.impl.biome.MultiNoiseSamplerHooks;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise.NoiseParameters;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomState.class)
public class RandomStateMixin {
   @Shadow
   @Final
   private Sampler sampler;

   @Inject(method = "<init>", at = @At("TAIL"))
   private void init(NoiseGeneratorSettings chunkGeneratorSettings, HolderGetter<NoiseParameters> arg, long seed, CallbackInfo ci) {
      ((MultiNoiseSamplerHooks)this.sampler).fabric_setSeed(seed);
   }
}
