package mezz.jei.library.ingredients;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.common.ingredients.TypedIngredient;
import mezz.jei.common.ingredients.TypedIngredientUtil;
import mezz.jei.common.ingredients.itemStacks.TypedItemStack;
import mezz.jei.common.platform.IPlatformFluidHelperInternal;
import mezz.jei.common.platform.Services;
import mezz.jei.common.util.ErrorUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

public class SimpleIngredientAcceptor implements IIngredientAcceptor<SimpleIngredientAcceptor> {
   private final IIngredientManagerInternal ingredientManager;
   private final ContextMap contextMap;
   private final RecipeIngredientRole role;
   private final List<SlotIngredient<?>> ingredients = new ArrayList<>();

   public SimpleIngredientAcceptor(IIngredientManagerInternal ingredientManager, ContextMap contextMap, RecipeIngredientRole role) {
      this.ingredientManager = ingredientManager;
      this.contextMap = contextMap;
      this.role = role;
   }

   @Override
   public ContextMap getContextMap() {
      return this.contextMap;
   }

   public SimpleIngredientAcceptor add(ItemLike itemLike) {
      Preconditions.checkNotNull(itemLike, "itemLike");
      ITypedIngredient<ItemStack> ingredient = TypedItemStack.create(itemLike);
      this.ingredients.add(new SlotIngredient<>(ingredient));
      return this;
   }

   public SimpleIngredientAcceptor add(ItemStackTemplate itemStackTemplate) {
      Preconditions.checkNotNull(itemStackTemplate, "itemStackTemplate");
      ITypedIngredient<ItemStack> ingredient = TypedItemStack.create(itemStackTemplate);
      this.ingredients.add(new SlotIngredient<>(ingredient));
      return this;
   }

   public SimpleIngredientAcceptor addIngredientsUnsafe(List<?> ingredients) {
      Preconditions.checkNotNull(ingredients, "ingredients");

      for (Object ingredient : ingredients) {
         ITypedIngredient<?> typedIngredient = TypedIngredient.createAndFilterInvalid(this.ingredientManager, ingredient, false);
         if (typedIngredient != null) {
            this.ingredients.add(new SlotIngredient<>(typedIngredient));
         }
      }

      return this;
   }

   public <T> SimpleIngredientAcceptor addIngredients(IIngredientType<T> ingredientType, List<T> ingredients) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      Preconditions.checkNotNull(ingredients, "ingredients");

      for (ITypedIngredient<T> typedIngredientOptional : TypedIngredient.createAndFilterInvalidList(this.ingredientManager, ingredientType, ingredients, false)) {
         if (typedIngredientOptional != null) {
            this.ingredients.add(new SlotIngredient<>(typedIngredientOptional));
         }
      }

