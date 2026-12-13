package dev.architectury.registry.client.keymappings.fabric;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class KeyMappingRegistryImpl {
   public static void register(KeyMapping mapping) {
      KeyMappingHelper.registerKeyMapping(mapping);
   }
}
