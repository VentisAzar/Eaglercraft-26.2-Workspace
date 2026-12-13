package com.crispytwig.naturalist.world.entity;

public interface MultipartMob {
   MobPart[] getMobParts();

   float getSegmentPitchOffset(int var1, float var2);

   float getSegmentYawOffset(int var1, float var2);
}
