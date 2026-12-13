package net.fabricmc.fabric.mixin.debug.client;

import java.util.List;
import net.fabricmc.fabric.impl.debug.client.renderer.DebugRendererRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
abstract class DebugRendererMixin {
   @Shadow
   @Final
   private List<SimpleDebugRenderer> renderers;

   private DebugRendererMixin() {
   }

   @Inject(method = "refreshRendererList", at = @At("RETURN"))
   private void registerRenderers(CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();

      for (DebugRendererRegistryImpl.Entry entry : DebugRendererRegistryImpl.RENDERERS) {
         this.renderers.add(entry.rendererFactory().create(minecraft));
      }
   }
}
