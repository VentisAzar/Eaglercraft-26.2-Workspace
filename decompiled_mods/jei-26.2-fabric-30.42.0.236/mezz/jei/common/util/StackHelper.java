package mezz.jei.common.util;

import java.util.List;
import java.util.Objects;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IStackHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.ISubtypeManager;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.common.ingredients.TypedIngredientUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class StackHelper implements IStackHelper {
   private final ISubtypeManager subtypeManager;

   public StackHelper(ISubtypeManager subtypeManager) {
      this.subtypeManager = subtypeManager;
   }

   @Override
   public boolean isEquivalent(@Nullable ItemStack lhs, @Nullable ItemStack rhs, UidContext context) {
      ErrorUtil.checkNotNull(context, "context");
      if (lhs == rhs) {
         return true;
      }

      if (lhs != null && rhs != null) {
         if (lhs.getItem() != rhs.getItem()) {
            return false;
         }

         Object keyLhs = this.subtypeManager.getSubtypeData(lhs, context);
         Object keyRhs = this.subtypeManager.getSubtypeData(rhs, context);
         return Objects.equals(keyLhs, keyRhs);
      } else {
         return false;
      }
   }

   @Override
   public Object getUidForStack(ItemStack stack, UidContext context) {
      Item item = stack.getItem();
      Object subtypeData = this.subtypeManager.getSubtypeData(stack, context);
      return subtypeData != null ? List.of(item, (Item)subtypeData) : item;
   }

   @Override
   public Object getUidForStack(ITypedIngredient<ItemStack> typedIngredient, UidContext context) {
      ITypedIngredient<ItemStack> checkedIngredient = TypedIngredientUtil.checkTypedIngredientFromApi(typedIngredient);
      Item item = checkedIngredient.getBaseIngredient(VanillaTypes.ITEM_STACK);
      Object subtypeData = this.subtypeManager.getSubtypeData(VanillaTypes.ITEM_STACK, checkedIngredient, context);
      return subtypeData != null ? List.of(item, (Item)subtypeData) : item;
   }

   public boolean hasSubtypes(ItemStack stack) {
      return this.subtypeManager.hasSubtypes(stack);
   }
}
