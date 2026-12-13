package com.noxcrew.noxesium.core.fabric.feature;

import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.nms.registry.NmsGameComponentTypes;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;

public class CustomServerCreativeItems {
   private static final ResourceKey<CreativeModeTab> CREATIVE_TAB = ResourceKey.create(
      Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("noxesium", "server_items")
   );

   public CustomServerCreativeItems() {
      Registry.register(
         BuiltInRegistries.CREATIVE_MODE_TAB,
         CREATIVE_TAB,
         FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.noxesium.server_items")).displayItems((parameters, output) -> {
            ArrayList<ItemStack> list = new ArrayList<>();

            for (ItemStack item : (List)GameComponents.getInstance().noxesium$getComponentOr(NmsGameComponentTypes.CUSTOM_CREATIVE_ITEMS, List::of)) {
               if (!item.isEmpty()) {
                  list.add(item);
               }
            }

            output.acceptAll(list);
         }).icon(() -> {
            ItemStack item = new ItemStack(Items.STRUCTURE_BLOCK);
            item.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of("server_items_header"), List.of()));
            return item;
         }).build()
      );
   }
}
