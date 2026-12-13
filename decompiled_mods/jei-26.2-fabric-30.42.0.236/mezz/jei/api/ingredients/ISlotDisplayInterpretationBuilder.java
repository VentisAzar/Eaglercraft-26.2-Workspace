package mezz.jei.api.ingredients;

import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ISlotDisplayInterpretationBuilder<T> {
   @Deprecated(since = "30.25.0", forRemoval = true)
   ISlotDisplayInterpretationBuilder<T> setWrappedDisplay(SlotDisplay var1);

   @Deprecated(since = "30.25.0", forRemoval = true)
   ISlotDisplayInterpretationBuilder<T> setChildDisplays(List<? extends SlotDisplay> var1);

   ISlotDisplayInterpretationBuilder<T> addChildDisplay(SlotDisplay var1);

   ISlotDisplayInterpretationBuilder<T> addChildDisplay(SlotDisplay var1, UnaryOperator<T> var2);

   @Deprecated(since = "30.21.0", forRemoval = true)
   ISlotDisplayInterpretationBuilder<T> setMatchesAllSubtypes(boolean var1);

   ISlotDisplayInterpretationBuilder<T> setWildcardForSubtypes(boolean var1);

   ISlotDisplayInterpretationBuilder<T> setTagKey(TagKey<?> var1);

   ISlotDisplayInterpretationBuilder<T> clearTagKey();

   ISlotDisplayInterpretationBuilder<T> setTooltipHeader(Component var1);

   ISlotDisplayInterpretationBuilder<T> clearTooltipHeader();
}
