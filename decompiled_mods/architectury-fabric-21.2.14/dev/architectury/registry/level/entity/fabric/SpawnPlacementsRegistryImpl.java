package dev.architectury.registry.level.entity.fabric;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class SpawnPlacementsRegistryImpl {
   public static <T extends Mob> void register(
      Supplier<? extends EntityType<T>> type, SpawnPlacementType spawnPlacement, Types heightmapType, SpawnPredicate<T> spawnPredicate
   ) {
      SpawnPlacements.register(type.get(), spawnPlacement, heightmapType, spawnPredicate);
   }
}
