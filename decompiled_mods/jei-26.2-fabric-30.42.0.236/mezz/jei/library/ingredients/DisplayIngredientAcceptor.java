package mezz.jei.library.ingredients;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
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

public class DisplayIngredientAcceptor implements IIngredientAcceptor<DisplayIngredientAcceptor> {
   private final IIngredientManagerInternal ingredientManager;
   private final ContextMap contextMap;
   private final RecipeIngredientRole role;
   private final Runnable onChange;
   private final List<@Nullable SlotIngredient<?>> ingredients = new ArrayList<>();

   public DisplayIngredientAcceptor(IIngredientManagerInternal ingredientManager, ContextMap contextMap, RecipeIngredientRole role) {
      this(ingredientManager, contextMap, role, () -> {});
   }

   public DisplayIngredientAcceptor(IIngredientManagerInternal ingredientManager, ContextMap contextMap, RecipeIngredientRole role, Runnable onChange) {
      this.ingredientManager = ingredientManager;
      this.contextMap = contextMap;
      this.role = role;
      this.onChange = onChange;
   }

   @Override
   public ContextMap getContextMap() {
      return this.contextMap;
   }

   public DisplayIngredientAcceptor addIngredientsUnsafe(List<?> ingredients) {
      Preconditions.checkNotNull(ingredients, "ingredients");

      for (Object ingredient : ingredients) {
         ITypedIngredient<?> typedIngredient = TypedIngredient.createAndFilterInvalid(this.ingredientManager, ingredient, false);
         if (ingredient == null || typedIngredient != null) {
            this.addSlotIngredient(createSlotIngredient(typedIngredient));
         }
      }

      return this;
   }

   public DisplayIngredientAcceptor add(SlotDisplay slotDisplay) {
      Preconditions.checkNotNull(slotDisplay, "slotDisplay");
      this.ingredientManager.resolveSlotDisplay(this.contextMap, this.role, slotDisplay).forEach(this::addSlotIngredient);
      return this;
   }

   public <I> DisplayIngredientAcceptor add(IIngredientType<I> ingredientType, SlotDisplay slotDisplay) {
      Preconditions.checkNotNull(ingredientType, "ingredientType");
      Preconditions.checkNotNull(slotDisplay, "slotDisplay");
      this.ingredientManager.resolveSlotDisplay(ingredientType, this.contextMap, this.role, slotDisplay).forEach(this::addSlotIngredient);
      return this;
   }

   public DisplayIngredientAcceptor add(ItemStack itemStack) {
      ErrorUtil.checkNotNull(itemStack, "itemStack");
      this.addIngredientInternal(VanillaTypes.ITEM_STACK, itemStack);
      return this;
   }

   public DisplayIngredientAcceptor addItemStacks(List<ItemStack> itemStacks) {
      return this.addIngredients(VanillaTypes.ITEM_STACK, itemStacks);
   }

   public <T> DisplayIngredientAcceptor addIngredients(IIngredientType<T> ingredientType, List<T> ingredients) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      Preconditions.checkNotNull(ingredients, "ingredients");
      List<ITypedIngredient<T>> typedIngredients = TypedIngredient.createAndFilterInvalidList(this.ingredientManager, ingredientType, ingredients, false);

      for (int i = 0; i < typedIngredients.size(); i++) {
         T ingredient = ingredients.get(i);
         ITypedIngredient<T> typedIngredient = typedIngredients.get(i);
         if (ingredient == null || typedIngredient != null) {
            this.addSlotIngredient(createSlotIngredient(typedIngredient));
         }
      }

