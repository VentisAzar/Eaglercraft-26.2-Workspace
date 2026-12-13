package mezz.jei.library.gui.ingredients;

import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.Internal;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.gui.RecipeSlotOptionsTooltipComponent;
import mezz.jei.common.gui.elements.OffsetDrawable;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
import mezz.jei.common.platform.IPlatformRenderHelper;
import mezz.jei.common.platform.IPlatformScreenHelper;
import mezz.jei.common.platform.Services;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.common.util.MathUtil;
import mezz.jei.common.util.SafeIngredientUtil;
import mezz.jei.common.util.function.LazySupplier;
import mezz.jei.library.ingredients.IIngredientManagerInternal;
import mezz.jei.library.ingredients.SlotDisplayData;
import mezz.jei.library.ingredients.SlotDisplayInfo;
import mezz.jei.library.ingredients.SlotIngredient;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextMap;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;

public class RecipeSlot implements IRecipeSlotView, IRecipeSlotDrawable {
   private final RecipeIngredientRole role;
   private final RecipeSlotIngredients ingredients;
   private final ICycler cycler;
   private final List<IRecipeSlotRichTooltipCallback> tooltipCallbacks;
   private final @Nullable RendererOverrides rendererOverrides;
   private final @Nullable OffsetDrawable background;
   private final @Nullable IDrawable overlay;
   private final @Nullable String slotName;
   private final LazySupplier<Optional<TagKey<?>>> tagKey;
   private @Nullable List<ITypedIngredient<?>> visibleCandidates;
   private RecipeSlot.@Nullable TooltipData tooltipData;
   private Runnable displayOverridesChangedListener = () -> {};
   private ImmutableRect2i rect;
   private ImmutableRect2i hoverBounds;

   public RecipeSlot(
      IIngredientManagerInternal ingredientManager,
      RecipeIngredientRole role,
      ImmutableRect2i rect,
      ImmutableRect2i hoverBounds,
      ICycler cycler,
      List<IRecipeSlotRichTooltipCallback> tooltipCallbacks,
      List<? extends @Nullable SlotIngredient<?>> allIngredients,
      @Nullable List<? extends @Nullable SlotIngredient<?>> focusedIngredients,
      IFocusGroup focusGroup,
      @Nullable OffsetDrawable background,
      @Nullable IDrawable overlay,
      @Nullable String slotName,
      @Nullable RendererOverrides rendererOverrides,
      ContextMap contextMap
   ) {
      this.ingredients = new RecipeSlotIngredients(
         ingredientManager, contextMap, role, allIngredients, focusedIngredients, focusGroup, this::onDisplayOverridesChanged
      );
      this.background = background;
      this.overlay = overlay;
      this.slotName = slotName;
      this.rendererOverrides = rendererOverrides;
      this.role = role;
      this.rect = rect;
      this.hoverBounds = hoverBounds;
      this.cycler = cycler;
      this.tooltipCallbacks = tooltipCallbacks;
      this.tagKey = new LazySupplier<>(this::calculateTagKey);
   }

   @Override
   public Stream<ITypedIngredient<?>> getAllIngredients() {
      return this.ingredients.getAllIngredients();
   }

   @Override
   public @Unmodifiable List<@Nullable ITypedIngredient<?>> getAllIngredientsList() {
      return this.ingredients.getAllIngredientsList();
   }

   @Override
   public boolean isEmpty() {
      return this.ingredients.isEmpty();
   }

   @Override
   public Optional<ITypedIngredient<?>> getDisplayedIngredient() {
      return this.getDisplayedSlotIngredient().map(SlotIngredient::typedIngredient);
   }

   @Override
   public Stream<ITypedIngredient<?>> getDisplayedIngredients() {
      if (!this.ingredients.hasDisplayOverrides()) {
         return this.visibleCandidates != null ? this.visibleCandidates.stream() : this.ingredients.getVisibleTypedIngredients();
      } else {
         return this.getDisplayedSlotIngredient()
            .stream()
            .flatMap(
               displayed -> this.tooltipData != null && this.tooltipData.displayGroup() == displayed.slotDisplayData()
                  ? this.tooltipData.candidates().stream()
                  : this.ingredients.getVisibleTypedIngredientsInDisplayGroup((SlotIngredient<?>)displayed)
            );
      }
   }

