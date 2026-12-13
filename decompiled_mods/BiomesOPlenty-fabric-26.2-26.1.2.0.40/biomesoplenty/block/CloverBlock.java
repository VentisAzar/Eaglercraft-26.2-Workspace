package biomesoplenty.block;

import biomesoplenty.worldgen.feature.BOPVegetationFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class CloverBlock extends FlowerBedBlock {
   public CloverBlock(Properties properties) {
      super(properties);
   }

   public boolean isBonemealSuccess(Level worldIn, RandomSource rand, BlockPos pos, BlockState state) {
      return rand.nextFloat() < 0.4;
   }

   public void performBonemeal(ServerLevel level, RandomSource rand, BlockPos pos, BlockState state) {
      int i = (Integer)state.getValue(AMOUNT);
      if (i < 4) {
         level.setBlock(pos, (BlockState)state.setValue(AMOUNT, i + 1), 2);
      } else {
         this.growHugeClover(level, rand, pos, state);
      }
   }

   public boolean growHugeClover(ServerLevel level, RandomSource rand, BlockPos pos, BlockState state) {
      level.removeBlock(pos, false);
      Registry<ConfiguredFeature<?, ?>> configuredFeatureRegistry = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
      ConfiguredFeature<?, ?> configuredfeature = (ConfiguredFeature<?, ?>)((Reference)configuredFeatureRegistry.get(BOPVegetationFeatures.HUGE_CLOVER)
            .orElseThrow())
         .value();
      if (configuredfeature.place(level, level.getChunkSource().getGenerator(), rand, pos)) {
         return true;
      }

      level.setBlock(pos, state, 3);
      return false;
   }
}