      return this;
   }

   public DisplayIngredientAcceptor add(Ingredient ingredient) {
      Preconditions.checkNotNull(ingredient, "ingredient");
      return this.add(ingredient.display());
   }

   public <I> DisplayIngredientAcceptor add(IIngredientType<I> ingredientType, Ingredient ingredient) {
      Preconditions.checkNotNull(ingredient, "ingredient");
      return this.add(ingredientType, ingredient.display());
   }

   public <T> DisplayIngredientAcceptor add(IIngredientType<T> ingredientType, T ingredient) {
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(ingredient, "ingredient");
      this.addIngredientInternal(ingredientType, ingredient);
      return this;
   }

   public <I> DisplayIngredientAcceptor add(ITypedIngredient<I> typedIngredient) {
      ErrorUtil.checkNotNull(typedIngredient, "typedIngredient");
      ITypedIngredient<I> copy = TypedIngredientUtil.checkAndValidateTypedIngredientFromApi(this.ingredientManager, typedIngredient);
      this.addSlotIngredient(createSlotIngredient(copy));
      return this;
   }

   public DisplayIngredientAcceptor add(ItemLike itemLike) {
      Preconditions.checkNotNull(itemLike, "itemLike");
      ITypedIngredient<ItemStack> ingredient = TypedItemStack.create(itemLike);
      this.addSlotIngredient(new SlotIngredient<>(ingredient));
      return this;
   }

   public DisplayIngredientAcceptor add(ItemStackTemplate itemStackTemplate) {
      ErrorUtil.checkNotNull(itemStackTemplate, "itemStackTemplate");
      ITypedIngredient<ItemStack> ingredient = TypedItemStack.create(itemStackTemplate);
      this.addSlotIngredient(new SlotIngredient<>(ingredient));
      return this;
   }

   public DisplayIngredientAcceptor add(Fluid fluid) {
      IPlatformFluidHelperInternal<?> fluidHelper = Services.PLATFORM.getFluidHelper();
      return this.addFluidInternal(fluidHelper, fluid.builtInRegistryHolder(), fluidHelper.bucketVolume(), DataComponentPatch.EMPTY);
   }

   public DisplayIngredientAcceptor add(Fluid fluid, long amount) {
      IPlatformFluidHelperInternal<?> fluidHelper = Services.PLATFORM.getFluidHelper();
      return this.addFluidInternal(fluidHelper, fluid.builtInRegistryHolder(), amount, DataComponentPatch.EMPTY);
   }

   public DisplayIngredientAcceptor add(Fluid fluid, long amount, DataComponentPatch componentPatch) {
      IPlatformFluidHelperInternal<?> fluidHelper = Services.PLATFORM.getFluidHelper();
      return this.addFluidInternal(fluidHelper, fluid.builtInRegistryHolder(), amount, componentPatch);
   }

   private <T> DisplayIngredientAcceptor addFluidInternal(IPlatformFluidHelperInternal<T> fluidHelper, Holder<Fluid> fluid, long amount, DataComponentPatch tag) {
      T fluidStack = fluidHelper.create(fluid, amount, tag);
      IIngredientTypeWithSubtypes<Fluid, T> fluidIngredientType = fluidHelper.getFluidIngredientType();
      this.addIngredientInternal(fluidIngredientType, fluidStack);
      return this;
   }

   public DisplayIngredientAcceptor addTypedIngredients(List<ITypedIngredient<?>> ingredients) {
      ErrorUtil.checkNotNull(ingredients, "ingredients");

      for (ITypedIngredient<?> typedIngredient : ingredients) {
         this.add(typedIngredient);
      }

      return this;
   }

   public DisplayIngredientAcceptor addOptionalTypedIngredients(List<Optional<ITypedIngredient<?>>> ingredients) {
      ErrorUtil.checkNotNull(ingredients, "ingredients");

      for (Optional<ITypedIngredient<?>> o : ingredients) {
         if (o.isPresent()) {
            this.add(o.get());
         } else {
            this.addSlotIngredient(null);
         }
      }

      return this;
   }

   private <T> void addIngredientInternal(IIngredientType<T> ingredientType, @Nullable T ingredient) {
      ITypedIngredient<T> result = TypedIngredient.createAndFilterInvalid(this.ingredientManager, ingredientType, ingredient, false);
      this.addSlotIngredient(createSlotIngredient(result));
   }

   private void addSlotIngredient(@Nullable SlotIngredient<?> ingredient) {
      this.ingredients.add(ingredient);
      this.onChange.run();
   }

   public @UnmodifiableView List<? extends @Nullable ITypedIngredient<?>> getAllIngredients() {
      return this.ingredients.stream().map(DisplayIngredientAcceptor::getTypedIngredient).toList();
   }

   public @UnmodifiableView List<@Nullable SlotIngredient<?>> getAllSlotIngredients() {
      return Collections.unmodifiableList(this.ingredients);
   }

   public IntSet getMatches(IFocusGroup focusGroup, RecipeIngredientRole role) {
      return getMatches(this.getAllSlotIngredients(), focusGroup, role, this.ingredientManager);
   }

   static IntSet getMatches(
      List<? extends @Nullable SlotIngredient<?>> ingredients, IFocusGroup focusGroup, RecipeIngredientRole role, IIngredientManagerInternal ingredientManager
   ) {
      List<IFocus<?>> focuses = focusGroup.getFocuses(role).toList();
      IntSet results = new IntOpenHashSet();

      for (IFocus<?> focus : focuses) {
         boolean foundExactMatch = getMatches(ingredients, focus, UidContext.Ingredient, results, ingredientManager);
         if (!foundExactMatch) {
            getMatches(ingredients, focus, UidContext.Recipe, results, ingredientManager);
         }
      }

      return results;
   }

   private static <T> boolean getMatches(
      List<? extends @Nullable SlotIngredient<?>> ingredients,
      IFocus<T> focus,
      UidContext uidContext,
      IntSet results,
      IIngredientManagerInternal ingredientManager
   ) {
      if (ingredients.isEmpty()) {
         return false;
      }

      ITypedIngredient<T> focusValue = focus.getTypedValue();
      IIngredientType<T> ingredientType = focusValue.getType();
      IIngredientHelper<T> ingredientHelper = ingredientManager.getIngredientHelper(ingredientType);
      Object focusUid = ingredientHelper.getUid(focusValue, uidContext);
      boolean foundMatch = false;

      for (int i = 0; i < ingredients.size(); i++) {
         SlotIngredient<?> slotIngredient = (SlotIngredient<?>)ingredients.get(i);
         if (slotIngredient != null) {
            ITypedIngredient<?> typedIngredient = slotIngredient.typedIngredient();
            ITypedIngredient<T> ingredient = typedIngredient.cast(ingredientType);
            if (ingredient != null) {
               Object uniqueId = ingredientHelper.getUid(ingredient, uidContext);
               if (focusUid.equals(uniqueId) || uidContext == UidContext.Recipe && matchesAllSubtypes(focusValue, ingredient, ingredientHelper, slotIngredient)
                  )
                {
                  results.add(i);
                  foundMatch = true;
               }
            }
         }
      }

      return foundMatch;
   }

   private static <T> boolean matchesAllSubtypes(
      ITypedIngredient<T> focus, ITypedIngredient<T> ingredient, IIngredientHelper<T> ingredientHelper, SlotIngredient<?> slotIngredient
   ) {
      SlotDisplayData<?> slotDisplayData = slotIngredient.slotDisplayData();
      if (slotDisplayData != null && slotDisplayData.info().matchesAllSubtypes()) {
         Object focusGroupingUid = ingredientHelper.getGroupingUid(focus);
         Object ingredientGroupingUid = ingredientHelper.getGroupingUid(ingredient);
         return focusGroupingUid.equals(ingredientGroupingUid);
      } else {
         return false;
      }
   }

   private static <T> @Nullable SlotIngredient<T> createSlotIngredient(@Nullable ITypedIngredient<T> typedIngredient) {
      return typedIngredient == null ? null : new SlotIngredient<>(typedIngredient);
   }

   private static @Nullable ITypedIngredient<?> getTypedIngredient(@Nullable SlotIngredient<?> slotIngredient) {
      return slotIngredient == null ? null : slotIngredient.typedIngredient();
   }
}
