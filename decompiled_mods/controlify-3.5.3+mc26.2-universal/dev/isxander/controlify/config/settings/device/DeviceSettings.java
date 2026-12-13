package dev.isxander.controlify.config.settings.device;

import dev.isxander.controlify.config.dto.device.DeviceConfig;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.controller.input.mapping.ControllerMapping;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class DeviceSettings {
   public String name;
   public long lastSeen;
   public Identifier controllerType;
   public final GyroCalibrationSettings gyroCalibration;
   @Nullable
   public ControllerMapping mapping;

   private DeviceSettings(String uid) {
      this.name = uid;
      this.lastSeen = 0L;
      this.controllerType = ControllerType.DEFAULT.namespace();
      this.gyroCalibration = GyroCalibrationSettings.defaults();
      this.mapping = null;
   }

   public DeviceSettings(String name, long lastSeen, Identifier controllerType, GyroCalibrationSettings gyroCalibration, @Nullable ControllerMapping mapping) {
      this.name = name;
      this.lastSeen = lastSeen;
      this.controllerType = controllerType;
      this.gyroCalibration = gyroCalibration;
      this.mapping = mapping;
   }

   public static DeviceSettings defaults(String uid) {
      return new DeviceSettings(uid);
   }

   public static DeviceSettings fromDTO(DeviceConfig dto) {
      return new DeviceSettings(
         dto.name(), dto.lastSeen(), dto.controllerType(), GyroCalibrationSettings.fromDTO(dto.gyroCalibration()), dto.mapping().orElse(null)
      );
   }

   public DeviceConfig toDTO() {
      return new DeviceConfig(this.name, this.lastSeen, this.controllerType, this.gyroCalibration.toDTO(), Optional.ofNullable(this.mapping));
   }
}
