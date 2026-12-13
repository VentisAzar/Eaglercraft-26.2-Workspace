package mezz.jei.gui.overlay.ingredients;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.gui.input.IRecipeFocusSource;
import mezz.jei.gui.input.InputCommands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public interface IIngredientListOverlayContents extends IIngredientGridView, IIngredientGridPageNavigation, IRecipeFocusSource {
   void drawForeground(Minecraft var1, GuiGraphicsExtractor var2, int var3, int var4, float var5);

   void drawTooltips(Minecraft var1, GuiGraphicsExtractor var2, int var3, int var4);

   void drawOnForeground(GuiGraphicsExtractor var1, int var2, int var3);

   void tick();

   IInputTarget createDeleteItemInputHandler();

   IInputTarget createInputHandler();

   void registerInputCommands(InputCommands var1, IInternalKeyMappings var2, BooleanSupplier var3);

   IInputTarget getResizeInputHandler();

   Optional<IInputInteraction> beginDrag(Screen var1, UserInput var2);

   <T> Stream<T> getVisibleIngredients(IIngredientType<T> var1);
}
