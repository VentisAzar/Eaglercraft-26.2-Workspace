package mezz.jei.common.platform;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.FuelValues;
import org.jspecify.annotations.Nullable;

public interface IPlatformItemStackHelper {
   int getBurnTime(ItemStack var1, RecipeType<?> var2, FuelValues var3);

   Optional<String> getCreatorModId(ItemStack var1);

   List<Component> gatherTooltipLines(ItemStack var1, TooltipContext var2, @Nullable Player var3, TooltipFlag var4);

   default ItemAttributeModifiers getItemAttributeModifiers(ItemStack stack) {
      return (ItemAttributeModifiers)stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
   }

   boolean canEnchant(Holder<Enchantment> var1, ItemStack var2);
}
