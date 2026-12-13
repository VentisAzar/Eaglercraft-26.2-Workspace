package net.lostluma.dynamic_fps.impl.fabric.service;

import dynamic_fps.impl.service.Platform;
import dynamic_fps.impl.service.Platform.StartTickEvent;
import dynamic_fps.impl.util.Version;
import dynamic_fps.impl.util.Version.VersionParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public class FabricPlatform implements Platform {
   public String getName() {
      return this.isModLoaded("quilt_loader") ? "Quilt" : "Fabric";
   }

   public Path getCacheDir() {
      Path base = FabricLoader.getInstance().getGameDir();
      return this.ensureDir(base.resolve(".cache").resolve("dynamic_fps"));
   }

   public Path getConfigDir() {
      return FabricLoader.getInstance().getConfigDir();
   }

   public boolean isDevelopmentEnvironment() {
      return FabricLoader.getInstance().isDevelopmentEnvironment();
   }

   public boolean isModLoaded(String modId) {
      return FabricLoader.getInstance().isModLoaded(modId);
   }

   public Optional<Version> getModVersion(String modId) {
      Optional<ModContainer> optional = FabricLoader.getInstance().getModContainer(modId);
      if (!optional.isPresent()) {
         return Optional.empty();
      }

      String raw = optional.get().getMetadata().getVersion().getFriendlyString();

      try {
         return Optional.of(Version.of(raw));
      } catch (VersionParseException e) {
         throw new RuntimeException(e);
      }
   }

   public void registerStartTickEvent(StartTickEvent event) {
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)minecraft -> event.onStartTick());
   }

   private Path ensureDir(Path path) {
      try {
         Files.createDirectories(path);
         return path;
      } catch (IOException e) {
         throw new RuntimeException("Failed to create Dynamic FPS directory.", e);
      }
   }
}
