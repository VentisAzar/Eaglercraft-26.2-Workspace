package mezz.jei.library.plugins.vanilla.ingredients.subtypes;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.LightBlock;
import org.jspecify.annotations.Nullable;

public class LightSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
   public static final LightSubtypeInterpreter INSTANCE = new LightSubtypeInterpreter();

   private LightSubtypeInterpreter() {
   }

   public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
      BlockItemStateProperties properties = (BlockItemStateProperties)ingredient.get(DataComponents.BLOCK_STATE);
      return properties == null ? null : properties.get(LightBlock.LEVEL);
   }
}
