package com.crispytwig.naturalist.world.entity;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3fc;

public class SurfaceClimbing {
   private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
   private static final double PROBE_RANGE = 0.06;
   private static final int GRACE_TICKS = 12;
   private static final double GRADIENT_STEP = 0.2;
   private static final double WALL_NORMAL_Y = 0.9;
   private final Mob mob;
   private final EntityDataAccessor<Vector3fc> normalData;
   private Vec3 normal = UP;
   private boolean attached = true;
   private int grace = 12;
   private int switchCooldown;
   private int stuckTicks;
   private Vec3 nudgeDir = Vec3.ZERO;
   private Vec3 desiredDir = Vec3.ZERO;
   private Vec3 goalDelta = Vec3.ZERO;
   private double desiredSpeed;
   private int groundCooldown;
   private Vec3 renderNormal = UP;
   private Vec3 renderNormalO = UP;
   private Vec3 forward = new Vec3(0.0, 0.0, 1.0);
   private Vec3 forwardO = this.forward;
   private Vec3 tailForward = this.forward;
   private Vec3 tailForwardO = this.forward;
   private Vec3 anchor = Vec3.ZERO;
   private Vec3 anchorO = Vec3.ZERO;
   private Vec3 smoothedVelocity = Vec3.ZERO;
   private final List<AABB> sampleBoxes = new ArrayList<>();

   public SurfaceClimbing(Mob mob, EntityDataAccessor<Vector3fc> normalData) {
      this.mob = mob;
      this.normalData = normalData;
   }

   public void setDesired(Vec3 dir, double speed, Vec3 goalDelta) {
      this.desiredDir = dir;
      this.desiredSpeed = speed;
      this.goalDelta = goalDelta;
   }

   public void halt() {
      this.desiredDir = Vec3.ZERO;
      this.desiredSpeed = 0.0;
      this.goalDelta = Vec3.ZERO;
   }

   public void suppressClimbing(int ticks) {
      this.groundCooldown = ticks;
   }

   public Vec3 getNormal() {
      return this.normal;
   }

   public boolean isAttached() {
      return this.attached;
   }

   public boolean isOnSide() {
      return this.mob.level().isClientSide() ? ((Vector3fc)this.mob.getEntityData().get(this.normalData)).y() < 0.9 : this.attached && this.normal.y < 0.9;
   }

   public void tick() {
      if (this.mob.level().isClientSide()) {
         this.tickClient();
      } else {
         if (!this.attached && this.mob.onGround() && !this.mob.isInWater() && !this.mob.isInLava()) {
            this.attach(UP);
         }

         if (this.attached) {
            this.mob.resetFallDistance();
         }

         Vec3 synced = this.attached ? this.normal : UP;
         Vector3fc current = (Vector3fc)this.mob.getEntityData().get(this.normalData);
         if (current.x() != (float)synced.x || current.y() != (float)synced.y || current.z() != (float)synced.z) {
            this.mob.getEntityData().set(this.normalData, synced.toVector3f());
         }
      }
   }

   public boolean travel() {
      if (this.mob.isInWater() || this.mob.isInLava()) {
         this.attached = false;
         return false;
      }

      if (!this.attached) {
         return false;
      }

      Vec3 velocity = this.mob.getDeltaMovement().scale(0.6).add(this.desiredDir.scale(this.desiredSpeed * 0.16));
      boolean facePresent = this.probe(this.normal.scale(-1.0));
      Vec3 intended = !facePresent && !(this.normal.y > 0.5) && !(this.goalDelta.dot(this.normal) < 0.0) ? velocity : velocity.add(this.normal.scale(-0.08));
      if (this.stuckTicks > 2 && this.normal.y < 0.9) {
         if (this.stuckTicks == 3) {
            Vec3 cross = this.normal.cross(this.desiredDir);
            if (cross.lengthSqr() > 1.0E-6) {
               Vec3 crossNorm = cross.normalize();
               boolean plusFree = this.mob.level().noCollision(this.mob, this.mob.getBoundingBox().move(crossNorm.scale(0.35)));
               boolean minusFree = this.mob.level().noCollision(this.mob, this.mob.getBoundingBox().move(crossNorm.scale(-0.35)));
               if (plusFree) {
                  this.nudgeDir = crossNorm.scale(0.05);
               } else if (minusFree) {
                  this.nudgeDir = crossNorm.scale(-0.05);
               } else {
                  this.nudgeDir = Vec3.ZERO;
               }
            }
         }

         if (this.nudgeDir.lengthSqr() > 1.0E-8) {
            intended = intended.add(this.nudgeDir);
         }
      }

      Vec3 before = this.mob.position();
      this.mob.move(MoverType.SELF, intended);
      Vec3 actual = this.mob.position().subtract(before);
      this.mob.setDeltaMovement(velocity);
      this.updateAttachment(intended, actual);
      if (this.switchCooldown > 0) {
         this.switchCooldown--;
      }

      if (this.groundCooldown > 0) {
         this.groundCooldown--;
      }

      this.updateStuckEscape(actual);
      return true;
   }

