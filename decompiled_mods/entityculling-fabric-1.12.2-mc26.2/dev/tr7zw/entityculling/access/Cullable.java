package dev.tr7zw.entityculling.access;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface Cullable {
   void setTimeout();

   boolean isForcedVisible();

   void setCulled(boolean var1);

   boolean isCulled();

   void setOutOfCamera(boolean var1);

   boolean isOutOfCamera();

   boolean isShouldEntityAppearGlowing();

   void setShouldEntityAppearGlowing(boolean var1);

   AABB getEc$BoundingBox();

   void setEc$BoundingBox(AABB var1);

   Vec3 getEc$Position();

   void setEc$Position(Vec3 var1);

   BlockPos getEc$PBlockPos();

   void setEc$PBlockPos(BlockPos var1);

   Vec3 getEc$Velocity();

   void setEc$Velocity(Vec3 var1);
}
