package dev.isxander.controlify.config.settings.profile;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.config.dto.profile.ProfileConfig;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

public class ProfileSettings {
   @Nullable
   public String name;
   @Nullable
   public String controllerUid;
   public final GenericControllerSettings generic;
   public final InputSettings input;
   public final RumbleSettings rumble;
   public final HDHapticSettings hdHaptic;
   public final GyroSettings gyro;
   public final BluetoothDeviceSettings bluetoothDevice;
   public final DualsenseSettings dualsense;

   public ProfileSettings(
      @Nullable String name,
      @Nullable String controllerUid,
      GenericControllerSettings generic,
      InputSettings input,
      RumbleSettings rumble,
      HDHapticSettings hdHaptic,
      GyroSettings gyro,
      BluetoothDeviceSettings bluetoothDevice,
      DualsenseSettings dualsense
   ) {
      this.name = name;
      this.controllerUid = controllerUid;
      this.generic = generic;
      this.input = input;
      this.rumble = rumble;
      this.hdHaptic = hdHaptic;
      this.gyro = gyro;
      this.bluetoothDevice = bluetoothDevice;
      this.dualsense = dualsense;
   }

   public static ProfileSettings fromDTO(ProfileConfig dto) {
      return new ProfileSettings(
         dto.name().orElse(null),
         dto.controllerUid().orElse(null),
         GenericControllerSettings.fromDTO(dto.generic()),
         InputSettings.fromDTO(dto.input()),
         RumbleSettings.fromDTO(dto.rumble()),
         HDHapticSettings.fromDTO(dto.hdHaptic()),
         GyroSettings.fromDTO(dto.gyro()),
         BluetoothDeviceSettings.fromDTO(dto.bluetoothDevice()),
         DualsenseSettings.fromDTO(dto.dualsense())
      );
   }

   public ProfileConfig toDTO() {
      return new ProfileConfig(
         Optional.ofNullable(this.name),
         Optional.ofNullable(this.controllerUid),
         this.generic.toDTO(),
         this.input.toDTO(),
         this.rumble.toDTO(),
         this.hdHaptic.toDTO(),
         this.gyro.toDTO(),
         this.bluetoothDevice.toDTO(),
         this.dualsense.toDTO()
      );
   }

   public static ProfileSettings createDefault() {
      ProfileConfig dto = Controlify.instance().defaultConfigManager().getDefault();
      return fromDTO(dto);
   }
}
