package mezz.jei.library.ingredients;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import mezz.jei.api.ingredients.ISlotDisplayInterpretationBuilder;
import mezz.jei.common.util.ErrorUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.display.SlotDisplay;

final class SlotDisplayInterpretationBuilder<T> implements ISlotDisplayInterpretationBuilder<T> {
   private SlotDisplayInfo.Value<Boolean> matchesAllSubtypes = SlotDisplayInfo.Value.unspecified();
   private SlotDisplayInfo.Value<Boolean> wildcardForSubtypes = SlotDisplayInfo.Value.unspecified();
   private SlotDisplayInfo.Value<TagKey<?>> tagKey = SlotDisplayInfo.Value.unspecified();
   private SlotDisplayInfo.Value<Component> tooltipHeader = SlotDisplayInfo.Value.unspecified();
   private final List<SlotDisplayInterpretationBuilder.ChildDisplay<T>> childDisplays = new ArrayList<>();
   private boolean childDisplaysSet;

   @Deprecated(since = "30.25.0", forRemoval = true)
   @Override
   public ISlotDisplayInterpretationBuilder<T> setWrappedDisplay(SlotDisplay wrappedDisplay) {
      ErrorUtil.checkNotNull(wrappedDisplay, "wrappedDisplay");
      this.childDisplays.clear();
      this.childDisplays.add(new SlotDisplayInterpretationBuilder.ChildDisplay<>(wrappedDisplay, UnaryOperator.identity()));
      this.childDisplaysSet = true;
      return this;
   }

   @Deprecated(since = "30.25.0", forRemoval = true)
   @Override
   public ISlotDisplayInterpretationBuilder<T> setChildDisplays(List<? extends SlotDisplay> childDisplays) {
      ErrorUtil.checkNotNull(childDisplays, "childDisplays");
      List<SlotDisplayInterpretationBuilder.ChildDisplay<T>> newChildDisplays = createChildDisplays(childDisplays);
      this.childDisplays.clear();
      this.childDisplays.addAll(newChildDisplays);
      this.childDisplaysSet = true;
      return this;
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> addChildDisplay(SlotDisplay childDisplay) {
      return this.addChildDisplay(childDisplay, UnaryOperator.identity());
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> addChildDisplay(SlotDisplay childDisplay, UnaryOperator<T> ingredientTransformer) {
      ErrorUtil.checkNotNull(childDisplay, "childDisplay");
      ErrorUtil.checkNotNull(ingredientTransformer, "ingredientTransformer");
      this.childDisplays.add(new SlotDisplayInterpretationBuilder.ChildDisplay<>(childDisplay, ingredientTransformer));
      this.childDisplaysSet = true;
      return this;
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> setWildcardForSubtypes(boolean wildcardForSubtypes) {
      this.wildcardForSubtypes = SlotDisplayInfo.Value.of(wildcardForSubtypes);
      return this;
   }

   @Deprecated(since = "30.21.0", forRemoval = true)
   @Override
   public ISlotDisplayInterpretationBuilder<T> setMatchesAllSubtypes(boolean matchesAllSubtypes) {
      this.matchesAllSubtypes = SlotDisplayInfo.Value.of(matchesAllSubtypes);
      return this;
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> setTagKey(TagKey<?> tagKey) {
      ErrorUtil.checkNotNull(tagKey, "tagKey");
      this.tagKey = SlotDisplayInfo.Value.of(tagKey);
      return this;
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> clearTagKey() {
      this.tagKey = SlotDisplayInfo.Value.empty();
      return this;
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> setTooltipHeader(Component tooltipHeader) {
      ErrorUtil.checkNotNull(tooltipHeader, "tooltipHeader");
      this.tooltipHeader = SlotDisplayInfo.Value.of(tooltipHeader);
      return this;
   }

   @Override
   public ISlotDisplayInterpretationBuilder<T> clearTooltipHeader() {
      this.tooltipHeader = SlotDisplayInfo.Value.empty();
      return this;
   }

   SlotDisplayInfo buildInfo() {
      return new SlotDisplayInfo(this.matchesAllSubtypes, this.wildcardForSubtypes, this.tagKey, this.tooltipHeader);
   }

   List<SlotDisplayInterpretationBuilder.ChildDisplay<T>> getChildDisplays() {
      return this.childDisplays;
   }

   boolean isChildDisplaysSet() {
      return this.childDisplaysSet;
   }

   private static <T> List<SlotDisplayInterpretationBuilder.ChildDisplay<T>> createChildDisplays(List<? extends SlotDisplay> childDisplays) {
      return childDisplays.stream().map(childDisplay -> new SlotDisplayInterpretationBuilder.ChildDisplay<>(childDisplay, UnaryOperator.identity())).toList();
   }

   record ChildDisplay<T>(SlotDisplay slotDisplay, UnaryOperator<T> ingredientTransformer) {
      ChildDisplay {
         ErrorUtil.checkNotNull(slotDisplay, "slotDisplay");
         ErrorUtil.checkNotNull(ingredientTransformer, "ingredientTransformer");
      }
   }
}
