package mezz.jei.gui.input;

import java.util.stream.Stream;
import mezz.jei.common.input.IMouseOverable;

public interface IRecipeFocusSource extends IMouseOverable {
   Stream<IClickableIngredientInternal<?>> getIngredientUnderMouse(double var1, double var3);

   Stream<IDraggableIngredientInternal<?>> getDraggableIngredientUnderMouse(double var1, double var3);
}
