package mezz.jei.library.plugins.vanilla.crafting;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.ICodecHelper;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.IExtendableCraftingRecipeCategory;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.common.util.ImmutableSize2i;
import mezz.jei.library.recipes.CraftingExtensionHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.block.Blocks;

public class CraftingRecipeCategory extends AbstractRecipeCategory<RecipeHolder<CraftingRecipe>> implements IExtendableCraftingRecipeCategory {
   public static final int width = 116;
   public static final int height = 54;
   private final ICraftingGridHelper craftingGridHelper;
   private final CraftingExtensionHelper extendableHelper = new CraftingExtensionHelper();
   private final Map<Identifier, Identifier> replacementSources = new HashMap<>();

   public CraftingRecipeCategory(IGuiHelper guiHelper) {
      super(RecipeTypes.CRAFTING, Component.translatable("gui.jei.category.craftingTable"), guiHelper.createDrawableItemLike(Blocks.CRAFTING_TABLE), 116, 54);
      this.craftingGridHelper = guiHelper.createCraftingGridHelper();
   }

   public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CraftingRecipe> recipeHolder, IFocusGroup focuses) {
      ICraftingCategoryExtension<CraftingRecipe> recipeExtension = this.extendableHelper.getRecipeExtension(this, recipeHolder);
      recipeExtension.setRecipe(recipeHolder, builder, this.craftingGridHelper, focuses);
   }

   public void onDisplayedIngredientsUpdate(RecipeHolder<CraftingRecipe> recipeHolder, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {
      ICraftingCategoryExtension<CraftingRecipe> recipeExtension = this.extendableHelper.getRecipeExtension(this, recipeHolder);
      recipeExtension.onDisplayedIngredientsUpdate(recipeHolder, recipeSlots, focuses);
   }

   public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<CraftingRecipe> recipeHolder, IFocusGroup focuses) {
      ICraftingCategoryExtension<CraftingRecipe> recipeExtension = this.extendableHelper.getRecipeExtension(this, recipeHolder);
      int recipeWidth = this.getWidth();
      int recipeHeight = this.getHeight();
      builder.addWidget(new CraftingRecipeCategory.CraftingExtensionRecipeWidget(recipeExtension, recipeHolder, recipeWidth, recipeHeight));
      builder.addRecipeArrowWidget().setPosition(61, 0, 55, 54, HorizontalAlignment.LEFT, VerticalAlignment.CENTER);
      recipeExtension.createRecipeExtras(recipeHolder, builder, this.craftingGridHelper, focuses);
   }

   public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<CraftingRecipe> recipeHolder, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
      ICraftingCategoryExtension<CraftingRecipe> extension = this.extendableHelper.getRecipeExtension(this, recipeHolder);
      extension.getTooltip(tooltip, recipeHolder, mouseX, mouseY);
   }

   public boolean isHandled(RecipeHolder<CraftingRecipe> recipeHolder) {
      return this.extendableHelper.getOptionalRecipeExtension(recipeHolder).isPresent();
   }

   @Override
   public <R extends CraftingRecipe> void addExtension(Class<? extends R> recipeClass, ICraftingCategoryExtension<R> extension) {
      ErrorUtil.checkNotNull(recipeClass, "recipeClass");
      ErrorUtil.checkNotNull(extension, "extension");
      this.extendableHelper.addRecipeExtension(recipeClass, extension);
   }

   public Identifier getIdentifier(RecipeHolder<CraftingRecipe> recipeHolder) {
      ErrorUtil.checkNotNull(recipeHolder, "recipeHolder");
      return recipeHolder.id().identifier();
   }

   public List<Identifier> getSourceRecipeIds(RecipeHolder<CraftingRecipe> recipeHolder) {
      return this.extendableHelper.getOptionalRecipeExtension(recipeHolder).map(extension -> extension.getSourceRecipeIds(recipeHolder)).orElseGet(() -> {
         Identifier identifier = this.getIdentifier(recipeHolder);
         return List.of(this.replacementSources.getOrDefault(identifier, identifier));
      });
   }

   public void addReplacementSource(RecipeHolder<CraftingRecipe> replacement, RecipeHolder<CraftingRecipe> source) {
      this.replacementSources.put(replacement.id().identifier(), source.id().identifier());
   }

   @Override
   public Codec<RecipeHolder<CraftingRecipe>> getCodec(ICodecHelper codecHelper, IRecipeManager recipeManager) {
      return codecHelper.getRecipeHolderCodec();
   }

   public ImmutableSize2i getRecipeSize(RecipeHolder<CraftingRecipe> recipeHolder) {
      ErrorUtil.checkNotNull(recipeHolder, "recipeHolder");
      return this.extendableHelper.getOptionalRecipeExtension(recipeHolder).map(extension -> {
         int width = extension.getWidth(recipeHolder);
         int height = extension.getHeight(recipeHolder);
         return new ImmutableSize2i(width, height);
      }).orElse(ImmutableSize2i.EMPTY);
   }

   public List<SlotDisplay> getIngredients(RecipeHolder<CraftingRecipe> recipeHolder) {
      ErrorUtil.checkNotNull(recipeHolder, "recipeHolder");
      return this.extendableHelper.getOptionalRecipeExtension(recipeHolder).map(extension -> extension.getIngredients(recipeHolder)).orElse(List.of());
   }

   private record CraftingExtensionRecipeWidget(
      ICraftingCategoryExtension<CraftingRecipe> recipeExtension, RecipeHolder<CraftingRecipe> recipeHolder, int recipeWidth, int recipeHeight
   ) implements IRecipeWidget {
      @Override
      public ScreenPosition getPosition() {
         return new ScreenPosition(0, 0);
      }

      @Override
      public ScreenRectangle getScreenRectangle() {
         return new ScreenRectangle(0, 0, this.recipeWidth, this.recipeHeight);
      }

      @Override
      public void drawWidget(GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
         this.recipeExtension.drawInfo(this.recipeHolder, this.recipeWidth, this.recipeHeight, guiGraphics, mouseX, mouseY);
      }
   }
}
