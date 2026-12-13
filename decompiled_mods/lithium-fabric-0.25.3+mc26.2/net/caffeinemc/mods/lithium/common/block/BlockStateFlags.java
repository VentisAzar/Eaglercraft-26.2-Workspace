package net.caffeinemc.mods.lithium.common.block;

import java.util.ArrayList;
import net.caffeinemc.mods.lithium.common.ai.pathing.BlockStatePathingCache;
import net.caffeinemc.mods.lithium.common.ai.pathing.PathNodeCache;
import net.caffeinemc.mods.lithium.common.entity.FluidCachingEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.pathfinder.PathType;

public class BlockStateFlags {
   public static final boolean ENABLED = BlockCountingSection.class.isAssignableFrom(LevelChunkSection.class);
   public static final int NUM_TRACKED_FLAGS;
   public static final TrackedBlockStatePredicate[] TRACKED_FLAGS;
   public static final TrackedBlockStatePredicate OVERSIZED_SHAPE;
   public static final TrackedBlockStatePredicate PATH_NOT_OPEN;
   public static final TrackedBlockStatePredicate WATER;
   public static final TrackedBlockStatePredicate LAVA;
   public static final TrackedBlockStatePredicate RANDOM_TICKING;
   public static final TrackedBlockStatePredicate[] FLAGS;

   static {
      ArrayList<TrackedBlockStatePredicate> countingFlags = new ArrayList<>();
      OVERSIZED_SHAPE = new TrackedBlockStatePredicate(countingFlags.size()) {
         public boolean test(BlockState operand) {
            return operand.hasLargeCollisionShape();
         }
      };
      countingFlags.add(OVERSIZED_SHAPE);
      if (FluidCachingEntity.class.isAssignableFrom(Entity.class)) {
         WATER = new TrackedBlockStatePredicate(countingFlags.size()) {
            public boolean test(BlockState operand) {
               return operand.getFluidState().is(FluidTags.WATER);
            }
         };
         countingFlags.add(WATER);
         LAVA = new TrackedBlockStatePredicate(countingFlags.size()) {
            public boolean test(BlockState operand) {
               return operand.getFluidState().is(FluidTags.LAVA);
            }
         };
         countingFlags.add(LAVA);
      } else {
         WATER = null;
         LAVA = null;
      }

      if (BlockStatePathingCache.class.isAssignableFrom(BlockStateBase.class)) {
         PATH_NOT_OPEN = new TrackedBlockStatePredicate(countingFlags.size()) {
            public boolean test(BlockState operand) {
               return PathNodeCache.getNeighborPathNodeType(operand) != PathType.OPEN;
            }
         };
         countingFlags.add(PATH_NOT_OPEN);
      } else {
         PATH_NOT_OPEN = null;
      }

      RANDOM_TICKING = new TrackedBlockStatePredicate(countingFlags.size()) {
         public boolean test(BlockState operand) {
            return operand.isRandomlyTicking() || operand.getFluidState().isRandomlyTicking();
         }
      };
      countingFlags.add(RANDOM_TICKING);
      NUM_TRACKED_FLAGS = countingFlags.size();
      TRACKED_FLAGS = countingFlags.toArray(new TrackedBlockStatePredicate[NUM_TRACKED_FLAGS]);
      ArrayList<TrackedBlockStatePredicate> flags = new ArrayList<>(countingFlags);
      FLAGS = flags.toArray(new TrackedBlockStatePredicate[0]);
   }
}
