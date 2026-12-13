package net.raphimc.immediatelyfast.injection.mixins.font_atlas_resizing;

import net.minecraft.client.gui.font.FontTexture;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FontTexture.class)
public abstract class MixinFontTexture {
   @Unique
   private boolean immediatelyFast$shouldResizeFontAtlas;
   @Unique
   private int immediatelyFast$fontAtlasSize;

   @Inject(method = "<init>", at = @At("CTOR_HEAD"))
   private void cacheConfigState(CallbackInfo ci) {
      this.immediatelyFast$shouldResizeFontAtlas = ImmediatelyFast.runtimeConfig.font_atlas_resizing;
      this.immediatelyFast$fontAtlasSize = ImmediatelyFast.config.font_atlas_size;
   }

   @ModifyConstant(method = "*", constant = @Constant(intValue = 256))
   private int modifyTextureSize(int original) {
      return this.immediatelyFast$shouldResizeFontAtlas ? this.immediatelyFast$fontAtlasSize : 256;
   }

   @ModifyConstant(method = "*", constant = @Constant(floatValue = 256.0F))
   private float modifyTextureSize(float original) {
      return this.immediatelyFast$shouldResizeFontAtlas ? this.immediatelyFast$fontAtlasSize : 256.0F;
   }
}
