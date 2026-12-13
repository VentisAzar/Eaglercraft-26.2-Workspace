package net.kikoz.mcwbridges.init;

import net.kikoz.mcwbridges.objects.items.Plier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

public class ItemInit {
   public static final ResourceKey<Item> PLIERS_KEY = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mcwbridges", "pliers"));
   public static final Item PLIERS = registerItem(PLIERS_KEY, new Plier(new Properties().setId(PLIERS_KEY)));

   public static Item registerItem(ResourceKey<Item> key, Item item) {
      Registry.register(BuiltInRegistries.ITEM, key, item);
      return item;
   }

   public static void registerModItems() {
   }
}
