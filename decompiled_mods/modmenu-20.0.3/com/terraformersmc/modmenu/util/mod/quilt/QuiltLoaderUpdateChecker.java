package com.terraformersmc.modmenu.util.mod.quilt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.util.HttpUtil;
import com.terraformersmc.modmenu.util.JsonUtil;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.loader.api.QuiltLoader;
import org.quiltmc.loader.api.VersionFormatException;
import org.quiltmc.loader.api.Version.Semantic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuiltLoaderUpdateChecker implements UpdateChecker {
   public static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu/Quilt Update Checker");
   private static final URI LOADER_VERSIONS = URI.create("https://meta.quiltmc.org/v3/versions/loader");

   @Override
   public UpdateInfo checkForUpdates() {
      UpdateInfo result = null;

      try {
         result = checkForUpdates0();
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      } catch (IOException e) {
         LOGGER.error("Failed Quilt Loader update check!", e);
      }

      return result;
   }

   private static UpdateInfo checkForUpdates0() throws IOException, InterruptedException {
      UpdateChannel preferredChannel = UpdateChannel.getUserPreference();
      Builder request = HttpRequest.newBuilder().GET().uri(LOADER_VERSIONS);
      HttpResponse<String> response = HttpUtil.request(request, BodyHandlers.ofString());
      int status = response.statusCode();
      if (status != 200) {
         LOGGER.warn("Quilt Meta responded with a non-200 status: {}!", status);
         return null;
      }

      Optional<String> contentType = response.headers().firstValue("Content-Type");
      if (!contentType.isEmpty() && contentType.get().contains("application/json")) {
         JsonElement data = JsonParser.parseString(response.body());
         if (!data.isJsonArray()) {
            LOGGER.warn("Received invalid data from Quilt Meta, aborting loader update check!");
            return null;
         }

         Semantic match = null;
         Iterator current = data.getAsJsonArray().iterator();

         while (true) {
            Semantic parsed;
            while (true) {
               if (!current.hasNext()) {
                  Semantic currentx = getCurrentVersion();
                  if (match != null && isNewer(match, currentx)) {
                     LOGGER.debug("Quilt Loader has a matching update available!");
                     return new QuiltLoaderUpdateChecker.QuiltLoaderUpdateInfo(match);
                  }

                  LOGGER.debug("Quilt Loader is up to date.");
                  return null;
               }

               JsonElement child = (JsonElement)current.next();
               if (child.isJsonObject()) {
                  JsonObject object = child.getAsJsonObject();
                  Optional<String> version = JsonUtil.getString(object, "version");
                  if (!version.isEmpty()) {
                     try {
                        parsed = Semantic.of(version.get());
                        break;
                     } catch (VersionFormatException e) {
                     }
                  }
               }
            }

            if ((preferredChannel != UpdateChannel.RELEASE || parsed.preRelease().isEmpty())
               && (preferredChannel != UpdateChannel.BETA || isStableOrBeta(parsed.preRelease()))
               && (match == null || isNewer(parsed, match))) {
               match = parsed;
            }
         }
      } else {
         LOGGER.warn("Quilt Meta responded with a non-json content type, aborting loader update check!");
         return null;
      }
   }

   private static boolean isNewer(Semantic self, Semantic other) {
      return self.compareTo(other) > 0;
   }

   private static Semantic getCurrentVersion() {
      return ((ModContainer)QuiltLoader.getModContainer("quilt_loader").get()).metadata().version().semantic();
   }

   private static boolean isStableOrBeta(String preRelease) {
      return preRelease.isEmpty() || preRelease.startsWith("beta") || preRelease.startsWith("pre") || preRelease.startsWith("rc");
   }

   private record QuiltLoaderUpdateInfo(Semantic version) implements UpdateInfo {
      @Override
      public boolean isUpdateAvailable() {
         return true;
      }

      @NotNull
      @Override
      public Component getUpdateMessage() {
         return Component.translatable("modmenu.install_version", new Object[]{this.version.raw()});
      }

      @Override
      public String getDownloadLink() {
         return "https://quiltmc.org/en/install/client";
      }

      @Override
      public UpdateChannel getUpdateChannel() {
         String preRelease = this.version.preRelease();
         if (preRelease.isEmpty()) {
            return UpdateChannel.RELEASE;
         } else {
            return QuiltLoaderUpdateChecker.isStableOrBeta(preRelease) ? UpdateChannel.BETA : UpdateChannel.ALPHA;
         }
      }
   }
}
