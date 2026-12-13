package mezz.jei.library.gui.ingredients;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientVisibility;
import mezz.jei.common.Internal;
import mezz.jei.library.focus.FocusGroup;
import mezz.jei.library.ingredients.DisplayIngredientAcceptor;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import mezz.jei.library.ingredients.SlotDisplayData;
import mezz.jei.library.ingredients.SlotDisplayIngredientExpander;
import mezz.jei.library.ingredients.SlotIngredient;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextMap;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public final class RecipeSlotIngredients {
   private static final int MAX_DISPLAYED_INGREDIENTS = 100;
   private final IIngredientManagerInternal ingredientManager;
   private final ContextMap contextMap;
   private final RecipeIngredientRole role;
   private final IFocusGroup focusGroup;
   private final @Unmodifiable List<@Nullable SlotIngredient<?>> sourceSlotIngredients;
   private final @Nullable @Unmodifiable List<@Nullable SlotIngredient<?>> focusedSlotIngredients;
   private @Nullable @Unmodifiable List<@Nullable ITypedIngredient<?>> allIngredients;
   private @Nullable @Unmodifiable List<@Nullable SlotIngredient<?>> displayIngredients;
   private @Nullable DisplayIngredientAcceptor displayOverrides;
   private final Runnable displayOverridesChangedListener;
   private @Nullable @Unmodifiable List<@Nullable SlotIngredient<?>> displayOverrideIngredients;

   public RecipeSlotIngredients(
      IIngredientManagerInternal ingredientManager,
      ContextMap contextMap,
      RecipeIngredientRole role,
      List<? extends @Nullable SlotIngredient<?>> allIngredients,
      @Nullable List<? extends @Nullable SlotIngredient<?>> focusedIngredients,
      IFocusGroup focusGroup,
      Runnable displayOverridesChangedListener
   ) {
      this.ingredientManager = ingredientManager;
      this.contextMap = contextMap;
      this.role = role;
      this.focusGroup = focusGroup;
      this.displayOverridesChangedListener = displayOverridesChangedListener;
      this.sourceSlotIngredients = Collections.unmodifiableList(new ArrayList<>(allIngredients));
      if (focusedIngredients == null) {
         this.focusedSlotIngredients = null;
      } else {
         this.focusedSlotIngredients = Collections.unmodifiableList(new ArrayList<>(focusedIngredients));
      }
   }

   public Stream<ITypedIngredient<?>> getAllIngredients() {
      return this.getAllIngredientsList().stream().filter(Objects::nonNull);
   }

   public Optional<TagKey<?>> getSingleDisplayGroupTagKey(Supplier<Optional<TagKey<?>>> fallback) {
      return getSingleDisplayGroupTagKey(this.sourceSlotIngredients, fallback);
   }

   public static Optional<TagKey<?>> getSingleDisplayGroupTagKey(
      List<? extends @Nullable SlotIngredient<?>> sourceSlotIngredients, Supplier<Optional<TagKey<?>>> fallback
   ) {
      List<SlotIngredient<?>> sourceIngredients = sourceSlotIngredients.stream().filter(Objects::nonNull).map(ingredient -> ingredient).toList();
      if (sourceIngredients.isEmpty()) {
         return Optional.empty();
      } else {
         SlotDisplayData<?> firstDisplayData = sourceIngredients.getFirst().slotDisplayData();
         boolean hasMultipleDisplayGroups = sourceIngredients.stream().anyMatch(ingredient -> ingredient.slotDisplayData() != firstDisplayData);
         if (hasMultipleDisplayGroups) {
            return Optional.empty();
         } else {
            return firstDisplayData == null ? fallback.get() : firstDisplayData.info().tagKeyOrElse(fallback);
         }
      }
   }

   public @Unmodifiable List<ITypedIngredient<?>> getAllIngredientsList() {
      if (this.allIngredients == null) {
         this.allIngredients = SlotDisplayIngredientExpander.streamForDisplay(this.ingredientManager, this.sourceSlotIngredients)
            .map(RecipeSlotIngredients::getTypedIngredient)
            .toList();
      }

      return this.allIngredients;
   }

   public boolean isEmpty() {
      return this.sourceSlotIngredients.isEmpty() || this.sourceSlotIngredients.stream().allMatch(Objects::isNull);
   }

   public Optional<SlotIngredient<?>> getDisplayedIngredient(ICycler cycler) {
      return cycler.getCycled(this.getDisplayIngredients());
   }

   public Optional<SlotIngredient<?>> getFirstDisplayedIngredient() {
      List<SlotIngredient<?>> displayIngredients = this.getDisplayIngredients();
      return displayIngredients.isEmpty() ? Optional.empty() : Optional.ofNullable(displayIngredients.getFirst());
   }

   public Stream<SlotIngredient<?>> getVisibleSlotIngredientsInDisplayGroup(SlotIngredient<?> displayed) {
      IIngredientVisibility ingredientVisibility = Internal.getJeiRuntime().getJeiHelpers().getIngredientVisibility();
      return this.getCandidateSlotIngredientsInDisplayGroup(displayed)
         .filter(ingredient -> ingredientVisibility.isIngredientVisible(ingredient.typedIngredient(), UidContext.Recipe));
   }

   public Stream<ITypedIngredient<?>> getCandidateIngredientsInDisplayGroup(SlotIngredient<?> displayed) {
      return this.getCandidateSlotIngredientsInDisplayGroup(displayed).map(SlotIngredient::typedIngredient);
   }

   private Stream<SlotIngredient<?>> getCandidateSlotIngredientsInDisplayGroup(SlotIngredient<?> displayed) {
      return SlotDisplayIngredientExpander.streamForDisplay(this.ingredientManager, this.getEffectiveDisplayGroupIngredients(displayed))
         .filter(Objects::nonNull);
   }

   public Optional<TagKey<?>> getDisplayGroupTagKey(SlotIngredient<?> displayed, Supplier<Optional<TagKey<?>>> fallback) {
      return getSingleDisplayGroupTagKey(this.getEffectiveDisplayGroupIngredients(displayed), fallback);
   }

   public Stream<SlotIngredient<?>> getVisibleSlotIngredients() {
      IIngredientVisibility ingredientVisibility = Internal.getJeiRuntime().getJeiHelpers().getIngredientVisibility();
      return getVisibleSlotIngredients(
         this.getCandidateSource(), this.ingredientManager, ingredient -> ingredientVisibility.isIngredientVisible(ingredient, UidContext.Recipe)
      );
   }

   private List<@Nullable SlotIngredient<?>> getCandidateSource() {
      return this.displayOverrides == null ? this.sourceSlotIngredients : this.displayOverrides.getAllSlotIngredients();
   }

   private List<SlotIngredient<?>> getEffectiveDisplayGroupIngredients(SlotIngredient<?> displayed) {
      if (this.displayOverrides != null && this.displayOverrides.getAllSlotIngredients().size() == 1) {
         Optional<SlotIngredient<?>> matchingSourceIngredient = this.findMatchingSourceIngredient(displayed.typedIngredient());
         if (matchingSourceIngredient.isPresent()) {
            return getDisplayGroupIngredients(this.sourceSlotIngredients, matchingSourceIngredient.get());
         }
      }

      return getDisplayGroupIngredients(this.getCandidateSource(), displayed);
   }

   private <T> Optional<SlotIngredient<?>> findMatchingSourceIngredient(ITypedIngredient<T> displayed) {
      IIngredientType<T> ingredientType = displayed.getType();
      IIngredientHelper<T> ingredientHelper = this.ingredientManager.getIngredientHelper(ingredientType);
      Object displayedUid = ingredientHelper.getUid(displayed, UidContext.Ingredient);
      return SlotDisplayIngredientExpander.streamForDisplay(this.ingredientManager, this.sourceSlotIngredients).filter(Objects::nonNull).filter(candidate -> {
         ITypedIngredient<T> typedCandidate = candidate.typedIngredient().cast(ingredientType);
         return typedCandidate != null && displayedUid.equals(ingredientHelper.getUid(typedCandidate, UidContext.Ingredient));
      }).findFirst();
   }

   public static Stream<SlotIngredient<?>> getVisibleSlotIngredients(
      List<? extends @Nullable SlotIngredient<?>> ingredients, IIngredientManagerInternal ingredientManager, Predicate<ITypedIngredient<?>> isVisible
   ) {
      return SlotDisplayIngredientExpander.streamForDisplay(ingredientManager, ingredients)
         .filter(Objects::nonNull)
         .filter(ingredient -> isVisible.test(ingredient.typedIngredient()));
   }

   public Stream<ITypedIngredient<?>> getVisibleTypedIngredients() {
      return this.getVisibleSlotIngredients().map(SlotIngredient::typedIngredient);
   }

   public Stream<ITypedIngredient<?>> getVisibleTypedIngredientsInDisplayGroup(SlotIngredient<?> displayed) {
      return this.getVisibleSlotIngredientsInDisplayGroup(displayed).map(SlotIngredient::typedIngredient);
   }

   public void clearDisplayOverrides() {
      boolean changed = this.displayOverrides != null;
      this.displayOverrides = null;
      this.displayOverrideIngredients = null;
      if (changed) {
         this.displayOverridesChangedListener.run();
      }
   }

   public boolean hasDisplayOverrides() {
      return this.displayOverrides != null;
   }

   public IIngredientAcceptor<?> createDisplayOverrides() {
      this.displayOverrideIngredients = null;
      if (this.displayOverrides == null) {
         this.displayOverrides = new DisplayIngredientAcceptor(this.ingredientManager, this.contextMap, this.role, this::onDisplayOverridesChanged);
         this.onDisplayOverridesChanged();
      }

      return this.displayOverrides;
   }

   private void onDisplayOverridesChanged() {
      this.displayOverrideIngredients = null;
      this.displayOverridesChangedListener.run();
   }

   private List<@Nullable SlotIngredient<?>> getDisplayIngredients() {
      if (this.displayOverrides != null) {
         if (this.displayOverrideIngredients == null) {
            this.displayOverrideIngredients = calculateDisplayIngredients(
               this.displayOverrides.getAllSlotIngredients(), this.ingredientManager, FocusGroup.EMPTY, this.role
            );
         }

         return this.displayOverrideIngredients;
      } else {
         if (this.displayIngredients == null) {
            if (this.focusedSlotIngredients == null) {
               this.displayIngredients = calculateDisplayIngredients(this.sourceSlotIngredients, this.ingredientManager, FocusGroup.EMPTY, this.role);
            } else {
               this.displayIngredients = calculateDisplayIngredients(this.focusedSlotIngredients, this.ingredientManager, this.focusGroup, this.role);
            }
         }

         return this.displayIngredients;
      }
   }

   private static List<@Nullable SlotIngredient<?>> calculateDisplayIngredients(
      List<@Nullable SlotIngredient<?>> allIngredients, IIngredientManagerInternal ingredientManager, IFocusGroup focusGroup, RecipeIngredientRole role
   ) {
      IIngredientVisibility ingredientVisibility = Internal.getJeiRuntime().getJeiHelpers().getIngredientVisibility();
      return calculateDisplayIngredients(
         allIngredients, ingredientManager, focusGroup, role, ingredient -> ingredientVisibility.isIngredientVisible(ingredient, UidContext.Recipe)
      );
   }

   public static List<SlotIngredient<?>> calculateDisplayIngredients(
      List<? extends SlotIngredient<?>> allIngredients,
      IIngredientManagerInternal ingredientManager,
      IFocusGroup focusGroup,
      RecipeIngredientRole role,
      Predicate<ITypedIngredient<?>> isVisible
   ) {
      if (allIngredients.isEmpty()) {
         return List.of();
      }

      Supplier<Stream<SlotIngredient<?>>> expandedIngredients = () -> SlotDisplayIngredientExpander.streamForDisplay(
         ingredientManager, allIngredients, focusGroup, role
      );
      return filterVisibleIngredients(expandedIngredients, isVisible, 100);
   }

   public static List<@Nullable SlotIngredient<?>> filterVisibleIngredients(
      List<? extends @Nullable SlotIngredient<?>> ingredients, Predicate<ITypedIngredient<?>> isVisible, int limit
   ) {
      return filterVisibleIngredients(ingredients::stream, isVisible, limit);
   }

   private static List<SlotIngredient<?>> filterVisibleIngredients(
      Supplier<? extends Stream<? extends SlotIngredient<?>>> ingredients, Predicate<ITypedIngredient<?>> isVisible, int limit
   ) {
      List<SlotIngredient<?>> visibleIngredients = ingredients.get()
         .filter(ingredient -> ingredient == null || isVisible.test(ingredient.typedIngredient()))
         .map(ingredient -> ingredient)
         .limit(limit)
         .toList();
      return !visibleIngredients.isEmpty() ? visibleIngredients : ingredients.get().<SlotIngredient<?>>map(ingredient -> ingredient).limit(limit).toList();
   }

   public static <T> List<SlotIngredient<?>> getDisplayGroupIngredients(List<? extends @Nullable SlotIngredient<?>> ingredients, SlotIngredient<T> displayed) {
      SlotDisplayData<T> slotDisplayData = displayed.slotDisplayData();
      return slotDisplayData != null
         ? slotDisplayData.ingredients().stream().map(ingredient -> new SlotIngredient<>((ITypedIngredient<T>)ingredient, slotDisplayData)).toList()
         : ingredients.stream().filter(Objects::nonNull).filter(ingredient -> ingredient.slotDisplayData() == null).map(ingredient -> ingredient).toList();
   }

   private static @Nullable ITypedIngredient<?> getTypedIngredient(@Nullable SlotIngredient<?> ingredient) {
      return ingredient == null ? null : ingredient.typedIngredient();
   }
}
