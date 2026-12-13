package net.caffeinemc.mods.sodium.mixin.features.textures.scan;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.TextureAtlasSpriteExtension;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents.AnimationState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextureAtlasSprite.class)
public class TextureAtlasSpriteMixin implements TextureAtlasSpriteExtension {
   @Unique
   private boolean hasUnknownImageContents;

   @WrapOperation(
      method = "createAnimationState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/SpriteContents;createAnimationState(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;I)Lnet/minecraft/client/renderer/texture/SpriteContents$AnimationState;"
      )
   )
   private AnimationState hookTickerInstantiation(SpriteContents instance, GpuBufferSlice uboSlice, int spriteUboSize, Operation<AnimationState> original) {
      AnimationState ticker = (AnimationState)original.call(new Object[]{instance, uboSlice, spriteUboSize});
      if (ticker != null && !AnimationState.class.equals(ticker.getClass())) {
         this.hasUnknownImageContents = true;
      }

      return ticker;
   }

   @Override
   public boolean sodium$hasUnknownImageContents() {
      return this.hasUnknownImageContents;
   }
}
