package com.terraformersmc.cinderscapes.feature;

import com.terraformersmc.cinderscapes.feature.config.ShaleFeatureConfig;
import com.terraformersmc.terraform.shapes.api.Position;
import com.terraformersmc.terraform.shapes.api.Quaternion;
import com.terraformersmc.terraform.shapes.api.Shapes;
import com.terraformersmc.terraform.shapes.api.filler.Filler;
import com.terraformersmc.terraform.shapes.api.layer.Layer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ShaleFeature extends Feature<ShaleFeatureConfig> {
   public ShaleFeature() {
      super(ShaleFeatureConfig.CODEC);
   }

   public boolean place(FeaturePlaceContext<ShaleFeatureConfig> context) {
      RandomSource random = context.random();
      ShaleFeatureConfig config = (ShaleFeatureConfig)context.config();
      WorldGenLevel level = context.level();
      BlockPos pos = context.origin();
      if (!level.isEmptyBlock(pos) && level.getBlockState(pos.above()).isAir() && !level.getBlockState(pos).is(Blocks.BLACKSTONE)) {
         float radius = random.nextInt(config.max() - config.min()) + config.min();
         if (level.getBlockState(pos).is(Blocks.LAVA)) {
            radius *= 1.5F;
         }

         float ztheta = random.nextFloat() * 30.0F - 15.0F;
         float ytheta = random.nextFloat() * 360.0F;
         Shapes.ellipsoid(2.0, radius / 1.5, radius)
            .applyLayer(Layer.rotate(Quaternion.of(0.0, ytheta, ztheta, true)))
            .applyLayer(Layer.translate(Position.of(pos)))
            .fill(Filler.simple(level, config.state()));
         return true;
      } else {
         return false;
      }
   }
}
