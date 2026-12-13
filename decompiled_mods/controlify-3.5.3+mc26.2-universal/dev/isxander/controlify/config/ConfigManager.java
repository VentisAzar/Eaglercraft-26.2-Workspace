package dev.isxander.controlify.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.isxander.controlify.config.dto.SharedConfig;
import dev.isxander.controlify.config.dto.dfu.ControlifyDataFixer;
import dev.isxander.controlify.config.dto.profile.ProfileConfig;
import dev.isxander.controlify.config.settings.ControlifySettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;
import dev.isxander.controlify.debug.DebugProperties;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class ConfigManager implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Pattern PROFILE_FILE = Pattern.compile("profile-(\\d+)\\.json");
   private final Path configDirectory;
   private final Path sharedPath;
   private final Path legacyPath;
   @Nullable
   private ConfigMigrator configMigrator;
   private ControlifySettings settings = ControlifySettings.defaults();
   private int activeProfileIndex = -1;
   private FileChannel activeLockChannel;
   private FileLock activeLock;
   private boolean dirty;

   public ConfigManager(Path minecraftConfigDirectory) {
      this.configDirectory = minecraftConfigDirectory.resolve("controlify");
      this.sharedPath = this.configDirectory.resolve("controlify.json");
      this.legacyPath = minecraftConfigDirectory.resolve("controlify.json");
   }

   public ControlifySettings getSettings() {
      return this.settings;
   }

   public int getActiveProfileIndex() {
      return this.activeProfileIndex;
   }

   public ProfileSettings getActiveProfile() {
      ProfileSettings profile = this.settings.getProfileSettings(this.activeProfileIndex);
      if (profile == null) {
         throw new IllegalStateException("No active Controlify profile");
      } else {
         return profile;
      }
   }

   public void loadOrDefault() {
      try {
         Files.createDirectories(this.configDirectory);
         if (Files.exists(this.sharedPath)) {
            this.loadShared();
         } else if (Files.exists(this.legacyPath)) {
            this.migrateLegacy();
         } else {
            this.settings = ControlifySettings.defaults();
            this.writeShared();
         }

         this.loadProfiles();
         this.selectStartupProfile();
      } catch (IOException e) {
         throw new RuntimeException("Failed to initialise Controlify configuration", e);
      }
   }

   private void loadShared() throws IOException {
      ConfigMigrator.MigrationResult<SharedConfig> migrated = this.configMigrator().migrateShared(readJson(this.sharedPath));
      this.settings = ControlifySettings.fromSharedDTO(migrated.config());
      if (migrated.requiresSaving()) {
         this.writeShared();
      }
   }

   private void migrateLegacy() throws IOException {
      ConfigMigrator.LegacyMigrationResult migrated = this.configMigrator().migrateLegacy(readJson(this.legacyPath));
      this.settings = ControlifySettings.fromSharedDTO(migrated.shared().config());

      for (int index = 0; index < migrated.profiles().size(); index++) {
         this.settings.putProfileSettings(index, ProfileSettings.fromDTO(migrated.profiles().get(index).config()));
      }

      if (this.settings.profileSettings().isEmpty()) {
         this.settings.putProfileSettings(0, ProfileSettings.createDefault());
      }

      IntBidirectionalIterator var4 = this.settings.profileSettings().keySet().iterator();

      while (var4.hasNext()) {
         int index = (Integer)var4.next();
         this.writeProfile(index, this.settings.getProfileSettings(index));
      }

      this.writeShared();
      this.archiveLegacy();
      LOGGER.info("Migrated legacy Controlify client config into {}", this.configDirectory.toAbsolutePath());
   }

   private void loadProfiles() throws IOException {
      try (DirectoryStream<Path> stream = Files.newDirectoryStream(this.configDirectory, "profile-*.json")) {
         for (Path path : stream) {
            Matcher matcher = PROFILE_FILE.matcher(path.getFileName().toString());
            if (!matcher.matches()) {
               LOGGER.warn("Ignoring invalid Controlify profile filename {}", path.getFileName());
            } else {
               int serializedIndex;
               try {
                  serializedIndex = Integer.parseInt(matcher.group(1));
               } catch (NumberFormatException e) {
                  LOGGER.warn("Ignoring out-of-range Controlify profile filename {}", path.getFileName());
                  continue;
               }

               if (serializedIndex < 1) {
                  LOGGER.warn("Ignoring invalid Controlify profile filename {}", path.getFileName());
               } else {
                  int index = serializedIndex - 1;

                  try {
                     this.settings.putProfileSettings(index, this.readProfile(path).settings());
                  } catch (IOException e) {
                     LOGGER.error("Failed to read Controlify profile {}", index, e);
                  }
               }
            }
         }
      }
   }

   private ConfigManager.ProfileLoad readProfile(Path path) throws IOException {
      ConfigMigrator.MigrationResult<ProfileConfig> migrated = this.configMigrator().migrateProfile(readJson(path));
      return new ConfigManager.ProfileLoad(ProfileSettings.fromDTO(migrated.config()), migrated.requiresSaving());
   }

   private void selectStartupProfile() throws IOException {
      if (DebugProperties.PROFILE != null) {
         if (!this.trySelectProfile(DebugProperties.PROFILE, true)) {
            throw new IllegalStateException("Controlify profile " + DebugProperties.PROFILE + " is locked by another client");
         }
      } else {
         int preferred = this.settings.globalSettings().preferredProfile;
         if (!this.trySelectProfile(preferred, true)) {
            IntBidirectionalIterator next = this.settings.profileSettings().keySet().iterator();

            while (next.hasNext()) {
               int index = (Integer)next.next();
               if (index != preferred && this.trySelectProfile(index, false)) {
                  return;
               }
            }

            int nextx = this.settings.profileSettings().isEmpty() ? 0 : this.settings.profileSettings().lastIntKey() + 1;
            if (!this.trySelectProfile(nextx, true)) {
               throw new IOException("Failed to lock newly-created Controlify profile " + nextx);
            }
         }
      }
   }

   private boolean trySelectProfile(int index, boolean createIfMissing) throws IOException {
      ConfigManager.LockHandle handle = this.tryLock(index);
      if (handle == null) {
         return false;
      }

      ProfileSettings profile = this.settings.getProfileSettings(index);
      if (profile == null && !createIfMissing) {
         handle.close();
         return false;
      }

      if (profile == null) {
         if (Files.exists(this.profilePath(index))) {
            this.makeBackup(this.profilePath(index));
         }

         profile = ProfileSettings.createDefault();
         this.settings.putProfileSettings(index, profile);
         this.writeProfile(index, profile);
      } else {
         Path profilePath = this.profilePath(index);
         if (Files.exists(profilePath)) {
            try {
               ConfigManager.ProfileLoad loaded = this.readProfile(profilePath);
               profile = loaded.settings();
               this.settings.putProfileSettings(index, profile);
               if (loaded.requiresSaving()) {
                  this.writeProfile(index, profile);
               }
            } catch (IOException e) {
               this.makeBackup(profilePath);
               profile = ProfileSettings.createDefault();
               this.settings.putProfileSettings(index, profile);
               this.writeProfile(index, profile);
            }
         }
      }

      this.activeProfileIndex = index;
      this.activeLockChannel = handle.channel();
      this.activeLock = handle.lock();
      LOGGER.info("Selected and locked Controlify profile {}", index);
      return true;
   }

   public int createProfile() throws IOException {
      int index = this.settings.profileSettings().isEmpty() ? 0 : Math.addExact(this.settings.profileSettings().lastIntKey(), 1);

      while (true) {
         ConfigManager.LockHandle handle = this.tryLock(index);
         if (handle != null) {
            try (handle) {
               if (!Files.exists(this.profilePath(index))) {
                  ProfileSettings profile = ProfileSettings.createDefault();
                  this.writeProfile(index, profile);
                  this.settings.putProfileSettings(index, profile);
                  LOGGER.info("Created Controlify profile {}", index);
                  return index;
               }
            }
         }

         index = Math.addExact(index, 1);
      }
   }

   public boolean switchProfile(int index, boolean remember) throws IOException {
      if (index < 0 || this.settings.getProfileSettings(index) == null) {
         return false;
      }

      if (index == this.activeProfileIndex) {
         if (remember && this.settings.globalSettings().preferredProfile != index) {
            this.settings.globalSettings().preferredProfile = index;
            this.writeShared();
         }

         return true;
      } else {
         this.writeProfile(this.activeProfileIndex, this.getActiveProfile());
         ConfigManager.LockHandle handle = this.tryLock(index);
         if (handle == null) {
            return false;
         }

         ProfileSettings profile = this.settings.getProfileSettings(index);

         try {
            Path profilePath = this.profilePath(index);
            if (Files.exists(profilePath)) {
               try {
                  ConfigManager.ProfileLoad loaded = this.readProfile(profilePath);
                  profile = loaded.settings();
                  if (loaded.requiresSaving()) {
                     this.writeProfile(index, profile);
                  }
               } catch (IOException e) {
                  this.makeBackup(profilePath);
                  profile = ProfileSettings.createDefault();
                  this.writeProfile(index, profile);
               }
            }

            if (remember && this.settings.globalSettings().preferredProfile != index) {
               int previousPreferred = this.settings.globalSettings().preferredProfile;
               this.settings.globalSettings().preferredProfile = index;

               try {
                  this.writeShared();
               } catch (IOException e) {
                  this.settings.globalSettings().preferredProfile = previousPreferred;
                  throw e;
               }
            }
         } catch (IOException | RuntimeException | Error t) {
            try {
               handle.close();
            } catch (IOException closeError) {
               t.addSuppressed(closeError);
            }

            throw t;
         }

         FileChannel previousChannel = this.activeLockChannel;
         FileLock previousLock = this.activeLock;
         this.settings.putProfileSettings(index, profile);
         this.activeProfileIndex = index;
         this.activeLockChannel = handle.channel();
         this.activeLock = handle.lock();
         closeLock(previousLock, previousChannel);
         LOGGER.info("Selected and locked Controlify profile {}", index);
         return true;
      }
   }

   public boolean deleteProfile(int index) throws IOException {
      if (index >= 0 && index != this.activeProfileIndex && this.settings.getProfileSettings(index) != null) {
         ConfigManager.LockHandle handle = this.tryLock(index);
         if (handle == null) {
            return false;
         }

         try (handle) {
            if (this.settings.globalSettings().preferredProfile == index) {
               int previousPreferred = this.settings.globalSettings().preferredProfile;
               this.settings.globalSettings().preferredProfile = this.activeProfileIndex;

               try {
                  this.writeShared();
               } catch (IOException e) {
                  this.settings.globalSettings().preferredProfile = previousPreferred;
                  throw e;
               }
            }

            Files.deleteIfExists(this.profilePath(index));
            this.settings.removeProfileSettings(index);
         }

         LOGGER.info("Deleted Controlify profile {}", index);
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   private ConfigManager.LockHandle tryLock(int index) throws IOException {
      FileChannel channel = FileChannel.open(this.lockPath(index), StandardOpenOption.CREATE, StandardOpenOption.WRITE);

      try {
         FileLock lock = channel.tryLock();
         if (lock == null) {
            channel.close();
            return null;
         } else {
            return new ConfigManager.LockHandle(channel, lock);
         }
      } catch (OverlappingFileLockException e) {
         channel.close();
         return null;
      }
   }

   public boolean save() throws IOException {
      this.writeShared();
      if (this.activeProfileIndex >= 0) {
         this.writeProfile(this.activeProfileIndex, this.getActiveProfile());
      }

      this.dirty = false;
      return true;
   }

   public boolean saveSafely() {
      try {
         return this.save();
      } catch (IOException e) {
         LOGGER.error("Failed to save Controlify config", e);
         return false;
      }
   }

   public void markDirty() {
      this.dirty = true;
   }

   public void saveIfDirty() {
      if (this.dirty) {
         this.saveSafely();
      }
   }

   private void writeShared() throws IOException {
      this.writeCodec(this.sharedPath, SharedConfig.CODEC, this.settings.toSharedDTO());
   }

   private void writeProfile(int index, ProfileSettings profile) throws IOException {
      this.writeCodec(this.profilePath(index), ProfileConfig.CODEC, profile.toDTO());
   }

   private <T> void writeCodec(Path path, Codec<T> codec, T value) throws IOException {
      JsonObject root = new JsonObject();
      root.addProperty("schema_version", 8);
      JsonObject encoded = ((JsonElement)codec.encodeStart(JsonOps.INSTANCE, value).result().orElseThrow(() -> new IOException("Failed to encode " + path)))
         .getAsJsonObject();
      encoded.entrySet().forEach(entry -> root.add((String)entry.getKey(), (JsonElement)entry.getValue()));
      String json = new GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(root);
      Path temporary = Files.createTempFile(this.configDirectory, path.getFileName().toString(), ".tmp");

      try {
         Files.writeString(temporary, json);

         try {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(temporary);
      }
   }

   private ConfigMigrator configMigrator() {
      if (this.configMigrator == null) {
         this.configMigrator = new ConfigMigrator(ProfileSettings.createDefault().toDTO(), ControlifyDataFixer.getFixer());
      }

      return this.configMigrator;
   }

   private static JsonObject readJson(Path path) throws IOException {
      try {
         return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
      } catch (JsonParseException | IllegalStateException e) {
         throw new IOException("Failed to parse " + path, e);
      }
   }

   private void makeBackup(Path path) throws IOException {
      int index = 0;

      Path backup;
      do {
         backup = path.resolveSibling(path.getFileName() + ".backup" + (index == 0 ? "" : index));
         index++;
      } while (Files.exists(backup));

      Files.copy(path, backup);
   }

   private void archiveLegacy() throws IOException {
      int index = 0;

      Path backup;
      do {
         backup = this.legacyPath.resolveSibling(this.legacyPath.getFileName() + ".backup" + (index == 0 ? "" : index));
         index++;
      } while (Files.exists(backup));

      Files.move(this.legacyPath, backup);
   }

   private Path profilePath(int index) {
      return this.configDirectory.resolve("profile-" + serializedProfileIndex(index) + ".json");
   }

   private Path lockPath(int index) {
      return this.configDirectory.resolve("profile-" + serializedProfileIndex(index) + ".lock");
   }

   private static int serializedProfileIndex(int index) {
      return Math.addExact(index, 1);
   }

   private static void closeLock(@Nullable FileLock lock, @Nullable FileChannel channel) {
      try {
         if (lock != null && lock.isValid()) {
            lock.release();
         }
      } catch (IOException e) {
         LOGGER.error("Failed to release Controlify profile lock", e);
      } finally {
         if (channel != null) {
            try {
               channel.close();
            } catch (IOException e) {
               LOGGER.error("Failed to close Controlify profile lock channel", e);
            }
         }
      }
   }

   @Override
   public void close() {
      this.saveIfDirty();
      closeLock(this.activeLock, this.activeLockChannel);
      this.activeLock = null;
      this.activeLockChannel = null;
   }

   private record LockHandle(FileChannel channel, FileLock lock) implements AutoCloseable {
      @Override
      public void close() throws IOException {
         this.lock.release();
         this.channel.close();
      }
   }

   private record ProfileLoad(ProfileSettings settings, boolean requiresSaving) {
   }
}
