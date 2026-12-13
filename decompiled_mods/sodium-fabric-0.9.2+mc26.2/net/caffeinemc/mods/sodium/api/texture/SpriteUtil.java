package net.caffeinemc.mods.sodium.api.texture;

import net.caffeinemc.mods.sodium.api.internal.DependencyInjection;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jspecify.annotations.NonNull;

@Experimental
public interface SpriteUtil {
   SpriteUtil INSTANCE = DependencyInjection.load(SpriteUtil.class, "net.caffeinemc.mods.sodium.client.render.texture.SpriteUtilImpl");

   void markSpriteActive(@NonNull TextureAtlasSprite var1);

   boolean hasAnimation(@NonNull TextureAtlasSprite var1);
}
