package mezz.jei.gui.input;

import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IMouseOverable;
import net.minecraft.client.input.CharacterEvent;

public interface ITextInputHandler extends IInputTarget, IMouseOverable {
   boolean hasKeyboardFocus();

   void clearFocus();

   boolean onCharTyped(CharacterEvent var1);
}
