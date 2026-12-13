package mezz.jei.common.input.interaction;

import com.mojang.blaze3d.platform.InputConstants.Key;
import mezz.jei.common.input.UserInput;

public interface IInputInteraction {
   void complete(UserInput var1);

   default void drag(double mouseX, double mouseY, Key button, double dragX, double dragY) {
   }

   default boolean capturesMouseMovement() {
      return false;
   }

   default void cancel() {
   }

   default boolean keepsCaptureOnRepeatedPress() {
      return false;
   }
}