   private void updateStuckEscape(Vec3 actual) {
      if (this.desiredSpeed <= 0.001) {
         this.stuckTicks = 0;
         this.nudgeDir = Vec3.ZERO;
      } else if (this.desiredDir.lengthSqr() > 1.0E-4 && actual.dot(this.desiredDir) > 1.0E-4) {
         this.stuckTicks = 0;
         if (this.nudgeDir.lengthSqr() < 1.0E-8 || actual.dot(this.desiredDir) > 0.005) {
            this.nudgeDir = Vec3.ZERO;
         }
      } else if (actual.lengthSqr() > 1.0E-6 && this.desiredDir.lengthSqr() <= 1.0E-4) {
         this.stuckTicks = 0;
         this.nudgeDir = Vec3.ZERO;
      } else {
         this.stuckTicks++;
         if (!(this.normal.y > 0.9)) {
            if (this.stuckTicks > 10) {
               this.stuckTicks = 0;
               this.nudgeDir = Vec3.ZERO;
               this.attached = false;
            }
         }
      }
   }

   private void updateAttachment(Vec3 intended, Vec3 actual) {
      Vec3 steered = this.findSteeredFace(intended, actual);
      if (steered != null) {
         this.attach(steered);
      } else if (this.probe(this.normal.scale(-1.0))) {
         this.grace = 12;
      } else {
         Vec3 nearest = this.findNearestFace();
         if (nearest == null || this.groundCooldown > 0 && !(nearest.y > 0.9)) {
            if (--this.grace <= 0) {
               this.attached = false;
            }
         } else {
            this.attach(nearest);
         }
      }
   }

   private void attach(Vec3 newNormal) {
      if (this.attached && newNormal.equals(this.normal)) {
         this.grace = 12;
      } else {
         this.normal = newNormal;
         this.attached = true;
         this.grace = 12;
         this.switchCooldown = 5;
         this.mob.setDeltaMovement(projectOntoPlane(this.mob.getDeltaMovement(), newNormal));
      }
   }

   private Vec3 findSteeredFace(Vec3 intended, Vec3 actual) {
      if (this.switchCooldown <= 0 && this.groundCooldown <= 0) {
         Vec3 best = null;
         double bestWeight = 0.0;

         for (int axis = 0; axis < 3; axis++) {
            double wanted = component(intended, axis);
            if (!(Math.abs(wanted - component(actual, axis)) < 1.0E-7) && !(Math.abs(wanted) < 1.0E-7)) {
               double weight = Math.abs(component(this.desiredDir, axis));
               if (!(weight < 0.05) && !(weight <= bestWeight)) {
                  Vec3 candidate = axisVec(axis, -Math.signum(wanted));
                  if (!(candidate.dot(this.normal) > 0.5)
                     && (!(this.normal.y > 0.9) || candidate.y != 0.0 || !this.canStepOver(candidate))
                     && this.probe(candidate.scale(-1.0))) {
                     best = candidate;
                     bestWeight = weight;
                  }
               }
            }
         }

         return best;
      } else {
         return null;
      }
   }

