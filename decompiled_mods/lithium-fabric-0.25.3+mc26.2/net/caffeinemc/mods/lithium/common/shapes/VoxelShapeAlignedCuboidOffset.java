package net.caffeinemc.mods.lithium.common.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.caffeinemc.mods.lithium.common.shapes.lists.OffsetFractionalDoubleList;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class VoxelShapeAlignedCuboidOffset extends VoxelShapeAlignedCuboid {
   private final double xOffset;
   private final double yOffset;
   private final double zOffset;

   public VoxelShapeAlignedCuboidOffset(VoxelShapeAlignedCuboid originalShape, DiscreteVoxelShape voxels, double xOffset, double yOffset, double zOffset) {
      super(
         voxels,
         originalShape.minX + xOffset,
         originalShape.minY + yOffset,
         originalShape.minZ + zOffset,
         originalShape.maxX + xOffset,
         originalShape.maxY + yOffset,
         originalShape.maxZ + zOffset,
         originalShape.xyzResolution
      );
      if (originalShape instanceof VoxelShapeAlignedCuboidOffset) {
         this.xOffset = ((VoxelShapeAlignedCuboidOffset)originalShape).xOffset + xOffset;
         this.yOffset = ((VoxelShapeAlignedCuboidOffset)originalShape).yOffset + yOffset;
         this.zOffset = ((VoxelShapeAlignedCuboidOffset)originalShape).zOffset + zOffset;
      } else {
         this.xOffset = xOffset;
         this.yOffset = yOffset;
         this.zOffset = zOffset;
      }
   }

   @Override
   public double collideX(AxisCycle cycleDirection, AABB moving, double maxDist) {
      if (Math.abs(maxDist) < 1.0E-7) {
         return 0.0;
      }

      return switch (cycleDirection) {
         case NONE -> limitMovement(
            maxDist,
            this.getXSegments(),
            this.xOffset,
            moving.minX,
            moving.maxX,
            moving.minY,
            moving.maxY,
            moving.minZ,
            moving.maxZ,
            this.minX,
            this.maxX,
            this.minY,
            this.maxY,
            this.minZ,
            this.maxZ
         );
         case FORWARD -> limitMovement(
            maxDist,
            this.getZSegments(),
            this.zOffset,
            moving.minZ,
            moving.maxZ,
            moving.minX,
            moving.maxX,
            moving.minY,
            moving.maxY,
            this.minZ,
            this.maxZ,
            this.minX,
            this.maxX,
            this.minY,
            this.maxY
         );
         case BACKWARD -> limitMovement(
            maxDist,
            this.getYSegments(),
            this.yOffset,
            moving.minY,
            moving.maxY,
            moving.minZ,
            moving.maxZ,
            moving.minX,
            moving.maxX,
            this.minY,
            this.maxY,
            this.minZ,
            this.maxZ,
            this.minX,
            this.maxX
         );
         default -> throw new MatchException(null, null);
      };
   }

   private static double limitMovement(
      double maxDist,
      int segmentsA,
      double offsetA,
      double bMinA,
      double bMaxA,
      double bMinB,
      double bMaxB,
      double bMinC,
      double bMaxC,
      double sMinA,
      double sMaxA,
      double sMinB,
      double sMaxB,
      double sMinC,
      double sMaxC
   ) {
      double maxMovement = limitMovement(maxDist, segmentsA, offsetA, sMinA, sMaxA, bMinA, bMaxA);
      return maxMovement != maxDist && hasOverlapFIE(sMinB, sMaxB, bMinB, bMaxB) && hasOverlapFIE(sMinC, sMaxC, bMinC, bMaxC) ? maxMovement : maxDist;
   }

   private static double limitMovement(double maxDist, int segments, double shapeOffset, double sMin, double sMax, double bMin, double bMax) {
      double maxMovement;
      if (maxDist > 0.0) {
         maxMovement = sMin - bMax;
         if (maxDist < maxMovement) {
            return maxDist;
         }

         double max = bMax - 1.0E-7;
         if (!(max < sMin) || maxMovement < -1.0E-7) {
            if (segments == 1) {
               return maxDist;
            }

            int nextWallIndex = findIndex(max, shapeOffset, segments) + 1;
            double wall = (double)nextWallIndex / segments + shapeOffset;
            boolean isNotBackWall = wall < sMax - 1.0E-6;
            if (isNotBackWall) {
               double newMaxMovement = wall - bMax;
               if (newMaxMovement < -1.0E-7) {
                  return maxDist;
               }

               return Math.min(maxDist, newMaxMovement);
            }

            return maxDist;
         }
      } else {
         maxMovement = sMax - bMin;
         if (maxDist > maxMovement) {
            return maxDist;
         }

         double min = bMin + 1.0E-7;
         if (min < sMax || maxMovement > 1.0E-7) {
            if (segments == 1) {
               return maxDist;
            }

            int nextWallIndex = findIndex(min, shapeOffset, segments);
            double wall = (double)nextWallIndex / segments + shapeOffset;
            boolean isNotBackWall = wall > sMin + 1.0E-6;
            if (isNotBackWall) {
               double newMaxMovement = wall - bMin;
               if (newMaxMovement > 1.0E-7) {
                  return maxDist;
               }

               return Math.max(maxDist, newMaxMovement);
            }

            return maxDist;
         }
      }

      return maxMovement;
   }

   @Override
   public DoubleList getCoords(Axis axis) {
      return switch (axis) {
         case X -> new OffsetFractionalDoubleList(this.getXSegments(), this.xOffset);
         case Y -> new OffsetFractionalDoubleList(this.getYSegments(), this.yOffset);
         case Z -> new OffsetFractionalDoubleList(this.getZSegments(), this.zOffset);
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   protected double get(Axis axis, int index) {
      return switch (axis) {
         case X -> this.xOffset + (double)index / this.getXSegments();
         case Y -> this.yOffset + (double)index / this.getYSegments();
         case Z -> this.zOffset + (double)index / this.getZSegments();
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public int findIndex(Axis axis, double coord) {
      return switch (axis) {
         case X -> findIndex(coord, this.xOffset, this.getXSegments());
         case Y -> findIndex(coord, this.yOffset, this.getYSegments());
         case Z -> findIndex(coord, this.zOffset, this.getZSegments());
         default -> throw new MatchException(null, null);
      };
   }

   private static int findIndex(double coord, double shapeOffset, int segments) {
      int index = Mth.floor((coord - shapeOffset + 1.0E-6) * segments);
      double boundary = (double)index / segments + shapeOffset;
      if (coord < boundary) {
         index--;
      }

      return Mth.clamp(index, -1, segments);
   }
}
