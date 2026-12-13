package net.caffeinemc.mods.sodium.client.render.texture;

import java.util.Objects;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jspecify.annotations.NonNull;

public class SpriteUtilImpl implements net.caffeinemc.mods.sodium.api.texture.SpriteUtil {
   @Override
   public void markSpriteActive(@NonNull TextureAtlasSprite sprite) {
      Objects.requireNonNull(sprite);
      ((SpriteContentsExtension)sprite.contents()).sodium$setActive(true);
   }

   @Override
   public boolean hasAnimation(@NonNull TextureAtlasSprite sprite) {
      Objects.requireNonNull(sprite);
      return ((SpriteContentsExtension)sprite.contents()).sodium$hasAnimation();
   }
}
