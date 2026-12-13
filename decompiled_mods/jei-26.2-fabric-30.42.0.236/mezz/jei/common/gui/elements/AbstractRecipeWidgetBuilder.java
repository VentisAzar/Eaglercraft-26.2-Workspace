package mezz.jei.common.gui.elements;

import java.util.Collection;
import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.IRecipeWidgetBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidgetTooltipCallback;
import mezz.jei.common.util.PlaceableUtil;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

public abstract class AbstractRecipeWidgetBuilder<THIS extends IRecipeWidgetBuilder<THIS>> implements IRecipeWidgetBuilder<THIS>, IRecipeWidget {
   private ScreenPosition position;
   private @Nullable IRecipeWidgetTooltipCallback tooltipCallback;

   protected AbstractRecipeWidgetBuilder(int xPos, int yPos) {
      this.position = new ScreenPosition(xPos, yPos);
   }

   protected abstract THIS getThis();

   @Override
   public ScreenPosition getPosition() {
      return this.position;
   }

   @Override
   public ScreenRectangle getScreenRectangle() {
      return new ScreenRectangle(this.position, this.getWidth(), this.getHeight());
   }

   @Override
   public THIS setPosition(int xPos, int yPos) {
      this.position = new ScreenPosition(xPos, yPos);
      return this.getThis();
   }

   @Override
   public THIS setPosition(int areaX, int areaY, int areaWidth, int areaHeight, HorizontalAlignment horizontalAlignment, VerticalAlignment verticalAlignment) {
      return PlaceableUtil.setPosition(this.getThis(), areaX, areaY, areaWidth, areaHeight, horizontalAlignment, verticalAlignment);
   }

   @Override
   public THIS setTooltip(FormattedText tooltip) {
      return this.setTooltip(builder -> builder.add(tooltip));
   }

   @Override
   public THIS setTooltip(Collection<? extends FormattedText> tooltip) {
      List<? extends FormattedText> tooltipCopy = List.copyOf(tooltip);
      return this.setTooltip(builder -> builder.addAll(tooltipCopy));
   }

   @Override
   public THIS setTooltip(TooltipComponent tooltip) {
      return this.setTooltip(builder -> builder.add(tooltip));
   }

   @Override
   public THIS setTooltip(IRecipeWidgetTooltipCallback tooltipCallback) {
      this.tooltipCallback = tooltipCallback;
      return this.getThis();
   }

   @Override
   public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
      if (this.isMouseOver(mouseX, mouseY)) {
         this.addConfiguredTooltip(tooltip);
      }
   }

   protected final boolean isMouseOver(double mouseX, double mouseY) {
      return mouseX >= 0.0 && mouseY >= 0.0 && mouseX < this.getWidth() && mouseY < this.getHeight();
   }

   protected final boolean hasConfiguredTooltip() {
      return this.tooltipCallback != null;
   }

   protected final void addConfiguredTooltip(ITooltipBuilder tooltip) {
      IRecipeWidgetTooltipCallback tooltipCallback = this.tooltipCallback;
      if (tooltipCallback != null) {
         tooltipCallback.onTooltip(tooltip);
      }
   }
}
