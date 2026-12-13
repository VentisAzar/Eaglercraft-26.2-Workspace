package mezz.jei.gui.overlay.ingredients;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Optional;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IIngredientGridConfig;
import mezz.jei.common.config.IngredientGridBackgroundStyle;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.gui.elements.ResizeDrag;
import mezz.jei.gui.elements.ResizeHandle;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.serializer.ConfigValueRange;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

final class IngredientGridResizer implements IInputTarget {
   private final IngredientGridWithNavigation grid;
   private final IIngredientGridConfig config;
   private final IClientConfig clientConfig;
   private @Nullable ResizeDrag drag;
   private ImmutableSize2i maximum = ImmutableSize2i.EMPTY;
   private int initialColumns;
   private int initialRows;

   IngredientGridResizer(IngredientGridWithNavigation grid, IIngredientGridConfig config, IClientConfig clientConfig) {
      this.grid = grid;
      this.config = config;
      this.clientConfig = clientConfig;
   }

   private ImmutableRect2i getArea() {
      ImmutableRect2i area = this.grid.getBackgroundArea();
      return !area.isEmpty() && !((IngredientGridBackgroundStyle)this.config.backgroundStyle().get()).isEnabled() ? area.expandBy(5) : area;
   }

   private ResizeHandle getHandle(double mouseX, double mouseY) {
      if ((Boolean)this.clientConfig.guiResizeEnabled().get() && this.grid.hasRoom() && !this.grid.isResizeExcluded(mouseX, mouseY)) {
         ResizeHandle handle = ResizeHandle.at(this.getArea(), mouseX, mouseY);
         return new ResizeHandle(
            handle.left() && this.config.horizontalAlignment().get() != HorizontalAlignment.LEFT,
            handle.right() && this.config.horizontalAlignment().get() != HorizontalAlignment.RIGHT,
            handle.top() && this.grid.getResizeVerticalAlignment() != VerticalAlignment.TOP,
            handle.bottom() && this.grid.getResizeVerticalAlignment() != VerticalAlignment.BOTTOM
         );
      } else {
         return ResizeHandle.NONE;
      }
   }

   boolean isMouseOver(double mouseX, double mouseY) {
      return this.drag != null || this.getHandle(mouseX, mouseY).isPresent();
   }

   boolean isOverResizeHandle(double mouseX, double mouseY) {
      return this.getHandle(mouseX, mouseY).isPresent();
   }

   void requestCursor(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      ResizeHandle handle = this.getHandle(mouseX, mouseY);
      if (this.drag != null) {
         handle = this.drag.handle();
      }

      handle.requestCursor(graphics);
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
      if ((Boolean)this.clientConfig.guiResizeEnabled().get() && input.is(keyBindings.getLeftClick())) {
         ResizeHandle handle = this.getHandle(input.getMouseX(), input.getMouseY());
         if (!handle.isPresent()) {
            return Optional.empty();
         }

         this.drag = new ResizeDrag(handle, input.getMouseX(), input.getMouseY(), this.grid.getIngredientGridArea().getSize());
         this.maximum = this.grid.getMaximumResizeSize();
         this.initialColumns = (Integer)this.config.maxColumns().get();
         this.initialRows = (Integer)this.config.maxRows().get();
         return Optional.of(MouseDrag.forWidget(this::drag, this::resetInput));
      } else {
         return Optional.empty();
      }
   }

   private void drag(double mouseX, double mouseY, Key mouseKey, double dragX, double dragY) {
      ResizeDrag drag = this.drag;
      if (drag != null && (Boolean)this.clientConfig.guiResizeEnabled().get() && mouseKey.getValue() == 0) {
         int slotWidth = IngredientGridLayout.INGREDIENT_WIDTH;
         int slotHeight = IngredientGridLayout.INGREDIENT_HEIGHT;
         ImmutableSize2i minimum = new ImmutableSize2i(this.config.getMinColumns() * slotWidth, this.config.getMinRows() * slotHeight);
         ImmutableSize2i size = drag.resize(
            mouseX,
            mouseY,
            this.config.horizontalAlignment().get() == HorizontalAlignment.CENTER,
            this.grid.getResizeVerticalAlignment() == VerticalAlignment.CENTER,
            minimum,
            this.maximum
         );
         int columns = this.initialColumns;
         if (drag.handle().horizontal()) {
            columns = Math.clamp(Math.round((float)size.width() / slotWidth), this.config.getMinColumns(), getMaximum(this.config.maxColumns()));
         }

         int rows = this.initialRows;
         if (drag.handle().vertical()) {
            rows = Math.clamp(Math.round((float)size.height() / slotHeight), this.config.getMinRows(), getMaximum(this.config.maxRows()));
         }

         if (columns == Math.round((float)drag.size().width() / slotWidth)) {
            columns = this.initialColumns;
         }

         if (rows == Math.round((float)drag.size().height() / slotHeight)) {
            rows = this.initialRows;
         }

         if ((Integer)this.config.maxColumns().get() != columns) {
            this.config.maxColumns().set(columns);
         }

         if ((Integer)this.config.maxRows().get() != rows) {
            this.config.maxRows().set(rows);
         }
      }
   }

   private static int getMaximum(IConfigValue<Integer> value) {
      return value.getEditorInfo().getSerializer().getRange().<Integer>map(ConfigValueRange::max).orElse(100);
   }

   @Override
   public void resetInput() {
      this.drag = null;
   }
}
