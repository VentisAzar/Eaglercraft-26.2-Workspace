package net.raphimc.immediatelyfast.feature.batch_animated_item_updates;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.DynamicAtlasAllocator.Slot;
import net.minecraft.client.gui.render.GuiItemAtlas.SlotView;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.util.Mth;

public class AnimatedItemAtlas extends GuiItemAtlas {
   private static final int MINIMUM_TEXTURE_SIZE = 128;
   private int lastUsedSlotCount;

   public static int computeTextureSizeFor(int slotTextureSize, int requiredSlotCount) {
      int preferredSlotCount = requiredSlotCount + requiredSlotCount / 2;
      int atlasSize = Mth.smallestSquareSide(preferredSlotCount);
      return Math.clamp(
         Mth.smallestEncompassingPowerOfTwo(atlasSize * slotTextureSize),
         128,
         RenderSystem.getDevice().getDeviceInfo().limits().maxTextureSizeForFormat(GpuFormat.RGBA8_UNORM)
      );
   }

   public AnimatedItemAtlas(FeatureRenderDispatcher featureRenderDispatcher, int textureSize, int slotTextureSize) {
      super(featureRenderDispatcher, textureSize, slotTextureSize);
   }

   public SlotView getOrUpdate(TrackingItemStackRenderState item) {
      if (!item.isAnimated()) {
         throw new IllegalArgumentException("Item is not animated");
      } else {
         return super.getOrUpdate(item);
      }
   }

   public void endFrame() {
      this.lastUsedSlotCount = this.allocator.usedSlotByKey.size();
      if (this.lastUsedSlotCount > 0) {
         RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.texture, GuiRenderer.CLEAR_COLOR, this.depthTexture, 0.0);

         for (Slot slot : this.allocator.usedSlotByKey.values()) {
            slot.fresh = true;
         }
      }

      super.endFrame();
   }

   public int getLastUsedSlotCount() {
      return this.lastUsedSlotCount;
   }
}
