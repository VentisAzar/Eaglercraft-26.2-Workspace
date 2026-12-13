package com.geckolib.cache;

import com.geckolib.GeckoLibConstants;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BakedAnimations;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public record BakedAnimationCache(Map<Identifier, BakedAnimations> cache) {
   private static final Set<String> MISSING_ANIMATION_ERRORS = ConcurrentHashMap.newKeySet();

   public int size() {
      return this.cache.size();
   }

   public @Nullable Animation getAnimation(Identifier animationFile, Identifier[] fallbackFiles, String animationName) {
      BakedAnimations animations = null;

      for (int i = -1; i < fallbackFiles.length; i++) {
         Identifier path = i == -1 ? animationFile : fallbackFiles[i];
         animations = this.cache.get(path);
         if (animations == null) {
            Identifier strippedPath = stripLegacyPath(path);
            if (!strippedPath.equals(path)) {
               GeckoLibConstants.LOGGER.error("Superfluous prefix or suffix found in animation resource path: '{}'. Should be '{}'", path, strippedPath);
               animations = this.cache.get(animationFile = stripLegacyPath(path));
            }
         }

         if (animations != null) {
            Animation animation = animations.getAnimation(animationName);
            if (animation != null) {
               return animation;
            }
         }
      }

      if (animations == null) {
         if (MISSING_ANIMATION_ERRORS.add(animationFile.toString())) {
            GeckoLibConstants.LOGGER.error("Unable to find animation file '{}'", animationFile);
         }

         return null;
      } else {
         if (MISSING_ANIMATION_ERRORS.add(animationFile + ": " + animationName)) {
            GeckoLibConstants.LOGGER.error("Unable to find animation: '{}' in animation file '{}'", animationName, animationFile);
         }

         return null;
      }
   }

   @Deprecated(forRemoval = true)
   @Internal
   private static Identifier stripLegacyPath(Identifier legacyPath) {
      String path = legacyPath.getPath();
      if (path.startsWith("geckolib/")) {
         path = path.substring(9);
      }

      if (path.startsWith("animations/")) {
         path = path.substring(11);
      }

      if (path.endsWith(".json")) {
         path = path.substring(0, path.length() - 5);
      }

      if (path.endsWith(".animations")) {
         path = path.substring(0, path.length() - 10);
      }

      return !path.equals(legacyPath.getPath()) ? legacyPath.withPath(path) : legacyPath;
   }
}
