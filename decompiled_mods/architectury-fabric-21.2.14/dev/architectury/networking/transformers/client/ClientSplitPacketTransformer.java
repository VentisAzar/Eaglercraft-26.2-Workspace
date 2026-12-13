package dev.architectury.networking.transformers.client;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.transformers.SplitPacketTransformer;
import java.util.Map;

public class ClientSplitPacketTransformer {
   public static void init(Map<SplitPacketTransformer.PartKey, SplitPacketTransformer.PartData> cache) {
      ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> cache.keySet().removeIf(key -> key.side() == NetworkManager.Side.S2C));
   }
}
