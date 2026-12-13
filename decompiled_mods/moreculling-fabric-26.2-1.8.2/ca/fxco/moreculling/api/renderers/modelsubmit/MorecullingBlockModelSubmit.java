package ca.fxco.moreculling.api.renderers.modelsubmit;

import ca.fxco.moreculling.api.renderers.MorecullingBlockModelFeatureRenderer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;

public abstract class MorecullingBlockModelSubmit implements TranslucentSubmit {
   private final Pose pose;
   private final RenderType renderType;
   private final List<BlockStateModelPart> modelParts;
   private final int[] tintLayers;
   private final int lightCoords;
   private final int overlayCoords;
   private final int tintColor;
   private final @Nullable Pose sheetedDecalPose;
   private final Object mesh;

   public MorecullingBlockModelSubmit(
      Pose pose,
      RenderType renderType,
      List<BlockStateModelPart> modelParts,
      int[] tintLayers,
      int lightCoords,
      int overlayCoords,
      int tintColor,
      @Nullable Pose sheetedDecalPose,
      Object mesh
   ) {
      this.pose = pose;
      this.renderType = renderType;
      this.modelParts = modelParts;
      this.tintLayers = tintLayers;
      this.lightCoords = lightCoords;
      this.overlayCoords = overlayCoords;
      this.tintColor = tintColor;
      this.sheetedDecalPose = sheetedDecalPose;
      this.mesh = mesh;
   }

   public abstract boolean shouldCull(Direction var1);

   public Pose pose() {
      return this.pose;
   }

   public RenderType renderType() {
      return this.renderType;
   }

   public List<BlockStateModelPart> modelParts() {
      return this.modelParts;
   }

   public int[] tintLayers() {
      return this.tintLayers;
   }

   public int lightCoords() {
      return this.lightCoords;
   }

   public int overlayCoords() {
      return this.overlayCoords;
   }

   public int tintColor() {
      return this.tintColor;
   }

   public Pose sheetedDecalPose() {
      return this.sheetedDecalPose;
   }

   public Object mesh() {
      return this.mesh;
   }

   public float distanceToCameraSq() {
      return TranslucentSubmit.computeDistanceToCameraSq(this.pose.pose(), 0.5F, 0.5F, 0.5F);
   }

   public FeatureRendererType<MorecullingBlockModelSubmit> featureType() {
      return MorecullingBlockModelFeatureRenderer.TYPE;
   }
}
