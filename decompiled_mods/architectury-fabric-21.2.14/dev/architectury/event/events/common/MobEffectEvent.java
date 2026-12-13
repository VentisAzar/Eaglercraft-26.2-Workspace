package dev.architectury.event.events.common;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public interface MobEffectEvent {
   Event<MobEffectEvent.AllowAdd> ALLOW_ADD = EventFactory.createEventResult();
   Event<MobEffectEvent.AfterAdd> AFTER_ADD = EventFactory.createLoop();
   Event<MobEffectEvent.AllowRemove> ALLOW_REMOVE = EventFactory.createEventResult();

   interface AfterAdd {
      void afterAdd(LivingEntity var1, MobEffectInstance var2);
   }

   interface AllowAdd {
      EventResult allowAdd(LivingEntity var1, MobEffectInstance var2);
   }

   interface AllowRemove {
      EventResult allowRemove(LivingEntity var1, MobEffectInstance var2);
   }
}
