package mezz.jei.library.plugins.vanilla.anvil;

import java.util.List;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record AnvilRecipe(List<ItemStack> leftInputs, List<ItemStack> rightInputs, List<ItemStack> outputs, @Nullable Identifier uid) implements IJeiAnvilRecipe {
   @Override
   public List<ItemStack> getLeftInputs() {
      return this.leftInputs;
   }

   @Override
   public List<ItemStack> getRightInputs() {
      return this.rightInputs;
   }

   @Override
   public List<ItemStack> getOutputs() {
      return this.outputs;
   }

   @Override
   public @Nullable Identifier getUid() {
      return this.uid;
   }
}
