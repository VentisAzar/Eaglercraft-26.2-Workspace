package net.caffeinemc.mods.lithium.common.client;

import java.util.concurrent.atomic.AtomicInteger;
import net.caffeinemc.mods.lithium.common.ai.brain.memories.BrainExtended;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemorySlot;

public class SharedFields {
   public static final AtomicInteger MAXIMUM_BIOME_PARTICLE_CHANCE = new AtomicInteger(Float.floatToIntBits(0.0F));
   public static final MemorySlot<?> DUMMY_SLOT;
   public static final Brain<?> DUMMY_BRAIN;

   static {
      if (BrainExtended.class.isAssignableFrom(Brain.class)) {
         DUMMY_SLOT = MemorySlot.create();
         Brain<LivingEntity> brain = new Brain();
         ((BrainExtended)brain).lithium$pretendAllMemoryTypesRegistered();
         DUMMY_BRAIN = brain;
      } else {
         DUMMY_SLOT = null;
         DUMMY_BRAIN = null;
      }
   }
}
