package mezz.jei.gui.recipes;

import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.RecipeLayoutDrawableErrored;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.ApiInputAdapter;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.ReleaseInsideBounds;
import mezz.jei.gui.bookmarks.RecipeBookmark;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import org.jspecify.annotations.Nullable;

public final class RecipeLayoutWithButtonsErrored<R> implements IRecipeLayoutWithButtons<R> {
   private final RecipeLayoutDrawableErrored<R> errorLayout;

   public RecipeLayoutWithButtonsErrored(IRecipeLayoutDrawable<R> brokenRecipeLayout) {
      IScalableDrawable recipeBackground = Internal.getTextures().getRecipeBackground();
      this.errorLayout = new RecipeLayoutDrawableErrored<>(brokenRecipeLayout.getRecipeCategory(), brokenRecipeLayout.getRecipe(), recipeBackground, 4);
      Rect2i rect = brokenRecipeLayout.getRect();
      this.errorLayout.setPosition(rect.getX(), rect.getY());
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.errorLayout.drawRecipe(guiGraphics, mouseX, mouseY);
   }

   @Override
   public void updateBounds(int recipeXOffset, int recipeYOffset) {
      Rect2i rectWithBorder = this.errorLayout.getRectWithBorder();
      Rect2i rect = this.errorLayout.getRect();
      this.errorLayout.setPosition(recipeXOffset - rectWithBorder.getX() + rect.getX(), recipeYOffset - rectWithBorder.getY() + rect.getY());
   }

   @Override
   public int totalWidth() {
      Rect2i area = this.errorLayout.getRect();
      Rect2i areaWithBorder = this.errorLayout.getRectWithBorder();
      int leftBorderWidth = area.getX() - areaWithBorder.getX();
      int rightAreaWidth = areaWithBorder.getWidth() - leftBorderWidth;
      return leftBorderWidth + rightAreaWidth;
   }

   @Override
   public IInputTarget createUserInputHandler() {
      return new RecipeLayoutWithButtonsErrored.ErroredRecipeInputTarget<>(this.errorLayout);
   }

   @Override
   public void tick() {
      this.errorLayout.tick();
   }

   @Override
   public IRecipeLayoutDrawable<R> getRecipeLayout() {
      return this.errorLayout;
   }

   @Override
   public @Nullable RecipeBookmark<?, ?> getRecipeBookmark() {
      return null;
   }

   @Override
   public void drawTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
   }

   @Override
   public int getMissingCountHint() {
      return Integer.MAX_VALUE;
   }

   private record ErroredRecipeInputTarget<R>(IRecipeLayoutDrawable<R> recipeLayout) implements IInputTarget {
      @Override
      public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
         return !this.recipeLayout.isMouseOver(input.getMouseX(), input.getMouseY())
            ? Optional.empty()
            : ApiInputAdapter.beginInput(screen, input, keyBindings, this.recipeLayout.getInputHandler())
               .map(interaction -> new ReleaseInsideBounds(interaction, this.recipeLayout::isMouseOver));
      }

      @Override
      public boolean scroll(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
         return this.recipeLayout.isMouseOver(mouseX, mouseY)
            && this.recipeLayout.getInputHandler().handleMouseScrolled(mouseX, mouseY, scrollDeltaX, scrollDeltaY);
      }
   }
}
