package net.fabricmc.fabric.api.client.rendering.v1;

import java.util.List;
import net.fabricmc.fabric.impl.client.rendering.AtlasRegistryImpl;
import net.minecraft.client.resources.model.sprite.AtlasManager.AtlasConfig;
import net.minecraft.resources.Identifier;

public final class AtlasRegistry {
   public static void register(AtlasConfig config) {
      AtlasRegistryImpl.register(config);
   }

   public static Identifier generateTextureLocation(Identifier atlasId) {
      return AtlasRegistryImpl.generateTextureLocation(atlasId);
   }

   public static List<AtlasConfig> getAtlases() {
      return AtlasRegistryImpl.getAtlases();
   }

   private AtlasRegistry() {
   }
}
