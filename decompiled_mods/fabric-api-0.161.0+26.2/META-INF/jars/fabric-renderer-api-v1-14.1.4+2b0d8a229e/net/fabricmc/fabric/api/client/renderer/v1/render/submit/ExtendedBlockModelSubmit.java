package net.fabricmc.fabric.api.client.renderer.v1.render.submit;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jspecify.annotations.Nullable;

public record ExtendedBlockModelSubmit(
   Pose pose,
   Function<ChunkSectionLayer, @Nullable RenderType> renderTypeFunction,
   List<BlockStateModelPart> modelParts,
   @Nullable Mesh mesh,
   int[] tintLayers,
   int lightCoords,
   int overlayCoords,
   int tintColor,
   @Nullable Pose sheetedDecalPose
) implements TranslucentSubmit {
   public static final FeatureRendererType<ExtendedBlockModelSubmit> TYPE = FeatureRendererType.create("Extended Block Model");

   public float distanceToCameraSq() {
      return TranslucentSubmit.computeDistanceToCameraSq(this.pose.pose(), 0.5F, 0.5F, 0.5F);
   }

   public FeatureRendererType<? extends TranslucentSubmit> featureType() {
      return TYPE;
   }
}
