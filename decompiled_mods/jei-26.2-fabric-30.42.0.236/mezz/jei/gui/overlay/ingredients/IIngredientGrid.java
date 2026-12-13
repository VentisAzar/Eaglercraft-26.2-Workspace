package mezz.jei.gui.overlay.ingredients;

import java.util.List;
import java.util.stream.Stream;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.overlay.elements.IElement;

public interface IIngredientGrid extends IRecipeFocusSource {
   @Override
   boolean isMouseOver(double var1, double var3);

   int size();

   int getColumnCount();

   int getRowCount();

   int getVisibleHeight();

   void set(int var1, List<IElement<?>> var2);

   void set(int var1, int var2, List<IElement<?>> var3);

   Stream<IElement<?>> getVisibleElements();

   void tick();
}
