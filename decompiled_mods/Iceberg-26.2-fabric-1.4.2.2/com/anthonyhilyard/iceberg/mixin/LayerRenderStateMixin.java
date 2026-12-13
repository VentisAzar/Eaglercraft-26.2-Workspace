package com.anthonyhilyard.iceberg.mixin;

import com.anthonyhilyard.iceberg.renderer.ILayerRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LayerRenderState.class)
public class LayerRenderStateMixin implements ILayerRenderState {
   @Shadow
   private List<BakedQuad> quads;
   @Shadow
   private FoilType foilType;
   @Shadow
   private IntList tintLayers;
   @Shadow
   private SpecialModelRenderer<Object> specialRenderer;
   @Shadow
   private Object argumentForSpecialRendering;

   @Override
   public void renderWithoutTransform(
      PoseStack poseStack, ItemDisplayContext displayContext, SubmitNodeCollector submitNodeCollector, int packedLight, int overlay, int seed
   ) {
      if (this.specialRenderer != null) {
         this.specialRenderer
            .submit(this.argumentForSpecialRendering, poseStack, submitNodeCollector, packedLight, overlay, this.foilType != FoilType.NONE, seed);
      } else {
         submitNodeCollector.submitItem(poseStack, displayContext, packedLight, overlay, seed, this.tintLayers.toIntArray(), this.quads, this.foilType);
      }
   }
}
