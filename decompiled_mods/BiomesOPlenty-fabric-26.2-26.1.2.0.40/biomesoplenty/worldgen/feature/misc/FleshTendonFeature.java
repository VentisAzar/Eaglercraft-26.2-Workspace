package biomesoplenty.worldgen.feature.misc;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.init.ModTags;
import biomesoplenty.util.SimpleBlockPredicate;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;

public class FleshTendonFeature extends Feature<NoneFeatureConfiguration> {
   protected SimpleBlockPredicate replace = (world, pos) -> TreeFeature.isAirOrLeaves(world, pos)
      || world.getBlockState(pos).getBlock() == BOPBlocks.ROSE_QUARTZ_CLUSTER
      || world.getBlockState(pos).getBlock() == BOPBlocks.LARGE_ROSE_QUARTZ_BUD
      || world.getBlockState(pos).getBlock() == BOPBlocks.MEDIUM_ROSE_QUARTZ_BUD
      || world.getBlockState(pos).getBlock() == BOPBlocks.SMALL_ROSE_QUARTZ_BUD
      || world.getBlockState(pos).getBlock() == BOPBlocks.FLESH_TENDONS_STRAND
      || world.getBlockState(pos).getBlock() == BOPBlocks.FLESH_TENDONS
      || world.getBlockState(pos).getBlock() == BOPBlocks.PUS_BUBBLE
      || world.getBlockState(pos).getBlock() == BOPBlocks.HAIR
      || world.getBlockState(pos).getBlock() == BOPBlocks.EYEBULB
      || world.getBlockState(pos).getBlock() == BOPBlocks.BLOOD
      || world.getBlockState(pos).getBlock() == Blocks.LAVA;
   private static final int MIN_DISTANCE = 8;
   private static final int MAX_DISTANCE = 32;
   private static final float MID_POS_MULTIPLIER = 0.9F;
   private static final float TENDON_STEP = 0.005F;

   public FleshTendonFeature(Codec<NoneFeatureConfiguration> deserializer) {
      super(deserializer);
   }