   private Vec3 findNearestFace() {
      Vec3 best = null;
      double bestDot = -0.5;

      for (int axis = 0; axis < 3; axis++) {
         for (int sign = -1; sign <= 1; sign += 2) {
            Vec3 candidate = axisVec(axis, sign);
            if (!candidate.equals(this.normal) && this.probe(candidate.scale(-1.0))) {
               double dot = candidate.dot(this.normal);
               if (dot > bestDot) {
                  bestDot = dot;
                  best = candidate;
               }
            }
         }
      }

      return best;
   }

   private boolean canStepOver(Vec3 faceNormal) {
      return this.mob
         .level()
         .noCollision(this.mob, this.mob.getBoundingBox().deflate(0.001).move(-faceNormal.x * 0.06, this.mob.maxUpStep() + 0.001, -faceNormal.z * 0.06));
   }

   private boolean probe(Vec3 dir) {
      return !this.mob.level().noCollision(this.mob, this.mob.getBoundingBox().deflate(0.001).move(dir.x * 0.06, dir.y * 0.06, dir.z * 0.06));
   }

   private void tickClient() {
      this.renderNormalO = this.renderNormal;
      this.forwardO = this.forward;
      this.tailForwardO = this.tailForward;
      this.anchorO = this.anchor;
      this.collectNearbyBoxes();
      Vec3 center = this.mob.getBoundingBox().getCenter();
      Vec3 synced = new Vec3((Vector3fc)this.mob.getEntityData().get(this.normalData));
      Vec3 sampled = this.sampleFieldNormal(center);
      this.renderNormal = lerpUnit(this.renderNormal, sampled.lengthSqr() > 1.0E-4 ? sampled.add(synced.scale(0.6)).normalize() : synced, 0.3F);
      Vec3 anchorTarget = Vec3.ZERO;
      if (!this.sampleBoxes.isEmpty()) {
         double dist = this.surfaceDistance(center);
         if (dist < 0.75) {
            anchorTarget = center.subtract(this.renderNormal.scale(dist)).subtract(this.mob.position());
         }
      }

      this.anchor = this.anchor.lerp(anchorTarget, 0.4F);
      this.smoothedVelocity = this.smoothedVelocity
         .lerp(new Vec3(this.mob.getX() - this.mob.xo, this.mob.getY() - this.mob.yo, this.mob.getZ() - this.mob.zo), 0.3);
      Vec3 tangent = projectOntoPlane(this.smoothedVelocity, this.renderNormal);
      if (tangent.lengthSqr() > 2.5E-5) {
         this.forward = lerpUnit(this.forward, tangent.normalize(), 0.35F);
      } else {
         Vec3 bodyDir = projectOntoPlane(Vec3.directionFromRotation(0.0F, this.mob.yBodyRot), this.renderNormal);
         if (bodyDir.lengthSqr() > 1.0E-4) {
            this.forward = lerpUnit(this.forward, bodyDir.normalize(), 0.08F);
         }
      }

      this.forward = flattenOnto(this.forward, this.renderNormal);
      this.tailForward = flattenOnto(lerpUnit(this.tailForward, this.forward, 0.5F), this.renderNormal);
   }

   private void collectNearbyBoxes() {
      this.sampleBoxes.clear();
      AABB range = this.mob.getBoundingBox().inflate(0.5);

      for (BlockPos pos : BlockPos.betweenClosed(
         Mth.floor(range.minX), Mth.floor(range.minY), Mth.floor(range.minZ), Mth.floor(range.maxX), Mth.floor(range.maxY), Mth.floor(range.maxZ)
      )) {
         BlockState state = this.mob.level().getBlockState(pos);
         if (!state.isAir()) {
            VoxelShape shape = state.getCollisionShape(this.mob.level(), pos);
            if (!shape.isEmpty()) {
               for (AABB part : shape.toAabbs()) {
                  AABB world = part.move(pos);
                  if (world.intersects(range)) {
                     this.sampleBoxes.add(world);
                  }
               }
            }
         }
      }
   }

