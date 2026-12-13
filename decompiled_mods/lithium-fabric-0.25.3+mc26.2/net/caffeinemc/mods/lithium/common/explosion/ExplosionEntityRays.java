package net.caffeinemc.mods.lithium.common.explosion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ExplosionEntityRays {
   public static boolean doesRayHitOffsetAABBVolumes(AABB[] voxelShapeAABBs, BlockPos blockPos, Vec3 from, Vec3 to) {
      if (voxelShapeAABBs.length != 0) {
         double rayDx = to.x - from.x;
         double rayDy = to.y - from.y;
         double rayDz = to.z - from.z;
         double rayLengthSq = rayDx * rayDx + rayDy * rayDy + rayDz * rayDz;
         if (!(rayLengthSq < 1.0E-7)) {
            for (AABB aabb : voxelShapeAABBs) {
               if (doesRayHitOffsetAABBVolume(aabb, blockPos.getX(), blockPos.getY(), blockPos.getZ(), from, rayDx, rayDy, rayDz)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean doesRayHitOffsetAABBVolume(AABB aabb, int blockX, int blockY, int blockZ, Vec3 from, double rayDx, double rayDy, double dayDz) {
      double x2 = from.x + rayDx * 0.001;
      double y2 = from.y + rayDy * 0.001;
      double z2 = from.z + dayDz * 0.001;
      double minX = aabb.minX + blockX;
      double maxX = aabb.maxX + blockX;
      double minY = aabb.minY + blockY;
      double maxY = aabb.maxY + blockY;
      double minZ = aabb.minZ + blockZ;
      double maxZ = aabb.maxZ + blockZ;
      if (minX <= x2 && x2 < maxX && minY <= y2 && y2 < maxY && minZ <= z2 && z2 < maxZ) {
         return true;
      }

      if (rayDx > 1.0E-7) {
         if (doesRayHitAABBSurface(rayDx, rayDy, dayDz, minX, minY, maxY, minZ, maxZ, from.x, from.y, from.z)) {
            return true;
         }
      } else if (rayDx < -1.0E-7 && doesRayHitAABBSurface(rayDx, rayDy, dayDz, maxX, minY, maxY, minZ, maxZ, from.x, from.y, from.z)) {
         return true;
      }

      if (rayDy > 1.0E-7) {
         if (doesRayHitAABBSurface(rayDy, dayDz, rayDx, minY, minZ, maxZ, minX, maxX, from.y, from.z, from.x)) {
            return true;
         }
      } else if (rayDy < -1.0E-7 && doesRayHitAABBSurface(rayDy, dayDz, rayDx, maxY, minZ, maxZ, minX, maxX, from.y, from.z, from.x)) {
         return true;
      }

      if (dayDz > 1.0E-7) {
         return doesRayHitAABBSurface(dayDz, rayDx, rayDy, minZ, minX, maxX, minY, maxY, from.z, from.x, from.y);
      } else {
         return dayDz < -1.0E-7 ? doesRayHitAABBSurface(dayDz, rayDx, rayDy, maxZ, minX, maxX, minY, maxY, from.z, from.x, from.y) : false;
      }
   }

   private static boolean doesRayHitAABBSurface(
      double da, double db, double dc, double startA, double minB, double maxB, double minC, double maxC, double fromA, double fromB, double fromC
   ) {
      double s = (startA - fromA) / da;
      double pb = fromB + s * db;
      double pc = fromC + s * dc;
      return 0.0 < s && s < 1.0 && minB - 1.0E-7 < pb && pb < maxB + 1.0E-7 && minC - 1.0E-7 < pc && pc < maxC + 1.0E-7;
   }

   static {
      if (Axis.X.ordinal() != 0) {
         throw new IllegalStateException("Axis ordinals incorrect!");
      }

      if (Axis.Y.ordinal() != 1) {
         throw new IllegalStateException("Axis ordinals incorrect!");
      }

      if (Axis.Z.ordinal() != 2) {
         throw new IllegalStateException("Axis ordinals incorrect!");
      }
   }
}
