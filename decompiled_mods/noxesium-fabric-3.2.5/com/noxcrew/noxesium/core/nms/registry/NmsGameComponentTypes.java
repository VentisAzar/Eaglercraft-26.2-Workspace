package com.noxcrew.noxesium.core.nms.registry;

import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.api.registry.RegistryCollection;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public class NmsGameComponentTypes {
   public static final RegistryCollection<NoxesiumComponentType<?>> INSTANCE = new RegistryCollection(NoxesiumRegistries.GAME_COMPONENTS);
   public static NoxesiumComponentType<ItemStack> HAND_ITEM_OVERRIDE = register("hand_item_override", ItemStack.class);
   public static NoxesiumComponentType<List<ItemStack>> CUSTOM_CREATIVE_ITEMS = register("custom_creative_items", List.class);

   private static <T, R> NoxesiumComponentType<T> register(String key, Class<R> clazz) {
      return NoxesiumRegistries.register(INSTANCE, "noxesium", key, clazz);
   }
}
