package com.ishland.c2me.base.mixin.access;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.SimulationChunkTracker;
import net.minecraft.server.level.DistanceManager.PlayerTicketTracker;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DistanceManager.class)
public interface IChunkLevelManager {
   @Invoker("updatePlayerTickets")
   void invokeSetWatchDistance(int var1);

   @Accessor("playersPerChunk")
   Long2ObjectMap<ObjectSet<ServerPlayer>> getPlayersByChunkPos();

   @Accessor("playerTicketManager")
   PlayerTicketTracker getNearbyChunkTicketUpdater();

   @Accessor("simulationChunkTracker")
   SimulationChunkTracker getSimulationDistanceLevelPropagator();

   @Accessor("ticketStorage")
   TicketStorage getTicketManager();
}
