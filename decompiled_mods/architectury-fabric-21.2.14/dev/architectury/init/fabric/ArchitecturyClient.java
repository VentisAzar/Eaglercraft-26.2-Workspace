package dev.architectury.init.fabric;

import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.networking.ClientSpawnEntityPacket;
import net.minecraft.client.Minecraft;

public class ArchitecturyClient {
   public static void init() {
      LifecycleEvent.SETUP.invoker().run();
      ClientLifecycleEvent.CLIENT_SETUP.invoker().stateChanged(Minecraft.getInstance());
      ClientSpawnEntityPacket.register();
   }
}
