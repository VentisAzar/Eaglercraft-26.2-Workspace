package me.fzzyhmstrs.particle_core.mixins;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import me.fzzyhmstrs.particle_core.CustomBlockCollisionSpliterator;
import me.fzzyhmstrs.particle_core.interfaces.BlockPosStorer;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Particle.class)
public class ParticleMoveAdjustMixin {
   @Shadow
   protected double x;
   @Shadow
   protected double y;
   @Shadow
   protected double z;

   @WrapOperation(
      method = "move(DDD)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/phys/shapes/CollisionContext;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"
      ),
      require = 0
   )
   private Vec3 particle_core_optimizeOpenAirParticleCollisions(
      CollisionContext context, Vec3 movement, AABB entityBoundingBox, Level world, List<VoxelShape> collisions, Operation<Vec3> original
   ) {
      if (((BlockPosStorer)this).particle_core_getCachedEmpty()) {
         AABB movedBox = entityBoundingBox.move(movement);
         double fY = Mth.floor(this.y);
         if (fY <= movedBox.minY) {
            double cY = Mth.ceil(this.y);
            double fX = Mth.floor(this.x);
            if (cY >= movedBox.maxY) {
               if (fX <= movedBox.minX) {
                  double cX = Mth.ceil(this.x);
                  double fZ = Mth.floor(this.z);
                  if (cX >= movedBox.maxX) {
                     if (fZ <= movedBox.minZ) {
                        double cZ = Mth.ceil(this.z);
                        if (cZ >= movedBox.maxZ) {
                           return movement;
                        }

                        return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, true);
                     }

                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, true);
                  }

                  if (fZ <= movedBox.minZ) {
                     double cZ = Mth.ceil(this.z);
                     if (cZ >= movedBox.maxZ) {
                        return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, false);
                     }

                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, true);
                  }

                  return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, true);
               }

               double fZ = Mth.floor(this.z);
               if (fZ <= movedBox.minZ) {
                  double cZ = Mth.ceil(this.z);
                  if (cZ >= movedBox.maxZ) {
                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, false);
                  }

                  return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, true);
               }

               return adjustMovementForCollisions(movement, entityBoundingBox, world, true, false, true);
            }

            if (fX <= movedBox.minX) {
               double cX = Mth.ceil(this.x);
               double fZ = Mth.floor(this.z);
               if (cX >= movedBox.maxX) {
                  if (fZ <= movedBox.minZ) {
                     double cZ = Mth.ceil(this.z);
                     if (cZ >= movedBox.maxZ) {
                        return adjustMovementForCollisions(movement, entityBoundingBox, world, false, true, false);
                     }

                     return adjustMovementForCollisions(movement, entityBoundingBox, world, false, true, true);
                  }

                  return adjustMovementForCollisions(movement, entityBoundingBox, world, false, true, true);
               }

               if (fZ <= movedBox.minZ) {
                  double cZ = Mth.ceil(this.z);
                  if (cZ >= movedBox.maxZ) {
                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, true, false);
                  }
               }
            } else {
               double fZ = Mth.floor(this.z);
               if (fZ <= movedBox.minZ) {
                  double cZ = Mth.ceil(this.z);
                  if (cZ >= movedBox.maxZ) {
                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, true, false);
                  }
               }
            }
         } else {
            double fX = Mth.floor(this.x);
            if (fX <= movedBox.minX) {
               double cX = Mth.ceil(this.x);
               double fZ = Mth.floor(this.z);
               if (cX >= movedBox.maxX) {
                  if (fZ <= movedBox.minZ) {
                     double cZ = Mth.ceil(this.z);
                     if (cZ >= movedBox.maxZ) {
                        return adjustMovementForCollisions(movement, entityBoundingBox, world, false, true, false);
                     }

                     return adjustMovementForCollisions(movement, entityBoundingBox, world, false, true, true);
                  }

                  return adjustMovementForCollisions(movement, entityBoundingBox, world, false, true, true);
               }

               if (fZ <= movedBox.minZ) {
                  double cZ = Mth.ceil(this.z);
                  if (cZ >= movedBox.maxZ) {
                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, true, false);
                  }
               }
            } else {
               double fZ = Mth.floor(this.z);
               if (fZ <= movedBox.minZ) {
                  double cZ = Mth.ceil(this.z);
                  if (cZ >= movedBox.maxZ) {
                     return adjustMovementForCollisions(movement, entityBoundingBox, world, true, true, false);
                  }
               }
            }
         }
      }

      return (Vec3)original.call(new Object[]{context, movement, entityBoundingBox, world, collisions});
   }

   @Unique
   private static Vec3 adjustMovementForCollisions(Vec3 movement, AABB entityBoundingBox, Level world, boolean checkX, boolean checkY, boolean checkZ) {
      Builder<VoxelShape> builder = ImmutableList.builderWithExpectedSize(1);
      builder.addAll(getBlockCollisions(world, entityBoundingBox.expandTowards(movement), checkX, checkY, checkZ));
      return adjustMovementForCollisions(movement, entityBoundingBox, builder.build(), checkX, checkY, checkZ);
   }

   @Unique
   private static Vec3 adjustMovementForCollisions(
      Vec3 movement, AABB entityBoundingBox, List<VoxelShape> collisions, boolean checkX, boolean checkY, boolean checkZ
   ) {
      if (collisions.isEmpty()) {
         return movement;
      }

      double d = movement.x;
      double e = movement.y;
      double f = movement.z;
      if (checkY && e != 0.0) {
         e = Shapes.collide(Axis.Y, entityBoundingBox, collisions, e);
         if (e != 0.0) {
            entityBoundingBox = entityBoundingBox.move(0.0, e, 0.0);
         }
      }

      if (checkX && d != 0.0) {
         d = Shapes.collide(Axis.X, entityBoundingBox, collisions, d);
         if (d != 0.0) {
            entityBoundingBox = entityBoundingBox.move(d, 0.0, 0.0);
         }
      }

      if (checkZ && f != 0.0) {
         f = Shapes.collide(Axis.Z, entityBoundingBox, collisions, f);
      }

      return new Vec3(d, e, f);
   }

   @Unique
   private static Iterable<VoxelShape> getBlockCollisions(Level world, AABB box, boolean checkX, boolean checkY, boolean checkZ) {
      return () -> new CustomBlockCollisionSpliterator(world, null, box, checkX, checkY, checkZ);
   }
}
