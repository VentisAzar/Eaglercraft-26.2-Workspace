package mezz.jei.library.gui.recipes.layout.builder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.IRecipeCategoryDecorator;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IIngredientVisibility;
import mezz.jei.common.Internal;
import mezz.jei.common.util.ImmutablePoint2i;
import mezz.jei.common.util.Pair;
import mezz.jei.library.gui.ingredients.CycleTicker;
import mezz.jei.library.gui.ingredients.RecipeSlot;
import mezz.jei.library.gui.recipes.IngredientsTooltipCallback;
import mezz.jei.library.gui.recipes.OutputSlotTooltipCallback;
import mezz.jei.library.gui.recipes.RecipeLayout;
import mezz.jei.library.gui.recipes.ShapelessIcon;
import mezz.jei.library.ingredients.DisplayIngredientAcceptor;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import mezz.jei.library.ingredients.RecipeIngredientSupplier;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import org.jspecify.annotations.Nullable;

public class RecipeLayoutBuilder<T> implements IRecipeLayoutBuilder {
   private final List<RecipeSlotBuilder> visibleSlots = new ArrayList<>();
   private final List<List<RecipeSlotBuilder>> focusLinkedSlots = new ArrayList<>();
   private final IIngredientManagerInternal ingredientManager;
   private final ContextMap contextMap;
   private final IRecipeCategory<T> recipeCategory;
   private final T recipe;
   private boolean shapeless = false;
   private int shapelessX = -1;
   private int shapelessY = -1;
   private int recipeTransferX = -1;
   private int recipeTransferY = -1;
   private int nextSlotIndex = 0;

   public RecipeLayoutBuilder(IRecipeCategory<T> recipeCategory, T recipe, IIngredientManagerInternal ingredientManager, ContextMap contextMap) {
      this.recipeCategory = recipeCategory;
      this.recipe = recipe;
      this.ingredientManager = ingredientManager;
      this.contextMap = contextMap;
   }

   @Override
   public IRecipeSlotBuilder addSlot(RecipeIngredientRole role) {
      RecipeSlotBuilder slot = new RecipeSlotBuilder(this.ingredientManager, this.contextMap, this.nextSlotIndex++, role);
      if (role == RecipeIngredientRole.OUTPUT) {
         this.addOutputSlotTooltipCallback(slot);
      }

      this.visibleSlots.add(slot);
      return slot;
   }

   private void addOutputSlotTooltipCallback(RecipeSlotBuilder slot) {
      Identifier recipeId = this.recipeCategory.getIdentifier(this.recipe);
      List<Identifier> sourceRecipeIds = this.recipeCategory.getSourceRecipeIds(this.recipe);
      if (recipeId != null || !sourceRecipeIds.isEmpty()) {
         IRecipeType<T> recipeType = this.recipeCategory.getRecipeType();
         OutputSlotTooltipCallback callback = new OutputSlotTooltipCallback(recipeId, sourceRecipeIds, recipeType);
         slot.addRichTooltipCallback(callback);
      }
   }

   @Override
   public IIngredientAcceptor<?> addInvisibleIngredients(RecipeIngredientRole role) {
      return new RecipeSlotBuilder(this.ingredientManager, this.contextMap, this.nextSlotIndex++, role);
   }

   @Override
   public void moveRecipeTransferButton(int posX, int posY) {
      this.recipeTransferX = posX;
      this.recipeTransferY = posY;
   }

   @Override
   public void setShapeless() {
      this.shapeless = true;
   }

   @Override
   public void setShapeless(int posX, int posY) {
      this.shapeless = true;
      this.shapelessX = posX;
      this.shapelessY = posY;
   }

   @Override
   public void createFocusLink(IIngredientAcceptor<?>... slots) {
      this.createFocusLink(List.of(slots));
   }

   @Override
   public void createFocusLink(Collection<? extends IIngredientAcceptor<?>> slots) {
      List<RecipeSlotBuilder> builders = new ArrayList<>();
      int count = -1;

      for (IIngredientAcceptor<?> slot : slots) {
         RecipeSlotBuilder builder = (RecipeSlotBuilder)slot;
         builders.add(builder);
         DisplayIngredientAcceptor displayIngredientAcceptor = builder.getIngredientAcceptor();
         int ingredientCount = displayIngredientAcceptor.getAllIngredients().size();
         if (count == -1) {
            count = ingredientCount;
         } else if (count != ingredientCount) {
            IntSummaryStatistics stats = slots.stream()
               .map(RecipeSlotBuilder.class::cast)
               .map(RecipeSlotBuilder::getIngredientAcceptor)
               .map(DisplayIngredientAcceptor::getAllIngredients)
               .mapToInt(Collection::size)
               .summaryStatistics();
            throw new IllegalArgumentException(
               "All slots must have the same number of ingredients in order to create a focus link. " + String.format("slot stats: %s", stats)
            );
         }
      }

      this.focusLinkedSlots.add(builders);
   }

