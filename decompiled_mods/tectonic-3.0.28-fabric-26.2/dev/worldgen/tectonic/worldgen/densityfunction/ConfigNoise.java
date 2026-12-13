package dev.worldgen.tectonic.worldgen.densityfunction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.config.ConfigState;
import dev.worldgen.tectonic.config.object.NoiseState;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;

public record ConfigNoise(
   NoiseHolder noise, DensityFunction shiftX, DensityFunction shiftZ, double scale, double multiplier, double offset, boolean smootherScaling
) implements DensityFunction {
   public static MapCodec<ConfigNoise> DATA_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.fieldOf("key").forGetter(df -> ""),
            NoiseHolder.CODEC.fieldOf("noise").forGetter(ConfigNoise::noise),
            DensityFunction.CODEC.fieldOf("shift_x").forGetter(ConfigNoise::shiftX),
            DensityFunction.CODEC.fieldOf("shift_z").forGetter(ConfigNoise::shiftZ)
         )
         .apply(instance, ConfigNoise::create)
   );
   public static KeyDispatchDataCodec<ConfigNoise> CODEC_HOLDER = KeyDispatchDataCodec.of(DATA_CODEC);

   public static ConfigNoise create(String key, NoiseHolder noise, DensityFunction shiftX, DensityFunction shiftZ) {
      NoiseState state = ((ConfigState)Tectonic.CONFIG.getState()).getNoiseState(key);
      return new ConfigNoise(noise, shiftX, shiftZ, state.scale, state.multiplier, state.offset, state.smootherScaling);
   }

   public double compute(FunctionContext context) {
      double x;
      double z;
      if (this.smootherScaling) {
         x = (context.blockX() + this.shiftX.compute(context)) * this.scale;
         z = (context.blockZ() + this.shiftZ.compute(context)) * this.scale;
      } else {
         x = context.blockX() * this.scale + this.shiftX.compute(context);
         z = context.blockZ() * this.scale + this.shiftZ.compute(context);
      }

      return this.noise.getValue(x, 0.0, z) * this.multiplier + this.offset;
   }

   public void fillArray(double[] doubles, ContextProvider contextProvider) {
      contextProvider.fillAllDirectly(doubles, this);
   }

   public DensityFunction mapChildren(Visitor visitor) {
      return this.smootherScaling
         ? new ConfigNoise(
            visitor.visitNoise(this.noise), visitor.apply(this.shiftX), visitor.apply(this.shiftZ), this.scale, this.multiplier, this.offset, true
         )
         : DensityFunctions.add(
               DensityFunctions.mul(
                  DensityFunctions.shiftedNoise2d(this.shiftX, this.shiftZ, this.scale, this.noise.noiseData()), DensityFunctions.constant(this.multiplier)
               ),
               DensityFunctions.constant(this.offset)
            )
            .mapChildren(visitor);
   }

   public double minValue() {
      return -this.maxValue();
   }

   public double maxValue() {
      return this.noise.maxValue();
   }

   public KeyDispatchDataCodec<? extends DensityFunction> codec() {
      return CODEC_HOLDER;
   }
}
