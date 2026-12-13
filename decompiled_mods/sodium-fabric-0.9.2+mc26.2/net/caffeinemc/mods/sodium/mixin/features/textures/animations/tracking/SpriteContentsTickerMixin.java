package net.caffeinemc.mods.sodium.mixin.features.textures.animations.tracking;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.render.texture.SpriteContentsExtension;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteContents.AnimatedTexture;
import net.minecraft.client.renderer.texture.SpriteContents.AnimationState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnimationState.class)
public class SpriteContentsTickerMixin {
   @Shadow
   @Final
   private AnimatedTexture animationInfo;
   @Shadow
   private int frame;
   @Unique
   private SpriteContents parent;
   @Unique
   private boolean hasUploadedAllOnce = false;
   @Unique
   private boolean wasActiveThisTick = false;

   @Inject(method = "<init>", at = @At("RETURN"))
   public void assignParent(
      SpriteContents this$0,
      AnimatedTexture animationInfo,
      Int2ObjectMap<GpuTextureView> frameTexturesByIndex,
      GpuBufferSlice[] spriteUbosByMip,
      CallbackInfo ci
   ) {
      this.parent = this$0;
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void captureActiveState(CallbackInfo ci) {
      SpriteContentsExtension parent = (SpriteContentsExtension)this.parent;
      this.wasActiveThisTick = parent.sodium$isActive();
      parent.sodium$setActive(false);
   }

   @Inject(method = "needsToDraw", at = @At("HEAD"), cancellable = true)
   private void preTick(CallbackInfoReturnable<Boolean> cir) {
      boolean onDemand = SodiumClientMod.options().performance.animateOnlyVisibleTextures;
      if (!this.hasUploadedAllOnce) {
         if (this.frame != this.animationInfo.frames.size() - 1) {
            return;
         }

         this.hasUploadedAllOnce = true;
      }

      if (onDemand && !this.wasActiveThisTick) {
         cir.setReturnValue(false);
      }
   }
}
