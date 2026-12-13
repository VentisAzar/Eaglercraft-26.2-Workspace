package net.fabricmc.fabric.api.client.renderer.v1.render.submit;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.world.item.ItemDisplayContext;

public record ExtendedItemSubmit(
   Pose pose,
   ItemDisplayContext displayContext,
   int lightCoords,
   int overlayCoords,
   int outlineColor,
   int[] tintLayers,
   List<BakedQuad> quads,
   MeshView mesh,
   FoilType foilType
) implements TranslucentSubmit {
   public static final FeatureRendererType<ExtendedItemSubmit> TYPE = FeatureRendererType.create("Extended Item");

   public boolean hasTranslucency() {
      for (BakedQuad quad : this.quads()) {
         if (quad.materialInfo().itemRenderType().hasBlending()) {
            return true;
         }
      }

      var quadInspector = new Consumer<QuadView>() {
         private boolean translucent = false;

         public void accept(QuadView quad) {
            if (quad.itemRenderType().hasBlending()) {
               this.translucent = true;
            }
         }
      };
      this.mesh.forEach(quadInspector);
      return quadInspector.translucent;
   }

   public float distanceToCameraSq() {
      return TranslucentSubmit.computeDistanceToCameraSq(this.pose.pose());
   }

   public FeatureRendererType<? extends TranslucentSubmit> featureType() {
      return TYPE;
   }
}
