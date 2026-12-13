package mezz.jei.gui.recipes;

import java.util.Optional;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IModIdHelper;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

public class RecipeCategoryTab extends RecipeGuiTab {
   private final IRecipeGuiLogic logic;
   private final IRecipeCategory<?> category;
   private final IRecipeManager recipeManager;
   private final IGuiHelper guiHelper;

   public RecipeCategoryTab(IRecipeGuiLogic logic, IRecipeCategory<?> category, int x, int y, IRecipeManager recipeManager, IGuiHelper guiHelper) {
      super(x, y);
      this.logic = logic;
      this.category = category;
      this.recipeManager = recipeManager;
      this.guiHelper = guiHelper;
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
      if (!this.isMouseOver(input.getMouseX(), input.getMouseY())) {
         return Optional.empty();
      } else {
         return input.is(keyBindings.getLeftClick()) ? Optional.of(InputAction.run(() -> {
            this.logic.setRecipeCategory(this.category);
            SoundManager soundHandler = Minecraft.getInstance().getSoundManager();
            soundHandler.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
         }).within(this::isMouseOver)) : Optional.empty();
      }
   }

   @Override
   public void draw(boolean selected, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      super.draw(selected, guiGraphics, mouseX, mouseY);
      IDrawable icon = RecipeCategoryIconUtil.create(this.category, this.recipeManager, this.guiHelper);
      int iconX = this.area.x() + (24 - icon.getWidth()) / 2;
      int iconY = this.area.y() + (24 - icon.getHeight()) / 2;
      icon.draw(guiGraphics, iconX, iconY);
   }

   @Override
   public boolean isSelected(IRecipeCategory<?> selectedCategory) {
      return this.category.getRecipeType().equals(selectedCategory.getRecipeType());
   }

   @Override
   public JeiTooltip getTooltip() {
      JeiTooltip tooltip = new JeiTooltip();
      Component title = this.category.getTitle();
      if (title != null) {
         tooltip.add(title);
      }

      Identifier uid = this.category.getRecipeType().getUid();
      String modId = uid.getNamespace();
      IModIdHelper modIdHelper = Internal.getJeiRuntime().getJeiHelpers().getModIdHelper();
      if (modIdHelper.isDisplayingModNameEnabled()) {
         Component modName = modIdHelper.getFormattedModNameComponentForModId(modId);
         tooltip.add(modName);
      }

      return tooltip;
   }
}