   public Optional<RecipeLayout<T>> buildRecipeLayout(
      IFocusGroup focuses, Collection<IRecipeCategoryDecorator<T>> decorators, IScalableDrawable recipeBackground, int recipeBorderPadding
   ) {
      ShapelessIcon shapelessIcon = this.createShapelessIcon(this.recipeCategory);
      ImmutablePoint2i recipeTransferButtonPosition = this.getRecipeTransferButtonPosition(this.recipeCategory, recipeBorderPadding);
      List<Pair<Integer, RecipeSlot>> slots = new ArrayList<>();
      CycleTicker cycleTicker = CycleTicker.createWithRandomOffset();
      IIngredientVisibility ingredientVisibility = Internal.getJeiRuntime().getJeiHelpers().getIngredientVisibility();
      Set<RecipeSlotBuilder> focusLinkedSlots = new HashSet<>();

      class LayoutSupplier implements Supplier<IRecipeLayoutDrawable<?>> {
         private @Nullable IRecipeLayoutDrawable<?> drawable;

         public @Nullable IRecipeLayoutDrawable<?> get() {
            return this.drawable;
         }
      }

      for (List<RecipeSlotBuilder> linkedSlots : this.focusLinkedSlots) {
         RecipeIngredientSupplier.FocusLink focusLink = new RecipeIngredientSupplier.FocusLink(
            linkedSlots.stream()
               .map(slot -> new RecipeIngredientSupplier.FocusLink.Slot(slot.getRole(), slot.getIngredientAcceptor().getAllSlotIngredients()))
               .toList()
         );
         Set<Integer> linkedIndexes = focusLink.getVisibleIngredientIndexes(
            focuses, this.ingredientManager, ingredient -> ingredientVisibility.isIngredientVisible(ingredient, UidContext.Recipe)
         );
         if (linkedIndexes == null) {
            return Optional.empty();
         }

         for (RecipeSlotBuilder slotBuilder : linkedSlots) {
            if (this.visibleSlots.contains(slotBuilder)) {
               Pair<Integer, RecipeSlot> slotDrawable = slotBuilder.build(linkedIndexes, focuses, cycleTicker);
               slots.add(slotDrawable);
            }
         }

         focusLinkedSlots.addAll(linkedSlots);
      }

      LayoutSupplier layoutSupplier = new LayoutSupplier();

      for (RecipeSlotBuilder slotBuilder : this.visibleSlots) {
         if (!focusLinkedSlots.contains(slotBuilder)) {
            if (slotBuilder.getRole() == RecipeIngredientRole.OUTPUT) {
               slotBuilder.addRichTooltipCallback(new IngredientsTooltipCallback(layoutSupplier));
            }

            Pair<Integer, RecipeSlot> slotDrawable = slotBuilder.build(focuses, cycleTicker);
            slots.add(slotDrawable);
         }
      }

      RecipeLayout<T> recipeLayout = new RecipeLayout<>(
         this.recipeCategory,
         decorators,
         this.recipe,
         recipeBackground,
         recipeBorderPadding,
         shapelessIcon,
         recipeTransferButtonPosition,
         sortSlots(slots),
         cycleTicker,
         focuses
      );
      layoutSupplier.drawable = recipeLayout;
      return Optional.of(recipeLayout);
   }

   private static List<RecipeSlot> sortSlots(List<Pair<Integer, RecipeSlot>> indexedSlots) {
      return indexedSlots.stream().sorted(Comparator.comparingInt(Pair::first)).map(Pair::second).toList();
   }

   private @Nullable ShapelessIcon createShapelessIcon(IRecipeCategory<?> recipeCategory) {
      if (!this.shapeless) {
         return null;
      }

      IDrawable icon = Internal.getTextures().getShapelessIcon();
      int x;
      int y;
      if (this.shapelessX >= 0 && this.shapelessY >= 0) {
         x = this.shapelessX;
         y = this.shapelessY;
      } else {
         x = recipeCategory.getWidth() - icon.getWidth();
         y = 0;
      }

      return new ShapelessIcon(icon, x, y);
   }

   private ImmutablePoint2i getRecipeTransferButtonPosition(IRecipeCategory<?> recipeCategory, int recipeBorderPadding) {
      return this.recipeTransferX >= 0 && this.recipeTransferY >= 0
         ? new ImmutablePoint2i(this.recipeTransferX, this.recipeTransferY)
         : new ImmutablePoint2i(recipeCategory.getWidth() + recipeBorderPadding + 2, recipeCategory.getHeight() + recipeBorderPadding - 13);
   }
}
