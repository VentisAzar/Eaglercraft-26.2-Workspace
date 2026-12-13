package net.fabricmc.fabric.api.item.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantment.Builder;

public final class EnchantmentEvents {
   public static final Event<EnchantmentEvents.AllowEnchanting> ALLOW_ENCHANTING = EventFactory.createArrayBacked(
      EnchantmentEvents.AllowEnchanting.class, callbacks -> (enchantment, target, context) -> {
         for (EnchantmentEvents.AllowEnchanting callback : callbacks) {
            TriState result = callback.allowEnchanting(enchantment, target, context);
            if (result != TriState.DEFAULT) {
               return result;
            }
         }

         return TriState.DEFAULT;
      }
   );
   @Deprecated
   public static final Event<EnchantmentEvents.Modify> MODIFY = EventFactory.createArrayBacked(
      EnchantmentEvents.Modify.class, callbacks -> (key, builder, source) -> {
         for (EnchantmentEvents.Modify callback : callbacks) {
            callback.modify(key, builder, source);
         }
      }
   );
   public static final Event<EnchantmentEvents.ModifyWithLookup> MODIFY_WITH_LOOKUP = EventFactory.createArrayBacked(
      EnchantmentEvents.ModifyWithLookup.class, callbacks -> (key, builder, source, registries) -> {
         for (EnchantmentEvents.ModifyWithLookup callback : callbacks) {
            callback.modify(key, builder, source, registries);
         }
      }
   );

   private EnchantmentEvents() {
   }

   @FunctionalInterface
   public interface AllowEnchanting {
      TriState allowEnchanting(Holder<Enchantment> var1, ItemStack var2, EnchantingContext var3);
   }

   @FunctionalInterface
   @Deprecated
   public interface Modify {
      void modify(ResourceKey<Enchantment> var1, Builder var2, EnchantmentSource var3);
   }

   @FunctionalInterface
   public interface ModifyWithLookup {
      void modify(ResourceKey<Enchantment> var1, Builder var2, EnchantmentSource var3, RegistryInfoLookup var4);
   }
}
