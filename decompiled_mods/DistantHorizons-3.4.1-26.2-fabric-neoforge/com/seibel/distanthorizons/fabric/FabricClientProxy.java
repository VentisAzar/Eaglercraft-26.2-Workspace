package com.seibel.distanthorizons.fabric;

import com.seibel.distanthorizons.common.AbstractModInitializer;
import com.seibel.distanthorizons.common.AbstractPluginPacketSender;
import com.seibel.distanthorizons.common.CommonPacketPayload;
import com.seibel.distanthorizons.common.util.DebugKeybindHandler;
import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftClientWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IPluginPacketSender;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import java.util.concurrent.AbstractExecutorService;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AfterOpaqueTerrain;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AfterTranslucentTerrain;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.HitResult.Type;

@Environment(EnvType.CLIENT)
public class FabricClientProxy implements AbstractModInitializer.IEventProxy {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final MinecraftClientWrapper MC = MinecraftClientWrapper.INSTANCE;
   private static final AbstractPluginPacketSender PACKET_SENDER = (AbstractPluginPacketSender)SingletonInjector.INSTANCE.get(IPluginPacketSender.class);

   @Override
   public void registerEvents() {
      LOGGER.info("Registering Fabric Client Events");
      ClientChunkEvents.CHUNK_LOAD.register((Load)(level, chunk) -> {
         if (MC.clientConnectedToDedicatedServer()) {
            AbstractExecutorService executor = ThreadPoolUtil.getFileHandlerExecutor();
            if (executor != null) {
               executor.execute(() -> {
                  IClientLevelWrapper wrappedLevel = ClientLevelWrapper.getWrapper(level);
                  SharedApi.INSTANCE.applyChunkUpdate(new ChunkWrapper(chunk, wrappedLevel), wrappedLevel, true);
               });
            }
         }
      });
      AttackBlockCallback.EVENT.register((AttackBlockCallback)(player, level, interactionHand, blockPos, direction) -> {
         if (MC.clientConnectedToDedicatedServer()) {
            IClientLevelWrapper wrappedLevel = ClientLevelWrapper.getWrapper((ClientLevel)level);
            if (!SharedApi.isChunkAtBlockPosAlreadyUpdating(wrappedLevel, blockPos.getX(), blockPos.getZ())) {
               AbstractExecutorService executor = ThreadPoolUtil.getFileHandlerExecutor();
               if (executor != null) {
                  executor.execute(() -> {
                     ChunkAccess chunk = level.getChunk(blockPos);
                     if (chunk != null) {
                        SharedApi.INSTANCE.applyChunkUpdate(new ChunkWrapper(chunk, wrappedLevel), wrappedLevel, true);
                     }
                  });
               }
            }
         }

         return InteractionResult.PASS;
      });
      UseBlockCallback.EVENT.register((UseBlockCallback)(player, level, hand, hitResult) -> {
         if (MC.clientConnectedToDedicatedServer() && hitResult.getType() == Type.BLOCK && !hitResult.isInside()) {
            IClientLevelWrapper wrappedLevel = ClientLevelWrapper.getWrapper((ClientLevel)level);
            if (!SharedApi.isChunkAtBlockPosAlreadyUpdating(wrappedLevel, hitResult.getBlockPos().getX(), hitResult.getBlockPos().getZ())) {
               AbstractExecutorService executor = ThreadPoolUtil.getFileHandlerExecutor();
               if (executor != null) {
                  executor.execute(() -> {
                     ChunkAccess chunk = level.getChunk(hitResult.getBlockPos());
                     if (chunk != null) {
                        SharedApi.INSTANCE.applyChunkUpdate(new ChunkWrapper(chunk, wrappedLevel), wrappedLevel, true);
                     }
                  });
               }
            }
         }

         return InteractionResult.PASS;
      });
      LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register((AfterTranslucentTerrain)levelRenderContext -> ClientApi.INSTANCE.renderFadeTransparent());
      LevelRenderEvents.AFTER_OPAQUE_TERRAIN.register((AfterOpaqueTerrain)levelTerrainRenderContext -> ClientApi.INSTANCE.renderFadeOpaque());
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         if (client.player != null) {
            DebugKeybindHandler.checkDebugKeysEachTick();
         }
      });
      PayloadTypeRegistry.clientboundPlay().register(CommonPacketPayload.TYPE, new CommonPacketPayload.Codec());
      ClientPlayNetworking.registerGlobalReceiver(CommonPacketPayload.TYPE, (payload, context) -> {
         if (payload.message() != null) {
            ClientApi.INSTANCE.pluginMessageReceived(payload.message());
         }
      });
   }
}
