package com.geckolib.mixin.client;

import com.geckolib.renderer.texture.GeckoLibAnimatedTexture;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TextureManager.class, priority = 2000)
public abstract class TextureManagerMixin {
   @Shadow
   protected abstract TextureContents loadContentsSafe(Identifier var1, ReloadableTexture var2);

   @Shadow
   public abstract void register(Identifier var1, AbstractTexture var2);

   @WrapOperation(
      method = "getTexture(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/AbstractTexture;",
      at = @At(value = "NEW", target = "(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/SimpleTexture;"),
      require = 0
   )
   private SimpleTexture geckolib$replaceAnimatableTexture(Identifier location, Operation<SimpleTexture> original) {
      GeckoLibAnimatedTexture animatableTexture = new GeckoLibAnimatedTexture(location);
      TextureContents contents = this.loadContentsSafe(location, animatableTexture);
      if (animatableTexture.isAnimated()) {
         animatableTexture.apply(contents);
         this.register(location, animatableTexture);
         return animatableTexture;
      } else {
         contents.close();
         return (SimpleTexture)original.call(new Object[]{location});
      }
   }

   @WrapWithCondition(
      method = "getTexture(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/AbstractTexture;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/TextureManager;registerAndLoad(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/renderer/texture/ReloadableTexture;)V"
      ),
      require = 0
   )
   private boolean geckolib$skipAnimatableTextureRegistration(TextureManager textureManager, Identifier id, ReloadableTexture texture) {
      return !(texture instanceof GeckoLibAnimatedTexture);
   }
}
