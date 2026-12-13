package biomesoplenty.worldgen.feature.tree;

import biomesoplenty.worldgen.feature.configurations.BigTreeConfiguration;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageSetter;

public class BigTreeFeature extends BOPTreeFeature<BigTreeConfiguration> {
   private final double trunkHeightScale = 0.618;
   private final double branchSlope = 0.381;
   private final double widthScale = 1.0;
   private final int trunkWidth = 1;

   public BigTreeFeature(Codec<BigTreeConfiguration> codec) {
      super(codec);
   }

   private void crossSection(WorldGenLevel world, BlockPos pos, float radius, RandomSource random, FoliageSetter leaves, BigTreeConfiguration config) {
      int r = (int)(radius + 0.618);

      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (Math.pow(Math.abs(dx) + 0.5, 2.0) + Math.pow(Math.abs(dz) + 0.5, 2.0) <= radius * radius) {
               BlockPos blockpos = pos.offset(dx, 0, dz);
               if (this.canReplace(world, blockpos)) {
                  if (config.altFoliageProvider.getState(world, random, pos) != Blocks.AIR.defaultBlockState()) {
                     int rand = random.nextInt(4);
                     if (rand == 0) {
                        this.placeAltLeaves(world, blockpos, leaves, config);
                     } else {
                        this.placeLeaves(world, blockpos, leaves, config);
                     }
                  } else {
                     this.placeLeaves(world, blockpos, leaves, config);
                  }
               }

               int hanging_height = random.nextInt(3) + 1;
               if (config.hangingProvider.getState(world, random, pos) != Blocks.AIR.defaultBlockState() && random.nextInt(4) == 0) {
                  for (int i = 0; i < hanging_height; i++) {
                     if (this.canReplace(world, blockpos.below(i))) {
                        this.setHanging(world, blockpos.below(i), config);
                     }
                  }
               }
            }
         }
      }
   }

   private float treeShape(int height, int y) {
      if (y < height * 0.3F) {
         return -1.0F;
      }

      float radius = height / 2.0F;
      float adjacent = radius - y;
      float distance = Mth.sqrt(radius * radius - adjacent * adjacent);
      if (adjacent == 0.0F) {
         distance = radius;
      } else if (Math.abs(adjacent) >= radius) {
         return 0.0F;
      }

      return distance * 0.5F;
   }

   private float foliageShape(int y, BigTreeConfiguration config) {
      if (y < 0 || y >= config.foliageHeight) {
         return -1.0F;
      } else {
         return y != 0 && y != config.foliageHeight - 1 ? 3.0F : 2.0F;
      }
   }

   private void foliageCluster(WorldGenLevel world, BlockPos pos, RandomSource random, FoliageSetter leaves, BigTreeConfiguration config) {
      for (int y = 0; y < config.foliageHeight; y++) {
         this.crossSection(world, pos.above(y), this.foliageShape(y, config), random, leaves, config);
      }
   }

   private int checkLineAndOptionallySet(
      WorldGenLevel world, BlockPos startPos, BlockPos endPos, boolean set, BiConsumer<BlockPos, BlockState> logs, BigTreeConfiguration config
   ) {
      if (!set && Objects.equals(startPos, endPos)) {
         return -1;
      }

      BlockPos delta = endPos.offset(-startPos.getX(), -startPos.getY(), -startPos.getZ());
      int steps = this.getGreatestDistance(delta);
      float dx = (float)delta.getX() / steps;
      float dy = (float)delta.getY() / steps;
      float dz = (float)delta.getZ() / steps;

      for (int j = 0; j <= steps; j++) {
         BlockPos deltaPos = startPos.offset(Mth.floor(0.5F + j * dx), Mth.floor(0.5F + j * dy), Mth.floor(0.5F + j * dz));
         if (set) {
            this.placeLog(world, deltaPos, this.getLogAxis(startPos, deltaPos), logs, config);
         } else if (!isFree(world, deltaPos)) {
            return j;
         }
      }

      return -1;
   }

   private int getGreatestDistance(BlockPos posIn) {
      int i = Mth.abs(posIn.getX());
      int j = Mth.abs(posIn.getY());
      int k = Mth.abs(posIn.getZ());
      return k > i && k > j ? k : (j > i ? j : i);
   }

   private Axis getLogAxis(BlockPos startPos, BlockPos endPos) {
      Axis axis = Axis.Y;
      int xDiff = Math.abs(endPos.getX() - startPos.getX());
      int zDiff = Math.abs(endPos.getZ() - startPos.getZ());
      int maxDiff = Math.max(xDiff, zDiff);
      if (maxDiff > 0) {
         if (xDiff == maxDiff) {
            axis = Axis.X;
         } else if (zDiff == maxDiff) {
            axis = Axis.Z;
         }
      }

      return axis;
   }

   private void makeFoliage(
      WorldGenLevel worldIn,
      int height,
      BlockPos pos,
      List<BigTreeFeature.FoliageCoordinates> coordinates,
      RandomSource random,
      FoliageSetter leaves,
      BigTreeConfiguration config
   ) {
      for (BigTreeFeature.FoliageCoordinates coordinate : coordinates) {
         if (this.trimBranches(height, coordinate.getBranchBase() - pos.getY())) {
            this.foliageCluster(worldIn, coordinate, random, leaves, config);
         }
      }
   }

   private boolean trimBranches(int height, int localY) {
      return localY >= height * 0.2;
   }

   private void makeTrunk(WorldGenLevel world, BlockPos pos, int height, BiConsumer<BlockPos, BlockState> logs, BigTreeConfiguration config) {
      this.checkLineAndOptionallySet(world, pos, pos.above(height), true, logs, config);
   }

   private void makeBranches(
      WorldGenLevel world,
      int height,
      BlockPos origin,
      List<BigTreeFeature.FoliageCoordinates> coordinates,
      BiConsumer<BlockPos, BlockState> logs,
      BigTreeConfiguration config
   ) {
      for (BigTreeFeature.FoliageCoordinates coordinate : coordinates) {
         int branchBase = coordinate.getBranchBase();
         BlockPos baseCoord = new BlockPos(origin.getX(), branchBase, origin.getZ());
         if (!baseCoord.equals(coordinate) && this.trimBranches(height, branchBase - origin.getY())) {
            this.checkLineAndOptionallySet(world, baseCoord, coordinate, true, logs, config);
         }
      }
   }

   protected boolean doPlace(
      WorldGenLevel world,
      RandomSource random,
      BlockPos pos,
      BiConsumer<BlockPos, BlockState> roots,
      BiConsumer<BlockPos, BlockState> logs,
      FoliageSetter leaves,
      TreeConfiguration configBase
   ) {
      BigTreeConfiguration config = (BigTreeConfiguration)configBase;
      int height = this.checkLocation(world, pos, config.minHeight + random.nextInt(config.maxHeight), logs, config);
      if (height == -1) {
         return false;
      }

      if (world.getBlockState(pos.below()).getBlock() == Blocks.GRASS_BLOCK || world.getBlockState(pos.below()).getBlock() == Blocks.MYCELIUM) {
         this.setBlock(world, pos.below(), Blocks.DIRT.defaultBlockState());
      }

      int trunkHeight = (int)(height * 0.618);
      if (trunkHeight >= height) {
         trunkHeight = height - 1;
      }

      int clustersPerY = (int)(1.382 + Math.pow(config.foliageDensity * height / 13.0, 2.0));
      if (clustersPerY < 1) {
         clustersPerY = 1;
      }

      int trunkTop = pos.getY() + trunkHeight;
      int relativeY = height - config.foliageHeight;
      List<BigTreeFeature.FoliageCoordinates> foliageCoords = Lists.newArrayList();
      foliageCoords.add(new BigTreeFeature.FoliageCoordinates(pos.above(relativeY), trunkTop));

      for (; relativeY >= 0; relativeY--) {
         float treeShape = this.treeShape(height, relativeY);
         if (!(treeShape < 0.0F)) {
            for (int i = 0; i < clustersPerY; i++) {
               double radius = 1.0 * treeShape * (random.nextFloat() + 0.328);
               double angle = random.nextFloat() * 2.0F * Math.PI;
               int x = Mth.floor(radius * Math.sin(angle) + 0.5);
               int z = Mth.floor(radius * Math.cos(angle) + 0.5);
               BlockPos checkStart = pos.offset(x, relativeY - 1, z);
               BlockPos checkEnd = checkStart.above(5);
               if (this.checkLineAndOptionallySet(world, checkStart, checkEnd, false, logs, config) == -1) {
                  int dx = pos.getX() - checkStart.getX();
                  int dz = pos.getZ() - checkStart.getZ();
                  double branchHeight = checkStart.getY() - Math.sqrt(dx * dx + dz * dz) * 0.381;
                  int branchTop = branchHeight > trunkTop ? trunkTop : (int)branchHeight;
                  BlockPos checkBranchBase = new BlockPos(pos.getX(), branchTop, pos.getZ());
                  if (this.checkLineAndOptionallySet(world, checkBranchBase, checkStart, false, logs, config) == -1) {
                     foliageCoords.add(new BigTreeFeature.FoliageCoordinates(checkStart, checkBranchBase.getY()));
                  }
               }
            }
         }
      }

      this.makeFoliage(world, height, pos, foliageCoords, random, leaves, config);
      this.makeTrunk(world, pos, trunkHeight, logs, config);
      this.makeBranches(world, height, pos, foliageCoords, logs, config);
      return true;
   }

   private int checkLocation(WorldGenLevel world, BlockPos pos, int height, BiConsumer<BlockPos, BlockState> logs, BigTreeConfiguration config) {
      int step = this.checkLineAndOptionallySet(world, pos, pos.above(height - 1), false, logs, config);
      if (step == -1) {
         return height;
      } else {
         return step < 6 ? -1 : step;
      }
   }

   static class FoliageCoordinates extends BlockPos {
      private final int branchBase;

      public FoliageCoordinates(BlockPos pos, int branchBase) {
         super(pos.getX(), pos.getY(), pos.getZ());
         this.branchBase = branchBase;
      }

      public int getBranchBase() {
         return this.branchBase;
      }
   }
}
