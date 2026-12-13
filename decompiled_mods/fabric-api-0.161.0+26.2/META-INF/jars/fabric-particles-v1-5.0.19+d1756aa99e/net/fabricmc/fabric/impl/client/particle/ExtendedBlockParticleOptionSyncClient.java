package net.fabricmc.fabric.impl.client.particle;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.impl.particle.ExtendedBlockParticleOptionSync;

public class ExtendedBlockParticleOptionSyncClient implements ClientModInitializer {
   public void onInitializeClient() {
      ClientConfigurationNetworking.registerGlobalReceiver(ExtendedBlockParticleOptionSync.DummyPayload.ID, (var0, var1) -> {});
   }
}
