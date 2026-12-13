package com.ishland.c2me.rewrites.chunksystem.mixin.scalablelux;

import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import com.ishland.c2me.rewrites.chunksystem.common.TheChunkSystem;
import com.ishland.c2me.rewrites.chunksystem.common.TicketTypeExtension;
import com.ishland.c2me.rewrites.chunksystem.common.async_chunkio.AsyncSerializationUtil;
import com.ishland.c2me.rewrites.chunksystem.common.ducks.IChunkSystemAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(targets = "ca/spottedleaf/starlight/common/integration/v0/ChunkSystemHooks")
public class MixinChunkSystemHooks {
   @Overwrite
   public static boolean isTicketThreadSafe() {
      return true;
   }

   @Overwrite
   public static boolean isNonFullTicket() {
      return true;
   }

   @Overwrite
   public static boolean avoidLightCopy() {
      return AsyncSerializationUtil.duringUnloadSerialization.isBound();
   }

   @Overwrite
   public static void addLightTicket(ServerLevel world, ChunkPos pos) {
      TheChunkSystem theChunkSystem = ((IChunkSystemAccess)world.getChunkSource().chunkMap).c2me$getTheChunkSystem();
      theChunkSystem.addTicket(pos, TicketTypeExtension.LIGHT_TICKET, pos, NewChunkStatus.fromVanillaStatus(ChunkStatus.LIGHT), null);
   }

   @Overwrite
   public static void removeLightTicket(ServerLevel world, ChunkPos pos) {
      TheChunkSystem theChunkSystem = ((IChunkSystemAccess)world.getChunkSource().chunkMap).c2me$getTheChunkSystem();
      theChunkSystem.removeTicket(pos, TicketTypeExtension.LIGHT_TICKET, pos, NewChunkStatus.fromVanillaStatus(ChunkStatus.LIGHT));
   }
}
