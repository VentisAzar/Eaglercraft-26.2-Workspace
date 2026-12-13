package dev.isxander.controlify.api;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.InputMode;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.rumble.RumbleEffect;
import dev.isxander.controlify.rumble.RumbleSource;
import java.util.Optional;
import org.jetbrains.annotations.NotNull;

public interface ControlifyApi {
   @NotNull
   Optional<ControllerEntity> getCurrentController();

   @NotNull
   InputMode currentInputMode();

   boolean setInputMode(@NotNull InputMode mode);

   default void playRumbleEffect(@NotNull RumbleSource rumbleSource, @NotNull RumbleEffect rumbleEffect) {
      this.getCurrentController().flatMap(ControllerEntity::rumble).ifPresent(r -> r.rumbleManager().play(rumbleSource, rumbleEffect));
   }

   static ControlifyApi get() {
      return Controlify.instance();
   }
}
