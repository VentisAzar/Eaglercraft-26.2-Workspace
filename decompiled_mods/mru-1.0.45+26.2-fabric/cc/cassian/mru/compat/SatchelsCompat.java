package cc.cassian.mru.compat;

import java.util.stream.Stream;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.ItemStack;
import net.rose.satchels.common.data_component.SatchelContentsDataComponent;
import net.rose.satchels.common.init.ModDataComponents;

public class SatchelsCompat {
   public static Stream<ItemStack> getContents(DataComponentMap components) {
      return isSatchel(components) ? ((SatchelContentsDataComponent)components.get(ModDataComponents.SATCHEL_CONTENTS)).stacks().stream() : Stream.empty();
   }

   public static boolean isSatchel(DataComponentMap stack) {
      return stack.has(ModDataComponents.SATCHEL_CONTENTS);
   }
}
