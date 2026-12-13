package mezz.jei.api.recipe.vanilla;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IJeiAnvilRecipe {
   @Unmodifiable List<ItemStack> getLeftInputs();

   @Unmodifiable List<ItemStack> getRightInputs();

   @Unmodifiable List<ItemStack> getOutputs();

   @Nullable Identifier getUid();
}