   private Optional<SlotIngredient<?>> getDisplayedSlotIngredient() {
      IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
      return !clientConfig.recipeSlotCyclingEnabled().get()
         ? this.ingredients.getFirstDisplayedIngredient()
         : this.ingredients.getDisplayedIngredient(this.cycler);
   }

   @Override
   public Optional<String> getSlotName() {
      return Optional.ofNullable(this.slotName);
   }

   @Override
   public RecipeIngredientRole getRole() {
      return this.role;
   }

   @Override
   public void drawHighlight(GuiGraphicsExtractor guiGraphics, int color) {
      int x = this.rect.getX();
      int y = this.rect.getY();
      int width = this.rect.getWidth();
      int height = this.rect.getHeight();
      guiGraphics.fillGradient(x, y, x + width, y + height, color, color);
   }

   private <T> void addIngredientTooltip(ITooltipBuilder tooltip, SlotIngredient<T> slotIngredient) {
      IIngredientManager ingredientManager = Internal.getJeiRuntime().getIngredientManager();
      ITypedIngredient<T> typedIngredient = slotIngredient.typedIngredient();
      RecipeSlot.TooltipData tooltipData = this.getTooltipData(ingredientManager, slotIngredient);
      IIngredientType<T> ingredientType = typedIngredient.getType();
      IIngredientRenderer<T> ingredientRenderer = this.getIngredientRenderer(ingredientType);
      SafeIngredientUtil.getRichTooltip(tooltip, ingredientManager, ingredientRenderer, typedIngredient);
      addSlotDisplayTooltip(tooltip, slotIngredient);
      addTagNameTooltip(tooltip, tooltipData);
      IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
      if ((Boolean)clientConfig.tagContentTooltipEnabled().get() && tooltipData.candidates().size() > 1) {
         tooltip.add(tooltipData.grid().get());
      }

      if (tooltipData.candidates().size() > 1) {
         IJeiKeyMappingInternal pauseRecipeCycling = Internal.getKeyMappings().getPauseRecipeCycling();
         if (!pauseRecipeCycling.isUnbound() && !pauseRecipeCycling.isDown()) {
            tooltip.add(new RecipeSlotOptionsTooltipComponent(pauseRecipeCycling));
         }
      }
   }

   private void addTooltip(ITooltipBuilder tooltip) {
      this.getDisplayedSlotIngredient().ifPresent(ingredient -> this.addIngredientTooltip(tooltip, (SlotIngredient<?>)ingredient));

      for (IRecipeSlotRichTooltipCallback tooltipCallback : this.tooltipCallbacks) {
         tooltipCallback.onRichTooltip(this, tooltip);
      }
   }

   @Deprecated
   private <T> List<Component> getLegacyTooltip(SlotIngredient<T> slotIngredient) {
      IIngredientManager ingredientManager = Internal.getJeiRuntime().getIngredientManager();
      ITypedIngredient<T> typedIngredient = slotIngredient.typedIngredient();
      IIngredientType<T> ingredientType = typedIngredient.getType();
      IIngredientRenderer<T> ingredientRenderer = this.getIngredientRenderer(ingredientType);
      RecipeSlot.TooltipData tooltipData = this.getTooltipData(ingredientManager, slotIngredient);
      JeiTooltip tooltip = new JeiTooltip();
      SafeIngredientUtil.getRichTooltip(tooltip, ingredientManager, ingredientRenderer, typedIngredient);
      addSlotDisplayTooltip(tooltip, slotIngredient);
      addTagNameTooltip(tooltip, tooltipData);
      return tooltip.getLegacyComponents();
   }

