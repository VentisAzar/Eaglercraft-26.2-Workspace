package com.terraformersmc.modmenu.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.api.UpdateChannel;
import com.terraformersmc.modmenu.api.UpdateChecker;
import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.util.mod.Mod;
import com.terraformersmc.modmenu.util.mod.ModrinthUpdateInfo;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UpdateCheckerUtil {
   public static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu/Update Checker");
   private static boolean modrinthApiV2Removed = false;

   private static boolean allowsUpdateChecks(Mod mod) {
      return mod.allowsUpdateChecks();
   }

   public static void checkForUpdates() {
      if (ModMenuConfig.UPDATE_CHECKER.getValue()) {
         LOGGER.info("Checking mod updates...");
         Util.nonCriticalIoPool().execute(UpdateCheckerUtil::checkForUpdates0);
      }
   }

   private static void checkForUpdates0() {
      List<Mod> withoutUpdateChecker = new ArrayList<>();
      Map<String, Instant> currentVersions = null;
      Map<String, UpdateCheckerUtil.VersionUpdate> updatedVersions = null;
      List<Mod> updatableMods = ModMenu.MODS.values().stream().filter(UpdateCheckerUtil::allowsUpdateChecks).toList();
      ExecutorService executor = Executors.newThreadPerTaskExecutor(new UpdateCheckerThreadFactory());

      Map<String, Set<Mod>> modHashes;
      try {
         for (Mod mod : updatableMods) {
            UpdateChecker updateChecker = mod.getUpdateChecker();
            if (updateChecker == null) {
               withoutUpdateChecker.add(mod);
            } else {
               executor.submit(() -> {
                  Thread.currentThread().setName("ModMenu/Update Checker/%s".formatted(mod.getName()));
                  UpdateInfo update = updateChecker.checkForUpdates();
                  mod.setUpdateInfo(update);
                  if (update != null && update.isUpdateAvailable()) {
                     LOGGER.info("Update available for '{}@{}'", mod.getId(), mod.getVersion());
                  }
               });
            }
         }

         if (modrinthApiV2Removed) {
            return;
         }

         modHashes = getModHashes(withoutUpdateChecker);
         Future<Map<String, Instant>> currentVersionsFuture = executor.submit(() -> getCurrentVersions(modHashes.keySet()));
         Future<Map<String, UpdateCheckerUtil.VersionUpdate>> updatedVersionsFuture = executor.submit(() -> getUpdatedVersions(modHashes.keySet()));

         try {
            currentVersions = currentVersionsFuture.get();
            updatedVersions = updatedVersionsFuture.get();
         } catch (ExecutionException e) {
            LOGGER.error("Error checking for updates: ", e.getCause() != null ? e.getCause() : e);
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Error checking for updates: ", e);
         }
      } finally {
         executor.shutdown();
      }

      if (currentVersions != null && updatedVersions != null) {
         for (String hash : modHashes.keySet()) {
            Instant date = currentVersions.get(hash);
            UpdateCheckerUtil.VersionUpdate data = updatedVersions.get(hash);
            if (date != null && data != null && !Objects.equals(hash, data.hash) && date.compareTo(data.releaseDate) < 0) {
               for (Mod mod : modHashes.get(hash)) {
                  mod.setUpdateInfo(data.asUpdateInfo());
                  LOGGER.info("Update available for '{}@{}', (-> {})", new Object[]{mod.getId(), mod.getVersion(), data.versionNumber});
               }
            }
         }
      }
   }

   private static Map<String, Set<Mod>> getModHashes(Collection<Mod> mods) {
      Map<String, Set<Mod>> results = new HashMap<>();

      for (Mod mod : mods) {
         String modId = mod.getId();

         try {
            String hash = mod.getSha512Hash();
            if (hash != null) {
               LOGGER.debug("Hash for {} is {}", modId, hash);
               results.putIfAbsent(hash, new HashSet<>());
               results.get(hash).add(mod);
            }
         } catch (IOException e) {
            LOGGER.error("Error getting mod hash for mod {}: ", modId, e);
         }
      }

      return results;
   }

   public static void triggerV2RemovedToast() {
      if (modrinthApiV2Removed && ModMenuConfig.UPDATE_CHECKER.getValue()) {
         Minecraft.getInstance()
            .gui
            .toastManager()
            .addToast(
               new SystemToast(
                  SystemToastId.PERIODIC_NOTIFICATION,
                  Component.translatable("modmenu.modrinth.v2_removed.title"),
                  Component.translatable("modmenu.modrinth.v2_removed.description")
               )
            );
      }
   }

   @Nullable
   private static Map<String, Instant> getCurrentVersions(Collection<String> modHashes) {
      String body = ModMenu.GSON_MINIFIED.toJson(new UpdateCheckerUtil.CurrentVersionsFromHashes(modHashes));
      Builder request = HttpRequest.newBuilder()
         .POST(BodyPublishers.ofString(body))
         .header("Content-Type", "application/json")
         .uri(URI.create("https://api.modrinth.com/v2/version_files"));

      try {
         HttpResponse<String> response = HttpUtil.request(request, BodyHandlers.ofString());
         if (response.statusCode() == 410) {
            modrinthApiV2Removed = true;
            LOGGER.warn("Cannot check for updates because Modrinth's API v2 is no longer available.");
         } else if (response.statusCode() == 200) {
            Map<String, Instant> results = new HashMap<>();
            JsonObject data = JsonParser.parseString(response.body()).getAsJsonObject();
            data.asMap().forEach((hash, inner) -> {
               JsonObject version = inner.getAsJsonObject();

               Instant date;
               try {
                  date = Instant.parse(version.get("date_published").getAsString());
               } catch (DateTimeParseException e) {
                  return;
               }

               results.put(hash, date);
            });
            return results;
         }
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         LOGGER.error("Error checking for versions: ", e);
      } catch (IOException | RuntimeException e) {
         LOGGER.error("Error checking for versions: ", e);
      }

      return null;
   }

   private static UpdateChannel getUpdateChannel(String versionType) {
      try {
         return UpdateChannel.valueOf(versionType.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException | NullPointerException e) {
         return UpdateChannel.RELEASE;
      }
   }

   @Nullable
   private static Map<String, UpdateCheckerUtil.VersionUpdate> getUpdatedVersions(Collection<String> modHashes) {
      String mcVer = SharedConstants.getCurrentVersion().name();
      List<String> loaders = ModMenu.RUNNING_QUILT ? List.of("fabric", "quilt") : List.of("fabric");
      List<UpdateChannel> updateChannels = getUpdateChannels();
      String body = ModMenu.GSON_MINIFIED.toJson(new UpdateCheckerUtil.LatestVersionsFromHashesBody(modHashes, loaders, mcVer, updateChannels));
      LOGGER.debug("Body: {}", body);
      Builder latestVersionsRequest = HttpRequest.newBuilder()
         .POST(BodyPublishers.ofString(body))
         .header("Content-Type", "application/json")
         .uri(URI.create("https://api.modrinth.com/v2/version_files/update"));

      try {
         HttpResponse<String> latestVersionsResponse = HttpUtil.request(latestVersionsRequest, BodyHandlers.ofString());
         int status = latestVersionsResponse.statusCode();
         LOGGER.debug("Status: {}", status);
         if (status == 410) {
            modrinthApiV2Removed = true;
            LOGGER.warn("Cannot check for updates because Modrinth's API v2 is no longer available.");
         } else if (status == 200) {
            Map<String, UpdateCheckerUtil.VersionUpdate> results = new HashMap<>();
            JsonObject responseObject = JsonParser.parseString(latestVersionsResponse.body()).getAsJsonObject();
            LOGGER.debug(String.valueOf(responseObject));
            responseObject.asMap()
               .forEach(
                  (lookupHash, versionJson) -> {
                     JsonObject versionObj = versionJson.getAsJsonObject();
                     String projectId = versionObj.get("project_id").getAsString();
                     String versionType = versionObj.get("version_type").getAsString();
                     String versionNumber = versionObj.get("version_number").getAsString();
                     String versionId = versionObj.get("id").getAsString();
                     Optional<JsonElement> primaryFile = versionObj.get("files")
                        .getAsJsonArray()
                        .asList()
                        .stream()
                        .filter(file -> file.getAsJsonObject().get("primary").getAsBoolean())
                        .findFirst();
                     if (!primaryFile.isEmpty()) {
                        Instant date;
                        try {
                           date = Instant.parse(versionObj.get("date_published").getAsString());
                        } catch (DateTimeParseException e) {
                           return;
                        }

                        UpdateChannel updateChannel = getUpdateChannel(versionType);
                        String versionHash = primaryFile.get().getAsJsonObject().get("hashes").getAsJsonObject().get("sha512").getAsString();
                        results.put(lookupHash, new UpdateCheckerUtil.VersionUpdate(projectId, versionId, versionNumber, date, updateChannel, versionHash));
                     }
                  }
               );
            return results;
         }
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
         LOGGER.error("Error checking for updates: ", e);
      } catch (IOException | RuntimeException e) {
         LOGGER.error("Error checking for updates: ", e);
      }

      return null;
   }

   @NullMarked
   private static List<UpdateChannel> getUpdateChannels() {
      return switch (UpdateChannel.getUserPreference()) {
         case RELEASE -> List.of(UpdateChannel.RELEASE);
         case BETA -> List.of(UpdateChannel.BETA, UpdateChannel.RELEASE);
         default -> List.of(UpdateChannel.ALPHA, UpdateChannel.BETA, UpdateChannel.RELEASE);
      };
   }

   public static class CurrentVersionsFromHashes {
      public Collection<String> hashes;
      public String algorithm = "sha512";

      public CurrentVersionsFromHashes(Collection<String> hashes) {
         this.hashes = hashes;
      }
   }

   public static class LatestVersionsFromHashesBody {
      public Collection<String> hashes;
      public String algorithm = "sha512";
      public Collection<String> loaders;
      @SerializedName("game_versions")
      public Collection<String> gameVersions;
      @SerializedName("version_types")
      public Collection<String> versionTypes;

      public LatestVersionsFromHashesBody(Collection<String> hashes, Collection<String> loaders, String mcVersion, Collection<UpdateChannel> updateChannels) {
         this.hashes = hashes;
         this.loaders = loaders;
         this.gameVersions = Set.of(mcVersion);
         this.versionTypes = updateChannels.stream().map(value -> value.toString().toLowerCase()).toList();
      }
   }

   private record VersionUpdate(String projectId, String versionId, String versionNumber, Instant releaseDate, UpdateChannel updateChannel, String hash) {
      private UpdateInfo asUpdateInfo() {
         return new ModrinthUpdateInfo(this.projectId, this.versionId, this.versionNumber, this.updateChannel);
      }
   }
}
