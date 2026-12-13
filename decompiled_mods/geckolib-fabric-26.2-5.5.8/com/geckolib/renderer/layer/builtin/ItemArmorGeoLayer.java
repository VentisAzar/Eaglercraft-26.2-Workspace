package com.geckolib.renderer.layer.builtin;

import com.geckolib.GeckoLibClientServices;
import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.object.VanillaModelModifier;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.service.GeckoLibClient;
import com.geckolib.util.RenderStateUtil;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock.Type;
import net.minecraft.world.level.block.SkullBlock.Types;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public abstract class ItemArmorGeoLayer<T extends LivingEntity & GeoAnimatable, O, R extends EntityRenderState> extends GeoRenderLayer<T, O, R> {
   protected static final Function<Type, @Nullable SkullModelBase> SKULL_MODELS = Util.memoize(
      type -> SkullBlockRenderer.createModel(Minecraft.getInstance().getEntityModels(), type)
   );
   protected final EquipmentLayerRenderer equipmentRenderer;
   protected final EquipmentAssetManager equipmentAssets;
   protected final PlayerSkinRenderCache skinCache;
   protected final ItemModelResolver itemModelResolver;

   public ItemArmorGeoLayer(GeoRenderer<T, O, R> geoRenderer, Context context) {
      super(geoRenderer);
      this.equipmentRenderer = context.getEquipmentRenderer();
      this.equipmentAssets = context.getEquipmentAssets();
      this.skinCache = context.getPlayerSkinRenderCache();
      this.itemModelResolver = context.getItemModelResolver();
   }

   protected abstract List<ItemArmorGeoLayer.RenderData> getRelevantBones(RenderPassInfo<R> var1);

   public void addRenderData(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
      EnumMap<EquipmentSlot, ItemStack> equipment = (EnumMap<EquipmentSlot, ItemStack>)renderState.getOrDefaultGeckolibData(
         DataTickets.EQUIPMENT_BY_SLOT, new EnumMap(EquipmentSlot.class)
      );
      this.collectArmorData(renderState, animatable, partialTick, equipment);
      if (!equipment.get(EquipmentSlot.CHEST).isEmpty()) {
         renderState.addGeckolibData(
            DataTickets.ELYTRA_ROTATION,
            new Vec3(
               animatable.elytraAnimationState.getRotX(partialTick),
               animatable.elytraAnimationState.getRotY(partialTick),
               animatable.elytraAnimationState.getRotZ(partialTick)
            )
         );
      }
   }

   protected <S extends HumanoidRenderState, A extends HumanoidModel<S>> void collectArmorData(
      R baseRenderState, T animatable, float partialTick, EnumMap<EquipmentSlot, ItemStack> equipment
   ) {
      S headRenderState = this.getOrCreateHumanoidRenderState(baseRenderState, false);
      equipment.put(EquipmentSlot.HEAD, headRenderState.headEquipment = animatable.getItemBySlot(EquipmentSlot.HEAD));
      equipment.put(EquipmentSlot.CHEST, headRenderState.chestEquipment = animatable.getItemBySlot(EquipmentSlot.CHEST));
      equipment.put(EquipmentSlot.LEGS, headRenderState.legsEquipment = animatable.getItemBySlot(EquipmentSlot.LEGS));
      equipment.put(EquipmentSlot.FEET, headRenderState.feetEquipment = animatable.getItemBySlot(EquipmentSlot.FEET));
      GeoArmorRenderer.captureRenderStates(
         headRenderState,
         animatable,
         partialTick,
         (var0, slot) -> (A)GeckoLibClient.HUMANOID_ARMOR_MODEL.get().get(slot),
         slot -> slot == EquipmentSlot.HEAD ? headRenderState : this.getOrCreateHumanoidRenderState(baseRenderState, true)
      );
      baseRenderState.addGeckolibData(DataTickets.EQUIPMENT_BY_SLOT, equipment);
      if (headRenderState != baseRenderState && headRenderState.hasGeckolibData(DataTickets.PER_SLOT_RENDER_DATA)) {
         baseRenderState.addGeckolibData(
            DataTickets.PER_SLOT_RENDER_DATA, (EnumMap)Objects.requireNonNull((EnumMap)headRenderState.getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA))
         );
      }

      ItemStack headStack = equipment.get(EquipmentSlot.HEAD);
      if (!headStack.isEmpty()
         && !HumanoidArmorLayer.shouldRender(headStack, EquipmentSlot.HEAD)
         && baseRenderState instanceof LivingEntityRenderState livingRenderState
         && livingRenderState.headItem.isEmpty()) {
         this.itemModelResolver.updateForLiving(livingRenderState.headItem, headStack, ItemDisplayContext.HEAD, animatable);
      }
   }

   @Override
   public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      for (ItemArmorGeoLayer.RenderData renderData : this.getRelevantBones(renderPassInfo)) {
         renderPassInfo.poseStack().pushPose();
         renderPassInfo.model()
            .getBone(renderData.boneName)
            .ifPresentOrElse(
               bone -> this.submitRenderForBone(renderPassInfo, renderTasks, renderData, bone),
               () -> GeckoLibConstants.LOGGER
                  .error(
                     "Unable to find bone {} for ItemArmorGeoLayer in model `{}`, skipping",
                     renderData.boneName,
                     renderPassInfo.model().properties().resourcePath()
                  )
            );
         renderPassInfo.poseStack().popPose();
      }
   }

   protected void submitRenderForBone(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks, ItemArmorGeoLayer.RenderData renderData, GeoBone bone) {
      ItemStack stack = this.getEquipmentStack(renderPassInfo, bone, renderData);
      EquipmentSlot slot = renderData.armorSegment.equipmentSlot;
      if (!stack.isEmpty()) {
         renderPassInfo.renderPosed(() -> {
            Type skullType = slot == EquipmentSlot.HEAD ? this.findSkullBlockType(renderPassInfo, stack) : null;
            if (skullType != null) {
               this.submitSkullBlockRender(renderPassInfo, renderTasks, renderData, bone, stack, skullType);
            } else if (RenderUtil.getGeckoLibArmorRenderer(stack, slot) instanceof GeoArmorRenderer armorRenderer) {
               this.submitGeckoLibArmorRender(renderPassInfo, renderTasks, renderData, bone, stack, armorRenderer);
            } else if (!HumanoidArmorLayer.shouldRender(stack, slot)) {
               this.submitVanillaWornItemRender(renderPassInfo, renderTasks, renderData, bone, stack);
            } else {
               this.submitVanillaEquippableRender(renderPassInfo, renderTasks, renderData, bone, stack);
            }
         });
      }
   }

   protected ItemStack getEquipmentStack(RenderPassInfo<R> renderPassInfo, GeoBone bone, ItemArmorGeoLayer.RenderData renderData) {
      return renderPassInfo.getOrDefaultGeckolibData(DataTickets.EQUIPMENT_BY_SLOT, new EnumMap<>(EquipmentSlot.class))
         .getOrDefault(renderData.armorSegment.equipmentSlot, ItemStack.EMPTY);
   }

   protected void submitSkullBlockRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks, ItemArmorGeoLayer.RenderData renderData, GeoBone bone, ItemStack stack, Type skullType
   ) {
      SkullModelBase skullModel = SKULL_MODELS.apply(skullType);
      RenderType renderType = this.getSkullBlockRenderType(renderPassInfo, skullType, stack);
      PoseStack poseStack = renderPassInfo.poseStack();
      if (skullModel == null) {
         GeckoLibConstants.LOGGER.error("Cannot render skull block that doesn't have a registered model! Skull type: {}", skullType);
      } else {
         poseStack.pushPose();
         RenderUtil.transformToBone(poseStack, bone);
         poseStack.scale(1.1875F, 1.1875F, 1.1875F);
         poseStack.translate(-0.5F, 0.0F, -0.5F);
         SkullBlockRenderer.submitSkull(
            0.0F,
            poseStack,
            renderTasks,
            renderPassInfo.packedLight(),
            skullModel,
            renderType,
            ((EntityRenderState)renderPassInfo.renderState()).outlineColor,
            null
         );
         poseStack.popPose();
      }
   }

   protected @Nullable Type findSkullBlockType(RenderPassInfo<R> renderPassInfo, ItemStack slotStack) {
      if (renderPassInfo.renderState() instanceof LivingEntityRenderState livingState && livingState.wornHeadType != null) {
         return livingState.wornHeadType;
      } else {
         return slotStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock skullBlock
            ? skullBlock.getType()
            : null;
      }
   }

   protected RenderType getSkullBlockRenderType(RenderPassInfo<R> renderPassInfo, Type skullType, ItemStack wornStack) {
      if (skullType == Types.PLAYER) {
         ResolvableProfile skullProfile = renderPassInfo.renderState() instanceof LivingEntityRenderState livingState && livingState.wornHeadProfile != null
            ? livingState.wornHeadProfile
            : (ResolvableProfile)wornStack.get(DataComponents.PROFILE);
         if (skullProfile != null) {
            return this.skinCache.getOrDefault(skullProfile).renderType();
         }
      }

      return SkullBlockRenderer.getSkullRenderType(skullType, null);
   }

   protected void submitGeckoLibArmorRender(
      RenderPassInfo<R> renderPassInfo,
      SubmitNodeCollector renderTasks,
      ItemArmorGeoLayer.RenderData renderData,
      GeoBone bone,
      ItemStack stack,
      GeoArmorRenderer armorRenderer
   ) {
      EnumMap<EquipmentSlot, R> perSlotData = (EnumMap<EquipmentSlot, R>)((EntityRenderState)renderPassInfo.renderState())
         .getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA);
      PoseStack poseStack = renderPassInfo.poseStack();
      EquipmentSlot slot = renderData.armorSegment.equipmentSlot;
      R slotRenderState;
      if (perSlotData != null && (slotRenderState = perSlotData.get(slot)) != null) {
         HumanoidRenderState humanoidRenderState = this.getOrCreateHumanoidRenderState(slotRenderState, false);
         HumanoidModel<?> humanoidModel = (HumanoidModel<?>)humanoidRenderState.getGeckolibData(GeoArmorRenderer.BASE_MODEL);
         if (humanoidModel != null) {
            ModelPart modelPart = renderData.armorSegment.modelPartGetter.apply(humanoidModel);
            Vec3 relativeScale = this.getScaleFactorForBone(bone, modelPart);
            List<RenderPassInfo.BoneUpdater<R>> boneUpdaters = ObjectArrayList.of(
               new RenderPassInfo.BoneUpdater[]{
                  this.positionModelPartFromBone(renderPassInfo, bone, modelPart, humanoidModel, renderData, armorRenderer, humanoidRenderState, relativeScale),
                  this.hideUnusedBones(renderPassInfo, renderData, bone, stack, armorRenderer, humanoidRenderState)
               }
            );
            poseStack.pushPose();
            RenderUtil.transformToBone(poseStack, bone);
            bone.translateAwayFromPivotPoint(poseStack);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.scale((float)relativeScale.x, (float)relativeScale.y, (float)relativeScale.z);
            armorRenderer.performRenderPass(humanoidRenderState, poseStack, renderTasks, renderPassInfo.cameraState(), boneUpdaters);
            poseStack.popPose();
         }
      }
   }

   protected RenderPassInfo.BoneUpdater<R> positionModelPartFromBone(
      RenderPassInfo<R> renderPassInfo,
      GeoBone wearerBone,
      ModelPart modelPart,
      HumanoidModel humanoidModel,
      ItemArmorGeoLayer.RenderData renderData,
      GeoArmorRenderer<?, HumanoidRenderState> armorRenderer,
      HumanoidRenderState humanoidRenderState,
      Vec3 relativeScale
   ) {
      return (var7x, snapshots) -> {
         List<GeoArmorRenderer.ArmorSegment> segments = armorRenderer.getSegmentsForSlot(humanoidRenderState, renderData.armorSegment.equipmentSlot);
         if (!segments.isEmpty()) {
            BoneSnapshot wearerSnapshot = wearerBone.frameSnapshot;
            humanoidModel.setupAnim(humanoidRenderState);
            modelPart.setPos(
               -(wearerBone.pivotX() - (wearerBone.pivotX() * (float)relativeScale.x - wearerBone.pivotX()) / (float)relativeScale.x),
               -(wearerBone.pivotY() - (wearerBone.pivotY() * (float)relativeScale.y - wearerBone.pivotY()) / (float)relativeScale.y),
               wearerBone.pivotZ() - (wearerBone.pivotZ() * (float)relativeScale.z - wearerBone.pivotZ()) / (float)relativeScale.z
            );
            modelPart.xRot = wearerSnapshot == null ? 0.0F : -wearerSnapshot.getRotX();
            modelPart.yRot = wearerSnapshot == null ? 0.0F : -wearerSnapshot.getRotY();
            modelPart.zRot = wearerSnapshot == null ? 0.0F : wearerSnapshot.getRotZ();

            for (GeoArmorRenderer.ArmorSegment segment : segments) {
               snapshots.get(armorRenderer.getBoneNameForSegment(humanoidRenderState, segment))
                  .ifPresent(
                     snapshot -> {
                        ModelPart segmentPart = segment.modelPartGetter.apply(humanoidModel);
                        Vector3f bonePos = segment.modelPartMatcher.apply(new Vector3f(segmentPart.x, segmentPart.y, segmentPart.z));
                        snapshot.setRotX(-segmentPart.xRot)
                           .setRotY(-segmentPart.yRot)
                           .setRotZ(segmentPart.zRot)
                           .setTranslateX(bonePos.x)
                           .setTranslateY(bonePos.y)
                           .setTranslateZ(bonePos.z);
                     }
                  );
            }
         }
      };
   }

   protected RenderPassInfo.BoneUpdater<R> hideUnusedBones(
      RenderPassInfo<R> renderPassInfo,
      ItemArmorGeoLayer.RenderData renderData,
      GeoBone bone,
      ItemStack stack,
      GeoArmorRenderer armorRenderer,
      HumanoidRenderState humanoidRenderState
   ) {
      return (var3x, snapshots) -> {
         for (Object segment : armorRenderer.getSegmentsForSlot(humanoidRenderState, renderData.armorSegment.equipmentSlot)) {
            if (segment != renderData.armorSegment) {
               snapshots.get(armorRenderer.getBoneNameForSegment(humanoidRenderState, (GeoArmorRenderer.ArmorSegment)segment))
                  .ifPresent(bone2 -> bone2.skipRender(true).skipChildrenRender(true));
            }
         }
      };
   }

   protected void submitVanillaWornItemRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks, ItemArmorGeoLayer.RenderData renderData, GeoBone bone, ItemStack stack
   ) {
      PoseStack poseStack = renderPassInfo.poseStack();
      ItemStackRenderState itemRenderState = this.getNonEquippableItemRenderState(renderPassInfo, renderData, bone, stack);
      if (itemRenderState != null) {
         poseStack.pushPose();
         RenderUtil.transformToBone(poseStack, bone);
         poseStack.translate(0.0F, 0.25F, 0.0F);
         poseStack.scale(0.625F, 0.625F, 0.625F);
         itemRenderState.submit(
            poseStack, renderTasks, renderPassInfo.packedLight(), OverlayTexture.NO_OVERLAY, ((EntityRenderState)renderPassInfo.renderState()).outlineColor
         );
         poseStack.popPose();
      }
   }

   protected @Nullable ItemStackRenderState getNonEquippableItemRenderState(
      RenderPassInfo<R> renderPassInfo, ItemArmorGeoLayer.RenderData renderData, GeoBone bone, ItemStack stack
   ) {
      EquipmentSlot slot = renderData.armorSegment.equipmentSlot;
      R renderState = (R)renderPassInfo.renderState();
      if (slot == EquipmentSlot.HEAD && renderState instanceof LivingEntityRenderState livingRenderState && !livingRenderState.headItem.isEmpty()) {
         return livingRenderState.headItem;
      } else {
         ItemStackRenderState itemRenderState = new ItemStackRenderState();
         ItemDisplayContext displayContext = renderPassInfo.getOrDefaultGeckolibData(DataTickets.ITEM_RENDER_PERSPECTIVE, ItemDisplayContext.NONE);
         this.itemModelResolver.updateForTopItem(itemRenderState, stack, displayContext, null, null, displayContext.ordinal());
         return itemRenderState;
      }
   }

   protected void submitVanillaEquippableRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks, ItemArmorGeoLayer.RenderData renderData, GeoBone bone, ItemStack stack
   ) {
      Model<?> equippedModel = this.getEquippableModel(renderPassInfo, renderData, bone, stack);
      ModelPart modelPart = equippedModel instanceof HumanoidModel<?> humanoidModel
         ? renderData.armorSegment.modelPartGetter.apply(humanoidModel)
         : equippedModel.root();
      Equippable equippable = (Equippable)stack.get(DataComponents.EQUIPPABLE);
      if (equippable != null && !equippable.assetId().isEmpty() && !modelPart.cubes.isEmpty()) {
         ResourceKey<EquipmentAsset> assetId = (ResourceKey<EquipmentAsset>)equippable.assetId().get();
         PoseStack poseStack = renderPassInfo.poseStack();
         Vec3 relativeScale = this.getScaleFactorForBone(bone, modelPart);
         poseStack.pushPose();
         RenderUtil.transformToBone(poseStack, bone);
         bone.translateAwayFromPivotPoint(poseStack);
         poseStack.scale(-1.0F, -1.0F, 1.0F);
         poseStack.scale((float)relativeScale.x, (float)relativeScale.y, (float)relativeScale.z);
         this.renderVanillaEquippable(renderPassInfo, renderTasks, renderData, bone, stack, poseStack, equippedModel, modelPart, assetId);
         poseStack.popPose();
      }
   }

   protected void renderVanillaEquippable(
      RenderPassInfo<R> renderPassInfo,
      SubmitNodeCollector renderTasks,
      ItemArmorGeoLayer.RenderData renderData,
      GeoBone bone,
      ItemStack stack,
      PoseStack poseStack,
      Model<?> equippedModel,
      ModelPart modelPart,
      ResourceKey<EquipmentAsset> assetId
   ) {
      LayerType layerType = this.getEquipmentLayerType(renderPassInfo, renderData, bone, stack, equippedModel, modelPart, assetId);
      HumanoidRenderState cleanRenderState = this.getOrCreateHumanoidRenderState((R)renderPassInfo.renderState(), false);
      if (layerType == LayerType.WINGS) {
         if (equippedModel instanceof HumanoidModel humanoidModel && modelPart != humanoidModel.body) {
            return;
         }

         equippedModel = this.checkForElytraModel(renderPassInfo, layerType, bone, poseStack);
      }

      if (equippedModel instanceof var humanoidModel) {
         Vec3 relativeScale = this.getScaleFactorForBone(bone, modelPart);
         VanillaModelModifier.addModifierToState(cleanRenderState, (T)humanoidModel, this.setUnusedModelPartVisibility(modelPart, humanoidModel));
         VanillaModelModifier.addModifierToState(
            cleanRenderState,
            (T)humanoidModel,
            VanillaModelModifier.ofSetupOnly(
               var3x -> {
                  modelPart.resetPose();
                  modelPart.setPos(
                     -(bone.pivotX() - (bone.pivotX() * (float)relativeScale.x - bone.pivotX()) / (float)relativeScale.x),
                     -(bone.pivotY() - (bone.pivotY() * (float)relativeScale.y - bone.pivotY()) / (float)relativeScale.y),
                     bone.pivotZ() - (bone.pivotZ() * (float)relativeScale.z - bone.pivotZ()) / (float)relativeScale.z
                  );
               }
            )
         );
      }

      this.equipmentRenderer
         .renderLayers(
            layerType, assetId, equippedModel, cleanRenderState, stack, poseStack, renderTasks, renderPassInfo.packedLight(), cleanRenderState.outlineColor
         );
   }

   protected <S extends HumanoidRenderState> Model<?> getEquippableModel(
      RenderPassInfo<R> renderPassInfo, ItemArmorGeoLayer.RenderData renderData, GeoBone bone, ItemStack stack
   ) {
      S humanoidRenderState = (S)(renderPassInfo.renderState() instanceof HumanoidRenderState humanoidRenderState1
         ? humanoidRenderState1
         : new HumanoidRenderState());
      EquipmentSlot slot = renderData.armorSegment.equipmentSlot;
      LayerType layerType = slot == EquipmentSlot.LEGS ? LayerType.HUMANOID_LEGGINGS : LayerType.HUMANOID;
      HumanoidModel defaultModel = (HumanoidModel)GeckoLibClient.HUMANOID_ARMOR_MODEL.get().get(slot);
      return GeckoLibClientServices.ITEM_RENDERING.getArmorModelForItem(humanoidRenderState, stack, slot, layerType, defaultModel);
   }

   protected LayerType getEquipmentLayerType(
      RenderPassInfo<R> renderPassInfo,
      ItemArmorGeoLayer.RenderData renderData,
      GeoBone bone,
      ItemStack stack,
      Model<?> equippedModel,
      ModelPart modelPart,
      ResourceKey<EquipmentAsset> assetId
   ) {
      if (renderData.armorSegment.equipmentSlot == EquipmentSlot.LEGS) {
         return LayerType.HUMANOID_LEGGINGS;
      } else {
         return renderData.armorSegment.equipmentSlot == EquipmentSlot.CHEST && !this.equipmentAssets.get(assetId).getLayers(LayerType.WINGS).isEmpty()
            ? LayerType.WINGS
            : LayerType.HUMANOID;
      }
   }

   protected <S extends HumanoidRenderState, M extends HumanoidModel<S>> VanillaModelModifier<S, M> setUnusedModelPartVisibility(ModelPart usedPart, M model) {
      ModelPart[] parts = new ModelPart[]{model.head, model.body, model.leftArm, model.rightArm, model.leftLeg, model.rightLeg};
      return VanillaModelModifier.of(var2x -> {
         for (ModelPart part : parts) {
            if (part != usedPart) {
               part.skipDraw = true;
            }
         }
      }, var2x -> {
         for (ModelPart part : parts) {
            if (part != usedPart) {
               part.skipDraw = false;
            }
         }
      });
   }

   protected Model checkForElytraModel(RenderPassInfo<R> renderPassInfo, LayerType layerType, GeoBone bone, PoseStack poseStack) {
      ElytraModel model = GeckoLibClient.GENERIC_ELYTRA_MODEL.get();
      HumanoidRenderState humanoidRenderState = new HumanoidRenderState();
      R renderState = (R)renderPassInfo.renderState();
      Vec3 elytraRotation = (Vec3)renderState.getOrDefaultGeckolibData(DataTickets.ELYTRA_ROTATION, Vec3.ZERO);
      humanoidRenderState.isCrouching = (Boolean)renderState.getOrDefaultGeckolibData(DataTickets.IS_CROUCHING, false);
      humanoidRenderState.elytraRotX = (float)elytraRotation.x;
      humanoidRenderState.elytraRotY = (float)elytraRotation.y;
      humanoidRenderState.elytraRotZ = (float)elytraRotation.z;
      poseStack.translate(0.0F, -1.5F, 0.125F);
      return model;
   }

   protected Vec3 getScaleFactorForBone(GeoBone targetBone, ModelPart modelPart) {
      if (targetBone instanceof CuboidGeoBone cuboidBone && !modelPart.cubes.isEmpty() && cuboidBone.cubes.length != 0) {
         Cube armorCube = (Cube)modelPart.cubes.getFirst();
         double playerArmorSizeX = Math.abs(armorCube.maxX - armorCube.minX);
         double playerArmorSizeY = Math.abs(armorCube.maxY - armorCube.minY);
         double playerArmorSizeZ = Math.abs(armorCube.maxZ - armorCube.minZ);
         if (playerArmorSizeX != 0.0 && playerArmorSizeY != 0.0 && playerArmorSizeZ != 0.0) {
            double bodyPartSizeX = cuboidBone.cubes[0].size().x();
            double bodyPartSizeY = cuboidBone.cubes[0].size().y();
            double bodyPartSizeZ = cuboidBone.cubes[0].size().z();
            return new Vec3(bodyPartSizeX / playerArmorSizeX, bodyPartSizeY / playerArmorSizeY, bodyPartSizeZ / playerArmorSizeZ);
         } else {
            return new Vec3(1.0, 1.0, 1.0);
         }
      } else {
         return new Vec3(1.0, 1.0, 1.0);
      }
   }

   protected <S extends HumanoidRenderState> S getOrCreateHumanoidRenderState(R renderState, boolean forceNew) {
      S newState = (S)(!forceNew && renderState instanceof HumanoidRenderState state ? state : new HumanoidRenderState());
      if (newState != renderState) {
         RenderStateUtil.makeMinimalArmorRenderingClone(newState, renderState);
      }

      return newState;
   }

   public record RenderData(String boneName, GeoArmorRenderer.ArmorSegment armorSegment) {
      public static ItemArmorGeoLayer.RenderData head(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.HEAD);
      }

      public static ItemArmorGeoLayer.RenderData body(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.CHEST);
      }

      public static ItemArmorGeoLayer.RenderData leftArm(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.LEFT_ARM);
      }

      public static ItemArmorGeoLayer.RenderData rightArm(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.RIGHT_ARM);
      }

      public static ItemArmorGeoLayer.RenderData leftLeg(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.LEFT_LEG);
      }

      public static ItemArmorGeoLayer.RenderData rightLeg(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.RIGHT_LEG);
      }

      public static ItemArmorGeoLayer.RenderData leftFoot(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.LEFT_FOOT);
      }

      public static ItemArmorGeoLayer.RenderData rightFoot(String boneName) {
         return new ItemArmorGeoLayer.RenderData(boneName, GeoArmorRenderer.ArmorSegment.RIGHT_FOOT);
      }
   }
}
