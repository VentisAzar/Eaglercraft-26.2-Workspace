package mezz.jei.gui.overlay.elements;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.helpers.IModIdHelper;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiKeyMapping;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.common.Internal;
import mezz.jei.common.config.BookmarkTooltipFeature;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.gui.IngredientsTooltipComponent;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
import mezz.jei.common.transfer.RecipeTransferService;
import mezz.jei.common.util.SafeIngredientUtil;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.bookmarks.RecipeBookmark;
import mezz.jei.gui.overlay.bookmarks.PreviewTooltipComponent;
import mezz.jei.gui.overlay.ingredients.IngredientGridTooltipHelper;
import mezz.jei.gui.recipes.RecipeCategoryIconUtil;
import mezz.jei.gui.util.FocusUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

public class RecipeBookmarkElement<R, I> implements IElement<I> {
   private final RecipeBookmark<R, I> recipeBookmark;
   private final IClientConfig clientConfig;
   private final RecipeTransferService recipeTransferService;
   private @Nullable PreviewTooltipComponent<R> previewTooltipComponent;
   private @Nullable IngredientsTooltipComponent ingredientsTooltipComponent;
   private @Nullable Optional<IRecipeLayoutDrawable<R>> cachedLayoutDrawable;

   public RecipeBookmarkElement(RecipeBookmark<R, I> recipeBookmark, RecipeTransferService recipeTransferService) {
      this.recipeBookmark = recipeBookmark;
      this.recipeTransferService = recipeTransferService;
      this.clientConfig = Internal.getClientConfigs().getClientConfig();
   }

   @Override
   public ITypedIngredient<I> getTypedIngredient() {
      return this.recipeBookmark.getDisplayIngredient();
   }

   @Override
   public Optional<IBookmark> getBookmark() {
      return Optional.of(this.recipeBookmark);
   }

   @Override
   public IDrawable createRenderOverlay() {
      IRecipeCategory<R> recipeCategory = this.recipeBookmark.getRecipeCategory();
      return new RecipeBookmarkElement.RecipeBookmarkIcon(recipeCategory);
   }

