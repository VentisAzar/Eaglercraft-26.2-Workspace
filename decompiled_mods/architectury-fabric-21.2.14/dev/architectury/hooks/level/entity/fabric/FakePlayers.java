package dev.architectury.hooks.level.entity.fabric;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.world.entity.player.Player;

public interface FakePlayers {
   Event<FakePlayers> EVENT = EventFactory.createEventResult();

   EventResult isFakePlayer(Player var1);
}
