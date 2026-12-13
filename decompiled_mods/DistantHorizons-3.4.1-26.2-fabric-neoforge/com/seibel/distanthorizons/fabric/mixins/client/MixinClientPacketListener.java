package com.seibel.distanthorizons.fabric.mixins.client;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import java.util.concurrent.AbstractExecutorService;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {
   @Shadow
   private ClientLevel level;

   @Inject(method = "handleLogin", at = @At("RETURN"))
   void onHandleLoginEnd(CallbackInfo ci) {
      ClientApi.INSTANCE.onClientOnlyConnected();
   }

   @Inject(method = "close", at = @At("HEAD"))
   void onCleanupStart(CallbackInfo ci) {
      ClientApi.INSTANCE.onClientOnlyDisconnected();
   }

   @Inject(method = "enableChunkLight", at = @At("TAIL"))
   void onEnableChunkLight(LevelChunk chunk, int x, int z, CallbackInfo ci) {
      if (chunk != null) {
         AbstractExecutorService executor = ThreadPoolUtil.getFileHandlerExecutor();
         if (executor != null) {
            ClientLevel clientLevel = (ClientLevel)chunk.getLevel();
            executor.execute(() -> {
               IClientLevelWrapper clientLevelWrapper = ClientLevelWrapper.getWrapper(clientLevel);
               SharedApi.INSTANCE.applyChunkUpdate(new ChunkWrapper(chunk, clientLevelWrapper), clientLevelWrapper, true);
            });
         }
      }
   }
}