      return this;
   }

   public SimpleIngredientAcceptor add(SlotDisplay slotDisplay) {
      ErrorUtil.checkNotNull(slotDisplay, "slotDisplay");
      this.ingredientManager.resolveSlotDisplay(this.contextMap, this.role, slotDisplay).forEach(this.ingredients::add);
      return this;
   }

   public <I> SimpleIngredientAcceptor add(IIngredientType<I> ingredientType, SlotDisplay slotDisplay) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(slotDisplay, "slotDisplay");
      this.ingredientManager.resolveSlotDisplay(ingredientType, this.contextMap, this.role, slotDisplay).forEach(this.ingredients::add);
      return this;
   }

   public SimpleIngredientAcceptor add(ItemStack itemStack) {
      ErrorUtil.checkNotNull(itemStack, "itemStack");
      this.addIngredientInternal(VanillaTypes.ITEM_STACK, itemStack);
      return this;
   }

   public <T> SimpleIngredientAcceptor add(IIngredientType<T> ingredientType, T ingredient) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(ingredient, "ingredient");
      this.addIngredientInternal(ingredientType, ingredient);
      return this;
   }

   public <I> SimpleIngredientAcceptor add(ITypedIngredient<I> typedIngredient) {
      ErrorUtil.checkNotNull(typedIngredient, "typedIngredient");
      ITypedIngredient<I> checkedIngredient = TypedIngredientUtil.checkAndValidateTypedIngredientFromApi(this.ingredientManager, typedIngredient);
      if (checkedIngredient != null) {
         this.ingredients.add(new SlotIngredient<>(checkedIngredient));
      }

      return this;
   }

   public SimpleIngredientAcceptor add(Fluid fluid) {
      IPlatformFluidHelperInternal<?> fluidHelper = Services.PLATFORM.getFluidHelper();
      return this.addFluidInternal(fluidHelper, fluid.builtInRegistryHolder(), fluidHelper.bucketVolume(), DataComponentPatch.EMPTY);
   }

   public SimpleIngredientAcceptor add(Fluid fluid, long amount) {
      IPlatformFluidHelperInternal<?> fluidHelper = Services.PLATFORM.getFluidHelper();
      return this.addFluidInternal(fluidHelper, fluid.builtInRegistryHolder(), amount, DataComponentPatch.EMPTY);
   }

   public SimpleIngredientAcceptor add(Fluid fluid, long amount, DataComponentPatch component) {
      IPlatformFluidHelperInternal<?> fluidHelper = Services.PLATFORM.getFluidHelper();
      return this.addFluidInternal(fluidHelper, fluid.builtInRegistryHolder(), amount, component);
   }

   public SimpleIngredientAcceptor add(Ingredient ingredient) {
      ErrorUtil.checkNotNull(ingredient, "ingredient");
      return this.add(ingredient.display());
   }

   public <I> SimpleIngredientAcceptor add(IIngredientType<I> ingredientType, Ingredient ingredient) {
      ErrorUtil.checkNotNull(ingredient, "ingredient");
      return this.add(ingredientType, ingredient.display());
   }

   private <T> SimpleIngredientAcceptor addFluidInternal(
      IPlatformFluidHelperInternal<T> fluidHelper, Holder<Fluid> fluidHolder, long amount, DataComponentPatch component
   ) {
      T fluidStack = fluidHelper.create(fluidHolder, amount, component);
      IIngredientTypeWithSubtypes<Fluid, T> fluidIngredientType = fluidHelper.getFluidIngredientType();
      this.addIngredientInternal(fluidIngredientType, fluidStack);
      return this;
   }

   public SimpleIngredientAcceptor addTypedIngredients(List<ITypedIngredient<?>> ingredients) {
      ErrorUtil.checkNotNull(ingredients, "ingredients");

      for (ITypedIngredient<?> typedIngredient : ingredients) {
         this.add(typedIngredient);
      }

      return this;
   }

   public SimpleIngredientAcceptor addOptionalTypedIngredients(List<Optional<ITypedIngredient<?>>> ingredients) {
      ErrorUtil.checkNotNull(ingredients, "ingredients");

      for (Optional<ITypedIngredient<?>> optionalTypedIngredient : ingredients) {
         if (optionalTypedIngredient.isPresent()) {
            this.add(optionalTypedIngredient.get());
         }
      }

      return this;
   }

   public SimpleIngredientAcceptor addItemStacks(List<ItemStack> itemStacks) {
      return this.addIngredients(VanillaTypes.ITEM_STACK, itemStacks);
   }

   private <T> void addIngredientInternal(IIngredientType<T> ingredientType, @Nullable T ingredient) {
      if (ingredient != null) {
         ITypedIngredient<T> typedIngredient = TypedIngredient.createAndFilterInvalid(this.ingredientManager, ingredientType, ingredient, false);
         if (typedIngredient != null) {
            this.ingredients.add(new SlotIngredient<>(typedIngredient));
         }
      }
   }

   public @UnmodifiableView List<SlotIngredient<?>> getAllSlotIngredients() {
      return Collections.unmodifiableList(this.ingredients);
   }
}
