package dev.isxander.controlify.driver.sdl;

import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.gyro.GyroComponent;
import dev.isxander.controlify.controller.gyro.GyroState;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.controller.impl.ControllerStateImpl;
import dev.isxander.controlify.controller.input.GamepadInputs;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.controller.touchpad.TouchpadComponent;
import dev.isxander.controlify.controller.touchpad.Touchpads;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import dev.isxander.sdl.Sdl;
import dev.isxander.sdl.SdlGamepadHandle;
import dev.isxander.sdl.SdlGuid;
import dev.isxander.sdl.SdlJoystickId;
import dev.isxander.sdl.SdlPropertiesId;
import dev.isxander.sdl.SdlRefs.ByteRef;
import dev.isxander.sdl.SdlRefs.FloatRef;
import dev.isxander.sdl.SdlRefs.IntRef;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.joml.Vector2f;

public class SDL3GamepadDriver extends SDLCommonDriver<SdlGamepadHandle> {
   private static final int GYRO_AXIS_COUNT = 3;
   private static final List<SDLGamepadInputMapping> INPUT_MAPPINGS = List.of(
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.LEFT_STICK_AXIS_RIGHT, 0, true),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.LEFT_STICK_AXIS_LEFT, 0, false),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.LEFT_STICK_AXIS_DOWN, 1, true),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.LEFT_STICK_AXIS_UP, 1, false),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.RIGHT_STICK_AXIS_RIGHT, 2, true),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.RIGHT_STICK_AXIS_LEFT, 2, false),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.RIGHT_STICK_AXIS_DOWN, 3, true),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.RIGHT_STICK_AXIS_UP, 3, false),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.LEFT_TRIGGER_AXIS, 4, true),
      new SDLGamepadInputMapping.AxisMapping(GamepadInputs.RIGHT_TRIGGER_AXIS, 5, true),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.SOUTH_BUTTON, 0),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.EAST_BUTTON, 1),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.WEST_BUTTON, 2),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.NORTH_BUTTON, 3),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.LEFT_SHOULDER_BUTTON, 9),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.RIGHT_SHOULDER_BUTTON, 10),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.BACK_BUTTON, 4),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.START_BUTTON, 6),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.GUIDE_BUTTON, 5),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.DPAD_UP_BUTTON, 11),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.DPAD_DOWN_BUTTON, 12),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.DPAD_LEFT_BUTTON, 13),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.DPAD_RIGHT_BUTTON, 14),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.LEFT_STICK_BUTTON, 7),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.RIGHT_STICK_BUTTON, 8),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.MISC_1_BUTTON, 15),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.MISC_2_BUTTON, 21),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.MISC_3_BUTTON, 22),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.MISC_4_BUTTON, 23),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.MISC_5_BUTTON, 24),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.MISC_6_BUTTON, 25),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.LEFT_PADDLE_1_BUTTON, 17),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.LEFT_PADDLE_2_BUTTON, 19),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.RIGHT_PADDLE_1_BUTTON, 16),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.RIGHT_PADDLE_2_BUTTON, 18),
      new SDLGamepadInputMapping.ButtonMapping(GamepadInputs.TOUCHPAD_1_BUTTON, 20)
   );
   private InputComponent inputComponent;
   private GyroComponent gyroComponent;
   private TouchpadComponent touchpadComponent;
   private final boolean isGryoSupported;
   private final int numTouchpads;
   private final MemorySegment gyroMemory;
   private final FloatBuffer gyroBuffer;

   public SDL3GamepadDriver(Sdl sdl, SdlGamepadHandle ptrController, SdlJoystickId jid, ControllerType type, ControlifyLogger logger) {
      super(sdl, ptrController, jid, type, logger);
      this.isGryoSupported = sdl.gamepad().SDL_GamepadHasSensor(ptrController, 2);
      this.numTouchpads = sdl.gamepad().SDL_GetNumGamepadTouchpads(ptrController);
      if (this.isGryoSupported) {
         sdl.gamepad().SDL_SetGamepadSensorEnabled(ptrController, 2, true);
         this.gyroMemory = this.arena.allocate(ValueLayout.JAVA_FLOAT, 3L);
      } else {
         this.gyroMemory = MemorySegment.NULL;
      }

      this.gyroBuffer = this.gyroMemory.asByteBuffer().order(ByteOrder.nativeOrder()).asFloatBuffer();
   }

   @Override
   public void addComponents(ControllerEntity controller) {
      super.addComponents(controller);
      int buttonCount = (int)INPUT_MAPPINGS.stream()
         .filter(m -> m instanceof SDLGamepadInputMapping.ButtonMapping)
         .filter(m -> m.hasInput(this.sdl.gamepad(), this.ptrController))
         .count();
      int axisCount = (int)INPUT_MAPPINGS.stream()
         .filter(m -> m instanceof SDLGamepadInputMapping.AxisMapping)
         .filter(m -> m.hasInput(this.sdl.gamepad(), this.ptrController))
         .count();
      controller.setComponent(
         this.inputComponent = new InputComponent(
            controller, buttonCount, axisCount, 0, true, GamepadInputs.DEADZONE_GROUPS, controller.info().type().mappingId()
         )
      );
      if (this.isGryoSupported) {
         controller.setComponent(this.gyroComponent = new GyroComponent());
      }

      if (this.numTouchpads > 0) {
         controller.setComponent(
            this.touchpadComponent = new TouchpadComponent(
               new Touchpads(
                  IntStream.range(0, this.numTouchpads)
                     .mapToObj(i -> new Touchpads.Touchpad(this.sdl.gamepad().SDL_GetNumGamepadTouchpadFingers(this.ptrController, i)))
                     .toArray(Touchpads.Touchpad[]::new)
               )
            )
         );
      }
   }

   @Override
   public void update(ControllerEntity controller, boolean outOfFocus) {
      super.update(controller, outOfFocus);
      this.updateInput();
      this.updateGyro();
      this.updateTouchpad();
   }

   private void updateInput() {
      ControllerStateImpl state = new ControllerStateImpl();

      for (SDLGamepadInputMapping m : INPUT_MAPPINGS) {
         m.applyState(this.sdl.gamepad(), this.ptrController, state);
      }

      this.inputComponent.pushState(state);
   }

   private void updateGyro() {
      if (this.isGryoSupported) {
         if (this.sdl.gamepad().SDL_GetGamepadSensorData(this.ptrController, 2, this.gyroBuffer)) {
            this.gyroComponent.setState(new GyroState(this.gyroBuffer.get(0), this.gyroBuffer.get(1), this.gyroBuffer.get(2)));
         } else {
            CUtil.LOGGER.error("Could not get gyro data: {}", this.sdl.error().SDL_GetError());
         }
      }
   }

   private void updateTouchpad() {
      if (this.numTouchpads >= 1) {
         for (int touchpadIdx = 0; touchpadIdx < this.numTouchpads; touchpadIdx++) {
            Touchpads.Touchpad touchpad = this.touchpadComponent.touchpads()[touchpadIdx];
            List<Touchpads.Finger> fingers = new ArrayList<>();

            for (int fingerIdx = 0; fingerIdx < touchpad.maxFingers(); fingerIdx++) {
               ByteRef fingerState = new ByteRef();
               FloatRef x = new FloatRef();
               FloatRef y = new FloatRef();
               FloatRef pressure = new FloatRef();
               if (!this.sdl.gamepad().SDL_GetGamepadTouchpadFinger(this.ptrController, touchpadIdx, fingerIdx, fingerState, x, y, pressure)) {
                  CUtil.LOGGER.error("Failed to fetch touchpad finger: {}", this.sdl.error().SDL_GetError());
               } else if (fingerState.value == 1) {
                  fingers.add(new Touchpads.Finger(fingerIdx, new Vector2f(x.value, y.value), pressure.value));
               }
            }

            touchpad.pushFingers(fingers);
         }
      }
   }

   protected SdlPropertiesId SDL_GetControllerProperties(SdlGamepadHandle ptrController) {
      return this.sdl.gamepad().SDL_GetGamepadProperties(ptrController);
   }

   protected String SDL_GetControllerName(SdlGamepadHandle ptrController) {
      return this.sdl.gamepad().SDL_GetGamepadName(ptrController);
   }

   @Override
   protected SdlGuid SDL_GetControllerGUIDForID(SdlJoystickId jid) {
      return this.sdl.gamepad().SDL_GetGamepadGUIDForID(jid);
   }

   protected String SDL_GetControllerSerial(SdlGamepadHandle ptrController) {
      return this.sdl.gamepad().SDL_GetGamepadSerial(ptrController);
   }

   protected short SDL_GetControllerVendor(SdlGamepadHandle ptrController) {
      return this.sdl.gamepad().SDL_GetGamepadVendor(ptrController);
   }

   protected short SDL_GetControllerProduct(SdlGamepadHandle ptrController) {
      return this.sdl.gamepad().SDL_GetGamepadProduct(ptrController);
   }

   protected int SDL_GetControllerConnectionState(SdlGamepadHandle ptrController) {
      return this.sdl.gamepad().SDL_GetGamepadConnectionState(ptrController);
   }

   protected boolean SDL_CloseController(SdlGamepadHandle ptrController) {
      this.sdl.gamepad().SDL_CloseGamepad(ptrController);
      return true;
   }

   protected boolean SDL_RumbleController(SdlGamepadHandle ptrController, float strong, float weak, int durationMs) {
      return this.sdl.gamepad().SDL_RumbleGamepad(ptrController, (short)(strong * 65535.0F), (short)(weak * 65535.0F), durationMs);
   }

   protected boolean SDL_RumbleControllerTriggers(SdlGamepadHandle ptrController, float left, float right, int durationMs) {
      return this.sdl.gamepad().SDL_RumbleGamepadTriggers(ptrController, (short)(left * 65535.0F), (short)(right * 65535.0F), durationMs);
   }

   protected int SDL_GetControllerPowerInfo(SdlGamepadHandle ptrController, IntRef percent) {
      return this.sdl.gamepad().SDL_GetGamepadPowerInfo(ptrController, percent);
   }

   protected boolean SDL_SendControllerEffect(SdlGamepadHandle ptrController, ByteBuffer effect) {
      return this.sdl.gamepad().SDL_SendGamepadEffect(ptrController, effect);
   }

   protected boolean SDL_SetControllerLED(SdlGamepadHandle ptrController, byte red, byte green, byte blue) {
      return this.sdl.gamepad().SDL_SetGamepadLED(ptrController, red, green, blue);
   }
}
