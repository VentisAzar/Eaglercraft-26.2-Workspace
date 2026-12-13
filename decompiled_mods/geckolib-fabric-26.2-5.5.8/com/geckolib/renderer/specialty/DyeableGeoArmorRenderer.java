package com.geckolib.renderer.specialty;

import com.geckolib.animatable.GeoItem;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

public abstract class DyeableGeoArmorRenderer<T extends Item & GeoItem, R extends HumanoidRenderState> extends GeoArmorRenderer<T, R> {
   protected final Set<GeoBone> dyeableBones = new ReferenceOpenHashSet();
   protected @Nullable BakedGeoModel lastModel = null;

   public DyeableGeoArmorRenderer(GeoModel<T> model) {
      super(model);
   }

   protected abstract boolean isBoneDyeable(GeoBone var1);

   protected int getColorForBone(R renderState, GeoBone bone, int baseColour) {
      return baseColour;
   }

   @Override
   public int getRenderColor(T animatable, GeoArmorRenderer.RenderData stackAndSlot, float partialTick) {
      return -1;
   }

   @Override
   public void preRenderPass(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      super.preRenderPass(renderPassInfo, renderTasks);
      this.checkBoneDyeCache(renderPassInfo);

      for (GeoBone bone : this.dyeableBones) {
         renderPassInfo.addPerBoneRender(
            bone,
            (renderPassInfo1, bone1, renderTasks1) -> {
               R renderState = (R)renderPassInfo1.renderState();
               int renderColor = renderPassInfo1.renderColor();
               RenderType renderType = this.getRenderType(renderState, this.getTextureLocation(renderState));
               if (renderType != null) {
                  renderTasks1.submitCustomGeometry(
                     renderPassInfo1.poseStack(),
                     renderType,
                     (pose, vertexConsumer) -> this.renderDyedBone(renderState, pose, bone1, renderPassInfo1, vertexConsumer, renderColor)
                  );
               }
            }
         );
      }
   }

   protected void renderDyedBone(R renderState, Pose pose, GeoBone bone1, RenderPassInfo<R> renderPassInfo1, VertexConsumer vertexConsumer, int renderColor) {
      PoseStack poseStack = new PoseStack();
      poseStack.last().set(pose);
      bone1.render(
         renderPassInfo1,
         poseStack,
         vertexConsumer,
         renderPassInfo1.packedLight(),
         renderPassInfo1.packedOverlay(),
         ARGB.multiply(renderColor, this.getColorForBone(renderState, bone1, (Integer)renderState.getOrDefaultGeckolibData(DataTickets.RENDER_COLOR, -1)))
      );
   }

   @Override
   public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
      for (GeoBone bone : this.dyeableBones) {
         snapshots.get(bone).skipRender(true);
      }
   }

   protected void checkBoneDyeCache(RenderPassInfo<R> renderPassInfo) {
      BakedGeoModel model = renderPassInfo.model();
      if (model != this.lastModel) {
         this.lastModel = model;
         this.dyeableBones.clear();
         this.collectDyeableBones(model.topLevelBones());
      }
   }

   protected void collectDyeableBones(GeoBone[] bones) {
      for (GeoBone bone : bones) {
         if (this.isBoneDyeable(bone)) {
            this.dyeableBones.add(bone);
         }

         this.collectDyeableBones(bone.children());
      }
   }
}
