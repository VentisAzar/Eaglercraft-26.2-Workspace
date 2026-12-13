package net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlas;
import net.raphimc.immediatelyfast.injection.interfaces.IMapTextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.resources.MapTextureManager$MapInstance")
public abstract class MixinMapTextureManager_MapInstance {
   @Shadow
   @Final
   private DynamicTexture texture;
   @Unique
   private AbstractTexture immediatelyFast$atlasTexture;
   @Unique
   private int immediatelyFast$atlasX;
   @Unique
   private int immediatelyFast$atlasY;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void getAtlasParameters(MapTextureManager mapTextureManager, int id, MapItemSavedData data, CallbackInfo ci) {
      int location = ((IMapTextureManager)mapTextureManager).immediatelyFast$getAtlasLocation(id);
      if (location != -1) {
         this.immediatelyFast$atlasTexture = ((IMapTextureManager)mapTextureManager)
            .immediatelyFast$getAtlas(MapAtlas.getAtlasIdFromLocation(location))
            .getTexture();
         this.immediatelyFast$atlasX = MapAtlas.getAtlasXFromLocation(location) * 128;
         this.immediatelyFast$atlasY = MapAtlas.getAtlasYFromLocation(location) * 128;
      }
   }

   @Inject(
      method = "updateTextureIfNeeded",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V", shift = Shift.AFTER)
   )
   private void updateAtlasTexture(CallbackInfo ci) {
      if (this.immediatelyFast$atlasTexture != null) {
         RenderSystem.getDevice()
            .createCommandEncoder()
            .writeToTexture(
               this.immediatelyFast$atlasTexture.getTexture(), this.texture.getPixels(), 0, 0, this.immediatelyFast$atlasX, this.immediatelyFast$atlasY
            );
      }
   }
}
