package net.fabricmc.fabric.impl.networking;

import net.minecraft.network.protocol.Packet;

public interface PacketCallbackListener {
   void sent(Packet<?> var1);
}
