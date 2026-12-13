package net.caffeinemc.mods.sodium.mixin.core.world.map;

import java.util.Map;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTrackerHolder;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData.BlockEntityTagOutput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientChunkCache.class)
public class ClientChunkCacheMixin {
   @Shadow
   @Final
   private ClientLevel level;

   @Inject(
      method = "drop",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientChunkCache$Storage;drop(ILnet/minecraft/world/level/chunk/LevelChunk;)V",
         shift = Shift.AFTER
      )
   )
   private void onChunkUnloaded(ChunkPos pos, CallbackInfo ci) {
      ChunkTrackerHolder.get(this.level).onChunkStatusRemoved(pos.x(), pos.z(), 1);
   }

   @Inject(
      method = "replaceWithPacketData",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;onChunkLoaded(Lnet/minecraft/world/level/ChunkPos;)V",
         shift = Shift.AFTER
      )
   )
   private void onChunkLoaded(
      int chunkX,
      int chunkZ,
      FriendlyByteBuf readBuffer,
      Map<Types, long[]> heightmaps,
      Consumer<BlockEntityTagOutput> blockEntities,
      CallbackInfoReturnable<LevelChunk> cir
   ) {
      ChunkTrackerHolder.get(this.level).onChunkStatusAdded(chunkX, chunkZ, 1);
   }
}
