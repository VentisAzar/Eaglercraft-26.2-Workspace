package com.noxcrew.noxesium.core.fabric.mixin.feature.item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.noxcrew.noxesium.core.feature.item.Hoverable;
import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerScreen.class)
public abstract class HighlightableSlotMixin {
   @Shadow
   @Nullable
   protected Slot hoveredSlot;

   @WrapOperation(
      method = "extractSlotHighlightBack",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
      )
   )
   public void updateBackHighlight(
      GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier identifier, int i, int j, int k, int l, Operation<Void> original
   ) {
      Slot slot = this.hoveredSlot;
      if (slot != null && slot.getItem() != null) {
         Hoverable highlightable = (Hoverable)slot.getItem().noxesium$getComponent(CommonItemComponentTypes.HOVERABLE);
         if (highlightable != null) {
            if (highlightable.hoverable()) {
               original.call(
                  new Object[]{instance, renderPipeline, highlightable.backSprite().map(it -> Identifier.parse(it.asString())).orElse(identifier), i, j, k, l}
               );
            }

            return;
         }
      }

      original.call(new Object[]{instance, renderPipeline, identifier, i, j, k, l});
   }

   @WrapOperation(
      method = "extractSlotHighlightFront",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
      )
   )
   public void updateFrontHighlight(
      GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier identifier, int i, int j, int k, int l, Operation<Void> original
   ) {
      Slot slot = this.hoveredSlot;
      if (slot != null && slot.getItem() != null) {
         Hoverable highlightable = (Hoverable)slot.getItem().noxesium$getComponent(CommonItemComponentTypes.HOVERABLE);
         if (highlightable != null) {
            if (highlightable.hoverable()) {
               original.call(
                  new Object[]{instance, renderPipeline, highlightable.frontSprite().map(it -> Identifier.parse(it.asString())).orElse(identifier), i, j, k, l}
               );
            }

            return;
         }
      }

      original.call(new Object[]{instance, renderPipeline, identifier, i, j, k, l});
   }
}
