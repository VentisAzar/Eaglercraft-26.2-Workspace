package mezz.jei.library.ingredients;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ISlotDisplayInterpreter;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.ingredients.TypedIngredient;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public final class SlotDisplayIngredientResolver {
   private SlotDisplayIngredientResolver() {
   }

   static Stream<SlotIngredient<?>> resolve(
      IIngredientManager ingredientManager,
      SlotDisplayInterpreterRegistry interpreterRegistry,
      ContextMap contextMap,
      RecipeIngredientRole role,
      SlotDisplay slotDisplay
   ) {
      return ingredientManager.getRegisteredIngredientTypes()
         .stream()
         .flatMap(ingredientType -> resolve(ingredientManager, interpreterRegistry, (IIngredientType<?>)ingredientType, contextMap, role, slotDisplay));
   }

   static <T> Stream<SlotIngredient<T>> resolve(
      IIngredientManager ingredientManager,
      SlotDisplayInterpreterRegistry interpreterRegistry,
      IIngredientType<T> ingredientType,
      ContextMap contextMap,
      RecipeIngredientRole role,
      SlotDisplay slotDisplay
   ) {
      SlotDisplayIngredientResolver.ResolutionSession<T> session = new SlotDisplayIngredientResolver.ResolutionSession<>(
         ingredientManager, ingredientType, interpreterRegistry, contextMap, role
      );
      return session.resolveRoot(slotDisplay);
   }

   private static <T> Stream<SlotIngredient<T>> createSlotIngredients(SlotDisplayIngredientResolver.ResolvedGroup<T> group) {
      SlotDisplayData<T> slotDisplayData = new SlotDisplayData<>(group.ingredients(), group.info());
      return group.ingredients().stream().map(ingredient -> new SlotIngredient<>((ITypedIngredient<T>)ingredient, slotDisplayData));
   }

   private static final class ResolutionSession<T> {
      private final IIngredientManager ingredientManager;
      private final IIngredientType<T> ingredientType;
      private final IIngredientHelper<T> ingredientHelper;
      private final SlotDisplayInterpreterRegistry interpreterRegistry;
      private final ContextMap contextMap;
      private final RecipeIngredientRole role;
      private final Map<SlotDisplay, List<ITypedIngredient<T>>> resolvedIngredients = new IdentityHashMap<>();
      private final Map<SlotDisplay, List<SlotDisplayIngredientResolver.ResolvedGroup<T>>> resolvedGroups = new IdentityHashMap<>();
      private final Set<SlotDisplay> visiting = Collections.newSetFromMap(new IdentityHashMap<>());

      private ResolutionSession(
         IIngredientManager ingredientManager,
         IIngredientType<T> ingredientType,
         SlotDisplayInterpreterRegistry interpreterRegistry,
         ContextMap contextMap,
         RecipeIngredientRole role
      ) {
         this.ingredientManager = ingredientManager;
         this.ingredientType = ingredientType;
         this.ingredientHelper = ingredientManager.getIngredientHelper(ingredientType);
         this.interpreterRegistry = interpreterRegistry;
         this.contextMap = contextMap;
         this.role = role;
      }

      private Stream<SlotIngredient<T>> resolveRoot(SlotDisplay rootDisplay) {
         List<SlotDisplayIngredientResolver.ResolvedGroup<T>> groups = this.resolve(rootDisplay);
         return groups.stream().map(this::resolveWildcardForSubtypes).flatMap(SlotDisplayIngredientResolver::createSlotIngredients);
      }

      private SlotDisplayIngredientResolver.ResolvedGroup<T> resolveWildcardForSubtypes(SlotDisplayIngredientResolver.ResolvedGroup<T> group) {
         boolean hasSubtypes = this.role == RecipeIngredientRole.INPUT
            && group.ingredients().stream().map(ITypedIngredient::getIngredient).anyMatch(this.ingredientHelper::hasSubtypes);
         SlotDisplayInfo resolvedInfo = group.info()
            .resolveWildcardForSubtypes(hasSubtypes, () -> this.createAnySubtypeTooltipHeader(group.ingredients().getFirst()));
         return new SlotDisplayIngredientResolver.ResolvedGroup<>(group.ingredients(), resolvedInfo);
      }

      private Component createAnySubtypeTooltipHeader(ITypedIngredient<T> ingredient) {
         String displayName = this.ingredientHelper.getDisplayName(ingredient.getIngredient());
         return Component.translatable("jei.tooltip.recipe.any", new Object[]{displayName}).withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.ITALIC);
      }

      private List<SlotDisplayIngredientResolver.ResolvedGroup<T>> resolve(SlotDisplay slotDisplay) {
         List<SlotDisplayIngredientResolver.ResolvedGroup<T>> cached = this.resolvedGroups.get(slotDisplay);
         if (cached != null) {
            return cached;
         }

         if (!this.visiting.add(slotDisplay)) {
            return this.createGroup(slotDisplay, SlotDisplayInfo.EMPTY);
         }

         try {
            SlotDisplayInterpretationBuilder<T> interpretationBuilder = new SlotDisplayInterpretationBuilder<>();
            SlotDisplayIngredientResolver.ResolutionSession<T>.Context context = new SlotDisplayIngredientResolver.ResolutionSession.Context(slotDisplay);
            this.interpreterRegistry.interpret(this.ingredientType, slotDisplay, context, interpretationBuilder);
            SlotDisplayInfo displayInfo = interpretationBuilder.buildInfo();
            List<SlotDisplayIngredientResolver.ResolvedGroup<T>> resolved;
            if (interpretationBuilder.isChildDisplaysSet()) {
               resolved = this.resolveChildren(interpretationBuilder.getChildDisplays(), displayInfo);
            } else {
               resolved = this.createGroup(slotDisplay, displayInfo);
            }

            this.resolvedGroups.put(slotDisplay, resolved);
            return resolved;
         } finally {
            this.visiting.remove(slotDisplay);
         }
      }

      private List<SlotDisplayIngredientResolver.ResolvedGroup<T>> resolveChildren(
         List<SlotDisplayInterpretationBuilder.ChildDisplay<T>> children, SlotDisplayInfo displayInfo
      ) {
         List<SlotDisplayIngredientResolver.ResolvedGroup<T>> groups = new ArrayList<>();

         for (SlotDisplayInterpretationBuilder.ChildDisplay<T> child : children) {
            this.resolve(child.slotDisplay())
               .stream()
               .map(group -> this.transformIngredients((SlotDisplayIngredientResolver.ResolvedGroup<T>)group, child.ingredientTransformer()))
               .filter(group -> !group.ingredients().isEmpty())
               .map(group -> group.withOverlay(displayInfo))
               .forEach(groups::add);
         }

         return List.copyOf(groups);
      }

      private SlotDisplayIngredientResolver.ResolvedGroup<T> transformIngredients(
         SlotDisplayIngredientResolver.ResolvedGroup<T> group, UnaryOperator<T> ingredientTransformer
      ) {
         List<ITypedIngredient<T>> transformedIngredients = group.ingredients()
            .stream()
            .map(ITypedIngredient::getIngredient)
            .map(ingredientTransformer)
            .map(ingredient -> TypedIngredient.createAndFilterInvalid(this.ingredientHelper, this.ingredientType, (T)ingredient, false))
            .filter(Objects::nonNull)
            .toList();
         return new SlotDisplayIngredientResolver.ResolvedGroup<>(transformedIngredients, group.info());
      }

      private List<SlotDisplayIngredientResolver.ResolvedGroup<T>> createGroup(SlotDisplay slotDisplay, SlotDisplayInfo displayInfo) {
         List<ITypedIngredient<T>> ingredients = this.getIngredients(slotDisplay);
         return ingredients.isEmpty() ? List.of() : List.of(new SlotDisplayIngredientResolver.ResolvedGroup<>(ingredients, displayInfo));
      }

      private List<ITypedIngredient<T>> getIngredients(SlotDisplay slotDisplay) {
         return this.resolvedIngredients
            .computeIfAbsent(
               slotDisplay,
               display -> TypedIngredient.createAndFilterInvalidList(this.ingredientManager, this.ingredientType, this.contextMap, display, false)
                  .filter(Objects::nonNull)
                  .toList()
            );
      }

      private final class Context implements ISlotDisplayInterpreter.IContext<T> {
         private final SlotDisplay slotDisplay;

         private Context(SlotDisplay slotDisplay) {
            this.slotDisplay = slotDisplay;
         }

         @Override
         public List<ITypedIngredient<T>> getIngredients() {
            return ResolutionSession.this.getIngredients(this.slotDisplay);
         }

         @Override
         public IIngredientManager getIngredientManager() {
            return ResolutionSession.this.ingredientManager;
         }

         @Override
         public IIngredientHelper<T> getIngredientHelper() {
            return ResolutionSession.this.ingredientHelper;
         }

         @Override
         public ContextMap getContextMap() {
            return ResolutionSession.this.contextMap;
         }

         @Override
         public RecipeIngredientRole getRole() {
            return ResolutionSession.this.role;
         }

         @Override
         public Stream<T> resolve(SlotDisplay slotDisplay) {
            return ResolutionSession.this.ingredientHelper
               .getDisplayContentsFactory()
               .stream()
               .flatMap(displayContentsFactory -> slotDisplay.resolve(ResolutionSession.this.contextMap, displayContentsFactory));
         }
      }
   }

   private record ResolvedGroup<T>(List<ITypedIngredient<T>> ingredients, SlotDisplayInfo info) {
      private SlotDisplayIngredientResolver.ResolvedGroup<T> withOverlay(SlotDisplayInfo overlay) {
         return new SlotDisplayIngredientResolver.ResolvedGroup<>(this.ingredients, overlay.overlayOn(this.info));
      }
   }
}
