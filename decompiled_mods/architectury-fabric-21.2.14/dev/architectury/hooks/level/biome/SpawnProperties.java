package dev.architectury.hooks.level.biome;

import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.util.random.WeightedList.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import org.jetbrains.annotations.Nullable;

public interface SpawnProperties {
   float getCreatureProbability();

   @Nullable
   Map<MobCategory, Builder<SpawnerData>> getSpawners();

   @Nullable
   Map<EntityType<?>, MobSpawnCost> getMobSpawnCosts();

   interface Mutable extends SpawnProperties {
      SpawnProperties.Mutable setCreatureProbability(float var1);

      SpawnProperties.Mutable addSpawn(MobCategory var1, SpawnerData var2, int var3);

      boolean removeSpawns(BiPredicate<MobCategory, SpawnerData> var1);

      SpawnProperties.Mutable setSpawnCost(EntityType<?> var1, MobSpawnCost var2);

      SpawnProperties.Mutable setSpawnCost(EntityType<?> var1, double var2, double var4);

      SpawnProperties.Mutable clearSpawnCost(EntityType<?> var1);
   }
}
