package net.fabricmc.fabric.impl.client.rendering;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.mixin.client.rendering.AtlasManagerAccessor;
import net.minecraft.client.resources.model.sprite.AtlasManager.AtlasConfig;
import net.minecraft.resources.Identifier;

public final class AtlasRegistryImpl {
   private static final List<AtlasConfig> REGISTERED_CONFIGS = new ArrayList<>();
   private static final Set<Identifier> REGISTERED_TEXTURES = new HashSet<>();
   private static final Set<Identifier> REGISTERED_ATLASES = new HashSet<>();
   private static boolean frozen;

   public static void register(AtlasConfig config) {
      Objects.requireNonNull(config, "config must not be null");
      if (frozen) {
         throw new IllegalStateException("The atlas registry has already been finalized.");
      }

      if (REGISTERED_TEXTURES.contains(config.textureId())) {
         throw new IllegalArgumentException("An atlas with texture " + config.textureId() + " has already been registered.");
      }

      if (REGISTERED_ATLASES.contains(config.definitionLocation())) {
         throw new IllegalArgumentException("Atlas " + config.definitionLocation() + " has already been registered.");
      }

      REGISTERED_CONFIGS.add(config);
      REGISTERED_ATLASES.add(config.definitionLocation());
      REGISTERED_TEXTURES.add(config.textureId());
   }

   public static Identifier generateTextureLocation(Identifier atlasId) {
      Objects.requireNonNull(atlasId, "atlasId must not be null");
      return atlasId.withPath(path -> "textures/atlas/" + path + ".png");
   }

   public static List<AtlasConfig> getAtlases() {
      return List.copyOf(REGISTERED_CONFIGS);
   }

   public static List<AtlasConfig> finalizeConfigs() {
      frozen = true;
      return getAtlases();
   }

   private AtlasRegistryImpl() {
   }

   static {
      for (AtlasConfig knownAtlas : AtlasManagerAccessor.getKnownAtlases()) {
         REGISTERED_TEXTURES.add(knownAtlas.textureId());
         REGISTERED_ATLASES.add(knownAtlas.definitionLocation());
      }
   }
}
