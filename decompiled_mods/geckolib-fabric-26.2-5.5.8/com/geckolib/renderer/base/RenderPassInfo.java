package com.geckolib.renderer.base;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoLocator;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.object.DeferredCache;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public class RenderPassInfo<R extends GeoRenderState> {
   protected final GeoRenderer<?, ?, R> renderer;
   protected final R renderState;
   protected final PoseStack poseStack;
   protected final BakedGeoModel model;
   protected final CameraRenderState cameraState;
   protected final boolean willRender;
   protected final Pose objectRenderPose;
   protected final Pose modelRenderPose;
   protected final DeferredCache<List<RenderPassInfo.BoneUpdater<R>>, BoneSnapshot[]> boneUpdates = new DeferredCache<>(
      new ObjectArrayList(), this::compileBoneUpdates
   );
   protected final Map<GeoBone, List<PerBoneRender<R>>> boneRenderTasks = new Reference2ObjectArrayMap();
   protected final Map<GeoBone, List<RenderPassInfo.BonePositionListener>> bonePositionListeners = new Reference2ObjectArrayMap();
   protected final Map<GeoLocator, List<RenderPassInfo.BonePositionListener>> locatorPositionListeners = new Reference2ObjectArrayMap();

   protected RenderPassInfo(
      GeoRenderer<?, ?, R> renderer, R renderState, PoseStack poseStack, BakedGeoModel model, CameraRenderState cameraState, boolean willRender
   ) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.poseStack = poseStack;
      this.model = model;
      this.cameraState = cameraState;
      this.willRender = willRender;
      this.objectRenderPose = new Pose();
      this.modelRenderPose = new Pose();
      this.objectRenderPose.set(poseStack.last());
   }

   public GeoRenderer<?, ?, R> renderer() {
      return this.renderer;
   }

   public R renderState() {
      return this.renderState;
   }

   public PoseStack poseStack() {
      return this.poseStack;
   }

   public BakedGeoModel model() {
      return this.model;
   }

   public CameraRenderState cameraState() {
      return this.cameraState;
   }

   public int packedLight() {
      return this.renderState.getPackedLight();
   }

   public int packedOverlay() {
      return this.renderState.getOrDefaultGeckolibData(DataTickets.PACKED_OVERLAY, OverlayTexture.NO_OVERLAY);
   }

   public int renderColor() {
      return this.renderState.getOrDefaultGeckolibData(DataTickets.RENDER_COLOR, -1);
   }

   public boolean willRender() {
      return this.willRender;
   }

   public <D> @Nullable D getGeckolibData(DataTicket<D> dataTicket) {
      return this.renderState().getGeckolibData(dataTicket);
   }

   @Contract("_,null->null;_,!null->!null")
   public <D> @Nullable D getOrDefaultGeckolibData(DataTicket<D> dataTicket, @Nullable D fallback) {
      return this.renderState().getOrDefaultGeckolibData(dataTicket, fallback);
   }

   public Pose getPreRenderMatrixPose() {
      return this.objectRenderPose;
   }

   public Matrix4f getPreRenderMatrixState() {
      return this.objectRenderPose.pose();
   }

   public Pose getModelRenderMatrixPose() {
      return this.modelRenderPose;
   }

   public Matrix4f getModelRenderMatrixState() {
      if ((this.modelRenderPose.pose().properties() & 4) != 0) {
         throw new IllegalStateException("Attempting to access model render matrix state before it has been set");
      } else {
         return this.modelRenderPose.pose();
      }
   }

   public void addPerBoneRender(GeoBone bone, PerBoneRender<R> render) {
      this.boneRenderTasks.computeIfAbsent(bone, key -> new ObjectArrayList()).add(render);
   }

   public void addBoneUpdater(RenderPassInfo.BoneUpdater<R> updater) {
      try {
         this.boneUpdates.getInput().add(updater);
      } catch (IllegalStateException ex) {
         GeckoLibConstants.LOGGER.error("BoneUpdater added after render pass submission", ex);
      }
   }

   public void addBonePositionListener(String boneName, RenderPassInfo.BonePositionListener listener) {
      this.model.getBone(boneName).ifPresent(bone -> this.addBonePositionListener(bone, listener));
   }

   public void addBonePositionListener(GeoBone bone, RenderPassInfo.BonePositionListener listener) {
      this.bonePositionListeners.computeIfAbsent(bone, key -> new ObjectArrayList()).add(listener);
   }

   public void addLocatorPositionListener(String locatorName, RenderPassInfo.BonePositionListener listener) {
      this.model
         .getLocator(locatorName)
         .ifPresent(locator -> this.locatorPositionListeners.computeIfAbsent(locator, var0 -> new ObjectArrayList()).add(listener));
   }

   public void renderPosed(Runnable renderTask) {
      BoneSnapshot[] updates = this.boneUpdates.compute();

      for (BoneSnapshot update : updates) {
         update.apply();
      }

      if (!this.bonePositionListeners.isEmpty()) {
         for (Entry<GeoBone, List<RenderPassInfo.BonePositionListener>> boneListeners : this.bonePositionListeners.entrySet()) {
            boneListeners.getKey().positionListeners = boneListeners.getValue().toArray(new RenderPassInfo.BonePositionListener[0]);
         }
      }

      if (!this.locatorPositionListeners.isEmpty()) {
         for (Entry<GeoLocator, List<RenderPassInfo.BonePositionListener>> locatorListeners : this.locatorPositionListeners.entrySet()) {
            locatorListeners.getKey().positionListeners = locatorListeners.getValue().toArray(new RenderPassInfo.BonePositionListener[0]);
         }
      }

      try {
         renderTask.run();
      } catch (Exception ex) {
         GeckoLibConstants.LOGGER.error("Error while rendering GeckoLib model", ex);
      } finally {
         for (BoneSnapshot snapshot : updates) {
            snapshot.cleanup();
         }

         if (!this.bonePositionListeners.isEmpty()) {
            for (GeoBone bone : this.bonePositionListeners.keySet()) {
               bone.positionListeners = null;
            }
         }

         if (!this.locatorPositionListeners.isEmpty()) {
            for (GeoLocator locator : this.locatorPositionListeners.keySet()) {
               locator.positionListeners = null;
            }
         }
      }
   }

   @Internal
   public static <R extends GeoRenderState> RenderPassInfo<R> create(
      GeoRenderer<?, ?, R> renderer, R renderState, PoseStack poseStack, CameraRenderState cameraState, boolean willRender
   ) {
      GeoModel<?> geoModel = renderer.getGeoModel();
      BakedGeoModel model = geoModel.getBakedModel(geoModel.getModelResource(renderState));
      RenderPassInfo<R> renderPassInfo = new RenderPassInfo<>(renderer, renderState, poseStack, model, cameraState, willRender);
      renderPassInfo.addBoneUpdater(renderer::applyAnimationControllers);
      renderPassInfo.addBoneUpdater(renderer::adjustModelBonesForRender);
      return renderPassInfo;
   }

   @Internal
   protected BoneSnapshot[] compileBoneUpdates(List<RenderPassInfo.BoneUpdater<R>> boneUpdaters) {
      List<BoneSnapshot> snapshots = new ObjectArrayList(boneUpdaters.size());

      for (RenderPassInfo.BoneUpdater<R> updater : boneUpdaters) {
         updater.run(this, boneName -> this.model.getBone(boneName).map(bone -> {
            if (bone.frameSnapshot == null) {
               snapshots.add(bone.frameSnapshot = BoneSnapshot.create(bone));
            }

            return bone.frameSnapshot;
         }));
      }

      BoneSnapshot[] array = snapshots.toArray(new BoneSnapshot[0]);

      for (int i = 0; i < array.length; i++) {
         array[i].cleanup();
      }

      return array;
   }

   @Internal
   public Map<GeoBone, List<PerBoneRender<R>>> getBoneRenderTasks() {
      return this.boneRenderTasks;
   }

   @Internal
   public void captureModelRenderPose() {
      this.modelRenderPose.set(this.poseStack.last());
   }

   @FunctionalInterface
   public interface BonePositionListener {
      void accept(@Nullable Vec3 var1, @Nullable Vec3 var2, @Nullable Vec3 var3);
   }

   @FunctionalInterface
   public interface BoneUpdater<R extends GeoRenderState> {
      void run(RenderPassInfo<R> var1, BoneSnapshots var2);
   }
}
