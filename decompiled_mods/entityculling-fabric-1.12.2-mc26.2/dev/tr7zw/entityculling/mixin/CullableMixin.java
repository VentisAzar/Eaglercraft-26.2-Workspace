package dev.tr7zw.entityculling.mixin;

import dev.tr7zw.entityculling.EntityCullingModBase;
import dev.tr7zw.entityculling.access.Cullable;
import dev.tr7zw.entityculling.versionless.EntityCullingVersionlessBase;
import lombok.Generated;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({Entity.class, BlockEntity.class})
public class CullableMixin implements Cullable {
   private long lasttime = 0L;
   private boolean culled = false;
   private boolean outOfCamera = false;
   private boolean shouldEntityAppearGlowing = false;
   private AABB ec$BoundingBox = null;
   private Vec3 ec$Position;
   private BlockPos ec$PBlockPos;
   private Vec3 ec$Velocity;

   @Override
   public void setTimeout() {
      this.lasttime = EntityCullingModBase.tickTimeMs + 1000L;
   }

   @Override
   public boolean isForcedVisible() {
      return this.lasttime > EntityCullingModBase.tickTimeMs;
   }

   @Override
   public void setCulled(boolean value) {
      this.culled = value;
      if (!value) {
         this.setTimeout();
      }
   }

   @Override
   public boolean isCulled() {
      return !EntityCullingVersionlessBase.enabled ? false : this.culled;
   }

   @Override
   public void setOutOfCamera(boolean value) {
      this.outOfCamera = value;
   }

   @Override
   public boolean isOutOfCamera() {
      return !EntityCullingVersionlessBase.enabled ? false : this.outOfCamera;
   }

   @Generated
   @Override
   public boolean isShouldEntityAppearGlowing() {
      return this.shouldEntityAppearGlowing;
   }

   @Generated
   @Override
   public void setShouldEntityAppearGlowing(boolean shouldEntityAppearGlowing) {
      this.shouldEntityAppearGlowing = shouldEntityAppearGlowing;
   }

   @Generated
   @Override
   public AABB getEc$BoundingBox() {
      return this.ec$BoundingBox;
   }

   @Generated
   @Override
   public void setEc$BoundingBox(AABB ec$BoundingBox) {
      this.ec$BoundingBox = ec$BoundingBox;
   }

   @Generated
   @Override
   public Vec3 getEc$Position() {
      return this.ec$Position;
   }

   @Generated
   @Override
   public void setEc$Position(Vec3 ec$Position) {
      this.ec$Position = ec$Position;
   }

   @Generated
   @Override
   public BlockPos getEc$PBlockPos() {
      return this.ec$PBlockPos;
   }

   @Generated
   @Override
   public void setEc$PBlockPos(BlockPos ec$PBlockPos) {
      this.ec$PBlockPos = ec$PBlockPos;
   }

   @Generated
   @Override
   public Vec3 getEc$Velocity() {
      return this.ec$Velocity;
   }

   @Generated
   @Override
   public void setEc$Velocity(Vec3 ec$Velocity) {
      this.ec$Velocity = ec$Velocity;
   }
}
