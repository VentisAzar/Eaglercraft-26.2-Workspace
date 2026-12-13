package net.fabricmc.fabric.api.networking.v1.context;

import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface PacketContextProvider {
   default PacketContext getPacketContext() {
      throw new UnsupportedOperationException("Implemented via mixin");
   }
}
