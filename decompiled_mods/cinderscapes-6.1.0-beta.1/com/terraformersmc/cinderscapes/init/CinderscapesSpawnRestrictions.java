package com.terraformersmc.cinderscapes.init;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class CinderscapesSpawnRestrictions {
   public static void init() {
      register(EntityTypes.ZOGLIN, SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
   }

   private static <T extends Mob> void register(EntityType<T> type, SpawnPlacementType location, Types heightmapType, SpawnPredicate<T> predicate) {
      try {
         SpawnPlacements.register(type, location, heightmapType, predicate);
      } catch (IllegalStateException var5) {
      }
   }
}
