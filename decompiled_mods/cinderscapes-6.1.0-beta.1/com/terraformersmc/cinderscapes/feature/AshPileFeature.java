package com.terraformersmc.cinderscapes.feature;

import com.terraformersmc.cinderscapes.block.AshLayerBlock;
import com.terraformersmc.cinderscapes.init.CinderscapesBlocks;
import com.terraformersmc.terraform.shapes.api.Position;
import com.terraformersmc.terraform.shapes.api.Shape;
import com.terraformersmc.terraform.shapes.api.Shapes;
import com.terraformersmc.terraform.shapes.api.layer.Layer;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class AshPileFeature extends Feature<NoneFeatureConfiguration> {
   private static final BlockState MATERIAL = CinderscapesBlocks.ASH_BLOCK.defaultBlockState();
   private static final List<BlockState> SUPPORTS = List.of(
      Blocks.NETHERRACK.defaultBlockState(), Blocks.SOUL_SOIL.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), Blocks.GRAVEL.defaultBlockState()
   );
   private static final List<BlockState> REPLACEABLE = List.of((BlockState)CinderscapesBlocks.ASH.defaultBlockState().setValue(AshLayerBlock.LAYERS, 1));

   public AshPileFeature() {
      super(NoneFeatureConfiguration.CODEC);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      RandomSource random = context.random();
      BlockPos origin = context.origin();
      WorldGenLevel level = context.level();
      int xRadius = random.nextInt(3) + 3;
      int zRadius = random.nextInt(3) + 3;
      int yRadius = random.nextInt(2) + 2;
      MutableBlockPos pos = origin.mutable();

      while (pos.getY() - 5 >= level.getMinY()) {
         if (this.validateSupport(level, pos)) {
            if (pos.getY() + yRadius > level.getMaxY()) {
               return false;
            }

            Position anchor = Position.of(pos);
            Shape[] pile = new Shape[]{Shapes.empty()};
            Shape ellipsoid = Shapes.ellipsoid(xRadius, zRadius, yRadius);
            ellipsoid.stream().filter(position -> position.getY() == 0.0).forEach(column -> {
               pos.set(anchor.getX() + column.getX(), anchor.getY(), anchor.getZ() + column.getZ());
               this.addColumn(level, random, pile, pos, ellipsoid, column);
            });
            pile[0].applyLayer(Layer.translate(anchor)).fill(position -> {
               pos.set(position.getX(), position.getY(), position.getZ());
               if (this.validateReplacement(level, pos)) {
                  level.setBlock(pos, MATERIAL, 4);
               }
            });
            return true;
         }

         pos.setY(pos.getY() - 1);
      }

      return false;
   }

   private void addColumn(WorldGenLevel level, RandomSource random, Shape[] pile, MutableBlockPos pos, Shape ellipsoid, Position column) {
      int height = 0;
      int bottom = 4;

      while (ellipsoid.equation().test(column.move(0.0, ++height, 0.0))) {
      }

      pos.setY(pos.getY() + bottom);

      while (bottom >= -4 && !this.validateSupport(level, pos)) {
         pos.setY(pos.getY() - 1);
         if (!this.validateReplacement(level, pos)) {
            return;
         }

         bottom--;
      }

      if (bottom >= -4) {
         if (height > 0 && random.nextBoolean()) {
            height--;
         }

         pile[0] = pile[0].applyLayer(Layer.add(Shapes.rectangularPrism(1.0, height, 1.0).applyLayer(Layer.translate(column.move(0.0, bottom, 0.0)))));
      }
   }

   private boolean validateReplacement(WorldGenLevel level, BlockPos pos) {
      return level.isEmptyBlock(pos) || REPLACEABLE.contains(level.getBlockState(pos));
   }

   private boolean validateSupport(WorldGenLevel level, MutableBlockPos pos) {
      pos.setY(pos.getY() - 1);
      BlockState blockState = level.getBlockState(pos);
      pos.setY(pos.getY() + 1);
      return SUPPORTS.contains(blockState);
   }
}
