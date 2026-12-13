package dev.isxander.controlify.controller.gyro;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.config.settings.device.DeviceSettings;
import dev.isxander.controlify.config.settings.profile.GyroSettings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.impl.ECSComponentImpl;
import dev.isxander.controlify.utils.CUtil;
import net.minecraft.resources.Identifier;

public class GyroComponent extends ECSComponentImpl {
   public static final Identifier ID = CUtil.rl("gyro");
   private GyroStateC gyroState = GyroStateC.ZERO;
   private final GyroCalibrator calibrator = new GyroCalibrator();
   private static final int CALIBRATION_SAVE_INTERVAL = 100;
   private int ticksSinceLastSave = 0;
   private GyroStateC lastSavedBias = GyroStateC.ZERO;

   @Override
   public void attach(ControllerEntity controller) {
      super.attach(controller);
      DeviceSettings deviceSettings = Controlify.instance().config().getSettings().getOrCreateDeviceSettings(controller.uid());
      GyroStateC savedOffset = deviceSettings.gyroCalibration.offset;
      this.calibrator.setBias(savedOffset);
      this.lastSavedBias = savedOffset;
   }

   public GyroStateC getState() {
      return this.gyroState;
   }

   public void setState(GyroStateC state) {
      this.calibrator.update(state);
      this.gyroState = this.calibrator.applyCalibration(state);
      this.ticksSinceLastSave++;
      if (this.ticksSinceLastSave >= 100) {
         this.ticksSinceLastSave = 0;
         this.saveCalibrationIfChanged();
      }
   }

   private void saveCalibrationIfChanged() {
      GyroStateC currentBias = this.calibrator.getCurrentBias();
      float threshold = 0.001F;
      if (Math.abs(currentBias.pitch() - this.lastSavedBias.pitch()) > threshold
         || Math.abs(currentBias.yaw() - this.lastSavedBias.yaw()) > threshold
         || Math.abs(currentBias.roll() - this.lastSavedBias.roll()) > threshold) {
         DeviceSettings deviceSettings = Controlify.instance().config().getSettings().getOrCreateDeviceSettings(this.controller().uid());
         deviceSettings.gyroCalibration.offset = new GyroState(currentBias);
         Controlify.instance().config().markDirty();
         this.lastSavedBias = currentBias;
      }
   }

   public GyroCalibrator getCalibrator() {
      return this.calibrator;
   }

   public GyroSettings settings() {
      return this.controller().settings().gyro;
   }

   public GyroSettings defaultSettings() {
      return this.controller().defaultSettings().gyro;
   }

   @Override
   public Identifier id() {
      return ID;
   }
}
