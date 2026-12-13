package com.ishland.c2me.opts.dfc.mixin;

import com.google.common.base.Stopwatch;
import com.ishland.c2me.opts.dfc.common.ast.opto.OptoPasses;
import com.ishland.c2me.opts.dfc.common.ducks.NoiseRouterExtension;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.DensityFunctions.BeardifierMarker;
import net.minecraft.world.level.levelgen.synth.NormalNoise.NoiseParameters;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RandomState.class, priority = 900)
public class MixinNoiseConfig {
   @Mutable
   @Shadow
   @Final
   private NoiseRouter router;
   @Mutable
   @Shadow
   @Final
   private Sampler sampler;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void postCreate(NoiseGeneratorSettings chunkGeneratorSettings, HolderGetter<NoiseParameters> noiseParametersLookup, long seed, CallbackInfo ci) {
      Stopwatch stopwatch = Stopwatch.createStarted();
      Reference2ReferenceMap<DensityFunction, OptoPasses.AstPair> optoCache = new Reference2ReferenceOpenHashMap();
      Reference2ReferenceMap<DensityFunction, DensityFunction> tempCache = new Reference2ReferenceOpenHashMap();
      DensityFunction finalFinalDensity = DensityFunctions.add(this.router.finalDensity(), BeardifierMarker.INSTANCE);
      NoiseRouter original = this.router;
      ((NoiseRouterExtension)original).c2me$setFinalFinalDensity(finalFinalDensity);
      this.router = new NoiseRouter(
         BytecodeGen.compile("barrier", this.router.barrierNoise(), optoCache, tempCache),
         BytecodeGen.compile("fluid_level_floodedness", this.router.fluidLevelFloodednessNoise(), optoCache, tempCache),
         BytecodeGen.compile("fluid_level_spread", this.router.fluidLevelSpreadNoise(), optoCache, tempCache),
         BytecodeGen.compile("lava", this.router.lavaNoise(), optoCache, tempCache),
         BytecodeGen.compile("temperature", this.router.temperature(), optoCache, tempCache),
         BytecodeGen.compile("vegetation", this.router.vegetation(), optoCache, tempCache),
         BytecodeGen.compile("continents", this.router.continents(), optoCache, tempCache),
         BytecodeGen.compile("erosion", this.router.erosion(), optoCache, tempCache),
         BytecodeGen.compile("depth", this.router.depth(), optoCache, tempCache),
         BytecodeGen.compile("ridges", this.router.ridges(), optoCache, tempCache),
         BytecodeGen.compile("preliminary_surface_level", this.router.preliminarySurfaceLevel(), optoCache, tempCache),
         BytecodeGen.compile("final_density", this.router.finalDensity(), optoCache, tempCache),
         BytecodeGen.compile("vein_toggle", this.router.veinToggle(), optoCache, tempCache),
         BytecodeGen.compile("vein_ridged", this.router.veinRidged(), optoCache, tempCache),
         BytecodeGen.compile("vein_gap", this.router.veinGap(), optoCache, tempCache)
      );
      ((NoiseRouterExtension)this.router).c2me$setFinalFinalDensity(BytecodeGen.compile("final_final_density", finalFinalDensity, optoCache, tempCache));
      ((NoiseRouterExtension)this.router).c2me$setOriginalNoiseRouter(original);
      this.sampler = new Sampler(
         BytecodeGen.compile("multiNoiseSampler_temperature", this.sampler.temperature(), optoCache, tempCache),
         BytecodeGen.compile("multiNoiseSampler_vegetation", this.sampler.humidity(), optoCache, tempCache),
         BytecodeGen.compile("multiNoiseSampler_continents", this.sampler.continentalness(), optoCache, tempCache),
         BytecodeGen.compile("multiNoiseSampler_erosion", this.sampler.erosion(), optoCache, tempCache),
         BytecodeGen.compile("multiNoiseSampler_depth", this.sampler.depth(), optoCache, tempCache),
         BytecodeGen.compile("multiNoiseSampler_ridges", this.sampler.weirdness(), optoCache, tempCache),
         this.sampler.spawnTarget()
      );
      stopwatch.stop();
      System.out.println(String.format("Density function compilation finished in %s", stopwatch));
   }
}
