package com.noxcrew.noxesium.core.fabric.feature;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;

public class NoxesiumKeybinds {
   public final KeyMapping keyDebugNoxesium = this.register("key.debug.noxesium", Type.KEYSYM, 87, Category.DEBUG);

   private KeyMapping register(String translationKey, Type type, int code, Category category) {
      KeyMapping keyMapping = new KeyMapping(translationKey, type, code, category);
      KeyMappingHelper.registerKeyMapping(keyMapping);
      return keyMapping;
   }
}
