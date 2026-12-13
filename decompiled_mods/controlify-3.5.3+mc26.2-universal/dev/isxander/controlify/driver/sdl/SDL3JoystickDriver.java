package dev.isxander.controlify.driver.sdl;

import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.controller.impl.ControllerStateImpl;
import dev.isxander.controlify.controller.input.HatState;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.controller.input.JoystickInputs;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import dev.isxander.sdl.Sdl;
import dev.isxander.sdl.SdlGuid;
import dev.isxander.sdl.SdlJoystickHandle;
import dev.isxander.sdl.SdlJoystickId;
import dev.isxander.sdl.SdlPropertiesId;
import dev.isxander.sdl.SdlRefs.IntRef;
import java.nio.ByteBuffer;
import java.util.Set;
import net.minecraft.util.Mth;

public class SDL3JoystickDriver extends SDLCommonDriver<SdlJoystickHandle> {
   private InputComponent inputComponent;
   private final int numAxes;
   private final int numButtons;
   private final int numHats;

   public SDL3JoystickDriver(Sdl sdl, SdlJoystickHandle ptrJoystick, SdlJoystickId jid, ControllerType type, ControlifyLogger logger) {
      super(sdl, ptrJoystick, jid, type, logger);
      this.numAxes = sdl.joystick().SDL_GetNumJoystickAxes(ptrJoystick);
      this.numButtons = sdl.joystick().SDL_GetNumJoystickButtons(ptrJoystick);
      this.numHats = sdl.joystick().SDL_GetNumJoystickHats(ptrJoystick);
   }

   @Override
   public void addComponents(ControllerEntity controller) {
      super.addComponents(controller);
      controller.setComponent(
         this.inputComponent = new InputComponent(
            controller, this.numButtons, this.numAxes * 2, this.numHats, false, Set.of(), controller.info().type().mappingId()
         )
      );
   }

   @Override
   public void update(ControllerEntity controller, boolean outOfFocus) {
      super.update(controller, outOfFocus);
      this.updateInput();
   }

   private void updateInput() {
      ControllerStateImpl state = new ControllerStateImpl();

      for (int i = 0; i < this.numAxes; i++) {
         float axis = mapShortToFloat(this.sdl.joystick().SDL_GetJoystickAxis(this.ptrController, i));
         state.setAxis(JoystickInputs.axis(i, true), Math.max(axis, 0.0F));
         state.setAxis(JoystickInputs.axis(i, false), -Math.min(axis, 0.0F));
      }

      for (int i = 0; i < this.numButtons; i++) {
         state.setButton(JoystickInputs.button(i), this.sdl.joystick().SDL_GetJoystickButton(this.ptrController, i));
      }

      for (int i = 0; i < this.numHats; i++) {
         HatState hatState = switch (this.sdl.joystick().SDL_GetJoystickHat(this.ptrController, i)) {
            case 0 -> HatState.CENTERED;
            case 1 -> HatState.UP;
            case 2 -> HatState.RIGHT;
            case 3 -> HatState.RIGHT_UP;
            case 4 -> HatState.DOWN;
            default -> throw new IllegalStateException("Unexpected value: " + this.sdl.joystick().SDL_GetJoystickHat(this.ptrController, i));
            case 6 -> HatState.RIGHT_DOWN;
            case 8 -> HatState.LEFT;
            case 9 -> HatState.LEFT_UP;
            case 12 -> HatState.LEFT_DOWN;
         };
         state.setHat(JoystickInputs.hat(i), hatState);
      }

      this.inputComponent.pushState(state);
   }

   private static float mapShortToFloat(short value) {
      return Mth.clampedMap(value, -32768.0F, 0.0F, -1.0F, 0.0F) + Mth.clampedMap(value, 0.0F, 32767.0F, 0.0F, 1.0F);
   }

   protected SdlPropertiesId SDL_GetControllerProperties(SdlJoystickHandle ptrController) {
      return this.sdl.joystick().SDL_GetJoystickProperties(ptrController);
   }

   protected String SDL_GetControllerName(SdlJoystickHandle ptrController) {
      return this.sdl.joystick().SDL_GetJoystickName(ptrController);
   }

   @Override
   protected SdlGuid SDL_GetControllerGUIDForID(SdlJoystickId jid) {
      return this.sdl.joystick().SDL_GetJoystickGUIDForID(jid);
   }

   protected String SDL_GetControllerSerial(SdlJoystickHandle ptrController) {
      return this.sdl.joystick().SDL_GetJoystickSerial(ptrController);
   }

   protected short SDL_GetControllerVendor(SdlJoystickHandle ptrController) {
      return this.sdl.joystick().SDL_GetJoystickVendor(ptrController);
   }

   protected short SDL_GetControllerProduct(SdlJoystickHandle ptrController) {
      return this.sdl.joystick().SDL_GetJoystickProduct(ptrController);
   }

   protected int SDL_GetControllerConnectionState(SdlJoystickHandle ptrController) {
      return this.sdl.joystick().SDL_GetJoystickConnectionState(ptrController);
   }

   protected boolean SDL_CloseController(SdlJoystickHandle ptrController) {
      this.sdl.joystick().SDL_CloseJoystick(ptrController);
      return true;
   }

   protected boolean SDL_RumbleController(SdlJoystickHandle ptrController, float strong, float weak, int durationMs) {
      return this.sdl.joystick().SDL_RumbleJoystick(ptrController, (short)(strong * 65535.0F), (short)(weak * 65535.0F), durationMs);
   }

   protected boolean SDL_RumbleControllerTriggers(SdlJoystickHandle ptrController, float left, float right, int durationMs) {
      return this.sdl.joystick().SDL_RumbleJoystickTriggers(ptrController, (short)(left * 65535.0F), (short)(right * 65535.0F), durationMs);
   }

   protected int SDL_GetControllerPowerInfo(SdlJoystickHandle ptrController, IntRef percent) {
      return this.sdl.joystick().SDL_GetJoystickPowerInfo(ptrController, percent);
   }

   protected boolean SDL_SendControllerEffect(SdlJoystickHandle ptrController, ByteBuffer effect) {
      return this.sdl.joystick().SDL_SendJoystickEffect(ptrController, effect);
   }

   protected boolean SDL_SetControllerLED(SdlJoystickHandle ptrController, byte red, byte green, byte blue) {
      return this.sdl.joystick().SDL_SetJoystickLED(ptrController, red, green, blue);
   }
}
