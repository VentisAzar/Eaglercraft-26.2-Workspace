package team.creative.creativecore.common.network;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.apache.logging.log4j.Logger;
import team.creative.creativecore.CreativeCore;
import team.creative.creativecore.common.level.ISubLevel;

public class CreativeNetwork {
   public final Identifier CHANNEL;
   private final HashMap<Class<? extends CreativePacket>, CreativeNetworkPacket> packetTypes = new HashMap<>();
   private final Logger logger;
   private final String modid;
   private int id = 0;

   public static boolean isSideOnlyPresent(Field field) {
      return field.isAnnotationPresent(Environment.class);
   }

   public CreativeNetwork(int version, Logger logger, Identifier location) {
      this.logger = logger;
      this.CHANNEL = location;
      this.modid = location.getNamespace();
      this.logger.debug("Created network " + location);
   }

   public <T extends CreativePacket> void registerType(Class<T> classType, Supplier<T> supplier) {
      CreativeNetworkPacket<T> handler = new CreativeNetworkPacket<>(Identifier.tryBuild(this.modid, this.id + ""), classType, supplier, true);
      PayloadTypeRegistry.clientboundPlay()
         .register(handler.sid, StreamCodec.ofMember((x, y) -> handler.write((T)x, (CreativeByteBuf)y, PacketFlow.CLIENTBOUND), x -> {
            T packet = handler.read((CreativeByteBuf)x, PacketFlow.CLIENTBOUND);
            packet.setType(handler.sid);
            return packet;
         }));
      PayloadTypeRegistry.serverboundPlay()
         .register(handler.sid, StreamCodec.ofMember((x, y) -> handler.write((T)x, (CreativeByteBuf)y, PacketFlow.SERVERBOUND), x -> {
            T packet = handler.read((CreativeByteBuf)x, PacketFlow.SERVERBOUND);
            packet.setType(handler.sid);
            return packet;
         }));
      if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
         CreativeNetworkClient.registerClientType(handler);
      }

      ServerPlayNetworking.registerGlobalReceiver(handler.sid, (payload, context) -> {
         try {
            context.server().execute(() -> payload.execute(context.player()));
         } catch (Throwable e) {
            CreativeCore.LOGGER.error("Executing a packet ran into an exception", e);
            CreativeCore.LOGGER.catching(e);
            throw e;
         }
      });
      this.packetTypes.put(classType, handler);
      this.id++;
   }

   public CreativeNetworkPacket getPacketType(Class<? extends CreativePacket> clazz) {
      return this.packetTypes.get(clazz);
   }

   protected <T extends CreativePacket> T prepare(T packet, PacketFlow flow) {
      packet.setType(this.packetTypes.get(packet.getClass()).sid);
      return packet;
   }

   public void sendToServer(CreativePacket message) {
      ClientPlayNetworking.send(this.prepare(message, PacketFlow.CLIENTBOUND));
   }

   public void sendToClient(CreativePacket message, ServerPlayer player) {
      ServerPlayNetworking.send(player, this.prepare(message, PacketFlow.SERVERBOUND));
   }

   public void sendToClient(CreativePacket message, Level level, BlockPos pos) {
      if (level instanceof ISubLevel) {
         this.sendToClientTracking(message, ((ISubLevel)level).getHolder());
      } else {
         this.sendToClient(message, level.getChunkAt(pos));
      }
   }

   public void sendToClient(CreativePacket message, LevelChunk chunk) {
      CreativePacket p = this.prepare(message, PacketFlow.SERVERBOUND);

      for (ServerPlayer player : ((ServerLevel)chunk.getLevel()).getChunkSource().chunkMap.getPlayers(chunk.getPos(), false)) {
         ServerPlayNetworking.send(player, p);
      }
   }

   public void sendToClientTracking(CreativePacket message, Entity entity) {
      if (entity.level() instanceof ISubLevel sub) {
         this.sendToClientTracking(message, sub.getHolder());
      } else {
         CreativePacket p = this.prepare(message, PacketFlow.SERVERBOUND);
         if (entity.level().getChunkSource() instanceof ServerChunkCache chunkCache) {
            chunkCache.sendToTrackingPlayers(entity, ServerPlayNetworking.createClientboundPacket(p));
         }
      }
   }

   public void sendToClientTrackingAndSelf(CreativePacket message, Entity entity) {
      if (entity.level() instanceof ISubLevel sub) {
         this.sendToClientTrackingAndSelf(message, sub.getHolder());
      } else {
         CreativePacket p = this.prepare(message, PacketFlow.SERVERBOUND);
         if (entity.level().getChunkSource() instanceof ServerChunkCache chunkCache) {
            chunkCache.sendToTrackingPlayersAndSelf(entity, ServerPlayNetworking.createClientboundPacket(p));
         }
      }
   }

   public void sendToClientAll(MinecraftServer server, CreativePacket message) {
      this.prepare(message, PacketFlow.SERVERBOUND);

      for (ServerPlayer player : PlayerLookup.all(server)) {
         ServerPlayNetworking.send(player, message);
      }
   }
}
