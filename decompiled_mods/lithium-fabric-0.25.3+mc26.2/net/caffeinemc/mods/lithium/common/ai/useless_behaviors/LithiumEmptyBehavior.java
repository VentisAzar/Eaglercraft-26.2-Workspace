package net.caffeinemc.mods.lithium.common.ai.useless_behaviors;

import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.Behavior.Status;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class LithiumEmptyBehavior<E extends LivingEntity> implements BehaviorControl<E> {
   public static LithiumEmptyBehavior EMPTY_BEHAVIOR_SENTINEL = new LithiumEmptyBehavior();

   public Status getStatus() {
      return Status.STOPPED;
   }

   public Set<MemoryModuleType<?>> getRequiredMemories() {
      return Set.of();
   }

   public boolean tryStart(ServerLevel serverLevel, E livingEntity, long l) {
      return false;
   }

   public void tickOrStop(ServerLevel serverLevel, E livingEntity, long l) {
   }

   public void doStop(ServerLevel serverLevel, E livingEntity, long l) {
   }

   public String debugString() {
      return "Lithium Empty Behavior";
   }
}
