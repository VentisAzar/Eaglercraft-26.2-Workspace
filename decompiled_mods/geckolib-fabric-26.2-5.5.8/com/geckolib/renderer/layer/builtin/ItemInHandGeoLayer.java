package com.geckolib.renderer.layer.builtin;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.jspecify.annotations.Nullable;

public class ItemInHandGeoLayer<T extends LivingEntity & GeoAnimatable, O, R extends GeoRenderState> extends BlockAndItemGeoLayer<T, O, R> {
   public static final DataTicket<Boolean> MAINHAND_SHIELD = DataTicket.create("iteminhandgeolayer_mainhand_shield", Boolean.class);
   public static final DataTicket<Boolean> OFFHAND_SHIELD = DataTicket.create("iteminhandgeolayer_offhand_shield", Boolean.class);
   protected final @Nullable String rightHandBone;
   protected final @Nullable String leftHandBone;

   public ItemInHandGeoLayer(Context context, GeoRenderer<T, O, R> renderer) {
      this(context, renderer, "RightHandItem", "LeftHandItem");
   }

   public ItemInHandGeoLayer(Context context, GeoRenderer<T, O, R> renderer, @Nullable String rightHandBoneName, @Nullable String leftHandBoneName) {
      super(context, renderer);
      this.rightHandBone = rightHandBoneName;
      this.leftHandBone = leftHandBoneName;
   }

   protected List<BlockAndItemGeoLayer.RenderData> getRelevantBones(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
      List<BlockAndItemGeoLayer.RenderData> relevantBones = new ObjectArrayList(2);
      BlockAndItemGeoLayer.RenderData rightHand = this.rightHandBone == null
         ? null
         : this.renderDataForHand(this.rightHandBone, HumanoidArm.RIGHT, animatable, renderState);
      BlockAndItemGeoLayer.RenderData leftHand = this.leftHandBone == null
         ? null
         : this.renderDataForHand(this.leftHandBone, HumanoidArm.LEFT, animatable, renderState);
      if (rightHand != null) {
         relevantBones.add(rightHand);
      }

      if (leftHand != null) {
         relevantBones.add(leftHand);
      }

      return relevantBones;
   }

   protected BlockAndItemGeoLayer.RenderData renderDataForHand(String boneName, HumanoidArm arm, T animatable, R renderState) {
      HumanoidArm mainHandArm = animatable.getMainArm() == HumanoidArm.LEFT ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
      EquipmentSlot slot = arm == mainHandArm ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;

      ItemDisplayContext context = switch (slot) {
         case MAINHAND -> mainHandArm == HumanoidArm.RIGHT ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
         case OFFHAND -> mainHandArm == HumanoidArm.RIGHT ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
         default -> ItemDisplayContext.NONE;
      };
      ItemStack stack = animatable.getItemBySlot(slot);
      if (stack.getItem() instanceof ShieldItem) {
         renderState.addGeckolibData(slot == EquipmentSlot.MAINHAND ? MAINHAND_SHIELD : OFFHAND_SHIELD, true);
      }

      return BlockAndItemGeoLayer.RenderData.item(boneName, context, RenderUtil.createRenderStateForItem(stack, this.itemModelResolver, context, animatable));
   }

   public void addRenderData(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
      List<BlockAndItemGeoLayer.RenderData> contents = this.getRelevantBones(animatable, relatedObject, renderState, partialTick);
      if (!contents.isEmpty()) {
         renderState.addGeckolibData(BlockAndItemGeoLayer.CONTENTS, contents);
         renderState.addGeckolibData(DataTickets.IS_LEFT_HANDED, animatable.getMainArm() == HumanoidArm.LEFT);
      }
   }

   @Override
   protected void submitItemStackRender(
      PoseStack poseStack,
      GeoBone bone,
      ItemStackRenderState stackState,
      ItemDisplayContext displayContext,
      R renderState,
      SubmitNodeCollector renderTasks,
      int packedLight
   ) {
      poseStack.pushPose();
      if (displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
         poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
         poseStack.translate(0.0F, 0.125F, -0.0625F);
         if (renderState.getOrDefaultGeckolibData(
            renderState.getOrDefaultGeckolibData(DataTickets.IS_LEFT_HANDED, false) ? OFFHAND_SHIELD : MAINHAND_SHIELD, false
         )) {
            poseStack.translate(0.0, 0.125, -0.25);
         }
      } else if (displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
         poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
         poseStack.translate(0.0F, 0.125F, -0.0625F);
         if (renderState.getOrDefaultGeckolibData(
            renderState.getOrDefaultGeckolibData(DataTickets.IS_LEFT_HANDED, false) ? MAINHAND_SHIELD : OFFHAND_SHIELD, false
         )) {
            poseStack.translate(0.0, 0.125, 0.25);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
         }
      }

      super.submitItemStackRender(poseStack, bone, stackState, displayContext, renderState, renderTasks, packedLight);
      poseStack.popPose();
   }
}
