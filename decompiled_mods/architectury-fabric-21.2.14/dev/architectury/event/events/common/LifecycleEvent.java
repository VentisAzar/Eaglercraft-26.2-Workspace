package dev.architectury.event.events.common;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public interface LifecycleEvent {
   Event<LifecycleEvent.ServerState> SERVER_BEFORE_START = EventFactory.createLoop();
   Event<LifecycleEvent.ServerState> SERVER_STARTING = EventFactory.createLoop();
   Event<LifecycleEvent.ServerState> SERVER_STARTED = EventFactory.createLoop();
   Event<LifecycleEvent.ServerState> SERVER_STOPPING = EventFactory.createLoop();
   Event<LifecycleEvent.ServerState> SERVER_STOPPED = EventFactory.createLoop();
   Event<LifecycleEvent.ServerLevelState> SERVER_LEVEL_LOAD = EventFactory.createLoop();
   Event<LifecycleEvent.ServerLevelState> SERVER_LEVEL_UNLOAD = EventFactory.createLoop();
   Event<LifecycleEvent.ServerLevelState> SERVER_LEVEL_SAVE = EventFactory.createLoop();
   Event<Runnable> SETUP = EventFactory.createLoop();
   Event<LifecycleEvent.TagsUpdated> TAGS_UPDATED = EventFactory.createLoop();
   Event<LifecycleEvent.DatapackSync> DATAPACK_SYNC = EventFactory.createLoop();

   interface DatapackSync {
      void sync(ServerPlayer var1, boolean var2);
   }

   interface InstanceState<T> {
      void stateChanged(T var1);
   }

   interface LevelState<T extends Level> {
      void act(T var1);
   }

   interface ServerLevelState extends LifecycleEvent.LevelState<ServerLevel> {
   }

   interface ServerState extends LifecycleEvent.InstanceState<MinecraftServer> {
   }

   interface TagsUpdated {
      void tagsUpdated(RegistryAccess var1, boolean var2);
   }
}
