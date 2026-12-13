package dev.worldgen.abridged.worldgen.stateprovider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;

public class GradientStateProvider extends BlockStateProvider {
   public static final MapCodec<GradientStateProvider> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("upper").forGetter(GradientStateProvider::upper),
            BlockStateProvider.CODEC.fieldOf("lower").forGetter(GradientStateProvider::lower),
            Codec.INT.fieldOf("start_y").forGetter(GradientStateProvider::startY),
            Codec.INT.fieldOf("end_y").forGetter(GradientStateProvider::endY)
         )
         .apply(instance, GradientStateProvider::new)
   );
   public static final BlockStateProviderType<GradientStateProvider> TYPE = new BlockStateProviderType(CODEC);
   private final BlockStateProvider upper;
   private final BlockStateProvider lower;
   private final int startY;
   private final int endY;

   public GradientStateProvider(BlockStateProvider upper, BlockStateProvider lower, int startY, int endY) {
      this.upper = upper;
      this.lower = lower;
      this.startY = startY;
      this.endY = endY;
   }

   public BlockStateProvider upper() {
      return this.upper;
   }

   public BlockStateProvider lower() {
      return this.lower;
   }

   public int startY() {
      return this.startY;
   }

   public int endY() {
      return this.endY;
   }

   protected BlockStateProviderType<?> type() {
      return TYPE;
   }

   public BlockState getState(WorldGenLevel level, RandomSource random, BlockPos pos) {
      int y = pos.getY();
      if (y > this.endY) {
         return this.upper.getState(level, random, pos);
      }

      if (y < this.startY) {
         return this.lower.getState(level, random, pos);
      }

      double d = (double)(y - this.startY) / (this.endY - this.startY);
      return random.nextFloat() < d ? this.upper.getState(level, random, pos) : this.lower.getState(level, random, pos);
   }
}
