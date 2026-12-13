package com.frikinjay.letmedespawn.util;

import net.minecraft.core.BlockPos;

public interface DespawnTracked {
   boolean letmedespawn$isFromSpawner();

   void letmedespawn$markFromSpawner();

   boolean letmedespawn$isFromTrialSpawner();

   void letmedespawn$markFromTrialSpawner();

   BlockPos letmedespawn$getTrialSpawnerPos();

   void letmedespawn$setTrialSpawnerPos(BlockPos var1);

   boolean letmedespawn$isReleasedByTrialSpawner();

   void letmedespawn$releaseFromTrialSpawner();
}
