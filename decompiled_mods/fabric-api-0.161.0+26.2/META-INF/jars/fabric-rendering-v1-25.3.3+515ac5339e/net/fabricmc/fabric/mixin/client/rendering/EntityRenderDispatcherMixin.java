package net.fabricmc.fabric.mixin.client.rendering;

import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.impl.client.rendering.ArmorRendererRegistryImpl;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
class EntityRenderDispatcherMixin {
   @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
   private void createArmorRenderers(ResourceManager manager, CallbackInfo ci, @Local(name = "context") Context context) {
      ArmorRendererRegistryImpl.createArmorRenderers(context);
   }
}
