package glitchcore.fabric.core;

import glitchcore.core.GlitchCore;
import glitchcore.event.EventManager;
import glitchcore.event.RegistryEvent;
import glitchcore.event.TagsUpdatedEvent;
import glitchcore.event.TickEvent;
import glitchcore.event.server.RegisterCommandsEvent;
import glitchcore.fabric.GlitchCoreInitializer;
import glitchcore.util.Remapper;
import java.lang.reflect.Field;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TagsLoaded;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndLevelTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartLevelTick;
import net.fabricmc.fabric.api.event.registry.FabricRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class GlitchCoreFabric implements ModInitializer {
   public void onInitialize() {
      GlitchCore.init();
      FabricLoader.getInstance().getEntrypointContainers("glitchcore", GlitchCoreInitializer.class).forEach(entrypoint -> {
         GlitchCoreInitializer initializer = (GlitchCoreInitializer)entrypoint.getEntrypoint();
         initializer.onInitialize();
      });
      postRegisterEvents();
      ServerTickEvents.START_LEVEL_TICK.register((StartLevelTick)level -> EventManager.fire(new TickEvent.Level(TickEvent.Phase.START, level)));
      ServerTickEvents.END_LEVEL_TICK.register((EndLevelTick)level -> EventManager.fire(new TickEvent.Level(TickEvent.Phase.END, level)));
      CommandRegistrationCallback.EVENT
         .register(
            (CommandRegistrationCallback)(dispatcher, context, selection) -> EventManager.fire(new RegisterCommandsEvent(dispatcher, selection, context))
         );
      CommonLifecycleEvents.TAGS_LOADED
         .register(
            (TagsLoaded)(registries, client) -> EventManager.fire(
               new TagsUpdatedEvent(registries, client ? TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED : TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD)
            )
         );

      for (Field field : BuiltInRegistries.class.getFields()) {
         if (FabricRegistry.class.isAssignableFrom(field.getType())) {
            try {
               FabricRegistry fabricRegistry = (FabricRegistry)field.get(null);
               ResourceKey<? extends Registry<?>> registryKey = ((Registry)fabricRegistry).key();
               Remapper.getRemaps(registryKey).forEach((key, value) -> fabricRegistry.addAlias(key.identifier(), value.identifier()));
            } catch (IllegalAccessException var7) {
            }
         }
      }
   }

   private static void postRegisterEvents() {
      for (Identifier registryName : BuiltInRegistries.LOADERS.keySet()) {
         ResourceKey<? extends Registry<?>> registryKey = ResourceKey.createRegistryKey(registryName);
         BuiltInRegistries.REGISTRY
            .get(registryName)
            .ifPresent(
               registry -> EventManager.fire(
                  new RegistryEvent(registryKey, (location, value) -> Registry.register((Registry)registry.value(), location, value))
               )
            );
      }
   }
}
