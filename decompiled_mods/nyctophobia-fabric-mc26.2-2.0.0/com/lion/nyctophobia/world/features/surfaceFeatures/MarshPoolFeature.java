package com.lion.nyctophobia.world.features.surfaceFeatures;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MarshPoolFeature extends Feature<NoneFeatureConfiguration> {
   private static final int COLUMNS_MIN = 6;
   private static final int COLUMNS_EXTRA = 13;
   private static final int GROW_REACH = 5;
   private static final int ROLL = 1;
   private static final int RIM_MAX = 2;
   private static final int SCAN_UP = 6;
   private static final int SCAN_DOWN = 8;
   private static final int REACH = 6;
   private static final int SPAN = 13;
   private static final int NO_GROUND = Integer.MIN_VALUE;
   private static final int UNKNOWN = Integer.MAX_VALUE;
   private static final int[] STEP_X = new int[]{1, -1, 0, 0};
   private static final int[] STEP_Z = new int[]{0, 0, 1, -1};

   public MarshPoolFeature(Codec<NoneFeatureConfiguration> configCodec) {
      super(configCodec);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel world = context.level();
      BlockPos origin = context.origin();
      RandomSource random = context.random();
      MutableBlockPos mutable = new MutableBlockPos();
      int x = origin.getX();
      int z = origin.getZ();
      int[] ground = new int[169];
      Arrays.fill(ground, Integer.MAX_VALUE);
      int base = world.getHeight(Types.OCEAN_FLOOR, x, z);
      ground[index(0, 0)] = groundAt(world, mutable, x, z, base + 6, base - 8);
      if (ground[index(0, 0)] != Integer.MIN_VALUE && isMarshSurface(world.getBlockState(mutable.set(x, ground[index(0, 0)] - 1, z)))) {
         base = ground[index(0, 0)];
         int waterY = base - 1;
         boolean[] puddle = new boolean[169];
         int[] members = new int[338];
         int count = grow(world, mutable, random, ground, puddle, members, x, z, base);
         if (count < 6) {
            return false;
         }

         if (!dam(world, mutable, puddle, members, count, x, z, base, waterY)) {
            return false;
         }

         for (int i = 0; i < count; i++) {
            fillPuddle(world, mutable, x + members[i * 2], z + members[i * 2 + 1], base, waterY);
         }

         muddyShore(world, mutable, random, puddle, members, count, x, z, base);
         return true;
      } else {
         return false;
      }
   }

   private static int grow(
      WorldGenLevel world, MutableBlockPos mutable, RandomSource random, int[] ground, boolean[] puddle, int[] members, int x, int z, int base
   ) {
      puddle[index(0, 0)] = true;
      int count = 1;
      int target = 6 + random.nextInt(13);

      for (int attempt = target * 6; count < target && attempt > 0; attempt--) {
         int from = random.nextInt(count) * 2;
         int step = random.nextInt(STEP_X.length);
         int dx = members[from] + STEP_X[step];
         int dz = members[from + 1] + STEP_Z[step];
         if (dx * dx + dz * dz <= 25 && !puddle[index(dx, dz)]) {
            int level = groundOf(world, mutable, ground, x, z, dx, dz, base);
            if (level != Integer.MIN_VALUE && Math.abs(level - base) <= 1 && isMarshSurface(world.getBlockState(mutable.set(x + dx, level - 1, z + dz)))) {
               puddle[index(dx, dz)] = true;
               members[count * 2] = dx;
               members[count * 2 + 1] = dz;
               count++;
            }
         }
      }

      return count;
   }

   private static boolean dam(WorldGenLevel world, MutableBlockPos mutable, boolean[] puddle, int[] members, int count, int x, int z, int base, int waterY) {
      for (int i = 0; i < count; i++) {
         for (int step = 0; step < STEP_X.length; step++) {
            int dx = members[i * 2] + STEP_X[step];
            int dz = members[i * 2 + 1] + STEP_Z[step];
            if (!puddle[index(dx, dz)]) {
               int level = groundAt(world, mutable, x + dx, z + dz, base + 6, base - 8);
               if (level == Integer.MIN_VALUE || waterY - level + 1 > 2) {
                  return false;
               }

               for (int y = level; y <= waterY; y++) {
                  world.setBlock(mutable.set(x + dx, y, z + dz), Blocks.MUD.defaultBlockState(), 2);
               }
            }
         }
      }

      return true;
   }

   private static void fillPuddle(WorldGenLevel world, MutableBlockPos mutable, int x, int z, int base, int waterY) {
      for (int y = waterY + 1; y <= base + 1; y++) {
         mutable.set(x, y, z);
         if (!world.getBlockState(mutable).isAir()) {
            world.setBlock(mutable, Blocks.AIR.defaultBlockState(), 2);
         }
      }

      world.setBlock(mutable.set(x, waterY, z), Blocks.WATER.defaultBlockState(), 2);
      world.setBlock(mutable.set(x, waterY - 1, z), Blocks.MUD.defaultBlockState(), 2);
   }

   private static void muddyShore(
      WorldGenLevel world, MutableBlockPos mutable, RandomSource random, boolean[] puddle, int[] members, int count, int x, int z, int base
   ) {
      for (int i = 0; i < count; i++) {
         for (int nx = members[i * 2] - 1; nx <= members[i * 2] + 1; nx++) {
            for (int nz = members[i * 2 + 1] - 1; nz <= members[i * 2 + 1] + 1; nz++) {
               if (Math.abs(nx) <= 6 && Math.abs(nz) <= 6 && !puddle[index(nx, nz)] && random.nextInt(4) != 0) {
                  int level = groundAt(world, mutable, x + nx, z + nz, base + 6, base - 8);
                  if (level != Integer.MIN_VALUE && Math.abs(level - base) <= 1) {
                     mutable.set(x + nx, level - 1, z + nz);
                     if (isMarshSurface(world.getBlockState(mutable))) {
                        world.setBlock(mutable, Blocks.MUD.defaultBlockState(), 2);
                     }
                  }
               }
            }
         }
      }
   }

   private static int groundOf(WorldGenLevel world, MutableBlockPos mutable, int[] ground, int x, int z, int dx, int dz, int base) {
      int at = index(dx, dz);
      if (ground[at] == Integer.MAX_VALUE) {
         ground[at] = groundAt(world, mutable, x + dx, z + dz, base + 6, base - 8);
      }

      return ground[at];
   }

   private static int groundAt(WorldGenLevel world, MutableBlockPos mutable, int x, int z, int top, int bottom) {
      for (int y = top; y >= bottom; y--) {
         BlockState state = world.getBlockState(mutable.set(x, y, z));
         if (!state.is(BlockTags.LEAVES)) {
            if (state.is(BlockTags.LOGS)) {
               return Integer.MIN_VALUE;
            }

            if (state.blocksMotion()) {
               return y + 1;
            }
         }
      }

      return Integer.MIN_VALUE;
   }

   private static boolean isMarshSurface(BlockState state) {
      return state.is(Blocks.GRASS_BLOCK)
         || state.is(Blocks.DIRT)
         || state.is(Blocks.COARSE_DIRT)
         || state.is(Blocks.ROOTED_DIRT)
         || state.is(Blocks.MOSS_BLOCK)
         || state.is(Blocks.MUD);
   }

   private static int index(int dx, int dz) {
      return (dx + 6) * 13 + dz + 6;
   }
}
