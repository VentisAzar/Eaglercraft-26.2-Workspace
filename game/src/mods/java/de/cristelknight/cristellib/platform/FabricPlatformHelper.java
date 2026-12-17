package de.cristelknight.cristellib.platform;

import com.mojang.datafixers.util.Pair;
import de.cristelknight.cristellib.Constants;
import de.cristelknight.cristellib.api.CristelLibAPI;
import de.cristelknight.cristellib.data.PathFinder;
import de.cristelknight.cristellib.platform.services.IPlatformHelper;
import de.cristelknight.cristellib.util.Platform;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.fabric.impl.resource.pack.ModNioPackResources;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.jetbrains.annotations.Nullable;

public class FabricPlatformHelper implements IPlatformHelper {
   @Override
   public Path getConfigDirectory() {
      return FabricLoader.getInstance().getConfigDir();
   }

   @Override
   public InputStream getResourceStream(String modId, String subPath) {
      Path pathC = getResourceDirectory(modId, subPath);
      if (pathC == null) {
         return null;
      }

      try {
         return Files.newInputStream(pathC);
      } catch (IOException e) {
         Constants.LOG.warn("Couldn't create Input Stream for Path {}", pathC, e);
         return null;
      }
   }

   @Override
   public Pair<PackResources, PackResources> registerBuiltinResourcePack(Identifier id, Component displayName) {
      String modId = id.getNamespace();
      ModContainer container = (ModContainer)FabricLoader.getInstance().getModContainer(modId).orElse(null);
      if (container != null) {
         ModNioPackResources server = ModNioPackResources.create(
            id.toString(), container, id.getPath(), PackType.SERVER_DATA, PackActivationType.ALWAYS_ENABLED, false
         );
         ModNioPackResources client = ModNioPackResources.create(
            id.toString(), container, id.getPath(), PackType.CLIENT_RESOURCES, PackActivationType.ALWAYS_ENABLED, false
         );
         return new Pair(server, client);
      } else {
         Constants.LOG.warn("Couldn't get mod container for modId: {}", modId);
         return null;
      }
   }

   @Override
   public PackResources createOverlay(PackResources pack, String overlay) {
      if (pack instanceof ModNioPackResources modNioPack) {
         return modNioPack.createOverlay(overlay);
      } else {
         Constants.LOG.warn("Couldn't create overlay for Pack: {}, because it does not support overlays", pack.packId());
         return null;
      }
   }

   @Override
   public String getModDisplayName(String modId) {
      return FabricLoader.getInstance().getModContainer(modId).map(container -> container.getMetadata().getName()).orElse(modId);
   }

   @Override
   public Platform getPlatform() {
      return Platform.FABRIC;
   }

   @Override
   public boolean isClient() {
      return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
   }

   @Override
   public void findInModFiles(String modId, String startingFolder, Predicate<Path> fileFilter, Consumer<String> consumer) {
      for (Path root : getRootPaths(modId)) {
         try {
            PathFinder.walk(root.resolve(startingFolder), fileFilter, consumer);
         } catch (IOException e) {
            throw new RuntimeException(Constants.getWithPrefix("Error while trying to walk through mod files"), e);
         }
      }
   }

   @Override
   public Map<String, CristelLibAPI> getApis() {
      Map<String, CristelLibAPI> apiMap = new HashMap<>();
      FabricLoader.getInstance().getEntrypointContainers("cristellib", CristelLibAPI.class).forEach(entrypoint -> {
         String modId = entrypoint.getProvider().getMetadata().getId();
         apiMap.put(modId, (CristelLibAPI)entrypoint.getEntrypoint());
      });
      return apiMap;
   }

   @Override
   public boolean isDevelopmentEnvironment() {
      return FabricLoader.getInstance().isDevelopmentEnvironment();
   }

   @Nullable
   private static Path getResourceDirectory(String modId, String subPath) {
      ModContainer container = (ModContainer)FabricLoader.getInstance().getModContainer(modId).orElse(null);
      if (container != null) {
         Path path = (Path)container.findPath(subPath).orElse(null);
         if (path == null) {
            Constants.LOG.debug("Path for subPath: {} in modId: {} is null", subPath, modId);
         }

         return path;
      } else {
         Constants.LOG.debug("Mod container for modId: {} is null", modId);
         return null;
      }
   }

   public static List<Path> getRootPaths(String modId) {
      ModContainer container = (ModContainer)FabricLoader.getInstance().getModContainer(modId).orElse(null);
      List<Path> paths = new ArrayList<>();
      if (container != null) {
         paths = container.getRootPaths();
      }

      return paths;
   }
}
