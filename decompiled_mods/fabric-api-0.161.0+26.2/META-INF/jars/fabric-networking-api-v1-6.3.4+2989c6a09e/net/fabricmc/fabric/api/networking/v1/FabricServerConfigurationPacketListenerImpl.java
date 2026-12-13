package net.fabricmc.fabric.api.networking.v1;

import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ConfigurationTask.Type;

public interface FabricServerConfigurationPacketListenerImpl {
   default void addTask(ConfigurationTask task) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }

   default void completeTask(Type key) {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
