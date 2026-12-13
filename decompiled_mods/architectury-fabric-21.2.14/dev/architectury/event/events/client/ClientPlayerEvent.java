package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

public interface ClientPlayerEvent {
   Event<ClientPlayerEvent.ClientPlayerJoin> CLIENT_PLAYER_JOIN = EventFactory.createLoop();
   Event<ClientPlayerEvent.ClientPlayerQuit> CLIENT_PLAYER_QUIT = EventFactory.createLoop();
   Event<ClientPlayerEvent.ClientPlayerRespawn> CLIENT_PLAYER_RESPAWN = EventFactory.createLoop();

   interface ClientPlayerJoin {
      void join(LocalPlayer var1);
   }

   interface ClientPlayerQuit {
      void quit(@Nullable LocalPlayer var1);
   }

   interface ClientPlayerRespawn {
      void respawn(LocalPlayer var1, LocalPlayer var2);
   }
}
