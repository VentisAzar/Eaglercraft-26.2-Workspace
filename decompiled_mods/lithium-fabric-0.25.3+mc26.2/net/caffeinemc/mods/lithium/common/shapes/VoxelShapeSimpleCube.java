package net.caffeinemc.mods.lithium.common.shapes;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.List;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes.DoubleLineConsumer;

public class VoxelShapeSimpleCube extends VoxelShape implements VoxelShapeCaster {
   static final double EPSILON = 1.0E-7;
   final double minX;
   final double minY;
   final double minZ;
   final double maxX;
   final double maxY;
   final double maxZ;
   public final boolean isTiny;

   public VoxelShapeSimpleCube(DiscreteVoxelShape voxels, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      super(voxels);
      this.minX = minX;
      this.minY = minY;
      this.minZ = minZ;
      this.maxX = maxX;
      this.maxY = maxY;
      this.maxZ = maxZ;
      this.isTiny = this.minX + 3.0E-7 >= this.maxX || this.minY + 3.0E-7 >= this.maxY || this.minZ + 3.0E-7 >= this.maxZ;
   }

   public VoxelShape move(double x, double y, double z) {
      return new VoxelShapeSimpleCube(this.shape, this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
   }

   public double collideX(AxisCycle cycleDirection, AABB moving, double maxDist) {
      if (Math.abs(maxDist) < 1.0E-7) {
         return 0.0;
      }

      return switch (cycleDirection) {
         case NONE -> limitMovement(
            maxDist,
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
      double maxMovement = limitMovement(maxDist, sMinA, sMaxA, bMinA, bMaxA);
      return maxMovement != maxDist && hasOverlapFIE(sMinB, sMaxB, bMinB, bMaxB) && hasOverlapFIE(sMinC, sMaxC, bMinC, bMaxC) ? maxMovement : maxDist;
   }

   static boolean hasOverlapFIE(double sMin, double sMax, double bMin, double bMax) {
      return !(bMax - 1.0E-7 < sMin) && bMin + 1.0E-7 < sMax;
   }

   private static double limitMovement(double maxDist, double sMin, double sMax, double bMin, double bMax) {
      double maxMovement;
      if (maxDist > 0.0) {
         maxMovement = sMin - bMax;
         if (!(bMax - 1.0E-7 < sMin) || maxMovement < -1.0E-7 || maxDist < maxMovement) {
            return maxDist;
         }
      } else {
         maxMovement = sMax - bMin;
         if (bMin + 1.0E-7 < sMax || maxMovement > 1.0E-7 || maxDist > maxMovement) {
            return maxDist;
         }
      }

      return maxMovement;
   }

   public List<AABB> toAabbs() {
      return Lists.newArrayList(new AABB[]{this.bounds()});
   }

   public AABB bounds() {
      return new AABB(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
   }

   public double min(Axis axis) {
      return axis.choose(this.minX, this.minY, this.minZ);
   }

   public double max(Axis axis) {
      return axis.choose(this.maxX, this.maxY, this.maxZ);
   }

   protected double get(Axis axis, int index) {
      if (index >= 0 && index <= 1) {
         return switch (axis) {
            case X -> index == 0 ? this.minX : this.maxX;
            case Y -> index == 0 ? this.minY : this.maxY;
            case Z -> index == 0 ? this.minZ : this.maxZ;
            default -> throw new MatchException(null, null);
         };
      } else {
         throw new ArrayIndexOutOfBoundsException();
      }
   }

   public DoubleList getCoords(Axis axis) {
      return switch (axis) {
         case X -> DoubleArrayList.wrap(new double[]{this.minX, this.maxX});
         case Y -> DoubleArrayList.wrap(new double[]{this.minY, this.maxY});
         case Z -> DoubleArrayList.wrap(new double[]{this.minZ, this.maxZ});
         default -> throw new MatchException(null, null);
      };
   }

   public boolean isEmpty() {
      return this.minX >= this.maxX || this.minY >= this.maxY || this.minZ >= this.maxZ;
   }

   public int findIndex(Axis axis, double coord) {
      if (coord < this.min(axis)) {
         return -1;
      } else {
         return coord >= this.max(axis) ? 1 : 0;
      }
   }

   @Override
   public boolean intersectsJNE(AABB box, double blockX, double blockY, double blockZ) {
      return box.minX < this.maxX + blockX - 1.0E-7
         && this.minX + blockX < box.maxX - 1.0E-7
         && box.minY < this.maxY + blockY - 1.0E-7
         && this.minY + blockY < box.maxY - 1.0E-7
         && box.minZ < this.maxZ + blockZ - 1.0E-7
         && this.minZ + blockZ < box.maxZ - 1.0E-7;
   }

   public void forAllBoxes(DoubleLineConsumer boxConsumer) {
      boxConsumer.consume(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
   }
}
