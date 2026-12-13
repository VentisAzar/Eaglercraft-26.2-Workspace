package net.caffeinemc.mods.lithium.mixin.collections.mob_spawning;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.MobSpawnSettings.MobSpawnCost;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobSpawnSettings.class)
public class MobSpawnSettingsMixin {
   @Mutable
   @Shadow
   @Final
   private Map<MobCategory, WeightedList<SpawnerData>> spawners;

   @Inject(method = "<init>(FLjava/util/Map;Ljava/util/Map;)V", at = @At("RETURN"))
   private void reinit(
      float creatureSpawnProbability, Map<MobCategory, WeightedList<SpawnerData>> spawners, Map<EntityType<?>, MobSpawnCost> spawnCosts, CallbackInfo ci
   ) {
      Map<MobCategory, WeightedList<SpawnerData>> spawns = Maps.newEnumMap(MobCategory.class);
      spawns.putAll(this.spawners);
      this.spawners = spawns;
   }
}
