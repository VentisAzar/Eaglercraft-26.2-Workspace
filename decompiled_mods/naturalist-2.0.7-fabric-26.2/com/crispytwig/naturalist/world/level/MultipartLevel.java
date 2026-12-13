package com.crispytwig.naturalist.world.level;

import com.crispytwig.naturalist.world.entity.MobPart;
import org.jetbrains.annotations.Nullable;

public interface MultipartLevel {
   void naturalist$addMobPart(MobPart var1);

   void naturalist$removeMobPart(MobPart var1);

   @Nullable
   MobPart naturalist$getMobPart(int var1);
}
