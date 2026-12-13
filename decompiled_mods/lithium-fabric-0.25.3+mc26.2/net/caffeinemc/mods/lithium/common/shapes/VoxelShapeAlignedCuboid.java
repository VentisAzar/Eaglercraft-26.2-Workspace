package net.caffeinemc.mods.lithium.common.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CubePointRange;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VoxelShapeAlignedCuboid extends VoxelShapeSimpleCube {
   static final double LARGE_EPSILON = 1.0E-6;
   protected final byte xyzResolution;

   public VoxelShapeAlignedCuboid(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int xRes, int yRes, int zRes) {
      super(new CuboidVoxelSet(1 << xRes, 1 << yRes, 1 << zRes, minX, minY, minZ, maxX, maxY, maxZ), minX, minY, minZ, maxX, maxY, maxZ);
      if (xRes <= 3 && yRes <= 3 && zRes <= 3 && xRes >= 0 && yRes >= 0 && zRes >= 0) {
         this.xyzResolution = (byte)(xRes << 4 | yRes << 2 | zRes);
      } else {
         throw new IllegalArgumentException("Resolution must be between 0 and 3");
      }
   }

   public VoxelShapeAlignedCuboid(DiscreteVoxelShape voxels, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, byte xyzResolution) {
      super(voxels, minX, minY, minZ, maxX, maxY, maxZ);
      this.xyzResolution = xyzResolution;
   }

   @Override
   public VoxelShape move(double x, double y, double z) {
      return new VoxelShapeAlignedCuboidOffset(this, this.shape, x, y, z);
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
      double maxMovement = limitMovement(maxDist, segmentsA, sMinA, sMaxA, bMinA, bMaxA);
      return maxMovement != maxDist && hasOverlapFIE(sMinB, sMaxB, bMinB, bMaxB) && hasOverlapFIE(sMinC, sMaxC, bMinC, bMaxC) ? maxMovement : maxDist;
   }

   private static double limitMovement(double maxDist, int segments, double sMin, double sMax, double bMin, double bMax) {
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

            int nextWallIndex = findIndex(max, segments) + 1;
            double wall = (double)nextWallIndex / segments;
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

            int nextWallIndex = findIndex(min, segments);
            double wall = (double)nextWallIndex / segments;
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
         case X -> new CubePointRange(this.getXSegments());
         case Y -> new CubePointRange(this.getYSegments());
         case Z -> new CubePointRange(this.getZSegments());
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   protected double get(Axis axis, int index) {
      return switch (axis) {
         case X -> (double)index / this.getXSegments();
         case Y -> (double)index / this.getYSegments();
         case Z -> (double)index / this.getZSegments();
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public int findIndex(Axis axis, double coord) {
      int segments = switch (axis) {
         case X -> this.getXSegments();
         case Y -> this.getYSegments();
         case Z -> this.getZSegments();
         default -> throw new MatchException(null, null);
      };
      return findIndex(coord, segments);
   }

   private static int findIndex(double coord, int segments) {
      return Mth.clamp(Mth.floor(coord * segments), -1, segments);
   }

   protected int getXSegments() {
      return 1 << (this.xyzResolution >>> 4);
   }

   protected int getYSegments() {
      return 1 << (this.xyzResolution >>> 2 & 3);
   }

   protected int getZSegments() {
      return 1 << (this.xyzResolution & 3);
   }
}
