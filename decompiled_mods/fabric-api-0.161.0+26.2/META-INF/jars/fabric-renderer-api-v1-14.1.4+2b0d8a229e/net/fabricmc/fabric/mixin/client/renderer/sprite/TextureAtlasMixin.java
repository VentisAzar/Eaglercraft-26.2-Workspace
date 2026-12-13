package net.fabricmc.fabric.mixin.client.renderer.sprite;

import java.util.Map;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.FabricTextureAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.SpriteFinder;
import net.fabricmc.fabric.impl.client.renderer.SpriteFinderImpl;
import net.fabricmc.fabric.impl.client.renderer.SpriteLoaderPreparationsExtension;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteLoader.Preparations;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
abstract class TextureAtlasMixin implements FabricTextureAtlas {
   @Shadow
   private Map<Identifier, TextureAtlasSprite> texturesByName;
   @Shadow
   private @Nullable TextureAtlasSprite missingSprite;
   @Unique
   private volatile @Nullable SpriteFinder spriteFinder;

   @Inject(at = @At("RETURN"), method = "upload")
   private void uploadHook(Preparations stitchResult, CallbackInfo ci) {
      this.spriteFinder = ((SpriteLoaderPreparationsExtension)stitchResult).fabric_spriteFinderNullable();
   }

   @Override
   public SpriteFinder spriteFinder() {
      SpriteFinder result = this.spriteFinder;
      if (result == null) {
         synchronized (this) {
            result = this.spriteFinder;
            if (result == null) {
               if (this.missingSprite == null) {
                  throw new IllegalStateException("Tried to create sprite finder, but atlas is not initialized");
               }

               this.spriteFinder = result = new SpriteFinderImpl(this.texturesByName, this.missingSprite);
            }
         }
      }

      return result;
   }
}
