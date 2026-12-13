package com.geckolib.renderer.layer.builtin;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoQuad;
import com.geckolib.cache.model.GeoVertex;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public class CustomBoneTextureGeoLayer<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRenderLayer<T, O, R> {
   protected final String boneName;
   protected final Identifier texture;

   public CustomBoneTextureGeoLayer(GeoRenderer<T, O, R> renderer, String boneName, Identifier texture) {
      super(renderer);
      this.boneName = boneName;
      this.texture = texture;
   }

   public boolean shouldRenderBone(R renderState) {
      return true;
   }

   @Override
   protected Identifier getTextureResource(R renderState) {
      return this.texture;
   }

   protected @Nullable RenderType getRenderType(R renderState, Identifier texture) {
      return this.renderer.getRenderType(renderState, texture);
   }

   @Internal
   @Override
   public void preRender(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      if (renderPassInfo.willRender()) {
         renderPassInfo.addBoneUpdater(
            (var2x, snapshots) -> snapshots.get(this.boneName)
               .filter(snapshot -> snapshot.getBone() instanceof CuboidGeoBone && this.shouldRenderBone(renderPassInfo.renderState()))
               .ifPresent(snapshot -> {
                  boolean skipChildren = snapshot.areChildrenHidden();
                  snapshot.skipRender(true);
                  snapshot.skipChildrenRender(skipChildren);
               })
         );
      }
   }

   @Override
   public void addPerBoneRender(RenderPassInfo<R> renderPassInfo, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
      if (renderPassInfo.willRender() && this.shouldRenderBone(renderPassInfo.renderState())) {
         renderPassInfo.model()
            .getBone(this.boneName)
            .filter(CuboidGeoBone.class::isInstance)
            .ifPresentOrElse(
               bone -> consumer.accept(bone, this::renderBone),
               () -> GeckoLibConstants.LOGGER.error("Unable to find bone for CustomBoneTextureGeoLayer: {}, skipping", this.boneName)
            );
      }
   }

   protected void renderBone(RenderPassInfo<R> renderPassInfo, GeoBone bone, SubmitNodeCollector renderTasks) {
      R renderState = renderPassInfo.renderState();
      Identifier boneTexture = this.getTextureResource(renderState);
      Identifier baseTexture = this.renderer.getTextureLocation(renderState);
      IntIntPair boneTextureSize = RenderUtil.getTextureDimensions(boneTexture);
      IntIntPair baseTextureSize = RenderUtil.getTextureDimensions(baseTexture);
      float widthRatio = (float)baseTextureSize.firstInt() / boneTextureSize.firstInt();
      float heightRatio = (float)baseTextureSize.secondInt() / boneTextureSize.secondInt();
      int packedLight = renderPassInfo.packedLight();
      int packedOverlay = renderPassInfo.packedOverlay();
      int renderColor = renderPassInfo.renderColor();
      RenderType renderType = this.getRenderType(renderState, boneTexture);
      if (renderType != null) {
         renderTasks.submitCustomGeometry(renderPassInfo.poseStack(), renderType, (pose, buffer) -> {
            PoseStack poseStack = renderPassInfo.poseStack();
            poseStack.pushPose();
            poseStack.last().set(pose);
            bone.translateAwayFromPivotPoint(poseStack);

            for (GeoCube cube : ((CuboidGeoBone)bone).cubes) {
               poseStack.pushPose();
               this.renderCube(cube, poseStack, buffer, packedLight, packedOverlay, renderColor, widthRatio, heightRatio);
               poseStack.popPose();
            }

            poseStack.popPose();
         });
      }
   }

   @Internal
   public void renderCube(
      GeoCube cube,
      PoseStack poseStack,
      VertexConsumer vertexConsumer,
      int packedLight,
      int packedOverlay,
      int renderColor,
      float widthRatio,
      float heightRatio
   ) {
      cube.translateToPivotPoint(poseStack);
      cube.rotate(poseStack);
      cube.translateAwayFromPivotPoint(poseStack);
      Matrix3f normalisedPoseState = poseStack.last().normal();
      Matrix4f poseState = poseStack.last().pose();

      for (GeoQuad quad : cube.quads()) {
         if (quad != null) {
            Vector3f normal = normalisedPoseState.transform(quad.normalVec());
            RenderUtil.fixInvertedFlatCube(cube, normal);
            this.renderQuad(quad, poseState, normal, vertexConsumer, packedLight, packedOverlay, renderColor, widthRatio, heightRatio);
         }
      }
   }

   @Internal
   protected void renderQuad(
      GeoQuad quad,
      Matrix4f pose,
      Vector3f normal,
      VertexConsumer vertexConsumer,
      int packedLight,
      int packedOverlay,
      int renderColor,
      float widthRatio,
      float heightRatio
   ) {
      for (GeoVertex vertex : quad.vertices()) {
         Vector4f vector4f = pose.transform(new Vector4f(vertex.posX(), vertex.posY(), vertex.posZ(), 1.0F));
         vertexConsumer.addVertex(
            vector4f.x(),
            vector4f.y(),
            vector4f.z(),
            renderColor,
            vertex.texU() * widthRatio,
            vertex.texV() * heightRatio,
            packedOverlay,
            packedLight,
            normal.x(),
            normal.y(),
            normal.z()
         );
      }
   }
}
