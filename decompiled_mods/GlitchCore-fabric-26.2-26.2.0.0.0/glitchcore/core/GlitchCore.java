package glitchcore.core;

import glitchcore.network.PacketHandler;
import glitchcore.network.SyncConfigPacket;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GlitchCore {
   public static final String MOD_ID = "glitchcore";
   public static final Logger LOGGER = LogManager.getLogger("glitchcore");
   private static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("glitchcore", "main");
   public static final PacketHandler PACKET_HANDLER = new PacketHandler(CHANNEL);

   public static void init() {
      registerPackets();
   }

   private static void registerPackets() {
      PACKET_HANDLER.register(Identifier.fromNamespaceAndPath("glitchcore", "sync_config"), new SyncConfigPacket());
   }
}
