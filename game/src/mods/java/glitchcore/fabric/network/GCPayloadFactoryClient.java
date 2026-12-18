package glitchcore.fabric.network;

import glitchcore.network.CustomPacket;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.ConfigurationPayloadHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.PlayPayloadHandler;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class GCPayloadFactoryClient<T extends CustomPacket<T>> extends GCPayloadFactory<T> {
   public GCPayloadFactoryClient(Identifier channel, CustomPacket<T> packet) {
      super(channel, packet);
      if (packet.getPhase() == CustomPacket.Phase.PLAY) {
         ClientPlayNetworking.registerGlobalReceiver(this.type, new PlayPayloadHandler<GCPayloadFactory<T>.Impl>() {
            public void receive(GCPayloadFactory<T>.Impl payload, final Context context) {
               GCPayloadFactoryClient.this.packet.handle(payload.data, new CustomPacket.Context() {
                  @Override
                  public boolean isClientSide() {
                     return true;
                  }

                  @Override
                  public Optional<Player> getPlayer() {
                     return Optional.of(context.player());
                  }
               });
            }
         });
      } else if (packet.getPhase() == CustomPacket.Phase.CONFIGURATION) {
         ClientConfigurationNetworking.registerGlobalReceiver(this.type, new ConfigurationPayloadHandler<GCPayloadFactory<T>.Impl>() {
            public void receive(GCPayloadFactory<T>.Impl payload, net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.Context context) {
               GCPayloadFactoryClient.this.packet.handle(payload.data, new CustomPacket.Context() {
                  @Override
                  public boolean isClientSide() {
                     return true;
                  }

                  @Override
                  public Optional<Player> getPlayer() {
                     return Optional.empty();
                  }
               });
            }
         });
      }
   }
}