   private double surfaceDistance(Vec3 point) {
      double best = Double.MAX_VALUE;

      for (AABB box : this.sampleBoxes) {
         best = Math.min(best, box.distanceToSqr(point));
      }

      return Math.sqrt(best);
   }

   private Vec3 sampleFieldNormal(Vec3 center) {
      if (this.sampleBoxes.isEmpty()) {
         return Vec3.ZERO;
      }

      Vec3 gradient = new Vec3(
         this.surfaceDistance(center.add(0.2, 0.0, 0.0)) - this.surfaceDistance(center.add(-0.2, 0.0, 0.0)),
         this.surfaceDistance(center.add(0.0, 0.2, 0.0)) - this.surfaceDistance(center.add(0.0, -0.2, 0.0)),
         this.surfaceDistance(center.add(0.0, 0.0, 0.2)) - this.surfaceDistance(center.add(0.0, 0.0, -0.2))
      );
      return gradient.lengthSqr() > 1.0E-6 ? gradient.normalize() : Vec3.ZERO;
   }

   public Vec3 getRenderNormal(float partialTick) {
      return lerpUnit(this.renderNormalO, this.renderNormal, partialTick);
   }

   public Vec3 getRenderForward(float partialTick) {
      return lerpUnit(this.forwardO, this.forward, partialTick);
   }

   public Vec3 getRenderForwardFlattened(float partialTick, Vec3 renderNormal) {
      Vec3 flat = projectOntoPlane(this.getRenderForward(partialTick), renderNormal);
      if (flat.lengthSqr() < 1.0E-6) {
         flat = projectOntoPlane(new Vec3(0.0, 0.0, 1.0), renderNormal);
         if (flat.lengthSqr() < 1.0E-6) {
            flat = projectOntoPlane(UP, renderNormal);
         }
      }

      return flat.normalize();
   }

   public Vec3 getRenderAnchor(float partialTick) {
      return this.anchorO.lerp(this.anchor, partialTick);
   }

   public float getTailLag(float partialTick) {
      Vec3 heading = this.getRenderForward(partialTick);
      Vec3 tail = lerpUnit(this.tailForwardO, this.tailForward, partialTick);
      return (float)Mth.atan2(tail.cross(heading).dot(this.getRenderNormal(partialTick)), tail.dot(heading));
   }

   public void save(ValueOutput output) {
      if (this.attached) {
         output.putFloat("ClimbNormalX", (float)this.normal.x);
         output.putFloat("ClimbNormalY", (float)this.normal.y);
         output.putFloat("ClimbNormalZ", (float)this.normal.z);
      }
   }

   public void load(ValueInput input) {
      if (input.read("ClimbNormalY", Codec.FLOAT).isPresent()) {
         Vec3 loaded = new Vec3(input.getFloatOr("ClimbNormalX", 0.0F), input.getFloatOr("ClimbNormalY", 0.0F), input.getFloatOr("ClimbNormalZ", 0.0F));
         this.normal = loaded.lengthSqr() > 1.0E-4 ? loaded.normalize() : UP;
         this.attached = true;
         this.grace = 12;
      }
   }

   private static double component(Vec3 vec, int axis) {
      return axis == 0 ? vec.x : (axis == 1 ? vec.y : vec.z);
   }

   private static Vec3 axisVec(int axis, double sign) {
      return axis == 0 ? new Vec3(sign, 0.0, 0.0) : (axis == 1 ? new Vec3(0.0, sign, 0.0) : new Vec3(0.0, 0.0, sign));
   }

   public static Vec3 projectOntoPlane(Vec3 vec, Vec3 planeNormal) {
      return vec.subtract(planeNormal.scale(vec.dot(planeNormal)));
   }

   private static Vec3 flattenOnto(Vec3 vec, Vec3 normal) {
      Vec3 flat = projectOntoPlane(vec, normal);
      return flat.lengthSqr() > 1.0E-6 ? flat.normalize() : vec;
   }

   private static Vec3 lerpUnit(Vec3 from, Vec3 to, float delta) {
      Vec3 mixed = from.lerp(to, delta);
      return mixed.lengthSqr() > 1.0E-8 ? mixed.normalize() : to;
   }
}
