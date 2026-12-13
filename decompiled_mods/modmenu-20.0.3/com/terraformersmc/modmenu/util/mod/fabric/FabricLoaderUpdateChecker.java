package com.terraformersmc.modmenu.util.mod.fabric;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.util.HttpUtil;
import com.terraformersmc.modmenu.util.JsonUtil;
import com.terraformersmc.modmenu.util.OptionalUtil;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Iterator;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FabricLoaderUpdateChecker implements UpdateChecker {
   public static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu/Fabric Update Checker");
   private static final URI LOADER_VERSIONS = URI.create("https://meta.fabricmc.net/v2/versions/loader");

   @Override
   public UpdateInfo checkForUpdates() {
      UpdateInfo result = null;

      try {
         result = checkForUpdates0();
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      } catch (IOException e) {
         LOGGER.error("Failed Fabric Loader update check!", e);
      }

      return result;
   }

   private static UpdateInfo checkForUpdates0() throws IOException, InterruptedException {
      UpdateChannel preferredChannel = UpdateChannel.getUserPreference();
      Builder request = HttpRequest.newBuilder().GET().uri(LOADER_VERSIONS);
      HttpResponse<String> response = HttpUtil.request(request, BodyHandlers.ofString());
      int status = response.statusCode();
      if (status != 200) {
         LOGGER.warn("Fabric Meta responded with a non-200 status: {}!", status);
         return null;
      }

      Optional<String> contentType = response.headers().firstValue("Content-Type");
      if (!contentType.isEmpty() && contentType.get().contains("application/json")) {
         JsonElement data = JsonParser.parseString(response.body());
         if (!data.isJsonArray()) {
            LOGGER.warn("Received invalid data from Fabric Meta, aborting loader update check!");
            return null;
         }

         SemanticVersion match = null;
         boolean stableVersion = true;
         Iterator current = data.getAsJsonArray().iterator();

         while (true) {
            JsonObject object;
            SemanticVersion parsed;
            while (true) {
               if (!current.hasNext()) {
                  Version currentx = getCurrentVersion();
                  if (match != null && isNewer(match, currentx)) {
                     LOGGER.debug("Fabric Loader has a matching update available!");
                     return new FabricLoaderUpdateChecker.FabricLoaderUpdateInfo(match.getFriendlyString(), stableVersion);
                  }

                  LOGGER.debug("Fabric Loader is up to date.");
                  return null;
               }

               JsonElement child = (JsonElement)current.next();
               if (child.isJsonObject()) {
                  object = child.getAsJsonObject();
                  Optional<String> version = JsonUtil.getString(object, "version");
                  if (!version.isEmpty()) {
                     try {
                        parsed = SemanticVersion.parse(version.get());
                        break;
                     } catch (VersionParsingException e) {
                     }
                  }
               }
            }

            boolean stable = OptionalUtil.isPresentAndTrue(JsonUtil.getBoolean(object, "stable"));
            if ((preferredChannel != UpdateChannel.RELEASE || stable) && (match == null || isNewer(parsed, match))) {
               match = parsed;
               stableVersion = stable;
            }
         }
      } else {
         LOGGER.warn("Fabric Meta responded with a non-json content type, aborting loader update check!");
         return null;
      }
   }

   private static boolean isNewer(Version self, Version other) {
      return self.compareTo(other) > 0;
   }

   private static Version getCurrentVersion() {
      return ((ModContainer)FabricLoader.getInstance().getModContainer("fabricloader").get()).getMetadata().getVersion();
   }

   private static class FabricLoaderUpdateInfo implements UpdateInfo {
      private final String version;
      private final boolean isStable;

      private FabricLoaderUpdateInfo(String version, boolean isStable) {
         this.version = version;
         this.isStable = isStable;
      }

      @Override
      public boolean isUpdateAvailable() {
         return true;
      }

      @Nullable
      @Override
      public Component getUpdateMessage() {
         return Component.translatable("modmenu.install_version", new Object[]{this.version});
      }

      @Override
      public String getDownloadLink() {
         return "https://fabricmc.net/use/installer";
      }

      @Override
      public UpdateChannel getUpdateChannel() {
         return this.isStable ? UpdateChannel.RELEASE : UpdateChannel.BETA;
      }
   }
}
