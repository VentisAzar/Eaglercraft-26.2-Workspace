package net.raphimc.immediatelyfast.injection.mixins.batch_animated_item_updates;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.Set;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.raphimc.immediatelyfast.feature.batch_animated_item_updates.AnimatedItemAtlas;
import net.raphimc.immediatelyfast.injection.interfaces.IGuiRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public abstract class MixinGuiRenderer implements IGuiRenderer {
   @Shadow
   @Final
   private GuiRenderState renderState;
   @Shadow
   @Final
   private FeatureRenderDispatcher featureRenderDispatcher;
   @Shadow
   private int cachedGuiScale;
   @Unique
   private AnimatedItemAtlas immediatelyFast$animatedItemAtlas;
   @Unique
   private boolean immediatelyFast$useAnimatedItemAtlas;

   @Inject(
      method = "prepareItemElements",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;prepareItemAtlas(Ljava/util/Set;I)Lnet/minecraft/client/gui/render/GuiItemAtlas;"
      )
   )
   private void prepareAnimatedItemAtlas(CallbackInfo ci) {
      ObjectSet<Object> animatedItemModelIdentities = new ObjectOpenHashSet();
      this.renderState.forEachItem(itemRenderState -> {
         TrackingItemStackRenderState itemStackRenderState = itemRenderState.itemStackRenderState();
         if (itemRenderState.oversizedItemBounds() == null && itemStackRenderState.isAnimated()) {
            animatedItemModelIdentities.add(itemStackRenderState.getModelIdentity());
         }
      });
      this.immediatelyFast$useAnimatedItemAtlas = this.immediatelyFast$prepareAnimatedItemAtlas(animatedItemModelIdentities, 16 * this.cachedGuiScale);
   }

   @ModifyReceiver(
      method = "lambda$prepareItemElements$0",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiItemAtlas;getOrUpdate(Lnet/minecraft/client/renderer/item/TrackingItemStackRenderState;)Lnet/minecraft/client/gui/render/GuiItemAtlas$SlotView;"
      )
   )
   private GuiItemAtlas useAnimatedItemAtlas(GuiItemAtlas instance, TrackingItemStackRenderState item) {
      return this.immediatelyFast$useAnimatedItemAtlas && item.isAnimated() ? this.immediatelyFast$animatedItemAtlas : instance;
   }

   @Inject(method = "endFrame", at = @At("RETURN"))
   private void endAnimatedItemAtlasFrame(CallbackInfo ci) {
      if (this.immediatelyFast$animatedItemAtlas != null) {
         this.immediatelyFast$animatedItemAtlas.endFrame();
      }
   }

   @Inject(method = "invalidateItemAtlas", at = @At("RETURN"))
   private void invalidateAnimatedItemAtlas(CallbackInfo ci) {
      this.immediatelyFast$closeAnimatedItemAtlas();
   }

   @Inject(method = "close", at = @At("RETURN"))
   private void closeAnimatedItemAtlas(CallbackInfo ci) {
      this.immediatelyFast$closeAnimatedItemAtlas();
   }

   @Unique
   private boolean immediatelyFast$prepareAnimatedItemAtlas(Set<Object> animatedItemsInFrame, int slotTextureSize) {
      if (animatedItemsInFrame.size() < 3) {
         return false;
      }

      int newTextureSize = AnimatedItemAtlas.computeTextureSizeFor(slotTextureSize, animatedItemsInFrame.size());
      if (this.immediatelyFast$animatedItemAtlas == null
         || newTextureSize > this.immediatelyFast$animatedItemAtlas.textureSize()
         || newTextureSize < this.immediatelyFast$animatedItemAtlas.textureSize() / 4) {
         this.immediatelyFast$closeAnimatedItemAtlas();
         this.immediatelyFast$animatedItemAtlas = new AnimatedItemAtlas(this.featureRenderDispatcher, newTextureSize, slotTextureSize);
      }

      return this.immediatelyFast$animatedItemAtlas.tryPrepareFor(animatedItemsInFrame);
   }

   @Unique
   private void immediatelyFast$closeAnimatedItemAtlas() {
      if (this.immediatelyFast$animatedItemAtlas != null) {
         this.immediatelyFast$animatedItemAtlas.close();
         this.immediatelyFast$animatedItemAtlas = null;
      }
   }

   @Override
   public AnimatedItemAtlas immediatelyFast$getAnimatedItemAtlas() {
      return this.immediatelyFast$animatedItemAtlas;
   }
}