   @Override
   public Optional<InputAction> prepareAction(UserInput input, IInternalKeyMappings keyBindings) {
      boolean transferOnce = input.is(keyBindings.getTransferRecipeBookmark());
      boolean transferMax = input.is(keyBindings.getMaxTransferRecipeBookmark());
      if (transferOnce || transferMax) {
         Minecraft minecraft = Minecraft.getInstance();
         Screen screen = minecraft.gui.screen();
         Player player = minecraft.player;
         if (player != null && screen instanceof AbstractContainerScreen<?> containerScreen) {
            IRecipeLayoutDrawable<R> recipeLayout = this.getRecipeLayoutDrawable().orElse(null);
            if (recipeLayout == null) {
               return Optional.empty();
            }

            IRecipeTransferError error = this.recipeTransferService.getTransferRecipeError(containerScreen, recipeLayout, player).orElse(null);
            if (error == null || error.getType().allowsTransfer) {
               return Optional.of(InputAction.run(() -> this.recipeTransferService.transferRecipe(containerScreen, recipeLayout, player, transferMax)));
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public void show(IRecipesGui recipesGui, FocusUtil focusUtil, List<RecipeIngredientRole> roles) {
      IRecipeCategory<R> recipeCategory = this.recipeBookmark.getRecipeCategory();
      R recipe = this.recipeBookmark.getRecipe();
      ITypedIngredient<?> ingredient = this.getTypedIngredient();
      List<IFocus<?>> focuses = focusUtil.createFocuses(ingredient, List.of(RecipeIngredientRole.OUTPUT));
      recipesGui.showRecipes(recipeCategory, List.of(recipe), focuses);
   }

   @Override
   public void getTooltip(
      JeiTooltip tooltip, IngredientGridTooltipHelper tooltipHelper, IIngredientRenderer<I> ingredientRenderer, IIngredientHelper<I> ingredientHelper
   ) {
      this.getTooltip(tooltip, ingredientRenderer, ingredientHelper, false);
   }

   public void getPinnedTooltip(JeiTooltip tooltip) {
      IJeiRuntime jeiRuntime = Internal.getJeiRuntime();
      IIngredientManager ingredientManager = jeiRuntime.getIngredientManager();
      ITypedIngredient<I> displayIngredient = this.recipeBookmark.getDisplayIngredient();
      IIngredientType<I> ingredientType = displayIngredient.getType();
      IIngredientRenderer<I> ingredientRenderer = ingredientManager.getIngredientRenderer(ingredientType);
      IIngredientHelper<I> ingredientHelper = ingredientManager.getIngredientHelper(ingredientType);
      this.getTooltip(tooltip, ingredientRenderer, ingredientHelper, true);
   }

   public Optional<PreviewTooltipComponent<R>> getInteractivePreview() {
      IJeiKeyMappingInternal pauseRecipeCycling = Internal.getKeyMappings().getPauseRecipeCycling();
      if (!pauseRecipeCycling.isUnbound() && this.getBookmarkTooltipFeatures().contains(BookmarkTooltipFeature.PREVIEW)) {
         PreviewTooltipComponent<R> component = this.previewTooltipComponent;
         if (component == null) {
            component = this.createPreviewTooltipComponent();
            if (component == null) {
               return Optional.empty();
            }

            this.previewTooltipComponent = component;
         }

         return Optional.of(component);
      } else {
         return Optional.empty();
      }
   }

   private void getTooltip(JeiTooltip tooltip, IIngredientRenderer<I> ingredientRenderer, IIngredientHelper<I> ingredientHelper, boolean pinned) {
      ITypedIngredient<I> displayIngredient = this.recipeBookmark.getDisplayIngredient();
      R recipe = this.recipeBookmark.getRecipe();
      IRecipeCategory<R> recipeCategory = this.recipeBookmark.getRecipeCategory();
      JeiTooltip bookmarkTooltip = new JeiTooltip();
      boolean previewAdded = this.addBookmarkTooltipFeaturesIfEnabled(bookmarkTooltip, pinned);
      if (this.recipeBookmark.isDisplayIsOutput()) {
         IJeiRuntime jeiRuntime = Internal.getJeiRuntime();
         IIngredientManager ingredientManager = jeiRuntime.getIngredientManager();
         IModIdHelper modIdHelper = jeiRuntime.getJeiHelpers().getModIdHelper();
         boolean recipeByAdded = false;
         Identifier recipeName = recipeCategory.getIdentifier(recipe);
         if (recipeName != null) {
            String recipeModId = recipeName.getNamespace();
            Identifier ingredientId = ingredientHelper.getIdentifier(displayIngredient.getIngredient());
            String ingredientModId = ingredientId.getNamespace();
            if (!recipeModId.equals(ingredientModId)) {
               Component modName = modIdHelper.getFormattedModNameComponentForModId(recipeModId);
               MutableComponent recipeBy = Component.translatable("jei.tooltip.recipe.by", new Object[]{modName});
               tooltip.add(recipeBy.withStyle(ChatFormatting.GRAY));
               recipeByAdded = true;
            }
         }

         if (recipeByAdded) {
            tooltip.add(Component.empty());
         }

         SafeIngredientUtil.getRichTooltip(tooltip, ingredientManager, ingredientRenderer, displayIngredient);
      }

      if (previewAdded && !pinned) {
         IJeiKeyMappingInternal pauseRecipeCycling = Internal.getKeyMappings().getPauseRecipeCycling();
         if (!pauseRecipeCycling.isUnbound()) {
            bookmarkTooltip.addKeyUsageComponent("jei.tooltip.bookmarks.preview.pin.usage", pauseRecipeCycling);
         }
      }

      if (pinned) {
         tooltip.addAll(bookmarkTooltip);
      } else {
         tooltip.addIngredientTooltipFooter(bookmarkTooltip);
      }
   }

   private boolean addBookmarkTooltipFeaturesIfEnabled(JeiTooltip tooltip, boolean pinned) {
      JeiTooltip transferComponents = new JeiTooltip();
      if (!pinned) {
         transferComponents.addAll(this.createTransferComponents());
      }

      List<BookmarkTooltipFeature> bookmarkTooltipFeatures = this.getBookmarkTooltipFeatures();
      if (bookmarkTooltipFeatures.isEmpty() && transferComponents.isEmpty()) {
         return false;
      }

      if (!pinned && (Boolean)this.clientConfig.holdShiftToShowBookmarkTooltipFeaturesEnabled().get()) {
         IJeiKeyMappingInternal pauseRecipeCycling = Internal.getKeyMappings().getPauseRecipeCycling();
         if (pauseRecipeCycling.isUnbound()) {
            return false;
         }

         if (!pauseRecipeCycling.isDown()) {
            tooltip.addKeyUsageComponent("jei.tooltip.bookmarks.tooltips.usage", pauseRecipeCycling);
            return false;
         }
      }

      boolean previewAdded = this.addBookmarkTooltipFeatures(tooltip, bookmarkTooltipFeatures);
      tooltip.addAll(transferComponents);
      return previewAdded;
   }

   private List<BookmarkTooltipFeature> getBookmarkTooltipFeatures() {
      List<BookmarkTooltipFeature> features = new ArrayList<>(2);
      if ((Boolean)this.clientConfig.bookmarkTooltipPreviewEnabled().get()) {
         features.add(BookmarkTooltipFeature.PREVIEW);
      }

      if ((Boolean)this.clientConfig.bookmarkTooltipIngredientsEnabled().get()) {
         features.add(BookmarkTooltipFeature.INGREDIENTS);
      }

      return List.copyOf(features);
   }

   private boolean addBookmarkTooltipFeatures(JeiTooltip tooltip, List<BookmarkTooltipFeature> features) {
      boolean previewAdded = false;

      for (BookmarkTooltipFeature feature : features) {
         boolean added = this.addBookmarkTooltipFeature(tooltip, feature);
         if (feature == BookmarkTooltipFeature.PREVIEW && added) {
            previewAdded = true;
         }

         if (!added) {
            break;
         }
      }

      return previewAdded;
   }

   private boolean addBookmarkTooltipFeature(JeiTooltip tooltip, BookmarkTooltipFeature feature) {
      return switch (feature) {
         case PREVIEW -> this.addPreviewTooltipComponent(tooltip);
         case INGREDIENTS -> this.addIngredientsTooltipComponent(tooltip);
      };
   }

   private boolean addPreviewTooltipComponent(JeiTooltip tooltip) {
      PreviewTooltipComponent<R> component = this.previewTooltipComponent;
      if (component == null) {
         component = this.createPreviewTooltipComponent();
         if (component == null) {
            return false;
         }

         this.previewTooltipComponent = component;
      }

      component.setStatic();
      tooltip.add(component);
      return true;
   }

   private @Nullable PreviewTooltipComponent<R> createPreviewTooltipComponent() {
      IRecipeLayoutDrawable<R> recipeLayout = this.getRecipeLayoutDrawable().orElse(null);
      return recipeLayout == null ? null : new PreviewTooltipComponent<>(recipeLayout, this.recipeTransferService);
   }

   private boolean addIngredientsTooltipComponent(JeiTooltip tooltip) {
      IngredientsTooltipComponent component = this.ingredientsTooltipComponent;
      if (component == null) {
         IRecipeLayoutDrawable<R> recipeLayout = this.getRecipeLayoutDrawable().orElse(null);
         if (recipeLayout == null) {
            return false;
         }

         component = new IngredientsTooltipComponent(recipeLayout);
         this.ingredientsTooltipComponent = component;
      }

      tooltip.add(component);
      return true;
   }

   private JeiTooltip createTransferComponents() {
      JeiTooltip results = new JeiTooltip();
      Minecraft minecraft = Minecraft.getInstance();
      Screen screen = minecraft.gui.screen();
      Player player = minecraft.player;
      if (player != null && screen instanceof AbstractContainerScreen<?> containerScreen) {
         IRecipeTransferError recipeTransferError = this.getRecipeLayoutDrawable()
            .flatMap(recipeLayout -> this.recipeTransferService.getTransferRecipeError(containerScreen, (IRecipeLayoutDrawable<?>)recipeLayout, player))
            .orElse(null);
         if (recipeTransferError == null || recipeTransferError.getType().allowsTransfer) {
            IInternalKeyMappings keyMappings = Internal.getKeyMappings();
            IJeiKeyMapping transferRecipeBookmark = keyMappings.getTransferRecipeBookmark();
            if (!transferRecipeBookmark.isUnbound()) {
               results.addKeyUsageComponent("jei.tooltip.bookmarks.tooltips.transfer.usage", transferRecipeBookmark);
            }

            IJeiKeyMapping maxTransferRecipeBookmark = keyMappings.getMaxTransferRecipeBookmark();
            if (!maxTransferRecipeBookmark.isUnbound()) {
               results.addKeyUsageComponent("jei.tooltip.bookmarks.tooltips.transfer.max.usage", maxTransferRecipeBookmark);
            }
         }
      }

      return results;
   }

   private Optional<IRecipeLayoutDrawable<R>> getRecipeLayoutDrawable() {
      if (this.cachedLayoutDrawable == null) {
         IJeiRuntime jeiRuntime = Internal.getJeiRuntime();
         IRecipeManager recipeManager = jeiRuntime.getRecipeManager();
         IFocusFactory focusFactory = jeiRuntime.getJeiHelpers().getFocusFactory();
         IScalableDrawable recipePreviewBackground = Internal.getTextures().getRecipePreviewBackground();
         this.cachedLayoutDrawable = recipeManager.createRecipeLayoutDrawable(
            this.recipeBookmark.getRecipeCategory(), this.recipeBookmark.getRecipe(), focusFactory.getEmptyFocusGroup(), recipePreviewBackground, 4
         );
      }

      return this.cachedLayoutDrawable;
   }

   @Override
   public boolean isVisible() {
      return this.recipeBookmark.isVisible();
   }

   @Override
   public void tick() {
      PreviewTooltipComponent<R> component = this.previewTooltipComponent;
      if (component != null) {
         component.tick();
      }
   }

   private static class RecipeBookmarkIcon implements IDrawable {
      private final IDrawable icon;

      public RecipeBookmarkIcon(IRecipeCategory<?> recipeCategory) {
         IJeiRuntime jeiRuntime = Internal.getJeiRuntime();
         IRecipeManager recipeManager = jeiRuntime.getRecipeManager();
         IJeiHelpers jeiHelpers = jeiRuntime.getJeiHelpers();
         IGuiHelper guiHelper = jeiHelpers.getGuiHelper();
         this.icon = RecipeCategoryIconUtil.create(recipeCategory, recipeManager, guiHelper);
      }

      @Override
      public int getWidth() {
         return 16;
      }

      @Override
      public int getHeight() {
         return 16;
      }

      @Override
      public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
         Matrix3x2fStack poseStack = guiGraphics.pose();
         poseStack.pushMatrix();
         poseStack.translate(8 + xOffset, 8 + yOffset);
         poseStack.scale(0.5F, 0.5F);
         this.icon.draw(guiGraphics);
         poseStack.popMatrix();
      }
   }
}
