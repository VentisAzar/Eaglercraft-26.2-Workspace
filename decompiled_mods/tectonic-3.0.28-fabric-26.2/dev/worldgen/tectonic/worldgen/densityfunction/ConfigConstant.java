package dev.worldgen.tectonic.worldgen.densityfunction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.config.ConfigState;
import java.util.Arrays;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.DensityFunction.ContextProvider;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.Visitor;

public record ConfigConstant(double value) implements DensityFunction {
   public static MapCodec<ConfigConstant> DATA_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.STRING.fieldOf("key").forGetter(df -> "")).apply(instance, ConfigConstant::create)
   );
   public static KeyDispatchDataCodec<ConfigConstant> CODEC_HOLDER = KeyDispatchDataCodec.of(DATA_CODEC);

   public static ConfigConstant create(String key) {
      return new ConfigConstant(((ConfigState)Tectonic.CONFIG.getState()).getValue(key));
   }

   public double compute(FunctionContext context) {
      return this.value;
   }

   public void fillArray(double[] doubles, ContextProvider contextProvider) {
      Arrays.fill(doubles, this.value);
   }

   public DensityFunction mapChildren(Visitor visitor) {
      return DensityFunctions.constant(this.value);
   }

   public double minValue() {
      return this.value;
   }

   public double maxValue() {
      return this.value;
   }

   public KeyDispatchDataCodec<? extends DensityFunction> codec() {
      return CODEC_HOLDER;
   }
}
