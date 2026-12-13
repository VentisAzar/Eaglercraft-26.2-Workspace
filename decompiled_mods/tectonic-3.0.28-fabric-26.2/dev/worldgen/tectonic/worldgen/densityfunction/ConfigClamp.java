package dev.worldgen.tectonic.worldgen.densityfunction;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;

public record ConfigClamp(DensityFunction input, DensityFunction min, DensityFunction max) implements DensityFunction {
   public static final MapCodec<ConfigClamp> DATA_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            DensityFunction.CODEC.fieldOf("input").forGetter(ConfigClamp::input),
            DensityFunction.CODEC.fieldOf("min").forGetter(ConfigClamp::min),
            DensityFunction.CODEC.fieldOf("max").forGetter(ConfigClamp::max)
         )
         .apply(instance, ConfigClamp::new)
   );
   public static KeyDispatchDataCodec<ConfigClamp> CODEC_HOLDER = KeyDispatchDataCodec.of(DATA_CODEC);

   public double compute(FunctionContext context) {
      return Math.min(Math.max(this.input.compute(context), this.min.compute(context)), this.max.compute(context));
   }

   public void fillArray(double[] densities, ContextProvider context) {
      context.fillAllDirectly(densities, this);
   }

   public DensityFunction mapChildren(Visitor visitor) {
      return visitor.apply(this.input.clamp(this.min.maxValue(), this.max.minValue()));
   }

   public double minValue() {
      return this.min.minValue();
   }

   public double maxValue() {
      return this.max.maxValue();
   }

   public KeyDispatchDataCodec<? extends DensityFunction> codec() {
      return CODEC_HOLDER;
   }
}