   private static void addSlotDisplayTooltip(ITooltipBuilder tooltip, SlotIngredient<?> slotIngredient) {
      Optional.ofNullable(slotIngredient.slotDisplayData())
         .map(SlotDisplayData::info)
         .flatMap(SlotDisplayInfo::tooltipHeader)
         .ifPresent(tooltipHeader -> tooltip.getLines().addFirst(Either.left(tooltipHeader)));
   }

   private static void addTagNameTooltip(ITooltipBuilder tooltip, RecipeSlot.TooltipData tooltipData) {
      if (tooltipData.displayGroupSize() != 0) {
         IClientConfig clientConfig = Internal.getClientConfigs().getClientConfig();
         if (!(Boolean)clientConfig.hideSingleTagContentTooltipEnabled().get() || tooltipData.displayGroupSize() != 1) {
            tooltipData.tagKey().get().ifPresent(tagKeyEquivalent -> {
               String registryName = tagKeyEquivalent.registry().identifier().getPath().replace('_', ' ');
               tooltip.add(Component.translatable("jei.tooltip.recipe.tag", new Object[]{StringUtils.capitalize(registryName)}).withStyle(ChatFormatting.GRAY));
               IPlatformRenderHelper renderHelper = Services.PLATFORM.getRenderHelper();
               Component tagName = renderHelper.getName((TagKey<?>)tagKeyEquivalent);
               tooltip.add(tagName.copy().withStyle(ChatFormatting.GRAY));
            });
         }
      }
   }

   @Override
   public Optional<TagKey<?>> getTagKey() {
      return this.tagKey.get();
   }

   private Optional<TagKey<?>> calculateTagKey() {
      IIngredientManager ingredientManager = Internal.getJeiRuntime().getIngredientManager();
      if (!this.ingredients.hasDisplayOverrides()) {
         List<ITypedIngredient<?>> allIngredients = this.ingredients.getAllIngredients().toList();
         return this.ingredients.getSingleDisplayGroupTagKey(() -> getTagKeyEquivalent(ingredientManager, allIngredients));
      } else {
         return this.getDisplayedSlotIngredient().flatMap(displayed -> {
            List<ITypedIngredient<?>> displayGroup = this.ingredients.getCandidateIngredientsInDisplayGroup((SlotIngredient<?>)displayed).toList();
            return this.ingredients.getDisplayGroupTagKey((SlotIngredient<?>)displayed, () -> getTagKeyEquivalent(ingredientManager, displayGroup));
         });
      }
   }

   private static Optional<TagKey<?>> getTagKeyEquivalent(IIngredientManager ingredientManager, List<ITypedIngredient<?>> ingredients) {
      return ingredients.stream().findFirst().flatMap(first -> getTagKeyEquivalent(ingredientManager, ingredients, (ITypedIngredient<?>)first));
   }

   private static <T> Optional<TagKey<?>> getTagKeyEquivalent(
      IIngredientManager ingredientManager, List<ITypedIngredient<?>> allIngredients, ITypedIngredient<T> first
   ) {
      IIngredientType<T> ingredientType = first.getType();
      List<T> ingredients = allIngredients.stream().map(ingredient -> ingredient.getIngredient(ingredientType)).flatMap(Optional::stream).toList();
      if (ingredients.size() != allIngredients.size()) {
         return Optional.empty();
      }

      IIngredientHelper<T> ingredientHelper = ingredientManager.getIngredientHelper(ingredientType);
      return ingredientHelper.getTagKeyEquivalent(ingredients);
   }

   private static <T> Optional<TagKey<?>> getTagKeyEquivalent(
      IIngredientManager ingredientManager, List<ITypedIngredient<?>> allIngredients, SlotIngredient<T> ingredient
   ) {
      if (allIngredients.isEmpty()) {
         return Optional.empty();
      }

      ITypedIngredient<T> typedIngredient = ingredient.typedIngredient();
      IIngredientType<T> ingredientType = typedIngredient.getType();
      List<T> ingredients = allIngredients.stream().map(candidate -> candidate.getIngredient(ingredientType)).flatMap(Optional::stream).toList();
      if (ingredients.size() != allIngredients.size()) {
         return Optional.empty();
      }

      IIngredientHelper<T> ingredientHelper = ingredientManager.getIngredientHelper(ingredientType);
      SlotDisplayData<T> slotDisplayData = ingredient.slotDisplayData();
      return slotDisplayData == null
         ? ingredientHelper.getTagKeyEquivalent(ingredients)
         : slotDisplayData.info().tagKeyOrElse(() -> ingredientHelper.getTagKeyEquivalent(ingredients));
   }

