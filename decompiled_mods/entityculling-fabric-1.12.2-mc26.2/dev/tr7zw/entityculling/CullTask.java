package dev.tr7zw.entityculling;

import dev.tr7zw.entityculling.access.Cullable;
import dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase;
import dev.tr7zw.entityculling.versionless.api.CullingProvider;
import dev.tr7zw.entityculling.versionless.api.EntityCullingAPIVersionless;
import dev.tr7zw.entityculling.versionless.occlusionculling.OcclusionCulling;
import dev.tr7zw.entityculling.versionless.occlusionculling.cache.OcclusionCache;
import dev.tr7zw.entityculling.versionless.occlusionculling.provider.DataProvider;
import dev.tr7zw.entityculling.versionless.occlusionculling.util.Vec3d;
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.concurrent.locks.LockSupport;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CullTask implements Runnable {
   public volatile boolean requestCull = false;
   public boolean disableEntityCulling = false;
   public boolean disableBlockEntityCulling = false;
   private OcclusionCulling culling;
   private OcclusionCache cache;
   private final int sleepDelay;
   private final int hitboxLimit;
   private final int maxVelocitySize;
   public double lastTime;
   private static final long PARK_TIMEOUT_NANOS = 1000000000L;
   private Vec3d lastPos;
   private Vec3d aabbMin;
   private Vec3d aabbMax;
   private boolean ingame;
   private List<Cullable> entitiesForRendering;
   private List<Cullable> blockEntities;
   private Vec3 cameraMC;
   private DataProvider dataProvider;

   public CullTask(OcclusionCulling culling, OcclusionCache cache, DataProvider dataProvider) {
      this.sleepDelay = EntityCullingModBase.instance.config.sleepDelay;
      this.hitboxLimit = EntityCullingModBase.instance.config.hitboxLimit;
      this.maxVelocitySize = 10;
      this.lastTime = 0.0;
      this.lastPos = new Vec3d(0.0, 0.0, 0.0);
      this.aabbMin = new Vec3d(0.0, 0.0, 0.0);
      this.aabbMax = new Vec3d(0.0, 0.0, 0.0);
      this.ingame = false;
      this.entitiesForRendering = new ArrayList<>();
      this.blockEntities = new ArrayList<>();
      this.cameraMC = new Vec3(0.0, 0.0, 0.0);
      this.culling = culling;
      this.cache = cache;
      this.dataProvider = dataProvider;
   }

   @Override
   public void run() {
      while (Minecraft.getInstance().isRunning()) {
         try {
            Thread.sleep(this.sleepDelay);
            if (!this.requestCull || !EntityCullingVersionlessBase.enabled || !this.ingame) {
               LockSupport.parkNanos(this, 1000000000L);
            }

            if (EntityCullingVersionlessBase.enabled && this.ingame) {
               if (this.requestCull || this.cameraMC.x != this.lastPos.x || this.cameraMC.y != this.lastPos.y || this.cameraMC.z != this.lastPos.z) {
                  long start = System.nanoTime();
                  this.requestCull = false;
                  this.lastPos.set(this.cameraMC.x, this.cameraMC.y, this.cameraMC.z);
                  Vec3d camera = this.lastPos;
                  this.cache.resetCache();
                  if (!EntityCullingModBase.instance.config.safeMode) {
                     EntityCullingModBase.instance.extractEntityData(Minecraft.getInstance());
                  }

                  this.cullBlockEntities(this.cameraMC, camera);
                  this.cullEntities(this.cameraMC, camera);
                  EntityCullingAPIVersionless.getCULLING_EVENT().callEvent((CullingProvider)(min, max) -> this.culling.isAABBVisible(min, max, camera));
                  this.dataProvider.postRun();
                  this.lastTime = (System.nanoTime() - start) / 1000000.0;
               }
            } else {
               this.lastTime = 0.0;
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      System.out.println("Shutting down culling task!");
   }

   private void cullEntities(Vec3 cameraMC, Vec3d camera) {
      if (!this.disableEntityCulling) {
         Cullable cullable = null;

         for (Cullable var8 : this.entitiesForRendering) {
            if (var8 == null) {
               break;
            }

            if (EntityCullingModBase.instance.isEntityDynamicWhitelisted(var8)) {
               var8.setCulled(false);
            } else if (!var8.isForcedVisible()) {
               if (var8.isShouldEntityAppearGlowing()) {
                  var8.setCulled(false);
               } else if (!var8.getEc$Position().closerThan(cameraMC, EntityCullingModBase.instance.config.tracingDistance)) {
                  var8.setCulled(false);
               } else {
                  AABB boundingBox = var8.getEc$BoundingBox();
                  if (boundingBox != null
                     && !(boundingBox.getXsize() > this.hitboxLimit)
                     && !(boundingBox.getYsize() > this.hitboxLimit)
                     && !(boundingBox.getZsize() > this.hitboxLimit)) {
                     Vec3 velocity = var8.getEc$Velocity();
                     this.aabbMin
                        .set(
                           boundingBox.minX + Math.clamp(velocity.x * 5.0, -10.0, 0.0),
                           boundingBox.minY + Math.clamp(velocity.y * 5.0, -10.0, 0.0),
                           boundingBox.minZ + Math.clamp(velocity.z * 5.0, -10.0, 0.0)
                        );
                     this.aabbMax
                        .set(
                           boundingBox.maxX + Math.clamp(velocity.x * 5.0, 0.0, 10.0),
                           boundingBox.maxY + Math.clamp(velocity.y * 5.0, 0.0, 10.0),
                           boundingBox.maxZ + Math.clamp(velocity.z * 5.0, 0.0, 10.0)
                        );
                     boolean visible = this.culling.isAABBVisible(this.aabbMin, this.aabbMax, camera);
                     var8.setCulled(!visible);
                  } else {
                     var8.setCulled(false);
                  }
               }
            }
         }
      }
   }

   private void cullBlockEntities(Vec3 cameraMC, Vec3d camera) {
      if (!this.disableBlockEntityCulling) {
         for (Cullable cullable : this.blockEntities) {
            try {
               ;
            } catch (NullPointerException | ConcurrentModificationException ex) {
               break;
            }

            if (cullable == null) {
               break;
            }

            if (EntityCullingModBase.instance.isBlockEntityDynamicWhitelisted(cullable)) {
               cullable.setCulled(false);
            } else if (!cullable.isForcedVisible()) {
               BlockPos pos = cullable.getEc$PBlockPos();
               if (pos != null && closerThan(pos, cameraMC, 64.0)) {
                  AABB boundingBox = cullable.getEc$BoundingBox();
                  if (!(boundingBox.getXsize() > this.hitboxLimit)
                     && !(boundingBox.getYsize() > this.hitboxLimit)
                     && !(boundingBox.getZsize() > this.hitboxLimit)) {
                     this.aabbMin.set(boundingBox.minX, boundingBox.minY, boundingBox.minZ);
                     this.aabbMax.set(boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ);
                     boolean visible = this.culling.isAABBVisible(this.aabbMin, this.aabbMax, camera);
                     cullable.setCulled(!visible);
                  } else {
                     cullable.setCulled(false);
                  }
               }
            }
         }
      }
   }

   private static boolean closerThan(BlockPos blockPos, Position position, double d) {
      return distSqr(blockPos, position.x(), position.y(), position.z(), true) < d * d;
   }

   private static double distSqr(BlockPos blockPos, double d, double e, double f, boolean bl) {
      double g = bl ? 0.5 : 0.0;
      double h = blockPos.getX() + g - d;
      double i = blockPos.getY() + g - e;
      double j = blockPos.getZ() + g - f;
      return h * h + i * i + j * j;
   }

   @Generated
   public void setIngame(boolean ingame) {
      this.ingame = ingame;
   }

   @Generated
   public void setEntitiesForRendering(List<Cullable> entitiesForRendering) {
      this.entitiesForRendering = entitiesForRendering;
   }

   @Generated
   public void setBlockEntities(List<Cullable> blockEntities) {
      this.blockEntities = blockEntities;
   }

   @Generated
   public void setCameraMC(Vec3 cameraMC) {
      this.cameraMC = cameraMC;
   }
}
