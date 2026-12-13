package dev.isxander.controlify.config.settings;

import dev.isxander.controlify.config.dto.SharedConfig;
import dev.isxander.controlify.config.settings.device.DeviceSettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMaps;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

public class ControlifySettings {
   private final Int2ObjectSortedMap<ProfileSettings> profileSettings = new Int2ObjectAVLTreeMap();
   private GlobalSettings globalSettings = GlobalSettings.defaults();
   private final Map<String, DeviceSettings> deviceSettings = new HashMap<>();

   private ControlifySettings() {
   }

   public static ControlifySettings defaults() {
      return new ControlifySettings();
   }

   public GlobalSettings globalSettings() {
      return this.globalSettings;
   }

   public Map<String, DeviceSettings> deviceSettings() {
      return Map.copyOf(this.deviceSettings);
   }

   public Int2ObjectSortedMap<ProfileSettings> profileSettings() {
      return Int2ObjectSortedMaps.unmodifiable(this.profileSettings);
   }

   @Nullable
   public ProfileSettings getProfileSettings(int profileIndex) {
      return (ProfileSettings)this.profileSettings.get(profileIndex);
   }

   public void putProfileSettings(int profileIndex, ProfileSettings settings) {
      if (profileIndex < 0) {
         throw new IllegalArgumentException("Profile index must be non-negative");
      }

      this.profileSettings.put(profileIndex, settings);
   }

   public void removeProfileSettings(int profileIndex) {
      this.profileSettings.remove(profileIndex);
   }

   public DeviceSettings getOrCreateDeviceSettings(String uid) {
      return this.deviceSettings.computeIfAbsent(uid, DeviceSettings::defaults);
   }

   public static ControlifySettings fromSharedDTO(SharedConfig dto) {
      ControlifySettings settings = defaults();
      settings.globalSettings = GlobalSettings.fromDTO(dto.globalConfig());
      dto.deviceConfig().forEach((uid, config) -> {
         DeviceSettings device = DeviceSettings.fromDTO(config);
         if (device.name.isBlank()) {
            device.name = uid;
         }

         settings.deviceSettings.put(uid, device);
      });
      return settings;
   }

   public SharedConfig toSharedDTO() {
      return new SharedConfig(
         this.globalSettings.toDTO(),
         this.deviceSettings.entrySet().stream().collect(HashMap::new, (map, entry) -> map.put(entry.getKey(), entry.getValue().toDTO()), HashMap::putAll)
      );
   }
}
