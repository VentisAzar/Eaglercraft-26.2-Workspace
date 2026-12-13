package net.caffeinemc.mods.sodium.client.render.chunk.occlusion;

import net.caffeinemc.mods.sodium.client.util.collections.BitArray;
import net.minecraft.client.renderer.chunk.VisibilitySet;
import net.minecraft.core.Direction;

public class DirectionalVisGraph {
   private static final int SIZE = 4096;
   private static final int STACK_SIZE = 48;
   private static final int DX = 1;
   private static final int DY = 256;
   private static final int DZ = 16;
   private static final int X_MASK = 15;
   private static final int Y_MASK = 3840;
   private static final int Z_MASK = 240;
   private static final int[] DIRECTION_SETS = new int[]{21, 22, 25, 37};
   private final BitArray blocks = new BitArray(4096);
   private int filled = 0;

   private static int getIndex(int x, int y, int z) {
      return x | z << 4 | y << 8;
   }

   public void setOpaque(int x, int y, int z) {
      this.blocks.set(getIndex(x, y, z));
      this.filled++;
   }

   public VisibilitySet[] resolve() {
      if (this.filled == 4096) {
         VisibilitySet visibilitySet = new VisibilitySet();
         visibilitySet.setAll(false);
         return new VisibilitySet[]{visibilitySet};
      }

      if (this.filled < 256) {
         VisibilitySet visibilitySet = new VisibilitySet();
         visibilitySet.setAll(true);
         return new VisibilitySet[]{visibilitySet};
      }

      VisibilitySet[] results = new VisibilitySet[DIRECTION_SETS.length];

      for (int i = 0; i < DIRECTION_SETS.length; i++) {
         results[i] = this.resolveWithDirections(DIRECTION_SETS[i]);
      }

      return results;
   }

   private VisibilitySet resolveWithDirections(int directionSet) {
      VisibilitySet visibilitySet = new VisibilitySet();
      int originDirections = ~directionSet & 63;
      short[] stackPos = new short[48];
      byte[] stackDirs = new byte[48];

      for (int i = 0; i < 3; i++) {
         int originDirection = Integer.numberOfTrailingZeros(originDirections);
         originDirections &= ~(1 << originDirection);
         int minX = 0;
         int minY = 0;
         int minZ = 0;
         int maxX = 15;
         int maxY = 15;
         int maxZ = 15;
         switch (originDirection) {
            case 0:
               maxY = 0;
               break;
            case 1:
               minY = 15;
               break;
            case 2:
               maxZ = 0;
               break;
            case 3:
               minZ = 15;
               break;
            case 4:
               maxX = 0;
               break;
            case 5:
               minX = 15;
         }

         BitArray visited = this.blocks.copy();

         for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
               for (int z = minZ; z <= maxZ; z++) {
                  int originIndex = getIndex(x, y, z);
                  if (!visited.getAndSet(originIndex)) {
                     this.search(visited, visibilitySet, stackPos, stackDirs, originDirection, directionSet, originIndex);
                  }
               }
            }
         }
      }

      return visibilitySet;
   }

   private void search(BitArray visited, VisibilitySet visibilitySet, short[] stackPos, byte[] stackDirs, int originFace, int directionSet, int originIndex) {
      int stackSize = 0;
      stackPos[stackSize++] = (short)originIndex;
      stackDirs[0] = (byte)directionSet;
      int connectedFaces = GraphDirectionSet.of(~directionSet);

      while (stackSize > 0) {
         int stackIndex = stackSize - 1;
         int remainingDirs = stackDirs[stackIndex];
         if (remainingDirs == 0) {
            stackSize--;
         } else {
            int nextDir = Integer.numberOfTrailingZeros(remainingDirs);
            stackDirs[stackIndex] &= (byte)(~(1 << nextDir));
            int currentIndex = stackPos[stackIndex];
            int neighborIndex;
            boolean reachedFace;
            switch (nextDir) {
               case 0:
                  neighborIndex = currentIndex - 256;
                  reachedFace = (neighborIndex & 3840) == 3840;
                  break;
               case 1:
                  neighborIndex = currentIndex + 256;
                  reachedFace = (neighborIndex & 3840) == 0;
                  break;
               case 2:
                  neighborIndex = currentIndex - 16;
                  reachedFace = (neighborIndex & 240) == 240;
                  break;
               case 3:
                  neighborIndex = currentIndex + 16;
                  reachedFace = (neighborIndex & 240) == 0;
                  break;
               case 4:
                  neighborIndex = currentIndex - 1;
                  reachedFace = (neighborIndex & 15) == 15;
                  break;
               case 5:
                  neighborIndex = currentIndex + 1;
                  reachedFace = (neighborIndex & 15) == 0;
                  break;
               default:
                  throw new IllegalStateException("Unexpected graph direction: " + nextDir);
            }

            if (reachedFace) {
               connectedFaces |= GraphDirectionSet.of(nextDir);
               if (connectedFaces == directionSet) {
                  break;
               }
            } else if (!visited.getAndSet(neighborIndex)) {
               stackPos[stackSize] = (short)neighborIndex;
               stackDirs[stackSize] = (byte)directionSet;
               stackSize++;
            }
         }
      }

      Direction originFaceEnum = GraphDirection.toEnum(originFace);

      for (int direction = 0; direction < 6; direction++) {
         if (GraphDirectionSet.contains(connectedFaces, direction)) {
            visibilitySet.set(originFaceEnum, GraphDirection.toEnum(direction), true);
         }
      }

      visibilitySet.set(originFaceEnum, originFaceEnum, true);
   }
}