   private RecipeSlot.TooltipData getTooltipData(IIngredientManager ingredientManager, SlotIngredient<?> displayed) {
      if (this.tooltipData == null || this.tooltipData.displayGroup() != displayed.slotDisplayData()) {
         List<ITypedIngredient<?>> displayGroup = this.getVisibleIngredientsInDisplayGroup(displayed);
         List<ITypedIngredient<?>> candidates;
         if (this.ingredients.hasDisplayOverrides()) {
            candidates = displayGroup;
         } else {
            if (this.visibleCandidates == null) {
               this.visibleCandidates = this.ingredients.getVisibleTypedIngredients().toList();
            }

            candidates = this.visibleCandidates;
         }

         this.tooltipData = new RecipeSlot.TooltipData(
            displayed.slotDisplayData(),
            candidates,
            displayGroup.size(),
            new LazySupplier<>(() -> getTagKeyEquivalent(ingredientManager, displayGroup, displayed)),
            new LazySupplier<>(() -> new TagContentTooltipComponent(ingredientManager, candidates))
         );
      }

      return this.tooltipData;
   }

   private void invalidateTooltipCache() {
      this.visibleCandidates = null;
      this.tooltipData = null;
   }

   private List<ITypedIngredient<?>> getVisibleIngredientsInDisplayGroup(SlotIngredient<?> displayed) {
      return this.ingredients.getVisibleTypedIngredientsInDisplayGroup(displayed).toList();
   }

   private boolean hasCandidates() {
      return this.getDisplayedIngredients().limit(2L).count() > 1L;
   }

   private <T> IIngredientRenderer<T> getIngredientRenderer(IIngredientType<T> ingredientType) {
      return Optional.ofNullable(this.rendererOverrides).flatMap(r -> r.getIngredientRenderer(ingredientType)).orElseGet(() -> {
         IIngredientManager ingredientManager = Internal.getJeiRuntime().getIngredientManager();
         return ingredientManager.getIngredientRenderer(ingredientType);
      });
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics) {
      this.draw(guiGraphics, false);
   }

   @Override
   public void draw(GuiGraphicsExtractor guiGraphics, boolean hovered) {
      int x = this.rect.getX();
      int y = this.rect.getY();
      if (this.background != null) {
         this.background.draw(guiGraphics, x, y);
      }

      if (hovered) {
         IPlatformScreenHelper screenHelper = Services.PLATFORM.getScreenHelper();
         this.drawHighlight(guiGraphics, screenHelper.getSlotHighlightBackSprite());
      }

      Optional<SlotIngredient<?>> displayedIngredient = this.getDisplayedSlotIngredient();
      displayedIngredient.map(SlotIngredient::typedIngredient).ifPresent(ingredient -> this.drawIngredient(guiGraphics, ingredient, x, y));
      if (this.overlay != null) {
         this.overlay.draw(guiGraphics, x, y);
      }

      displayedIngredient.ifPresent(ignored -> this.drawCandidatesBadge(guiGraphics));
      if (hovered) {
         IPlatformScreenHelper screenHelper = Services.PLATFORM.getScreenHelper();
         this.drawHighlight(guiGraphics, screenHelper.getSlotHighlightFrontSprite());
      }
   }

