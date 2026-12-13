package cc.cassian.mru.client.util;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class ClientVersionedUtil {
   public static void registerKeyMapping(KeyMapping keyMapping) {
      KeyMappingHelper.registerKeyMapping(keyMapping);
   }

   public static void registerOverlay(Identifier id, Overlay overlay) {
      HudElementRegistry.addFirst(id, overlay::render);
   }
}