   private static BlockPos quadratic(float t, BlockPos v0, BlockPos v1, BlockPos v2) {
      float dt = 1.0F - t;
      Vec3 v = new Vec3(v0.getX(), v0.getY(), v0.getZ())
         .scale(dt * dt)
         .add(new Vec3(v1.getX(), v1.getY(), v1.getZ()).scale(2.0F * dt * t))
         .add(new Vec3(v2.getX(), v2.getY(), v2.getZ()).scale(t * t));
      return BlockPos.containing(v.x, v.y, v.z);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel world = context.level();
      RandomSource rand = context.random();
      BlockPos pos = context.origin();
      int maxY = world.getMinY() + world.getHeight() - 1;
      if (this.respectsCutoff((WorldGenRegion)world, pos) && this.respectsCutoff((WorldGenRegion)world, pos.below())) {
         BlockState below = world.getBlockState(pos.below());
         if (!below.is(ModTags.Blocks.FLESH)) {
            return false;
         }

         int xOff = rand.nextInt(64) - 32;
         int zOff = rand.nextInt(64) - 32;
         int minX = rand.nextBoolean() ? 8 : -8;
         int minZ = rand.nextBoolean() ? 8 : -8;
         BlockPos endPos = pos.offset(Math.abs(xOff) < 8 ? minX : xOff, pos.getY(), Math.abs(zOff) < 8 ? minZ : zOff);
         if (!this.respectsCutoff((WorldGenRegion)world, endPos)) {
            return false;
         }

         while (world.isEmptyBlock(endPos) && endPos.getY() < maxY) {
            endPos = endPos.above();
            if (!this.respectsCutoff((WorldGenRegion)world, endPos)) {
               return false;
            }
         }

         if (endPos.getY() == pos.getY()) {
            return false;
         }

         BlockPos midPos = endPos.offset(0, Mth.floor(-(endPos.getY() - pos.getY()) * 0.9F), 0);

         for (float d = 0.0F; d < 1.0F; d += 0.005F) {
            BlockPos curPos = quadratic(d, pos, midPos, endPos);
            if (curPos.getY() >= maxY) {
               break;
            }

            BlockState fleshBlock = BOPBlocks.FLESH.defaultBlockState();
            if (rand.nextInt(5) == 0) {
               fleshBlock = BOPBlocks.POROUS_FLESH.defaultBlockState();
            }

            this.setBlock(world, curPos, fleshBlock);
            if (rand.nextInt(75) == 0) {
               this.generateFleshBall(world, curPos, rand);
            }

            if (rand.nextInt(4) == 0) {
               this.placeFleshTendonColumn(world, rand, curPos.below());
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean generateFleshBall(WorldGenLevel world, BlockPos pos, RandomSource rand) {
      this.setBlock(world, pos, BOPBlocks.POROUS_FLESH.defaultBlockState());
      this.setBlock(world, pos.north(), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
      this.setBlock(world, pos.south(), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
      this.setBlock(world, pos.east(), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
      this.setBlock(world, pos.west(), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
      this.setBlock(world, pos.north().west(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.south().west(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.north().east(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.south().east(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.above(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.above().north(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.above().south(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.above().east(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.above().west(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.below(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.below().north(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.below().south(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.below().east(), BOPBlocks.FLESH.defaultBlockState());
      this.setBlock(world, pos.below().west(), BOPBlocks.FLESH.defaultBlockState());
      this.placeFleshTendonColumn(world, rand, pos.below(2));
      return true;
   }

   public void placeFleshTendonColumn(WorldGenLevel p_67377_, RandomSource p_67378_, BlockPos p_67379_) {
      MutableBlockPos blockpos$mutable = new MutableBlockPos();
      blockpos$mutable.set(p_67379_);
      int rand = p_67378_.nextInt(6);
      int minHeight = rand == 0 ? 4 : 1;
      int maxHeight = rand == 0 ? 8 : 4;
      int height = Mth.nextInt(p_67378_, minHeight, maxHeight);
      if (this.respectsCutoff((WorldGenRegion)p_67377_, blockpos$mutable) && this.respectsCutoff((WorldGenRegion)p_67377_, blockpos$mutable.above())) {
         if (p_67377_.getBlockState(blockpos$mutable.above()).is(ModTags.Blocks.FLESH)) {
            for (int i = 0;
               i <= height
                  && this.respectsCutoff((WorldGenRegion)p_67377_, blockpos$mutable)
                  && this.respectsCutoff((WorldGenRegion)p_67377_, blockpos$mutable.below())
                  && this.respectsCutoff((WorldGenRegion)p_67377_, blockpos$mutable.above());
               i++
            ) {
               Block fleshCheck = p_67377_.getBlockState(blockpos$mutable.below()).getBlock();
               if (fleshCheck == BOPBlocks.FLESH_TENDONS || fleshCheck == BOPBlocks.FLESH_TENDONS_STRAND) {
                  break;
               }

               if (p_67377_.isEmptyBlock(blockpos$mutable)) {
                  if (i == height || !p_67377_.isEmptyBlock(blockpos$mutable.below())) {
                     this.setBlock(p_67377_, blockpos$mutable, BOPBlocks.FLESH_TENDONS.defaultBlockState(), 2);
                     break;
                  }

                  this.setBlock(p_67377_, blockpos$mutable, BOPBlocks.FLESH_TENDONS_STRAND.defaultBlockState(), 2);
               }

               blockpos$mutable.move(Direction.DOWN);
            }
         }
      }
   }

   public boolean setBlock(WorldGenLevel world, BlockPos pos, BlockState state) {
      if (this.respectsCutoff((WorldGenRegion)world, pos) && this.replace.matches(world, pos)) {
         super.setBlock(world, pos, state);
         return true;
      } else {
         return false;
      }
   }

   public boolean setBlock(WorldGenLevel world, BlockPos pos, BlockState state, int flags) {
      if (this.respectsCutoff((WorldGenRegion)world, pos) && this.replace.matches(world, pos)) {
         world.setBlock(pos, state, flags);
         return true;
      } else {
         return false;
      }
   }

   private boolean respectsCutoff(WorldGenRegion region, BlockPos pos) {
      int i = SectionPos.blockToSectionCoord(pos.getX());
      int j = SectionPos.blockToSectionCoord(pos.getZ());
      ChunkPos chunkpos = region.getCenter();
      int k = Math.abs(chunkpos.x() - i);
      int l = Math.abs(chunkpos.z() - j);
      return k <= region.generatingStep.blockStateWriteRadius() && l <= region.generatingStep.blockStateWriteRadius();
   }
}
