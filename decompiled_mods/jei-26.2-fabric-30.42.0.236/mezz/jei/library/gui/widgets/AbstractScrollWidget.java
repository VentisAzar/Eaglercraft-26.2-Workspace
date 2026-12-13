package mezz.jei.library.gui.widgets;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Objects;
import java.util.Optional;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.ScrollbarVisibility;
import mezz.jei.common.Internal;
import mezz.jei.common.config.NavigationVisibility;
import mezz.jei.common.gui.elements.Scrollbar;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.common.util.ImmutableRect2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;

public abstract class AbstractScrollWidget implements IRecipeWidget, IJeiInputHandler, IInputTarget {
   private static final int SCROLLBAR_PADDING = 2;
   protected ImmutableRect2i area;
   protected final ImmutableRect2i contentsArea;
   private final Scrollbar scrollbar;
   private ScrollbarVisibility scrollbarVisibility = ScrollbarVisibility.DEFAULT;
   private float scrollOffsetY = 0.0F;

   public static int getScrollBoxScrollbarExtraWidth() {
      return 16;
   }

   protected static ImmutableRect2i calculateScrollArea(int width, int height) {
      return new ImmutableRect2i(width - 14, 0, 14, height);
   }

   public AbstractScrollWidget(ImmutableRect2i area) {
      this.area = area;
      this.scrollbar = new Scrollbar(calculateScrollArea(area.width(), area.height()));
      this.contentsArea = new ImmutableRect2i(0, 0, area.width() - getScrollBoxScrollbarExtraWidth(), area.height());
   }

   protected abstract int getVisibleAmount();

   protected abstract int getHiddenAmount();

   protected abstract void drawContents(GuiGraphicsExtractor var1, double var2, double var4, float var6);

   protected float getScrollOffsetY() {
      return this.scrollOffsetY;
   }

   public AbstractScrollWidget setScrollbarVisibility(ScrollbarVisibility visibility) {
      this.scrollbarVisibility = Objects.requireNonNull(visibility);
      if (!this.isScrollbarVisible()) {
         this.scrollbar.stopDrag();
      }

      return this;
   }

   protected final boolean isScrollbarVisible() {
      NavigationVisibility visibility = switch (this.scrollbarVisibility) {
         case DEFAULT -> (NavigationVisibility)Internal.getClientConfigs().getIngredientListConfig().navigationVisibility().get();
         case ENABLED -> NavigationVisibility.ENABLED;
         case AUTO_HIDE -> NavigationVisibility.AUTO_HIDE;
         case DISABLED -> NavigationVisibility.DISABLED;
      };

      return switch (visibility) {
         case ENABLED -> true;
         case AUTO_HIDE -> this.getHiddenAmount() > 0;
         case DISABLED -> false;
      };
   }

   protected final void resetScroll() {
      this.scrollOffsetY = 0.0F;
      this.scrollbar.stopDrag();
   }

   protected ImmutableRect2i getWidgetArea() {
      return this.area;
   }

   @Override
   public final ScreenRectangle getArea() {
      return this.getWidgetArea().toScreenRectangle();
   }

   @Override
   public final ScreenPosition getPosition() {
      return this.getWidgetArea().getScreenPosition();
   }

   @Override
   public ScreenRectangle getScreenRectangle() {
      return this.getArea();
   }

   @Override
   public final void drawWidget(GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
      if (this.isScrollbarVisible()) {
         this.scrollbar.draw(guiGraphics, this.getVisibleAmount(), this.getHiddenAmount(), this.scrollOffsetY);
      } else {
         this.scrollbar.stopDrag();
      }

      this.drawContents(guiGraphics, mouseX, mouseY, this.scrollOffsetY);
   }

   @Override
   public final boolean handleInput(double mouseX, double mouseY, IJeiUserInput userInput) {
      if (!this.isScrollbarVisible()) {
         this.scrollbar.stopDrag();
         return false;
      }

      if (!userInput.is(Internal.getKeyMappings().getLeftClick())) {
         return false;
      }

      if (!userInput.isSimulate()) {
         this.scrollbar.stopDrag();
      }

      if (this.scrollbar.isMouseOver(mouseX, mouseY)) {
         if (this.getHiddenAmount() == 0) {
            return false;
         }

         if (userInput.isSimulate()) {
            Scrollbar.ScrollResult result = this.scrollbar.startDrag(mouseX, mouseY, this.getVisibleAmount(), this.getHiddenAmount(), this.scrollOffsetY);
            this.scrollOffsetY = result.scrollOffsetY();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public final Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keys) {
      if (this.isScrollbarVisible() && input.isMouseInput() && input.is(keys.getLeftClick()) && this.getHiddenAmount() != 0) {
         Scrollbar.ScrollResult result = this.scrollbar
            .startDrag(input.getMouseX(), input.getMouseY(), this.getVisibleAmount(), this.getHiddenAmount(), this.scrollOffsetY);
         if (!result.handled()) {
            return Optional.empty();
         }

         this.scrollOffsetY = result.scrollOffsetY();
         return Optional.of(MouseDrag.forWidget(this::handleMouseDragged, this.scrollbar::stopDrag));
      } else {
         return Optional.empty();
      }
   }

   @Override
   public final boolean handleMouseScrolled(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
      if (this.getHiddenAmount() > 0) {
         this.scrollOffsetY = this.scrollOffsetY - this.calculateScrollAmount(scrollDeltaY);
         this.scrollOffsetY = Mth.clamp(this.scrollOffsetY, 0.0F, 1.0F);
      } else {
         this.scrollOffsetY = 0.0F;
      }

      return true;
   }

   @Override
   public final boolean handleMouseDragged(double mouseX, double mouseY, Key mouseKey, double dragX, double dragY) {
      if (!this.isScrollbarVisible() || this.getHiddenAmount() == 0) {
         this.scrollbar.stopDrag();
         return false;
      }

      if (mouseKey.getValue() != 0) {
         return false;
      }

      Scrollbar.ScrollResult result = this.scrollbar.dragTo(mouseY, this.getVisibleAmount(), this.getHiddenAmount(), this.scrollOffsetY);
      this.scrollOffsetY = result.scrollOffsetY();
      return result.handled();
   }

   protected abstract float calculateScrollAmount(double var1);
}
