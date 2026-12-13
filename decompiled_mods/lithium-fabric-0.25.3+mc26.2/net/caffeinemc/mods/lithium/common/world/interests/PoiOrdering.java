package net.caffeinemc.mods.lithium.common.world.interests;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.level.ChunkPos;

public interface PoiOrdering {
   default boolean isOrdered(BlockPos center, PoiManager poiManager, List<BlockPos> positions) {
      if (!positions.isEmpty()) {
         BlockPos curr = positions.getFirst();

         for (int i = 1; i < positions.size(); i++) {
            BlockPos next = positions.get(i);
            int order = this.compare(center, poiManager, curr, next);
            if (order != 1) {
               return false;
            }

            curr = next;
         }
      }

      return true;
   }

   default void checkOrderOrThrow(BlockPos center, PoiManager poiManager, List<BlockPos> positions) {
      if (!positions.isEmpty()) {
         BlockPos curr = positions.getFirst();

         for (int i = 1; i < positions.size(); i++) {
            BlockPos next = positions.get(i);
            int order = this.compare(center, poiManager, curr, next);
            if (order != -1) {
               if (order == 0) {
                  order = this.compare(center, poiManager, curr, next);
                  throw new IllegalStateException("Positions are equal at index " + i + ": " + curr + " == " + next);
               }

               order = this.compare(center, poiManager, curr, next);
               throw new IllegalStateException(
                  "Positions are ordered incorrectly at index "
                     + i
                     + ": "
                     + curr
                     + " < "
                     + next
                     + "! Offsets: curr=("
                     + (curr.getX() - center.getX())
                     + ", "
                     + (curr.getY() - center.getY())
                     + ", "
                     + (curr.getZ() - center.getZ())
                     + "), next=("
                     + (next.getX() - center.getX())
                     + ", "
                     + (next.getY() - center.getY())
                     + ", "
                     + (next.getZ() - center.getZ())
                     + ")"
               );
            }

            curr = next;
         }
      }
   }

   default Comparator<BlockPos> getAsComparator(BlockPos center, PoiManager poiManager) {
      return (posA, posB) -> this.compare(center, poiManager, posA, posB);
   }

   int compare(BlockPos var1, PoiManager var2, BlockPos var3, BlockPos var4);

   record InChunk() implements PoiOrdering {
      public static final PoiOrdering.InChunk INSTANCE = new PoiOrdering.InChunk();

      @Override
      public int compare(BlockPos center, PoiManager poiManager, BlockPos posA, BlockPos posB) {
         if (posA.equals(posB)) {
            return 0;
         } else {
            int aChunkZ = posA.getZ() >> 4;
            int bChunkZ = posB.getZ() >> 4;
            int orderZ = Integer.compare(aChunkZ, bChunkZ);
            if (orderZ != 0) {
               throw new IllegalStateException(
                  "Positions are not in the same chunk: " + posA + " in " + ChunkPos.containing(posA) + " vs " + posB + " in " + ChunkPos.containing(posB)
               );
            } else {
               int aChunkX = posA.getX() >> 4;
               int bChunkX = posB.getX() >> 4;
               int orderX = Integer.compare(aChunkX, bChunkX);
               if (orderX != 0) {
                  throw new IllegalStateException(
                     "Positions are not in the same chunk: " + posA + " in " + ChunkPos.containing(posA) + " vs " + posB + " in " + ChunkPos.containing(posB)
                  );
               } else {
                  int aChunkY = posA.getY() >> 4;
                  int bChunkY = posB.getY() >> 4;
                  int orderY = Integer.compare(aChunkY, bChunkY);
                  if (orderY != 0) {
                     return orderY;
                  } else {
                     Optional<PoiSection> poiSection = poiManager.getOrLoad(SectionPos.asLong(posA));
                     if (poiSection.isEmpty()) {
                        throw new IllegalStateException("PoiManager " + poiManager + " has no section at position " + posA);
                     } else {
                        PoiSection poiSection1 = poiSection.get();
                        List<PoiRecord> retrievedRecords = poiSection1.getRecords(a -> true, Occupancy.ANY)
                           .filter(poiRecord -> poiRecord.getPos().equals(posA) || poiRecord.getPos().equals(posB))
                           .toList();
                        if (retrievedRecords.size() != 2) {
                           throw new IllegalStateException("Expected two POI records at " + posA + ", " + posB + ", found " + retrievedRecords.size());
                        } else if (retrievedRecords.getFirst().getPos().equals(posA)) {
                           return -1;
                        } else if (retrievedRecords.getFirst().getPos().equals(posB)) {
                           return 1;
                        } else {
                           throw new IllegalStateException(
                              "Expected two differing poi positions matching " + posA + ", " + posB + ", found " + retrievedRecords
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   record InSquare() implements PoiOrdering {
      public static final PoiOrdering.InSquare INSTANCE = new PoiOrdering.InSquare();

      @Override
      public int compare(BlockPos center, PoiManager poiManager, BlockPos posA, BlockPos posB) {
         int aChunkZ = posA.getZ() >> 4;
         int bChunkZ = posB.getZ() >> 4;
         int orderZ = Integer.compare(aChunkZ, bChunkZ);
         if (orderZ != 0) {
            return orderZ;
         }

         int aChunkX = posA.getX() >> 4;
         int bChunkX = posB.getX() >> 4;
         int orderX = Integer.compare(aChunkX, bChunkX);
         return orderX != 0 ? orderX : PoiOrdering.InChunk.INSTANCE.compare(center, poiManager, posA, posB);
      }
   }

   record L2ThenInSquare() implements PoiOrdering {
      public static final PoiOrdering.L2ThenInSquare INSTANCE = new PoiOrdering.L2ThenInSquare();

      @Override
      public int compare(BlockPos center, PoiManager poiManager, BlockPos posA, BlockPos posB) {
         double distASq = center.distSqr(posA);
         double distBSq = center.distSqr(posB);
         int orderDist = Double.compare(distASq, distBSq);
         return orderDist != 0 ? orderDist : PoiOrdering.InSquare.INSTANCE.compare(center, poiManager, posA, posB);
      }
   }

   record L2ThenMinYThenInSquare() implements PoiOrdering {
      public static final PoiOrdering.L2ThenMinYThenInSquare INSTANCE = new PoiOrdering.L2ThenMinYThenInSquare();

      @Override
      public int compare(BlockPos center, PoiManager poiManager, BlockPos posA, BlockPos posB) {
         double distASq = center.distSqr(posA);
         double distBSq = center.distSqr(posB);
         int orderDist = Double.compare(distASq, distBSq);
         if (orderDist != 0) {
            return orderDist;
         }

         int orderY = Integer.compare(posA.getY(), posB.getY());
         return orderY != 0 ? orderY : PoiOrdering.InSquare.INSTANCE.compare(center, poiManager, posA, posB);
      }
   }
}
