package malte0811.ferritecore.impl;

import java.util.Collection;
import malte0811.ferritecore.ducks.FastMapStateHolder;
import malte0811.ferritecore.fastmap.FastMap;
import malte0811.ferritecore.mixin.accessors.StateHolderAccess;
import malte0811.ferritecore.mixin.config.FerriteConfig;
import net.minecraft.world.level.block.state.StateHolder;

public class FastMapStateHolderImpl {
   public static <S extends StateHolder<?, S>> void initializeFastMap(Collection<S> states) {
      S someState = (S)states.iterator().next();
      FastMap<S> mainMap = new FastMap<>(((StateHolderAccess)someState).getPropertyKeys(), FerriteConfig.COMPACT_FAST_MAP.isEnabled());

      for (S entry : states) {
         int index = mainMap.insertAtIndex(entry, StateHolder::getValue);
         ((FastMapStateHolder)entry).ferritecore_setStateMap(mainMap, index);
      }
   }

   public static Comparable<?> getPropertyValue(Comparable<?>[] vanillaValues, FastMap<?> fastMap, int fastMapIndex, int propertyIndex) {
      return vanillaValues != null ? vanillaValues[propertyIndex] : getPropertyValue(fastMap, fastMapIndex, propertyIndex);
   }

   public static Comparable<?> getPropertyValue(FastMap<?> fastMap, int fastMapIndex, int propertyIndex) {
      int internalIndex = fastMap.getValueIndex(fastMapIndex, propertyIndex);
      return (Comparable<?>)fastMap.getProperties()[propertyIndex].getPossibleValues().get(internalIndex);
   }
}
