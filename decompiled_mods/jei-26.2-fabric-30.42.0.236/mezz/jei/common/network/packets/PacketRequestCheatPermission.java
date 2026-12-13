package mezz.jei.common.network.packets;

import mezz.jei.common.config.IServerConfig;
import mezz.jei.common.network.IConnectionToClient;
import mezz.jei.common.network.ServerPacketContext;
import mezz.jei.common.util.ServerCommandUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class PacketRequestCheatPermission extends PlayToServerPacket<PacketRequestCheatPermission> {
   public static final PacketRequestCheatPermission INSTANCE = new PacketRequestCheatPermission();
   public static final Type<PacketRequestCheatPermission> TYPE = new Type(Identifier.fromNamespaceAndPath("jei", "request_cheat_permission"));
   public static final StreamCodec<RegistryFriendlyByteBuf, PacketRequestCheatPermission> STREAM_CODEC = StreamCodec.unit(INSTANCE);

   private PacketRequestCheatPermission() {
   }

   @Override
   public Type<PacketRequestCheatPermission> type() {
      return TYPE;
   }

   @Override
   public StreamCodec<RegistryFriendlyByteBuf, PacketRequestCheatPermission> streamCodec() {
      return STREAM_CODEC;
   }

   @Override
   public void process(ServerPacketContext context) {
      ServerPlayer player = context.player();
      IServerConfig serverConfig = context.serverConfig();
      boolean hasPermission = ServerCommandUtil.hasPermissionForCheatMode(player, serverConfig);
      PacketCheatPermission packetCheatPermission = new PacketCheatPermission(hasPermission, serverConfig);
      IConnectionToClient connection = context.connection();
      connection.sendPacketToClient(packetCheatPermission, player);
   }
}
