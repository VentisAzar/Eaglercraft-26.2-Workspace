package net.raphimc.immediatelyfast.feature.sign_text_buffering;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.util.RenderTargetTexture;
import org.joml.Vector4f;

public class SignAtlasRenderTarget extends TextureTarget implements AutoCloseable {
   private static final Vector4f CLEAR_COLOR = new Vector4f(0.0F);
   public static final int ATLAS_SIZE = ImmediatelyFast.config.experimental_sign_atlas_size;
   private final int id;
   private final Identifier textureId;
   private final SignAtlasRenderTarget.Slot rootSlot;

   public SignAtlasRenderTarget(int id) {
      super("ImmediatelyFast Sign Atlas", ATLAS_SIZE, ATLAS_SIZE, true, GpuFormat.RGBA8_UNORM);
      this.id = id;
      this.textureId = Identifier.fromNamespaceAndPath("immediatelyfast", "sign_atlas/" + id);
      Minecraft.getInstance().getTextureManager().register(this.textureId, new RenderTargetTexture(this));
      this.rootSlot = new SignAtlasRenderTarget.Slot(null, 0, 0, ATLAS_SIZE, ATLAS_SIZE);
   }

   public SignAtlasRenderTarget.Slot findSlot(int width, int height) {
      return this.rootSlot.findSlot(width, height);
   }

   public void clear() {
      RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.getColorTexture(), CLEAR_COLOR, this.getDepthTexture(), 0.0);
      this.rootSlot.subSlot1 = null;
      this.rootSlot.subSlot2 = null;
   }

   public int getId() {
      return this.id;
   }

   public Identifier getTextureId() {
      return this.textureId;
   }

   @Override
   public void close() {
      Minecraft.getInstance().getTextureManager().release(this.textureId);
      this.destroyBuffers();
   }

   public class Slot {
      public final int x;
      public final int y;
      public final int width;
      public final int height;
      public final SignAtlasRenderTarget.Slot parentSlot;
      public SignAtlasRenderTarget.Slot subSlot1;
      public SignAtlasRenderTarget.Slot subSlot2;
      public boolean occupied;

      public Slot(final SignAtlasRenderTarget.Slot parentSlot, final int x, final int y, final int width, final int height) {
         this.parentSlot = parentSlot;
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
      }

      public void markFree() {
         if (this.subSlot1 != null || this.subSlot2 != null) {
            throw new UnsupportedOperationException("Cannot mark slot as free if it has sub slots");
         }

         if (!this.occupied) {
            throw new UnsupportedOperationException("Cannot mark slot as free if it is not occupied");
         }

         this.occupied = false;
         removeUnoccupiedSubSlots(this);
         RenderSystem.getDevice()
            .createCommandEncoder()
            .clearColorAndDepthTextures(
               SignAtlasRenderTarget.this.getColorTexture(),
               SignAtlasRenderTarget.CLEAR_COLOR,
               SignAtlasRenderTarget.this.getDepthTexture(),
               0.0,
               this.x,
               SignAtlasRenderTarget.ATLAS_SIZE - this.y - this.height,
               this.width,
               this.height
            );
      }

      public SignAtlasRenderTarget.Slot findSlot(int width, int height) {
         if (this.subSlot1 != null && this.subSlot2 != null) {
            SignAtlasRenderTarget.Slot slot = this.subSlot1.findSlot(width, height);
            if (slot == null) {
               slot = this.subSlot2.findSlot(width, height);
            }

            return slot;
         } else {
            if (this.occupied) {
               return null;
            }

            if (width > this.width || height > this.height) {
               return null;
            }

            if (width == this.width && height == this.height) {
               this.occupied = true;
               return this;
            }

            int k = this.width - width;
            int l = this.height - height;
            if (k > l) {
               this.subSlot1 = SignAtlasRenderTarget.this.new Slot(this, this.x, this.y, width, this.height);
               this.subSlot2 = SignAtlasRenderTarget.this.new Slot(this, this.x + width, this.y, this.width - width, this.height);
            } else {
               this.subSlot1 = SignAtlasRenderTarget.this.new Slot(this, this.x, this.y, this.width, height);
               this.subSlot2 = SignAtlasRenderTarget.this.new Slot(this, this.x, this.y + height, this.width, this.height - height);
            }

            return this.subSlot1.findSlot(width, height);
         }
      }

      private static void removeUnoccupiedSubSlots(SignAtlasRenderTarget.Slot slot) {
         if (slot != null) {
            removeUnoccupiedSubSlots(slot.parentSlot);
            boolean subSlot1Unoccupied = slot.subSlot1 != null && !hasOccupiedSlot(slot.subSlot1);
            boolean subSlot2Unoccupied = slot.subSlot2 != null && !hasOccupiedSlot(slot.subSlot2);
            if (subSlot1Unoccupied && subSlot2Unoccupied) {
               slot.subSlot1 = null;
               slot.subSlot2 = null;
            }
         }
      }

      private static boolean hasOccupiedSlot(SignAtlasRenderTarget.Slot slot) {
         if (slot == null) {
            return false;
         } else {
            return slot.occupied ? true : hasOccupiedSlot(slot.subSlot1) || hasOccupiedSlot(slot.subSlot2);
         }
      }
   }
}
