package dev.isxander.controlify.driver.sdl;

import dev.isxander.controlify.controller.impl.ControllerStateImpl;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.sdl.SdlGamepad;
import dev.isxander.sdl.SdlGamepadHandle;
import net.minecraft.resources.Identifier;

public sealed interface SDLGamepadInputMapping permits SDLGamepadInputMapping.ButtonMapping, SDLGamepadInputMapping.AxisMapping {
   Identifier controlifyInput();

   boolean hasInput(SdlGamepad sdl, SdlGamepadHandle gamepad);

   void applyState(SdlGamepad sdl, SdlGamepadHandle gamepad, ControllerStateImpl state);

   record AxisMapping(Identifier controlifyInput, int sdlAxis, boolean positive) implements SDLGamepadInputMapping {
      @Override
      public boolean hasInput(SdlGamepad sdl, SdlGamepadHandle gamepad) {
         return sdl.SDL_GamepadHasAxis(gamepad, this.sdlAxis);
      }

      @Override
      public void applyState(SdlGamepad sdl, SdlGamepadHandle gamepad, ControllerStateImpl state) {
         if (this.hasInput(sdl, gamepad)) {
            float f = CUtil.mapShortToFloat(sdl.SDL_GetGamepadAxis(gamepad, this.sdlAxis));
            f = this.positive ? CUtil.positiveAxis(f) : CUtil.negativeAxis(f);
            state.setAxis(this.controlifyInput, f);
         }
      }
   }

   record ButtonMapping(Identifier controlifyInput, int sdlButton) implements SDLGamepadInputMapping {
      @Override
      public boolean hasInput(SdlGamepad sdl, SdlGamepadHandle gamepad) {
         return sdl.SDL_GamepadHasButton(gamepad, this.sdlButton);
      }

      @Override
      public void applyState(SdlGamepad sdl, SdlGamepadHandle gamepad, ControllerStateImpl state) {
         if (this.hasInput(sdl, gamepad)) {
            state.setButton(this.controlifyInput, sdl.SDL_GetGamepadButton(gamepad, this.sdlButton));
         }
      }
   }
}
