package net.fabricmc.fabric.impl.networking;

import java.util.ArrayList;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.ProtocolInfo.DetailsProvider;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.game.GameProtocols;
import org.jspecify.annotations.Nullable;

public record VanillaPacketTypes(PacketType<?>[] types) {
   public static final VanillaPacketTypes PLAY_S2C = of(GameProtocols.CLIENTBOUND_TEMPLATE);
   public static final VanillaPacketTypes PLAY_C2S = of(GameProtocols.SERVERBOUND_TEMPLATE);
   public static final VanillaPacketTypes CONFIGURATION_S2C = of(ConfigurationProtocols.CLIENTBOUND_TEMPLATE);
   public static final VanillaPacketTypes CONFIGURATION_C2S = of(ConfigurationProtocols.SERVERBOUND_TEMPLATE);

   public @Nullable PacketType<?> get(int id) {
      return id > 0 && id < this.types.length ? this.types[id] : null;
   }

   private static VanillaPacketTypes of(DetailsProvider factory) {
      ArrayList<PacketType<?>> list = new ArrayList<>();
      factory.details().listPackets((type, i) -> list.add(type));
      return new VanillaPacketTypes(list.toArray(PacketType[]::new));
   }

   public static VanillaPacketTypes get(ProtocolInfo<?> protocolInfo) {
      return switch (protocolInfo.id()) {
         case CONFIGURATION -> protocolInfo.flow() == PacketFlow.CLIENTBOUND ? CONFIGURATION_S2C : CONFIGURATION_C2S;
         case PLAY -> protocolInfo.flow() == PacketFlow.CLIENTBOUND ? PLAY_S2C : PLAY_C2S;
         default -> throw new IllegalArgumentException("Not implemented for " + protocolInfo.id() + "!");
      };
   }
}
