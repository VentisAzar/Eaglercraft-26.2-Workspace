package glitchcore.fabric.network;

import glitchcore.network.CustomPacket;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking.ConfigurationPayloadHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.Context;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.PlayPayloadHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class GCPayloadFactory<T extends CustomPacket<T>> {
   protected final Type<GCPayloadFactory<T>.Impl> type;
   protected final CustomPacket<T> packet;
   private final StreamCodec<? super FriendlyByteBuf, GCPayloadFactory<T>.Impl> codec;

   public GCPayloadFactory(Identifier name, CustomPacket<T> packet) {
      this.type = new Type(Identifier.parse(name.toString()));
      this.packet = packet;
      this.codec = CustomPacketPayload.codec(GCPayloadFactory.Impl::write, x$0 -> new GCPayloadFactory.Impl(x$0));
      if (packet.getPhase() == CustomPacket.Phase.PLAY) {
         PayloadTypeRegistry.serverboundPlay().register(this.type, this.codec);
         PayloadTypeRegistry.clientboundPlay().register(this.type, this.codec);
         ServerPlayNetworking.registerGlobalReceiver(this.type, new PlayPayloadHandler<GCPayloadFactory<T>.Impl>() {
            public void receive(GCPayloadFactory<T>.Impl payload, final Context context) {
               GCPayloadFactory.this.packet.handle(payload.data, new CustomPacket.Context() {
                  @Override
                  public boolean isClientSide() {
                     return false;
                  }

                  @Override
                  public Optional<Player> getPlayer() {
                     return Optional.of(context.player());
                  }
               });
            }
         });
      } else if (packet.getPhase() == CustomPacket.Phase.CONFIGURATION) {
         PayloadTypeRegistry.serverboundConfiguration().register(this.type, this.codec);
         PayloadTypeRegistry.clientboundConfiguration().register(this.type, this.codec);
         ServerConfigurationNetworking.registerGlobalReceiver(this.type, new ConfigurationPayloadHandler<GCPayloadFactory<T>.Impl>() {
            public void receive(GCPayloadFactory<T>.Impl payload, net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking.Context context) {
               GCPayloadFactory.this.packet.handle(payload.data, new CustomPacket.Context() {
                  @Override
                  public boolean isClientSide() {
                     return false;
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

   public CustomPacketPayload createPayload(T data) {
      return new GCPayloadFactory.Impl(data);
   }

   public class Impl implements CustomPacketPayload {
      protected final T data;

      private Impl(T data) {
         this.data = data;
      }

      Impl(FriendlyByteBuf buf) {
         this.data = GCPayloadFactory.this.packet.decode(buf);
      }

      public void write(FriendlyByteBuf buf) {
         this.data.encode(buf);
      }

      public Type<? extends CustomPacketPayload> type() {
         return GCPayloadFactory.this.type;
      }
   }
}
