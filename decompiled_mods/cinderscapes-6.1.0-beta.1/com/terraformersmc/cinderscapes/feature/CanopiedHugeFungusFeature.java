package com.terraformersmc.cinderscapes.feature;

import com.terraformersmc.cinderscapes.feature.config.CanopiedHugeFungusFeatureConfig;
import com.terraformersmc.terraform.shapes.api.Position;
import com.terraformersmc.terraform.shapes.api.Shape;
import com.terraformersmc.terraform.shapes.api.Shapes;
import com.terraformersmc.terraform.shapes.api.filler.Filler;
import com.terraformersmc.terraform.shapes.api.layer.Layer;
import com.terraformersmc.terraform.shapes.api.validator.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CanopiedHugeFungusFeature extends Feature<CanopiedHugeFungusFeatureConfig> {
   public CanopiedHugeFungusFeature() {
      super(CanopiedHugeFungusFeatureConfig.CODEC);
   }

   public boolean place(FeaturePlaceContext<CanopiedHugeFungusFeatureConfig> context) {
      CanopiedHugeFungusFeatureConfig config = (CanopiedHugeFungusFeatureConfig)context.config();
      WorldGenLevel level = context.level();
      BlockPos pos = context.origin();
      RandomSource random = context.random();
      List<BlockState> baseSafeList = new ArrayList<>(List.of(config.soilBlock(), Blocks.AIR.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState()));
      if (config.planted()) {
         if (level.getBlockState(pos.below()) != config.soilBlock()) {
            return false;
         }

         boolean solidGround = Shape.of(ipos -> true, Position.of(2.0, 0.0, 2.0), Position.of(-1.0, -1.0, -1.0))
            .applyLayer(Layer.translate(Position.of(pos)))
            .stream()
            .<BlockPos>map(Position::toBlockPos)
            .allMatch(ipos -> !level.isEmptyBlock(ipos) && Block.isFaceFull(level.getBlockState(ipos).getCollisionShape(level, pos.below()), Direction.UP));
         if (!solidGround) {
            return false;
         }

         BlockState groundZero = level.getBlockState(pos);
         if (groundZero.getBlock() instanceof NetherFungusBlock) {
            baseSafeList.add(groundZero);
         }
      }

      int stemHeight = random.nextInt(20) + 6;
      Shape stem = Shapes.ellipticalPrism(1.4, 1.4, 0.8 * stemHeight)
         .applyLayer(Layer.translate(Position.of(0.0, 0.6 * (stemHeight - 1), 0.0)))
         .applyLayer(Layer.translate(Position.of(pos)));
      Shape base = Shapes.rectangularPrism(3.0, 0.2 * stemHeight, 3.0)
         .applyLayer(Layer.translate(Position.of(0.0, 0.1 * (stemHeight - 1), 0.0)))
         .applyLayer(Layer.translate(Position.of(pos)));
      int canopyRadius = random.nextInt(3) + 6;
      int canopyHeight = random.nextInt(5) + 5;
      Position canopyPos = Position.of(pos.above(stemHeight - canopyHeight + 2));
      Shape canopy = Shapes.hemiEllipsoid(canopyRadius, canopyRadius, canopyHeight)
         .applyLayer(Layer.subtract(Shapes.hemiEllipsoid(canopyRadius - 1, canopyRadius - 1, canopyHeight - 1)))
         .applyLayer(
            Layer.add(
               Shapes.ellipticalPrism(canopyRadius, canopyRadius, 1.0)
                  .applyLayer(Layer.subtract(Shapes.ellipticalPrism(canopyRadius - 1, canopyRadius - 1, 1.0)))
            )
         )
         .applyLayer(Layer.translate(canopyPos));
      Shape flesh = Shapes.hemiEllipsoid(canopyRadius - 1, canopyRadius - 1, canopyHeight - 1)
         .applyLayer(Layer.subtract(Shapes.hemiEllipsoid(canopyRadius - 2, canopyRadius - 2, canopyHeight - 2)))
         .applyLayer(Layer.translate(canopyPos));
      Shape detailBlocks = Shapes.hemiEllipsoid(canopyRadius - 2, canopyRadius - 2, canopyHeight - 2)
         .applyLayer(Layer.subtract(Shapes.hemiEllipsoid(canopyRadius - 3, canopyRadius - 3, canopyHeight - 3)))
         .applyLayer(Layer.translate(canopyPos));
      Shape fleshDripping = Shapes.ellipticalPrism(canopyRadius - 1, canopyRadius - 1, 1.0)
         .applyLayer(Layer.subtract(Shapes.ellipticalPrism(canopyRadius - 2, canopyRadius - 2, 1.0)))
         .applyLayer(Layer.translate(canopyPos));
      Shape canopyDripping = Shapes.ellipticalPrism(canopyRadius, canopyRadius, 1.0)
         .applyLayer(Layer.subtract(Shapes.ellipticalPrism(canopyRadius - 1, canopyRadius - 1, 1.0)))
         .applyLayer(Layer.translate(Position.of(canopyPos.toBlockPos().below())));
      boolean baseClear = Validator.safelist(level, baseSafeList).validate(base);
      boolean stemClear = Validator.air(level).validate(stem);
      boolean canopyClear = Stream.of(canopy, flesh, detailBlocks, fleshDripping, canopyDripping).allMatch(shape -> Validator.air(level).validate(shape));
      if (baseClear && stemClear && canopyClear) {
         canopy.fill(Filler.simple(level, config.canopyBlock()));
         canopyDripping.fill(Filler.randomSimple(level, config.canopyBlock(), random, 0.5F));
         flesh.fill(Filler.simple(level, config.fleshBlock()));
         fleshDripping.fill(Filler.randomSimple(level, config.fleshBlock(), random, 0.5F));
         detailBlocks.fill(Filler.randomSimple(level, config.decorationBlock(), random, 0.2F));
         stem.fill(Filler.simple(level, config.stemBlock()));
         base.fill(Filler.simple(level, config.hyphaeBlock()));
         if (!config.planted()) {
            this.makePlatform(level, config, pos);
         }

         return true;
      } else {
         return false;
      }
   }

   private void makePlatform(WorldGenLevel level, CanopiedHugeFungusFeatureConfig config, BlockPos origin) {
      for (BlockPos pos : Shapes.rectangularPrism(3.0, 1.0, 3.0).applyLayer(Layer.translate(Position.of(origin))).stream().map(Position::toBlockPos).toList()) {
         for (int i = 1; i < 5; i++) {
            if (level.getBlockState(pos.below(i)).isRedstoneConductor(level, pos.below(i))) {
               while (i > 1) {
                  level.setBlock(pos.below(i), Blocks.NETHERRACK.defaultBlockState(), 3);
                  i--;
               }
               break;
            }
         }

         level.setBlock(pos.below(), config.soilBlock(), 3);
      }
   }
}
