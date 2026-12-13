package mezz.jei.library.gui.recipes.supplier.builder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import mezz.jei.library.ingredients.RecipeIngredientSupplier;
import mezz.jei.library.ingredients.SlotIngredient;
import net.minecraft.util.context.ContextMap;

public class IngredientSupplierBuilder implements IRecipeLayoutBuilder {
   private final IIngredientManagerInternal ingredientManager;
   private final ContextMap contextMap;
   private final Map<RecipeIngredientRole, List<IngredientSlotBuilder>> ingredientSlotBuilders;
   private final List<List<IngredientSlotBuilder>> focusLinkedSlots = new ArrayList<>();

   public IngredientSupplierBuilder(IIngredientManagerInternal ingredientManager, ContextMap contextMap) {
      this.ingredientManager = ingredientManager;
      this.contextMap = contextMap;
      this.ingredientSlotBuilders = new EnumMap<>(RecipeIngredientRole.class);
   }

   @Override
   public IRecipeSlotBuilder addSlot(RecipeIngredientRole role, int x, int y) {
      return this.addSlot(role);
   }

   @Override
   public IRecipeSlotBuilder addSlot(RecipeIngredientRole role) {
      IngredientSlotBuilder slot = new IngredientSlotBuilder(this.ingredientManager, this.contextMap, role);
      this.ingredientSlotBuilders.computeIfAbsent(role, key -> new ArrayList<>()).add(slot);
      return slot;
   }

   @Override
   public IIngredientAcceptor<?> addInvisibleIngredients(RecipeIngredientRole role) {
      return this.addSlot(role);
   }

   @Override
   public void moveRecipeTransferButton(int posX, int posY) {
   }

   @Override
   public void setShapeless() {
   }

   @Override
   public void setShapeless(int posX, int posY) {
   }

   @Override
   public void createFocusLink(IIngredientAcceptor<?>... slots) {
      this.createFocusLink(List.of(slots));
   }

   @Override
   public void createFocusLink(Collection<? extends IIngredientAcceptor<?>> slots) {
      List<IngredientSlotBuilder> builders = new ArrayList<>(slots.size());

      for (IIngredientAcceptor<?> slot : slots) {
         IngredientSlotBuilder builder = (IngredientSlotBuilder)slot;
         builders.add(builder);
      }

      long ingredientCounts = builders.stream().map(IngredientSlotBuilder::getAllSlotIngredients).mapToInt(Collection::size).distinct().count();
      if (ingredientCounts > 1L) {
         throw new IllegalArgumentException("All slots must have the same number of ingredients in order to create a focus link.");
      }

      this.focusLinkedSlots.add(builders);
   }

   public RecipeIngredientSupplier buildIngredientSupplier() {
      Map<RecipeIngredientRole, List<SlotIngredient<?>>> ingredientsByRole = new EnumMap<>(RecipeIngredientRole.class);
      this.ingredientSlotBuilders
         .forEach(
            (role, builders) -> ingredientsByRole.put(
               role, builders.stream().flatMap(builder -> builder.getAllSlotIngredients().stream()).filter(Objects::nonNull).toList()
            )
         );
      List<RecipeIngredientSupplier.FocusLink> focusLinks = this.focusLinkedSlots
         .stream()
         .map(
            linkedSlots -> linkedSlots.stream().map(slot -> new RecipeIngredientSupplier.FocusLink.Slot(slot.getRole(), slot.getAllSlotIngredients())).toList()
         )
         .map(RecipeIngredientSupplier.FocusLink::new)
         .toList();
      return new RecipeIngredientSupplier(ingredientsByRole, focusLinks);
   }
}
