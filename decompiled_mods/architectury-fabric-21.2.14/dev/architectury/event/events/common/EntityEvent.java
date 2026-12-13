package dev.architectury.event.events.common;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import dev.architectury.utils.value.DoubleValue;
import dev.architectury.utils.value.FloatValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.jetbrains.annotations.Nullable;

public interface EntityEvent {
   Event<EntityEvent.LivingDeath> LIVING_DEATH = EventFactory.createEventResult();
   Event<EntityEvent.LivingHurt> LIVING_HURT = EventFactory.createEventResult();
   Event<EntityEvent.LivingCheckSpawn> LIVING_CHECK_SPAWN = EventFactory.createEventResult();
   Event<EntityEvent.LivingDamagePost> LIVING_DAMAGE_POST = EventFactory.createLoop();
   Event<EntityEvent.Add> ADD = EventFactory.createEventResult();
   Event<EntityEvent.Remove> REMOVE = EventFactory.createLoop();
   Event<EntityEvent.EquipmentChange> EQUIPMENT_CHANGE = EventFactory.createLoop();
   Event<EntityEvent.StartTracking> START_TRACKING = EventFactory.createLoop();
   Event<EntityEvent.StopTracking> STOP_TRACKING = EventFactory.createLoop();
   Event<EntityEvent.EnterSection> ENTER_SECTION = EventFactory.createLoop();
   Event<EntityEvent.AnimalTame> ANIMAL_TAME = EventFactory.createEventResult();
   Event<EntityEvent.LivingFall> LIVING_FALL = EventFactory.createEventResult();
   Event<EntityEvent.Mount> MOUNT = EventFactory.createEventResult();

   interface Add {
      EventResult add(Entity var1, Level var2);
   }

   interface AnimalTame {
      EventResult tame(Animal var1, Player var2);
   }

   interface EnterSection {
      void enterSection(Entity var1, int var2, int var3, int var4, int var5, int var6, int var7);
   }

   interface EquipmentChange {
      void change(LivingEntity var1, EquipmentSlot var2, ItemStack var3, ItemStack var4);
   }

   interface LivingCheckSpawn {
      EventResult canSpawn(LivingEntity var1, LevelAccessor var2, double var3, double var5, double var7, EntitySpawnReason var9, @Nullable BaseSpawner var10);
   }

   interface LivingDamagePost {
      void damage(LivingEntity var1, DamageSource var2, float var3, float var4, boolean var5);
   }

   interface LivingDeath {
      EventResult die(LivingEntity var1, DamageSource var2);
   }

   interface LivingFall {
      EventResult fall(LivingEntity var1, DoubleValue var2, FloatValue var3);
   }

   interface LivingHurt {
      EventResult hurt(LivingEntity var1, DamageSource var2, float var3);
   }

   interface Mount {
      EventResult mount(Entity var1, Entity var2, boolean var3);
   }

   interface Remove {
      void remove(Entity var1, Level var2);
   }

   interface StartTracking {
      void startTracking(Entity var1, ServerPlayer var2);
   }

   interface StopTracking {
      void stopTracking(Entity var1, ServerPlayer var2);
   }
}
