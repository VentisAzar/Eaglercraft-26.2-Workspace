package dev.isxander.controlify.driver.sdl;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.battery.BatteryLevelComponent;
import dev.isxander.controlify.controller.battery.PowerState;
import dev.isxander.controlify.controller.dualsense.DualsenseComponent;
import dev.isxander.controlify.controller.haptic.CompleteSoundData;
import dev.isxander.controlify.controller.haptic.HDHapticComponent;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.controller.info.DriverNameComponent;
import dev.isxander.controlify.controller.info.GUIDComponent;
import dev.isxander.controlify.controller.info.UIDComponent;
import dev.isxander.controlify.controller.led.LEDComponent;
import dev.isxander.controlify.controller.misc.BluetoothDeviceComponent;
import dev.isxander.controlify.controller.rumble.RumbleComponent;
import dev.isxander.controlify.controller.rumble.TriggerRumbleComponent;
import dev.isxander.controlify.driver.Driver;
import dev.isxander.controlify.driver.dualsense.DualsenseEffectsState;
import dev.isxander.controlify.driver.dualsense.DualsenseTriggerEffect;
import dev.isxander.controlify.rumble.RumbleState;
import dev.isxander.controlify.rumble.TriggerRumbleState;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import dev.isxander.sdl.Sdl;
import dev.isxander.sdl.SdlAudioDeviceId;
import dev.isxander.sdl.SdlAudioSpec;
import dev.isxander.sdl.SdlAudioStreamHandle;
import dev.isxander.sdl.SdlGuid;
import dev.isxander.sdl.SdlJoystickId;
import dev.isxander.sdl.SdlPropertiesId;
import dev.isxander.sdl.SdlAudio.SdlAudioSpecRef;
import dev.isxander.sdl.SdlRefs.IntRef;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sound.sampled.AudioFormat.Encoding;
import net.minecraft.util.Util;
import net.minecraft.util.Util.OS;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class SDLCommonDriver<SdlController> implements Driver {
   private static final int AUDIO_STREAM_TIMEOUT_TICKS = 360000;
   protected final Sdl sdl;
   private final ControlifyLogger logger;
   protected final Arena arena;
   protected SdlController ptrController;
   protected BatteryLevelComponent batteryLevelComponent;
   protected RumbleComponent rumbleComponent;
   protected TriggerRumbleComponent triggerRumbleComponent;
   protected HDHapticComponent hdHapticComponent;
   protected LEDComponent ledComponent;
   protected DualsenseComponent dualSenseComponent;
   protected final boolean isRumbleSupported;
   protected final boolean isTriggerRumbleSupported;
   protected final boolean isDualsense;
   protected final boolean isRGBLedSupported;
   protected final SdlGuid guid;
   protected final String guidString;
   @Nullable
   protected final String serial;
   @NotNull
   protected final String name;
   protected final SdlPropertiesId props;
   protected final short vendorId;
   protected final short productId;
   protected final SDLJoystickConnectionState connectionState;
   @Nullable
   protected SdlAudioDeviceId dualsenseAudioDev;
   @Nullable
   protected SdlAudioSpec dualsenseAudioSpec;
   protected final List<SDLCommonDriver.AudioStreamHandle> dualsenseAudioHandles;

   public SDLCommonDriver(Sdl sdl, SdlController ptrController, SdlJoystickId jid, ControllerType type, ControlifyLogger logger) {
      this.sdl = sdl;
      this.arena = Arena.ofConfined();
      this.ptrController = ptrController;
      this.logger = logger;
      this.props = this.SDL_GetControllerProperties(ptrController);
      this.name = Optional.ofNullable(this.SDL_GetControllerName(ptrController)).orElse("SDL Controller");
      this.guid = this.SDL_GetControllerGUIDForID(jid);
      this.guidString = sdl.guid().SDL_GUIDToString(this.guid);
      logger.debugLog("SDL GUID: {}", this.guidString);
      this.serial = this.SDL_GetControllerSerial(ptrController);
      logger.debugLog("SDL Serial: {}", this.serial);
      this.vendorId = this.SDL_GetControllerVendor(ptrController);
      this.productId = this.SDL_GetControllerProduct(ptrController);
      logger.debugLog("SDL VID: {} PID: {}", this.vendorId, this.productId);
      this.connectionState = SDLJoystickConnectionState.fromInt(this.SDL_GetControllerConnectionState(ptrController));
      logger.debugLog("SDL Connection State: {}", this.connectionState);
      this.isRumbleSupported = sdl.properties().SDL_GetBooleanProperty(this.props, "SDL.joystick.cap.rumble", false);
      this.isTriggerRumbleSupported = sdl.properties().SDL_GetBooleanProperty(this.props, "SDL.joystick.cap.trigger_rumble", false);
      this.isRGBLedSupported = sdl.properties().SDL_GetBooleanProperty(this.props, "SDL.joystick.cap.rgb_led", false);
      DecodedGUID decodedGuid = DecodedGUID.fromGUID(this.guid);
      logger.log("SDL GUID driver signature: {}", decodedGuid.getDriverHint());
      this.dualsenseAudioHandles = new ArrayList<>();
      this.isDualsense = CUtil.rl("dualsense").equals(type.namespace());
      if (this.isDualsense) {
         logger.debugLog("DualSense controller detected.");
         if (Util.getPlatform() != OS.OSX && sdl.init().SDL_WasInit(16) != 0) {
            SdlAudioDeviceId dualsenseAudioDev = null;
            SdlAudioSpecRef devSpec = new SdlAudioSpecRef();

            for (SdlAudioDeviceId dev : sdl.audio().SDL_GetAudioPlaybackDevices()) {
               String name = sdl.audio().SDL_GetAudioDeviceName(dev).toLowerCase();
               if (name.contains("dualsense") || name.contains("ps5") || name.contains("wireless controller")) {
                  sdl.audio().SDL_GetAudioDeviceFormat(dev, devSpec, new IntRef());
                  if (devSpec.value.channels() == 4) {
                     dualsenseAudioDev = dev;
                     break;
                  }
               }
            }

            if (dualsenseAudioDev != null) {
               logger.debugLog("DualSense HD Haptics audio device found.");
               this.dualsenseAudioSpec = devSpec.value;
               this.dualsenseAudioDev = sdl.audio().SDL_OpenAudioDevice(dualsenseAudioDev, this.dualsenseAudioSpec);
            } else {
               logger.debugLog("DualSense HD Haptics audio device not found.");
            }
         }
      }
   }

   @Override
   public void addComponents(ControllerEntity controller) {
      controller.setComponent(new DriverNameComponent(this.name));
      controller.setComponent(new GUIDComponent(this.guidString));
      controller.setComponent(new UIDComponent(this.createUid()));
      controller.setComponent(this.batteryLevelComponent = new BatteryLevelComponent());
      if (this.isRumbleSupported) {
         controller.setComponent(this.rumbleComponent = new RumbleComponent());
      }

      if (this.isTriggerRumbleSupported) {
         controller.setComponent(this.triggerRumbleComponent = new TriggerRumbleComponent());
      }

      if (this.isRGBLedSupported) {
         controller.setComponent(this.ledComponent = new LEDComponent(1));
      }

      if (this.isDualsense) {
         controller.setComponent(this.dualSenseComponent = new DualsenseComponent());
      }

      if (this.dualsenseAudioDev != null) {
         controller.setComponent(this.hdHapticComponent = new HDHapticComponent());
         this.hdHapticComponent.acceptPlayHaptic(this::playHaptic);
      }

      if (this.isBluetooth()) {
         controller.setComponent(new BluetoothDeviceComponent());
      }
   }

   @Override
   public void update(ControllerEntity controller, boolean outOfFocus) {
      if (this.ptrController == null) {
         throw new IllegalStateException("Tried to update controller when it's closed.");
      }

      this.updateRumble();
      this.updateBatteryLevel();
      this.updateLED();
      this.updateDualSense();
      this.updateHDHaptic();
   }

   @Override
   public void close() {
      if (this.ptrController == null) {
         throw new IllegalStateException("Tried to close controller when it's already closed.");
      }

      if (this.dualSenseComponent != null) {
         this.dualSenseComponent.setLeftTriggerEffect(DualsenseTriggerEffect.Off.INSTANCE);
         this.dualSenseComponent.setRightTriggerEffect(DualsenseTriggerEffect.Off.INSTANCE);
         this.dualSenseComponent.setMuteLight(false);
         this.updateDualSense();
      }

      this.SDL_CloseController(this.ptrController);
      this.ptrController = null;
      if (this.dualsenseAudioDev != null) {
         this.sdl.audio().SDL_CloseAudioDevice(this.dualsenseAudioDev);
         this.dualsenseAudioDev = null;

         for (SDLCommonDriver.AudioStreamHandle handle : this.dualsenseAudioHandles) {
            handle.close();
         }
      }

      this.arena.close();
   }

   protected void updateRumble() {
      if (this.isRumbleSupported) {
         Optional<RumbleState> stateOpt = this.rumbleComponent.consumeRumble();
         stateOpt.ifPresent(state -> {
            if (!this.SDL_RumbleController(this.ptrController, state.strong(), state.weak(), 5000)) {
               CUtil.LOGGER.error("Could not rumble gamepad: {}", this.sdl.error().SDL_GetError());
            }
         });
      }

      if (this.isTriggerRumbleSupported) {
         Optional<TriggerRumbleState> stateOpt = this.triggerRumbleComponent.consumeTriggerRumble();
         stateOpt.ifPresent(state -> {
            if (!this.SDL_RumbleControllerTriggers(this.ptrController, state.left(), state.right(), 0)) {
               CUtil.LOGGER.error("Could not rumble triggers gamepad: {}", this.sdl.error().SDL_GetError());
            }
         });
      }
   }

   private void updateBatteryLevel() {
      IntRef percent = new IntRef();
      int powerState = this.SDL_GetControllerPowerInfo(this.ptrController, percent);

      PowerState level = switch (powerState) {
         case -1, 0 -> new PowerState.Unknown();
         case 1 -> new PowerState.Depleting(percent.value);
         case 2 -> new PowerState.WiredOnly();
         case 3 -> new PowerState.Charging(percent.value);
         case 4 -> new PowerState.Full();
         default -> throw new IllegalStateException("Unexpected value");
      };
      this.batteryLevelComponent.setBatteryLevel(level);
   }

   private void updateLED() {
      if (this.ledComponent != null) {
         if (this.ledComponent.consumeDirty()) {
            int color = this.ledComponent.get(0);
            byte red = (byte)(color >> 16 & 0xFF);
            byte green = (byte)(color >> 8 & 0xFF);
            byte blue = (byte)(color & 0xFF);
            if (!this.SDL_SetControllerLED(this.ptrController, red, green, blue)) {
               this.logger.error("Could not set controller LED: {}", this.sdl.error().SDL_GetError());
            } else {
               this.logger.debugLog("Set controller LED to color: R={}, G={}, B={}", red, green, blue);
            }
         }
      }
   }

   private void updateDualSense() {
      if (this.dualSenseComponent != null) {
         if (this.dualSenseComponent.consumeDirty()) {
            DualsenseEffectsState effectsState = new DualsenseEffectsState();
            Optional.ofNullable(this.dualSenseComponent.getLeftTriggerEffect()).ifPresent(effect -> {
               effectsState.ucEnableBits1 = (byte)(effectsState.ucEnableBits1 | 8);
               effectsState.rgucLeftTriggerEffect = effect.createState();
            });
            Optional.ofNullable(this.dualSenseComponent.getRightTriggerEffect()).ifPresent(effect -> {
               effectsState.ucEnableBits1 = (byte)(effectsState.ucEnableBits1 | 4);
               effectsState.rgucRightTriggerEffect = effect.createState();
            });
            effectsState.ucEnableBits2 = (byte)(effectsState.ucEnableBits2 | 1);
            effectsState.ucMicLightMode = DualsenseEffectsState.MuteLightState.fromBoolean(this.dualSenseComponent.getMuteLight());

            try (Arena arena = Arena.ofConfined()) {
               MemorySegment memory = arena.allocate(DualsenseEffectsState.LAYOUT);
               effectsState.writeTo(memory);
               this.SDL_SendControllerEffect(this.ptrController, memory.asByteBuffer());
            }
         }
      }
   }

   private void updateHDHaptic() {
      for (int i = 0; i < this.dualsenseAudioHandles.size(); i++) {
         SDLCommonDriver.AudioStreamHandle handle = this.dualsenseAudioHandles.get(i);
         if (handle.isTimedOut()) {
            handle.close();
            this.dualsenseAudioHandles.remove(handle);
         } else {
            handle.tick();
         }
      }
   }

   private void playHaptic(CompleteSoundData sound) {
      if (this.ptrController != null && this.dualsenseAudioDev != null && this.dualsenseAudioSpec != null) {
         int format = -1;
         int ss = sound.format().getSampleSizeInBits();
         int byteSs = ss / 8;
         Encoding encoding = sound.format().getEncoding();
         if (ss == 8) {
            if (encoding == Encoding.PCM_SIGNED) {
               format = 32776;
            } else if (encoding == Encoding.PCM_UNSIGNED) {
               format = 8;
            }
         } else if (sound.format().isBigEndian()) {
            format = audioFmtEndian(ss, encoding, 36880, 36896, 37152);
         } else {
            format = audioFmtEndian(ss, encoding, 32784, 32800, 33056);
         }

         if (format == -1) {
            throw new IllegalStateException("Unsupported format");
         }

         SdlAudioSpec spec = new SdlAudioSpec((int)sound.format().getSampleRate(), format, sound.format().getChannels());
         SDLCommonDriver.AudioStreamHandle handle = null;

         for (SDLCommonDriver.AudioStreamHandle stream : this.dualsenseAudioHandles) {
            SdlAudioSpec streamSpec = stream.getSpec();
            if (streamSpec.format() == spec.format()
               && streamSpec.frequency() == spec.frequency()
               && streamSpec.channels() == spec.channels()
               && !stream.isInUse()) {
               handle = stream;
               break;
            }
         }

         int length = sound.audio().length / spec.frequency() / spec.channels() / byteSs * 20;
         if (handle != null) {
            handle.queueAudio(sound.audio(), length);
         } else {
            if (this.dualsenseAudioHandles.size() >= 16) {
               this.dualsenseAudioHandles.removeFirst().close();
            }

            SDLCommonDriver.AudioStreamHandle newHandle = SDLCommonDriver.AudioStreamHandle.createWithAudio(
               this.sdl, this.dualsenseAudioDev, spec, this.dualsenseAudioSpec, sound.audio(), length
            );
            this.dualsenseAudioHandles.add(newHandle);
         }
      }
   }

   protected String createUid() {
      int identifiers = 0;
      List<byte[]> bytes = new ArrayList<>();
      if (this.vendorId != 0 && this.productId != 0) {
         bytes.add(new byte[]{(byte)(this.vendorId >> 8), (byte)this.vendorId, (byte)(this.productId >> 8), (byte)this.productId});
         identifiers++;
      }

      if (this.serial != null) {
         bytes.add(this.serial.getBytes());
         identifiers++;
      }

      if (identifiers == 0) {
         bytes.add((byte[])this.guid.data().clone());
      }

      String uid = CUtil.createUIDFromBytes(bytes.toArray(new byte[0][]));
      String nonDuplicateUid = uid;
      int duplicateCount = (int)Controlify.instance()
         .getControllerManager()
         .orElseThrow()
         .getConnectedControllers()
         .stream()
         .filter(controller -> controller.uid().startsWith(nonDuplicateUid))
         .count();
      if (duplicateCount > 0) {
         uid = uid + "-" + duplicateCount;
      }

      return uid;
   }

   protected boolean isBluetooth() {
      return this.connectionState == SDLJoystickConnectionState.WIRELESS;
   }

   protected abstract SdlPropertiesId SDL_GetControllerProperties(SdlController ptrController);

   protected abstract String SDL_GetControllerName(SdlController ptrController);

   protected abstract SdlGuid SDL_GetControllerGUIDForID(SdlJoystickId jid);

   @Nullable
   protected abstract String SDL_GetControllerSerial(SdlController ptrController);

   protected abstract short SDL_GetControllerVendor(SdlController ptrController);

   protected abstract short SDL_GetControllerProduct(SdlController ptrController);

   protected abstract int SDL_GetControllerConnectionState(SdlController ptrController);

   protected abstract boolean SDL_CloseController(SdlController ptrController);

   protected abstract boolean SDL_RumbleController(SdlController ptrController, float strong, float weak, int durationMs);

   protected abstract boolean SDL_RumbleControllerTriggers(SdlController ptrController, float left, float right, int durationMs);

   protected abstract int SDL_GetControllerPowerInfo(SdlController ptrController, IntRef percent);

   protected abstract boolean SDL_SendControllerEffect(SdlController ptrController, ByteBuffer effect);

   protected abstract boolean SDL_SetControllerLED(SdlController ptrController, byte red, byte green, byte blue);

   private static int audioFmtEndian(int ss, Encoding encoding, int signed16, int signed32, int float32) {
      if (ss == 16) {
         if (encoding == Encoding.PCM_SIGNED) {
            return signed16;
         }
      } else if (ss == 32) {
         if (encoding == Encoding.PCM_SIGNED) {
            return signed32;
         }

         if (encoding == Encoding.PCM_FLOAT) {
            return float32;
         }
      }

      return -1;
   }

   protected static class AudioStreamHandle {
      private int streamLastPlayed;
      private final Sdl sdl;
      private final SdlAudioStreamHandle stream;
      private final SdlAudioSpec spec;

      private AudioStreamHandle(Sdl sdl, SdlAudioStreamHandle stream, SdlAudioSpec spec) {
         this.sdl = sdl;
         this.stream = stream;
         this.spec = spec;
         this.streamLastPlayed = 0;
      }

      public void queueAudio(byte[] audio, int tickLength) {
         try (Arena arena = Arena.ofConfined()) {
            MemorySegment memory = arena.allocateFrom(ValueLayout.JAVA_BYTE, audio);
            this.sdl.audio().SDL_PutAudioStreamData(this.stream, memory.asByteBuffer());
            this.streamLastPlayed = Math.min(0, this.streamLastPlayed);
            this.streamLastPlayed -= tickLength;
         }
      }

      public SdlAudioSpec getSpec() {
         return this.spec;
      }

      public boolean isInUse() {
         return this.streamLastPlayed < 0;
      }

      public boolean isTimedOut() {
         return this.streamLastPlayed >= 360000;
      }

      public void tick() {
         this.streamLastPlayed++;
      }

      public void close() {
         this.sdl.audio().SDL_DestroyAudioStream(this.stream);
      }

      public static SDLCommonDriver.AudioStreamHandle createWithAudio(
         Sdl sdl, SdlAudioDeviceId device, SdlAudioSpec audioSpec, SdlAudioSpec devSpec, byte[] audio, int tickLength
      ) {
         SdlAudioStreamHandle stream = sdl.audio().SDL_CreateAudioStream(audioSpec, devSpec);
         if (!sdl.audio().SDL_BindAudioStream(device, stream)) {
            throw SDLException.useSDLError(sdl, "binding audio stream");
         }

         int[] channelMap = switch (audioSpec.channels()) {
            case 1 -> new int[]{-1, -1, 0, 0};
            case 2 -> new int[]{-1, -1, 0, 1};
            default -> throw new IllegalStateException("Unsupported channel count " + audioSpec.channels());
         };
         if (!sdl.audio().SDL_SetAudioStreamOutputChannelMap(stream, channelMap)) {
            throw SDLException.useSDLError(sdl, "setting channel map");
         }

         SDLCommonDriver.AudioStreamHandle handle = new SDLCommonDriver.AudioStreamHandle(sdl, stream, audioSpec);
         handle.queueAudio(audio, tickLength);
         return handle;
      }
   }
}
