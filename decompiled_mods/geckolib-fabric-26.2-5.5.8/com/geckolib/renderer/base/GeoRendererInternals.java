package com.geckolib.renderer.base;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationProcessor;
import com.geckolib.animation.state.ControllerState;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.util.ClientUtil;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jspecify.annotations.Nullable;

public sealed interface GeoRendererInternals<T extends GeoAnimatable, O, R extends GeoRenderState> permits GeoRenderer {
   GeoModel<T> getGeoModel();

   default List<GeoRenderLayer<T, O, R>> getRenderLayers() {
      return List.of();
   }

   int getRenderColor(T var1, @Nullable O var2, float var3);

   int getPackedOverlay(T var1, @Nullable O var2, float var3, float var4);

   @OverrideOnly
   default long getInstanceId(T animatable, @Nullable O relatedObject) {
      return animatable.hashCode();
   }

   default Identifier getTextureLocation(R renderState) {
      return this.getGeoModel().getTextureResource(renderState);
   }

   @Internal
   default void captureDefaultRenderState(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
      long instanceId = this.getInstanceId(animatable, relatedObject);
      renderState.addGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, instanceId);
      renderState.addGeckolibData(DataTickets.ANIMATABLE_MANAGER, animatable.getAnimatableInstanceCache().getManagerForId(instanceId));
      renderState.addGeckolibData(DataTickets.PARTIAL_TICK, partialTick);
      renderState.addGeckolibData(DataTickets.RENDER_COLOR, this.getRenderColor(animatable, relatedObject, partialTick));
      renderState.addGeckolibData(DataTickets.PACKED_OVERLAY, this.getPackedOverlay(animatable, relatedObject, 0.0F, partialTick));
      renderState.addGeckolibData(DataTickets.IS_MOVING, false);
      renderState.addGeckolibData(DataTickets.ANIMATABLE_CLASS, (Class<? extends GeoAnimatable>)animatable.getClass());
      if (!DataTickets.TICK.canExtractFrom(renderState)) {
         renderState.addGeckolibData(DataTickets.TICK, ClientUtil.getCurrentTick(partialTick));
      }
   }

   R createRenderState(T var1, @Nullable O var2);

   @OverrideOnly
   void addRenderData(T var1, @Nullable O var2, R var3, float var4);

   void setMolangQueryValues(T var1, @Nullable O var2, R var3, float var4);

   @NonExtendable
   default R fillRenderState(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
      this.captureDefaultRenderState(animatable, relatedObject, renderState, partialTick);
      this.addRenderData(animatable, relatedObject, renderState, partialTick);
      this.getGeoModel().addAdditionalStateData(animatable, relatedObject, renderState);

      for (GeoRenderLayer<T, O, R> renderLayer : this.getRenderLayers()) {
         renderLayer.addRenderData(animatable, relatedObject, renderState, partialTick);
      }

      this.fireCompileRenderStateEvent(animatable, relatedObject, renderState, partialTick);
      this.setMolangQueryValues(animatable, relatedObject, renderState, partialTick);
      AnimationProcessor.extractControllerStates(animatable, renderState, this.getGeoModel());
      return renderState;
   }

   default void preApplyRenderLayers(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      for (GeoRenderLayer<T, O, R> renderLayer : this.getRenderLayers()) {
         renderLayer.preRender(renderPassInfo, renderTasks);
         renderLayer.addPerBoneRender(renderPassInfo, renderPassInfo::addPerBoneRender);
      }
   }

   default void applyRenderLayers(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      for (GeoRenderLayer<T, O, R> renderLayer : this.getRenderLayers()) {
         renderLayer.submitRenderTask(renderPassInfo, renderTasks);
      }
   }

   default void applyAnimationControllers(RenderPassInfo<R> renderPassInfo, BoneSnapshots boneSnapshots) {
      ControllerState[] controllerStates = renderPassInfo.getOrDefaultGeckolibData(DataTickets.ANIMATION_CONTROLLER_STATES, new ControllerState[0]);

      try {
         for (ControllerState controllerState : controllerStates) {
            AnimationProcessor.createBoneSnapshots(controllerState, boneSnapshots);
         }
      } catch (Exception ex) {
         GeckoLibConstants.LOGGER.error("Encountered an error while attempting to animate something. This is likely a GeckoLib issue!", ex);
      }
   }

   default void submitPerBoneRenderTasks(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      Map<GeoBone, List<PerBoneRender<R>>> perBoneRenders = renderPassInfo.getBoneRenderTasks();
      if (!perBoneRenders.isEmpty()) {
         renderPassInfo.renderPosed(() -> {
            PoseStack poseStack = renderPassInfo.poseStack();
            poseStack.pushPose();
            poseStack.last().set(renderPassInfo.getModelRenderMatrixPose());

            for (Entry<GeoBone, List<PerBoneRender<R>>> boneTasks : perBoneRenders.entrySet()) {
               GeoBone bone = boneTasks.getKey();
               poseStack.pushPose();
               RenderUtil.transformToBone(poseStack, bone);

               for (PerBoneRender<R> renderOp : boneTasks.getValue()) {
                  poseStack.pushPose();
                  renderOp.submitRenderTask(renderPassInfo, bone, renderTasks);
                  poseStack.popPose();
               }

               poseStack.popPose();
            }

            poseStack.popPose();
         });
      }
   }

   default void submitMissingModelRender(RenderPassInfo<R> renderPassInfo, OrderedSubmitNodeCollector renderTasks) {
      renderTasks.submitCustomGeometry(
         renderPassInfo.poseStack(),
         RenderTypes.entityCutout(MissingTextureAtlasSprite.getLocation()),
         (pose, vertexConsumer) -> {
            PoseStack poseStack = renderPassInfo.poseStack();
            poseStack.pushPose();
            poseStack.last().set(pose);
            renderPassInfo.renderPosed(
               () -> renderPassInfo.model()
                  .render(renderPassInfo, vertexConsumer, renderPassInfo.packedLight(), renderPassInfo.packedOverlay(), renderPassInfo.renderColor())
            );
            poseStack.popPose();
         }
      );
   }

   void fireCompileRenderLayersEvent();

   void fireCompileRenderStateEvent(T var1, @Nullable O var2, R var3, float var4);

   boolean firePreRenderEvent(RenderPassInfo<R> var1, SubmitNodeCollector var2);
}
