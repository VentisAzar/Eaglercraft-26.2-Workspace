package net.fabricmc.fabric.impl.networking;

public interface CommonPacketHandler {
   void onCommonVersionPacket(int var1);

   void onCommonRegisterPacket(CommonRegisterPayload var1);

   CommonRegisterPayload createRegisterPayload();

   int getNegotiatedVersion();
}
