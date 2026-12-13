package biomesoplenty.worldgen.feature.misc;

import biomesoplenty.api.block.BOPBlocks;
import biomesoplenty.util.SimpleBlockPredicate;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndscraperFeature extends Feature<NoneFeatureConfiguration> {
   protected SimpleBlockPredicate placeOn = (world, pos) -> world.getBlockState(pos).getBlock() == Blocks.END_STONE;
   protected SimpleBlockPredicate replace = (world, pos) -> TreeFeature.isAirOrLeaves(world, pos)
      || world.getBlockState(pos).is(BlockTags.REPLACEABLE_BY_TREES)
      || world.getBlockState(pos).getBlock() instanceof VegetationBlock
      || world.getBlockState(pos).getBlock() == BOPBlocks.NULL_END_STONE
      || world.getBlockState(pos).getBlock() == BOPBlocks.UNMAPPED_END_STONE;

   public EndscraperFeature(Codec<NoneFeatureConfiguration> deserializer) {
      super(deserializer);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
      WorldGenLevel world = featurePlaceContext.level();
      ChunkGenerator chunkGenerator = featurePlaceContext.chunkGenerator();
      RandomSource rand = featurePlaceContext.random();
      BlockPos startPos = featurePlaceContext.origin();
      NoneFeatureConfiguration config = (NoneFeatureConfiguration)featurePlaceContext.config();

      while (startPos.getY() >= world.getMinY() + 1 && this.replace.matches(world, startPos)) {
         startPos = startPos.below();
      }

      int size = 9 - 3 * rand.nextInt(2) + 3 * rand.nextInt(4);
      int stories = 1 + rand.nextInt(6);
      int roomHeight = 8;
      int height = stories * roomHeight + 1;
      if (!this.placeOn.matches(world, startPos.offset(size / 2, 0, size / 2))) {
         return false;
      }

      if (!this.checkSpace(world, startPos.above(), size, height)) {
         return false;
      }

      BlockPos pos = startPos.above();

      for (int x = -1; x <= size + 1; x++) {
         for (int z = -1; z <= size + 1; z++) {
            int depth = 4 + rand.nextInt(4);
            if (x != -1 && x != size + 1 || z != -1 && z != size + 1) {
               for (int y = 0; y <= depth; y++) {
                  this.setBlock(world, startPos.offset(x, -y, z), Blocks.END_STONE.defaultBlockState());
               }
            }
         }
      }

      for (int i = 0; i < stories; i++) {
         int roomType = rand.nextInt(16);
         switch (roomType) {
            case 0:
            case 1:
            case 2:
            case 3:
            default:
               this.generateEmptyRoom(world, pos.above(i * roomHeight), size, roomHeight, false);
               break;
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
               this.generateChainRoom(world, pos.above(i * roomHeight), size, roomHeight);
               break;
            case 9:
            case 10:
            case 11:
               this.generateDoorRoom(world, pos.above(i * roomHeight), size, roomHeight);
               break;
            case 12:
            case 13:
               this.generateChorusFruitRoom(world, pos.above(i * roomHeight), size, roomHeight);
               break;
            case 14:
               this.generatePoolRoom(world, pos.above(i * roomHeight), size, roomHeight);
               break;
            case 15:
               this.generateBackroom(world, pos.above(i * roomHeight), size, roomHeight);
         }
      }

      for (int x = 0; x <= size; x++) {
         for (int z = 0; z <= size; z++) {
            if (x != 0 && x != size && z != 0 && z != size) {
               this.setBlock(world, startPos.offset(x, height, z), ((Block)Blocks.CUT_COPPER_SLAB.waxed().weathered()).defaultBlockState());
            } else {
               BlockState edgeBlock = ((Block)Blocks.CUT_COPPER.waxed().weathered()).defaultBlockState();
               if (world.getRandom().nextInt(2) == 0) {
                  edgeBlock = ((Block)Blocks.COPPER_BLOCK.waxed().weathered()).defaultBlockState();
               }

               this.setBlock(world, startPos.offset(x, height, z), edgeBlock);
            }

            if (x == 0 && z == 0) {
               this.setBlock(
                  world,
                  startPos.offset(x, height + 1, z),
                  (BlockState)((BlockState)((Block)Blocks.COPPER_BARS.waxed().weathered()).defaultBlockState().setValue(IronBarsBlock.SOUTH, true))
                     .setValue(IronBarsBlock.EAST, true)
               );
            } else if (x == 0 && z == size) {
               this.setBlock(
                  world,
                  startPos.offset(x, height + 1, z),
                  (BlockState)((BlockState)((Block)Blocks.COPPER_BARS.waxed().weathered()).defaultBlockState().setValue(IronBarsBlock.NORTH, true))
                     .setValue(IronBarsBlock.EAST, true)
               );
            } else if (x == size && z == 0) {
               this.setBlock(
                  world,
                  startPos.offset(x, height + 1, z),
                  (BlockState)((BlockState)((Block)Blocks.COPPER_BARS.waxed().weathered()).defaultBlockState().setValue(IronBarsBlock.SOUTH, true))
                     .setValue(IronBarsBlock.WEST, true)
               );
            } else if (x == size && z == size) {
               this.setBlock(
                  world,
                  startPos.offset(x, height + 1, z),
                  (BlockState)((BlockState)((Block)Blocks.COPPER_BARS.waxed().weathered()).defaultBlockState().setValue(IronBarsBlock.NORTH, true))
                     .setValue(IronBarsBlock.WEST, true)
               );
            } else {
               if (x == 0 || x == size) {
                  this.setBlock(
                     world,
                     startPos.offset(x, height + 1, z),
                     (BlockState)((BlockState)((Block)Blocks.COPPER_BARS.waxed().weathered()).defaultBlockState().setValue(IronBarsBlock.NORTH, true))
                        .setValue(IronBarsBlock.SOUTH, true)
                  );
               }

               if (z == 0 || z == size) {
                  this.setBlock(
                     world,
                     startPos.offset(x, height + 1, z),
                     (BlockState)((BlockState)((Block)Blocks.COPPER_BARS.waxed().weathered()).defaultBlockState().setValue(IronBarsBlock.EAST, true))
                        .setValue(IronBarsBlock.WEST, true)
                  );
               }
            }
         }
      }

      return true;
   }

   public void generateEmptyRoom(WorldGenLevel world, BlockPos pos, int size, int roomHeight, boolean windowsOpen) {
      for (int x = 0; x <= size; x++) {
         for (int z = 0; z <= size; z++) {
            BlockState separatorBlock = ((Block)Blocks.CUT_COPPER.waxed().weathered()).defaultBlockState();
            if (world.getRandom().nextInt(2) == 0) {
               separatorBlock = ((Block)Blocks.COPPER_BLOCK.waxed().weathered()).defaultBlockState();
            }

            this.setBlock(world, pos.offset(x, 0, z), separatorBlock);
         }
      }

      pos = pos.above();

      for (int x = 0; x <= size; x++) {
         for (int z = 0; z <= size; z++) {
            for (int y = 0; y <= roomHeight - 2; y++) {
               BlockState wallBlock = Blocks.AIR.defaultBlockState();
               if (x == 0) {
                  if (z % 3 != 1 && z % 3 != 2) {
                     if (world.getRandom().nextInt(5) == 0) {
                        wallBlock = Blocks.END_STONE.defaultBlockState();
                     } else {
                        wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                     }
                  } else if (y % 3 == 1) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.WEST))
                           .setValue(TrapDoorBlock.HALF, Half.BOTTOM))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (y % 3 == 2) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.WEST))
                           .setValue(TrapDoorBlock.HALF, Half.TOP))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (world.getRandom().nextInt(5) == 0) {
                     wallBlock = Blocks.END_STONE.defaultBlockState();
                  } else {
                     wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                  }
               }

               if (x == size) {
                  if (z % 3 != 1 && z % 3 != 2) {
                     if (world.getRandom().nextInt(5) == 0) {
                        wallBlock = Blocks.END_STONE.defaultBlockState();
                     } else {
                        wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                     }
                  } else if (y % 3 == 1) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.EAST))
                           .setValue(TrapDoorBlock.HALF, Half.BOTTOM))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (y % 3 == 2) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.EAST))
                           .setValue(TrapDoorBlock.HALF, Half.TOP))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (world.getRandom().nextInt(5) == 0) {
                     wallBlock = Blocks.END_STONE.defaultBlockState();
                  } else {
                     wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                  }
               }

               if (z == 0) {
                  if (x % 3 != 1 && x % 3 != 2) {
                     if (world.getRandom().nextInt(5) == 0) {
                        wallBlock = Blocks.END_STONE.defaultBlockState();
                     } else {
                        wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                     }
                  } else if (y % 3 == 1) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.NORTH))
                           .setValue(TrapDoorBlock.HALF, Half.BOTTOM))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (y % 3 == 2) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.NORTH))
                           .setValue(TrapDoorBlock.HALF, Half.TOP))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (world.getRandom().nextInt(5) == 0) {
                     wallBlock = Blocks.END_STONE.defaultBlockState();
                  } else {
                     wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                  }
               }

               if (z == size) {
                  if (x % 3 != 1 && x % 3 != 2) {
                     if (world.getRandom().nextInt(5) == 0) {
                        wallBlock = Blocks.END_STONE.defaultBlockState();
                     } else {
                        wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                     }
                  } else if (y % 3 == 1) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.SOUTH))
                           .setValue(TrapDoorBlock.HALF, Half.BOTTOM))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (y % 3 == 2) {
                     wallBlock = (BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_TRAPDOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(TrapDoorBlock.FACING, Direction.SOUTH))
                           .setValue(TrapDoorBlock.HALF, Half.TOP))
                        .setValue(TrapDoorBlock.OPEN, !windowsOpen);
                  } else if (world.getRandom().nextInt(5) == 0) {
                     wallBlock = Blocks.END_STONE.defaultBlockState();
                  } else {
                     wallBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
                  }
               }

               if (!wallBlock.isAir()) {
                  this.setBlock(world, pos.offset(x, y, z), wallBlock);
               }
            }
         }
      }
   }

   public void generateChainRoom(WorldGenLevel world, BlockPos pos, int size, int roomHeight) {
      this.generateEmptyRoom(world, pos, size, roomHeight, false);

      for (int x = 1; x <= size - 1; x++) {
         for (int z = 1; z <= size - 1; z++) {
            if (world.getRandom().nextInt(4) == 0) {
               int chainHeight = world.getRandom().nextInt(roomHeight);

               for (int y = 0; y < chainHeight; y++) {
                  this.setBlock(world, pos.offset(x, roomHeight - 1 - y, z), ((Block)Blocks.COPPER_CHAIN.waxed().weathered()).defaultBlockState());
               }
            }
         }
      }
   }

   public void generateDoorRoom(WorldGenLevel world, BlockPos pos, int size, int roomHeight) {
      this.generateEmptyRoom(world, pos, size, roomHeight, false);

      for (int x = 1; x <= size - 1; x++) {
         for (int z = 1; z <= size - 1; z++) {
            if ((x % 3 == 1 || x % 3 == 2) && (z % 3 == 1 || z % 3 == 2)) {
               this.setBlock(world, pos.offset(x, roomHeight - 1, z), ((Block)Blocks.CHISELED_COPPER.waxed().weathered()).defaultBlockState());
            }

            if (x % 3 == 0 && z % 3 == 0) {
               Direction direction = Plane.HORIZONTAL.getRandomDirection(world.getRandom());
               DoorHingeSide hingeSide = DoorHingeSide.LEFT;
               boolean open = false;
               if (world.getRandom().nextInt(2) == 0) {
                  hingeSide = DoorHingeSide.RIGHT;
               }

               if (world.getRandom().nextInt(2) == 0) {
                  open = true;
               }

               this.setBlock(
                  world,
                  pos.offset(x, 1, z),
                  (BlockState)((BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_DOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER))
                           .setValue(DoorBlock.FACING, direction))
                        .setValue(DoorBlock.HINGE, hingeSide))
                     .setValue(DoorBlock.OPEN, open)
               );
               this.setBlock(
                  world,
                  pos.offset(x, 2, z),
                  (BlockState)((BlockState)((BlockState)((BlockState)((Block)Blocks.COPPER_DOOR.waxed().weathered())
                              .defaultBlockState()
                              .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER))
                           .setValue(DoorBlock.FACING, direction))
                        .setValue(DoorBlock.HINGE, hingeSide))
                     .setValue(DoorBlock.OPEN, open)
               );
            }
         }
      }
   }

   public void generateChorusFruitRoom(WorldGenLevel world, BlockPos pos, int size, int roomHeight) {
      this.generateEmptyRoom(world, pos, size, roomHeight, false);

      for (int x = 1; x <= size - 1; x++) {
         for (int z = 1; z <= size - 1; z++) {
            BlockState floorBlock = Blocks.END_STONE_BRICKS.defaultBlockState();
            if (world.getRandom().nextInt(3) == 0) {
               floorBlock = Blocks.END_STONE.defaultBlockState();
            }

            if (x == 1 || x == size - 1 || z == 1 || z == size - 1) {
               this.setBlock(world, pos.offset(x, 1, z), floorBlock);
            } else if (x % 3 == 0 && z % 3 == 0) {
               this.setBlock(world, pos.offset(x, 1, z), Blocks.END_STONE.defaultBlockState());
               this.setBlock(world, pos.offset(x, 2, z), Blocks.CHORUS_FLOWER.defaultBlockState());
            } else if (x % 3 != 0 && z % 3 != 0) {
               this.setBlock(world, pos.offset(x, 1, z), Blocks.PURPUR_PILLAR.defaultBlockState());
            } else {
               this.setBlock(world, pos.offset(x, 1, z), floorBlock);
            }
         }
      }
   }

   public void generatePoolRoom(WorldGenLevel world, BlockPos pos, int size, int roomHeight) {
      this.generateEmptyRoom(world, pos, size, roomHeight, true);

      for (int x = 1; x <= size - 1; x++) {
         for (int z = 1; z <= size - 1; z++) {
            if (x != 1 && x != size - 1 && z != 1 && z != size - 1) {
               this.setBlock(world, pos.offset(x, 1, z), Blocks.WATER.defaultBlockState());
            } else {
               this.setBlock(
                  world,
                  pos.offset(x, 1, z),
                  (BlockState)((Block)Blocks.COPPER_GRATE.waxed().weathered()).defaultBlockState().setValue(WaterloggedTransparentBlock.WATERLOGGED, true)
               );
            }
         }
      }
   }

   public void generateBackroom(WorldGenLevel world, BlockPos pos, int size, int roomHeight) {
      this.generateEmptyRoom(world, pos, size, roomHeight, false);

      for (int x = 1; x <= size - 1; x++) {
         for (int z = 1; z <= size - 1; z++) {
            for (int y = 1; y <= roomHeight - 1; y++) {
               if (x == 1 || x == size - 1 || z == 1 || z == size - 1) {
                  this.setBlock(world, pos.offset(x, y, z), Blocks.END_STONE.defaultBlockState());
               }
            }
         }
      }

      for (int x = 2; x <= size - 2; x++) {
         for (int z = 2; z <= size - 2; z++) {
            this.setBlock(world, pos.offset(x, 1, z), BOPBlocks.ALGAL_END_STONE.defaultBlockState());
         }
      }

      for (int x = 2; x <= size - 2; x++) {
         for (int z = 2; z <= size - 2; z++) {
            if (z % 3 == 0 && x != 2 && x != size - 2) {
               if (x % 3 == 1) {
                  this.setBlock(
                     world, pos.offset(x, roomHeight - 1, z), (BlockState)Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.EAST)
                  );
                  this.setBlock(world, pos.offset(x, roomHeight - 2, z), BOPBlocks.WISPJELLY.defaultBlockState());
               } else if (x % 3 == 2) {
                  this.setBlock(
                     world, pos.offset(x, roomHeight - 1, z), (BlockState)Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.WEST)
                  );
                  this.setBlock(world, pos.offset(x, roomHeight - 2, z), BOPBlocks.WISPJELLY.defaultBlockState());
               } else {
                  this.setBlock(world, pos.offset(x, roomHeight - 1, z), Blocks.END_STONE.defaultBlockState());
                  this.setBlock(world, pos.offset(x, roomHeight - 2, z), Blocks.END_STONE.defaultBlockState());
               }
            } else {
               this.setBlock(world, pos.offset(x, roomHeight - 1, z), Blocks.END_STONE.defaultBlockState());
               this.setBlock(world, pos.offset(x, roomHeight - 2, z), Blocks.END_STONE.defaultBlockState());
            }
         }
      }

      int wallLength = size / 3 - 1;
      int wallDistance = size / 3 - 2;

      for (int x = 0; x < wallLength; x++) {
         for (int y = 1; y <= roomHeight - 3; y++) {
            this.setBlock(world, pos.offset(2 + x, y, 2 + wallDistance), BOPBlocks.UNMAPPED_END_STONE.defaultBlockState());
            this.setBlock(world, pos.offset(size - 2 - x, y, 2 + wallDistance), BOPBlocks.UNMAPPED_END_STONE.defaultBlockState());
         }

         for (int y = 1; y <= roomHeight - 4; y++) {
            this.setBlock(world, pos.offset(2 + x, y, size - 2 - wallDistance), BOPBlocks.UNMAPPED_END_STONE.defaultBlockState());
            this.setBlock(world, pos.offset(size - 2 - x, y, size - 2 - wallDistance), BOPBlocks.UNMAPPED_END_STONE.defaultBlockState());
         }
      }
   }

   public boolean setBlock(WorldGenLevel world, BlockPos pos, BlockState state) {
      if (this.replace.matches(world, pos)) {
         super.setBlock(world, pos, state);
         return true;
      } else {
         return false;
      }
   }

   public boolean checkSpace(WorldGenLevel world, BlockPos pos, int size, int height) {
      for (int y = 0; y <= height; y++) {
         for (int x = -1; x <= size + 1; x++) {
            for (int z = -1; z <= size + 1; z++) {
               BlockPos pos1 = pos.offset(x, y, z);
               if (pos1.getY() >= 255 || !this.replace.matches(world, pos1) || !this.respectsCutoff((WorldGenRegion)world, pos1)) {
                  return false;
               }
            }
         }
      }

      return true;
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
