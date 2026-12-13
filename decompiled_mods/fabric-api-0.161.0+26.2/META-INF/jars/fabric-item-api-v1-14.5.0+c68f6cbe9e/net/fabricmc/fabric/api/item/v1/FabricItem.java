package net.fabricmc.fabric.api.item.v1;

import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.impl.item.FabricItemInternals;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentInitializers.Initializer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.apache.commons.lang3.function.TriFunction;
import org.jspecify.annotations.Nullable;

public interface FabricItem {
   default boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
      return true;
   }

   default boolean allowContinuingBlockBreaking(Player player, ItemStack oldStack, ItemStack newStack) {
      return false;
   }

   default @Nullable ItemStackTemplate getCraftingRemainder(ItemStack stack) {
      return ((Item)this).getCraftingRemainder();
   }

   default boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
      return context == EnchantingContext.PRIMARY
         ? ((Enchantment)enchantment.value()).isPrimaryItem(stack)
         : ((Enchantment)enchantment.value()).canEnchant(stack);
   }

   default String getCreatorNamespace(ItemStack stack) {
      Holder<?> holder = stack.typeHolder();
      if ((this instanceof PotionItem || this instanceof TippedArrowItem) && stack.has(DataComponents.POTION_CONTENTS)) {
         Optional<Holder<Potion>> potion = ((PotionContents)stack.get(DataComponents.POTION_CONTENTS)).potion();
         if (potion.isPresent()) {
            holder = potion.get();
         }
      } else if (stack.is(Items.ENCHANTED_BOOK) && stack.has(DataComponents.STORED_ENCHANTMENTS)) {
         Set<Holder<Enchantment>> enchantments = ((ItemEnchantments)stack.get(DataComponents.STORED_ENCHANTMENTS)).keySet();
         if (enchantments.size() == 1) {
            holder = enchantments.iterator().next();
         }
      }

      return ((ResourceKey)holder.unwrapKey().orElseThrow()).identifier().getNamespace();
   }

   interface Properties {
      default <T> net.minecraft.world.item.Item.Properties modifyComponent(
         DataComponentType<T> type, TriFunction<@Nullable T, Provider, ResourceKey<Item>, @Nullable T> modifier
      ) {
         return this.modifyComponents((builder, registries, id) -> builder.set(type, modifier.apply(builder.get(type), registries, id)));
      }

      default net.minecraft.world.item.Item.Properties modifyComponents(Initializer<Item> modifier) {
         net.minecraft.world.item.Item.Properties self = (net.minecraft.world.item.Item.Properties)this;
         self.componentInitializer = self.componentInitializer.andThen(modifier);
         return self;
      }

      default net.minecraft.world.item.Item.Properties equipmentSlot(EquipmentSlotProvider equipmentSlotProvider) {
         FabricItemInternals.computeExtraData((net.minecraft.world.item.Item.Properties)this).equipmentSlot(equipmentSlotProvider);
         return (net.minecraft.world.item.Item.Properties)this;
      }

      default net.minecraft.world.item.Item.Properties customDamage(CustomDamageHandler handler) {
         FabricItemInternals.computeExtraData((net.minecraft.world.item.Item.Properties)this).customDamage(handler);
         return (net.minecraft.world.item.Item.Properties)this;
      }

      default net.minecraft.world.item.Item.Properties modelId(Identifier modelId) {
         return (net.minecraft.world.item.Item.Properties)this;
      }

      default @Nullable ResourceKey<Item> itemId() {
         throw new AssertionError("Implemented in Mixin");
      }
   }
}
