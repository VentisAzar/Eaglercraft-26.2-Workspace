package mezz.jei.api.recipe.vanilla;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IJeiGrindstoneRecipe {
   @Unmodifiable List<ItemStack> getTopInputs();

   @Unmodifiable List<ItemStack> getBottomInputs();

   @Unmodifiable List<ItemStack> getOutputs();

   int getMinXpReward();

   int getMaxXpReward();

   @Nullable Identifier getUid();

   @Unmodifiable boolean isOutputRenderOnly();
}
