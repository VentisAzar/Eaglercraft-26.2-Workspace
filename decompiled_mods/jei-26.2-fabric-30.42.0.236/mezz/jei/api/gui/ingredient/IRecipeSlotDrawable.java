package mezz.jei.api.gui.ingredient;

import java.util.List;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IRecipeSlotDrawable extends IRecipeSlotView {
   @Deprecated(since = "30.1.0", forRemoval = true)
   void draw(GuiGraphicsExtractor var1);

   void draw(GuiGraphicsExtractor var1, boolean var2);

   @Deprecated(since = "30.1.0", forRemoval = true)
   void drawHoverOverlays(GuiGraphicsExtractor var1);

   @Deprecated(since = "21.1.0", forRemoval = true)
   List<Component> getTooltip();

   @Deprecated(since = "21.1.0", forRemoval = true)
   void getTooltip(ITooltipBuilder var1);

   void drawTooltip(GuiGraphicsExtractor var1, int var2, int var3);

   boolean isMouseOver(double var1, double var3);

   void setPosition(int var1, int var2);

   IIngredientAcceptor<?> createDisplayOverrides();

   void clearDisplayOverrides();

   Rect2i getAreaIncludingBackground();
}