   private void drawCandidatesBadge(GuiGraphicsExtractor guiGraphics) {
      if (this.hasCandidates()) {
         Textures textures = Internal.getTextures();
         IDrawable badgeIcon = this.getTagKey().map(tagKey -> textures.getTagBadgeIcon()).orElseGet(textures::getListBadgeIcon);
         int badgeX = this.rect.getX() + this.rect.getWidth() - badgeIcon.getWidth() + 1;
         int badgeY = this.rect.getY() - 1;
         badgeIcon.draw(guiGraphics, badgeX, badgeY);
      }
   }

   @Override
   public void drawHoverOverlays(GuiGraphicsExtractor guiGraphics) {
      IPlatformScreenHelper screenHelper = Services.PLATFORM.getScreenHelper();
      this.drawHighlight(guiGraphics, screenHelper.getSlotHighlightFrontSprite());
   }

   private void drawHighlight(GuiGraphicsExtractor guiGraphics, Identifier sprite) {
      int x = this.rect.getX();
      int y = this.rect.getY();
      int width = this.rect.getWidth();
      int height = this.rect.getHeight();
      guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x - 4, y - 4, width + 8, height + 8);
   }

   private <T> void drawIngredient(GuiGraphicsExtractor guiGraphics, ITypedIngredient<T> typedIngredient, int xPos, int yPos) {
      IIngredientType<T> ingredientType = typedIngredient.getType();
      IIngredientRenderer<T> ingredientRenderer = this.getIngredientRenderer(ingredientType);
      SafeIngredientUtil.render(guiGraphics, ingredientRenderer, typedIngredient, xPos, yPos);
   }

   @Deprecated
   @Override
   public List<Component> getTooltip() {
      JeiTooltip tooltip = new JeiTooltip();
      this.getDisplayedSlotIngredient().ifPresent(ingredient -> tooltip.addAll(this.getLegacyTooltip((SlotIngredient<?>)ingredient)));

      for (IRecipeSlotRichTooltipCallback tooltipCallback : this.tooltipCallbacks) {
         tooltipCallback.onRichTooltip(this, tooltip);
      }

      return tooltip.getLegacyComponents();
   }

   @Deprecated
   @Override
   public void getTooltip(ITooltipBuilder tooltipBuilder) {
      this.addTooltip(tooltipBuilder);
   }

   @Override
   public void drawTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      JeiTooltip tooltip = new JeiTooltip();
      this.addTooltip(tooltip);
      tooltip.draw(guiGraphics, mouseX, mouseY);
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.hoverBounds.contains(mouseX, mouseY);
   }

   @Override
   public void setPosition(int x, int y) {
      if (this.rect.x() != x || this.rect.y() != y) {
         int xOffset = x - this.rect.x();
         int yOffset = y - this.rect.y();
         this.rect = this.rect.setPosition(x, y);
         this.hoverBounds = this.hoverBounds.addOffset(xOffset, yOffset);
      }
   }

   @Override
   public void clearDisplayOverrides() {
      this.ingredients.clearDisplayOverrides();
   }

   @Override
   public IIngredientAcceptor<?> createDisplayOverrides() {
      return this.ingredients.createDisplayOverrides();
   }

   public void setDisplayOverridesChangedListener(Runnable listener) {
      this.displayOverridesChangedListener = listener;
   }

   private void onDisplayOverridesChanged() {
      this.invalidateTooltipCache();
      this.invalidateTagKey();
      this.displayOverridesChangedListener.run();
   }

   private void invalidateTagKey() {
      this.tagKey.invalidate();
   }

   @Override
   public Rect2i getAreaIncludingBackground() {
      return this.background == null ? this.rect.toMutable() : MathUtil.union(this.rect, this.background.getArea()).toMutable();
   }

   @Override
   public String toString() {
      return "RecipeSlot{rect=" + this.rect + ", hoverBounds=" + this.hoverBounds + "}";
   }

   private record TooltipData(
      @Nullable SlotDisplayData<?> displayGroup,
      List<ITypedIngredient<?>> candidates,
      int displayGroupSize,
      LazySupplier<Optional<TagKey<?>>> tagKey,
      LazySupplier<TagContentTooltipComponent> grid
   ) {
   }
}
