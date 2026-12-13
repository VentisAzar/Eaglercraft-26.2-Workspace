package mezz.jei.gui.input;

import java.util.Optional;
import java.util.function.BooleanSupplier;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.gui.elements.ScalableDrawable;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.TextHistory;
import mezz.jei.gui.input.focus.ScreenFocusHandler;
import mezz.jei.gui.overlay.ISearchField;
import mezz.jei.gui.search.ISearchCompletionProvider;
import mezz.jei.gui.search.SearchCompletionOverlay;
import mezz.jei.gui.search.SearchSyntaxHighlighter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class GuiTextFieldFilter extends EditBox implements ISearchField {
   private static final int maxSearchLength = 128;
   private static final TextHistory history = new TextHistory();
   private final BooleanSupplier filterEmpty;
   private final IClientConfig clientConfig;
   private ImmutableRect2i area;
   private final ScalableDrawable background;
   private ImmutableRect2i backgroundBounds;
   private @Nullable ScreenFocusHandler screenUnfocusHandler;
   private final SearchCompletionOverlay completionOverlay;

   public GuiTextFieldFilter(BooleanSupplier filterEmpty, IClientConfig clientConfig, ISearchCompletionProvider searchCompletionProvider) {
      super(Minecraft.getInstance().font, 0, 0, 0, 0, Component.translatable("gui.jei.search"));
      this.filterEmpty = filterEmpty;
      this.clientConfig = clientConfig;
      this.setMaxLength(128);
      this.area = ImmutableRect2i.EMPTY;
      Textures textures = Internal.getTextures();
      this.background = textures.getSearchBackground();
      this.completionOverlay = new SearchCompletionOverlay(
         searchCompletionProvider, textures.getCompletionOverlayBackground(), () -> (Integer)clientConfig.maxSearchCompletionRows().get()
      );
      this.backgroundBounds = ImmutableRect2i.EMPTY;
      this.setBordered(false);
      this.addFormatter(new SearchSyntaxHighlighter(filterEmpty, this::getValue, searchCompletionProvider)::format);
   }

   @Override
   public void updateBounds(ImmutableRect2i area) {
      this.backgroundBounds = area;
      this.setX(area.getX() + 4);
      this.setY(area.getY() + (area.getHeight() - 8) / 2);
      this.width = Math.max(0, area.getWidth() - 12);
      this.height = area.getHeight();
      this.area = area;
      this.completionOverlay.updateBounds(area);
   }

   public ImmutableRect2i getArea() {
      return this.area;
   }

   @Override
   public void setValue(String filterText) {
      if (!filterText.equals(this.getValue())) {
         super.setValue(filterText);
      }

      int color = JeiGuiColors.getColor(JeiGuiColors.GuiColor.SEARCH_FIELD_TEXT);
      if (this.filterEmpty.getAsBoolean()) {
         color = JeiGuiColors.getColor(JeiGuiColors.GuiColor.SEARCH_FIELD_ERROR_TEXT);
      }

      this.setTextColor(color);
   }

   public Optional<String> getHistory(TextHistory.Direction direction) {
      String currentText = this.getValue();
      return history.get(direction, currentText);
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.area.contains(mouseX, mouseY);
   }

   @Override
   public void setFocused(boolean keyboardFocus) {
      if (this.isFocused() != keyboardFocus) {
         Minecraft minecraft = Minecraft.getInstance();
         Screen screen = minecraft.gui.screen();
         if (keyboardFocus) {
            if (screen != null) {
               this.screenUnfocusHandler = ScreenFocusHandler.create(screen);
               if (this.screenUnfocusHandler != null) {
                  this.screenUnfocusHandler.unFocus();
               }
            }

            super.setFocused(true);
            if (screen != null) {
               screen.setFocused(this);
            }
         } else {
            super.setFocused(false);
            if (screen != null && screen.getFocused() == this) {
               screen.setFocused(null);
            }

            if (this.screenUnfocusHandler != null) {
               this.screenUnfocusHandler.focus();
               this.screenUnfocusHandler = null;
            }
         }

         String text = this.getValue();
         history.add(text);
      }
   }

   public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.extractBackgroundRenderState(guiGraphics);
      this.extractForegroundRenderState(guiGraphics, mouseX, mouseY, partialTicks);
   }

   public void extractBackgroundRenderState(GuiGraphicsExtractor guiGraphics) {
      if (this.isVisible()) {
         this.background.draw(guiGraphics, this.backgroundBounds);
      }
   }

   public void extractForegroundRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.extractWidgetRenderState(guiGraphics, mouseX, mouseY, partialTicks);
   }

   public void updateCompletion(int mouseX, int mouseY) {
      if ((Boolean)this.clientConfig.searchCompletionEnabled().get() && this.isFocused()) {
         this.completionOverlay.update(this.getValue(), this.getCursorPosition());
         this.completionOverlay.updateLayout(mouseX, mouseY);
      } else {
         this.completionOverlay.close();
      }
   }

   public void drawCompletion(GuiGraphicsExtractor guiGraphics) {
      this.completionOverlay.draw(guiGraphics);
   }

   public void hideCompletion() {
      this.completionOverlay.close();
   }

   public boolean isCompletionVisible() {
      return this.isFocused() && this.completionOverlay.isVisible();
   }

   public void moveCompletion(int delta) {
      this.completionOverlay.moveSelection(delta);
   }

   public void scrollCompletion(int delta) {
      this.completionOverlay.scroll(delta);
   }

   public void acceptCompletion() {
      this.completionOverlay.accept(this);
   }

   public void closeCompletion() {
      this.completionOverlay.dismiss(this.getValue(), this.getCursorPosition());
   }

   public boolean handleCompletionClick(double mouseX, double mouseY) {
      return this.completionOverlay.handleMouseClicked(mouseX, mouseY, this);
   }

   public boolean isCompletionMouseOver(double mouseX, double mouseY) {
      return this.completionOverlay.isMouseOver(mouseX, mouseY);
   }
}
