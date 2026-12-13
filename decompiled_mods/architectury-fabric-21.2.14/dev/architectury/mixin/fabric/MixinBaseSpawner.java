package dev.architectury.mixin.fabric;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BaseSpawner.class)
public abstract class MixinBaseSpawner {
   @Redirect(
      method = "serverTick",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Mob;checkSpawnRules(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/EntitySpawnReason;)Z",
         ordinal = 0
      )
   )
   private boolean checkSpawnerSpawn(Mob mob, LevelAccessor level, EntitySpawnReason reason) {
      EventResult result = EntityEvent.LIVING_CHECK_SPAWN.invoker().canSpawn(mob, level, mob.getX(), mob.getY(), mob.getZ(), reason, (BaseSpawner)this);
      return result.value() != null ? result.value() : mob.checkSpawnRules(level, reason) && mob.checkSpawnObstruction(level);
   }

   @Redirect(
      method = "serverTick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;checkSpawnObstruction(Lnet/minecraft/world/level/LevelReader;)Z", ordinal = 0)
   )
   private boolean skipDoubleObstruction(Mob mob, LevelReader levelReader) {
      return true;
   }
}
