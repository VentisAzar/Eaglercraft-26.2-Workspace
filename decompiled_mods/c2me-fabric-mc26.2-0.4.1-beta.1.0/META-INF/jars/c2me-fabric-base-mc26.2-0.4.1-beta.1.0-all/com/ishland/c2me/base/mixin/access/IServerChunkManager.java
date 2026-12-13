package com.ishland.c2me.base.mixin.access;

import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerChunkCache.MainThreadExecutor;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ServerChunkCache.class)
public interface IServerChunkManager {
   @Accessor("ticketStorage")
   TicketStorage getTicketManager();

   @Accessor("mainThreadProcessor")
   MainThreadExecutor getMainThreadExecutor();

   @Invoker("runDistanceManagerUpdates")
   boolean invokeUpdateChunks();
}
