package mezz.jei.library.ingredients;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;

public final class SlotDisplayInfo {
   public static final SlotDisplayInfo EMPTY = new SlotDisplayInfo(
      SlotDisplayInfo.Value.unspecified(), SlotDisplayInfo.Value.unspecified(), SlotDisplayInfo.Value.unspecified(), SlotDisplayInfo.Value.unspecified()
   );
   private final SlotDisplayInfo.Value<Boolean> matchesAllSubtypes;
   private final SlotDisplayInfo.Value<Boolean> wildcardForSubtypes;
   private final SlotDisplayInfo.Value<TagKey<?>> tagKey;
   private final SlotDisplayInfo.Value<Component> tooltipHeader;

   SlotDisplayInfo(
      SlotDisplayInfo.Value<Boolean> matchesAllSubtypes,
      SlotDisplayInfo.Value<Boolean> wildcardForSubtypes,
      SlotDisplayInfo.Value<TagKey<?>> tagKey,
      SlotDisplayInfo.Value<Component> tooltipHeader
   ) {
      this.matchesAllSubtypes = Objects.requireNonNull(matchesAllSubtypes);
      this.wildcardForSubtypes = Objects.requireNonNull(wildcardForSubtypes);
      this.tagKey = Objects.requireNonNull(tagKey);
      this.tooltipHeader = Objects.requireNonNull(tooltipHeader);
   }

   public boolean matchesAllSubtypes() {
      return this.matchesAllSubtypes.value().orElse(false);
   }

   public Optional<TagKey<?>> tagKey() {
      return this.tagKey.value();
   }

   public Optional<TagKey<?>> tagKeyOrElse(Supplier<Optional<TagKey<?>>> fallback) {
      Objects.requireNonNull(fallback);
      return this.tagKey.specified() ? this.tagKey.value() : Objects.requireNonNull(fallback.get());
   }

   public Optional<Component> tooltipHeader() {
      return this.tooltipHeader.value();
   }

   SlotDisplayInfo resolveWildcardForSubtypes(boolean hasSubtypes, Supplier<Component> automaticTooltipHeader) {
      if (!this.wildcardForSubtypes.value().orElse(false)) {
         return this;
      }

      SlotDisplayInfo.Value<Boolean> resolvedMatchesAllSubtypes;
      if (this.matchesAllSubtypes.specified()) {
         resolvedMatchesAllSubtypes = this.matchesAllSubtypes;
      } else {
         resolvedMatchesAllSubtypes = SlotDisplayInfo.Value.of(hasSubtypes);
      }

      SlotDisplayInfo.Value<Component> resolvedTooltipHeader = this.tooltipHeader;
      if (hasSubtypes && resolvedMatchesAllSubtypes.value().orElse(false) && !this.tooltipHeader.specified() && this.tagKey.value().isEmpty()) {
         resolvedTooltipHeader = SlotDisplayInfo.Value.of(automaticTooltipHeader.get());
      }

      return new SlotDisplayInfo(resolvedMatchesAllSubtypes, this.wildcardForSubtypes, this.tagKey, resolvedTooltipHeader);
   }

   SlotDisplayInfo overlayOn(SlotDisplayInfo childInfo) {
      return new SlotDisplayInfo(
         this.matchesAllSubtypes.overlayOn(childInfo.matchesAllSubtypes),
         this.wildcardForSubtypes.overlayOn(childInfo.wildcardForSubtypes),
         this.tagKey.overlayOn(childInfo.tagKey),
         this.tooltipHeader.overlayOn(childInfo.tooltipHeader)
      );
   }

   public boolean isEmpty() {
      return !this.matchesAllSubtypes.specified() && !this.wildcardForSubtypes.specified() && !this.tagKey.specified() && !this.tooltipHeader.specified();
   }

   record Value<T>(boolean specified, Optional<T> value) {
      Value {
         Objects.requireNonNull(value);
      }

      static <T> SlotDisplayInfo.Value<T> unspecified() {
         return new SlotDisplayInfo.Value<>(false, Optional.empty());
      }

      static <T> SlotDisplayInfo.Value<T> of(T value) {
         return new SlotDisplayInfo.Value<>(true, Optional.of(value));
      }

      static <T> SlotDisplayInfo.Value<T> empty() {
         return new SlotDisplayInfo.Value<>(true, Optional.empty());
      }

      SlotDisplayInfo.Value<T> overlayOn(SlotDisplayInfo.Value<T> childValue) {
         return this.specified ? this : childValue;
      }
   }
}
