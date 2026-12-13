package mezz.jei.api.gui.widgets;

import java.util.List;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawablesView;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.placement.IPlaceable;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeExtrasBuilder {
   IRecipeSlotDrawablesView getRecipeSlots();

   @Deprecated(since = "30.29.0", forRemoval = true)
   void addDrawable(IDrawable var1, int var2, int var3);

   @Deprecated(since = "30.29.0", forRemoval = true)
   IPlaceable<?> addDrawable(IDrawable var1);

   IDrawableWidget addDrawableWidget(IDrawable var1);

   IDrawableWidget addTooltipArea(int var1, int var2, int var3, int var4);

   void addWidget(IRecipeWidget var1);

   void addSlottedWidget(ISlottedRecipeWidget var1, List<IRecipeSlotDrawable> var2);

   void addInputHandler(IJeiInputHandler var1);

   void addGuiEventListener(IJeiGuiEventListener var1);

   IScrollBoxWidget addScrollBoxWidget(int var1, int var2, int var3, int var4);

   IScrollGridWidget addScrollGridWidget(List<IRecipeSlotDrawable> var1, int var2, int var3);

   @Deprecated(since = "30.29.0", forRemoval = true)
   IPlaceable<?> addRecipeArrow();

   IDrawableWidget addRecipeArrowWidget();

   @Deprecated(since = "30.29.0", forRemoval = true)
   IPlaceable<?> addRecipePlusSign();

   IDrawableWidget addRecipePlusSignWidget();

   @Deprecated(since = "30.29.0", forRemoval = true)
   IPlaceable<?> addAnimatedRecipeArrow(int var1);

   IDrawableWidget addAnimatedRecipeArrowWidget(int var1);

   @Deprecated(since = "30.29.0", forRemoval = true)
   IPlaceable<?> addAnimatedRecipeFlame(int var1);

   IDrawableWidget addAnimatedRecipeFlameWidget(int var1);

   default ITextWidget addText(FormattedText text, int maxWidth, int maxHeight) {
      return this.addText(List.of(text), maxWidth, maxHeight);
   }

   ITextWidget addText(List<FormattedText> var1, int var2, int var3);
}
