package com.geckolib.util;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public final class RenderUtil {
   public static void transformToBone(PoseStack poseStack, GeoBone bone) {
      List<GeoBone> boneQueue = new ObjectArrayList();
      GeoBone parent = bone;
      boneQueue.add(bone);

      while ((parent = parent.parent()) != null) {
         boneQueue.add(parent);
      }

      for (GeoBone bone2 : boneQueue.reversed()) {
         prepMatrixForBone(poseStack, bone2);
      }

      bone.translateToPivotPoint(poseStack);
   }

   public static void translateAndRotateMatrixForBone(PoseStack poseStack, GeoBone bone) {
      bone.translateToPivotPoint(poseStack);
      float xRot = bone.baseRotX();
      float yRot = bone.baseRotY();
      float zRot = bone.baseRotZ();
      if (bone.frameSnapshot != null) {
         xRot += bone.frameSnapshot.getRotX();
         yRot += bone.frameSnapshot.getRotY();
         zRot += bone.frameSnapshot.getRotZ();
      }

      optionalRotateZYX(poseStack, zRot, yRot, xRot);
   }

   public static void prepMatrixForBone(PoseStack poseStack, GeoBone bone) {
      prepMatrixForBoneAndUpdateListeners(poseStack, bone, null);
   }

   public static void prepMatrixForBoneAndUpdateListeners(PoseStack poseStack, GeoBone bone, @Nullable RenderPassInfo<?> renderPassInfo) {
      if (bone.frameSnapshot != null) {
         bone.frameSnapshot.translate(poseStack);
      }

      translateAndRotateMatrixForBone(poseStack, bone);
      if (bone.frameSnapshot != null) {
         bone.frameSnapshot.scale(poseStack);
      }

      if (renderPassInfo != null) {
         bone.updateBonePositionListeners(poseStack, renderPassInfo);
      }

      bone.translateAwayFromPivotPoint(poseStack);
   }

   public static Vec3 renderPoseToPosition(Matrix4fc pose, float xScale, float yScale, float zScale) {
      Vector4f position = pose.transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));
      return new Vec3(position.x() * xScale, position.y() * yScale, position.z() * zScale);
   }

   public static Matrix4f extractPoseFromRoot(Matrix4fc baseMatrix, Matrix4f inputMatrix) {
      inputMatrix = new Matrix4f(inputMatrix);
      inputMatrix.invert();
      inputMatrix.mul(baseMatrix);
      return inputMatrix;
   }

   public static Matrix4f addPosToMatrix(Matrix4f baseMatrix, Vec3 pos) {
      baseMatrix.m30(baseMatrix.m30() + (float)pos.x).m31(baseMatrix.m31() + (float)pos.y).m32(baseMatrix.m32() + (float)pos.z);
      return baseMatrix;
   }

   public static void providePositionsToListeners(PoseStack poseStack, RenderPassInfo<?> renderPassInfo, RenderPassInfo.BonePositionListener[] listeners) {
      Matrix4f bonePose = new Matrix4f(poseStack.last().pose());
      Matrix4f localPose = extractPoseFromRoot(bonePose, renderPassInfo.getPreRenderMatrixState());
      Matrix4f modelPose = extractPoseFromRoot(bonePose, renderPassInfo.getModelRenderMatrixState());
      Vec3 position = renderPassInfo.renderState().getGeckolibData(DataTickets.POSITION);
      Matrix4f worldPose = position == null ? null : addPosToMatrix(new Matrix4f(localPose), position);
      Vec3 localPos = renderPoseToPosition(localPose, 1.0F, 1.0F, 1.0F);
      Vec3 modelPos = renderPoseToPosition(modelPose, -16.0F, 16.0F, 16.0F);
      Vec3 worldPos = worldPose == null ? null : renderPoseToPosition(worldPose, 1.0F, 1.0F, 1.0F);

      for (RenderPassInfo.BonePositionListener positionListener : listeners) {
         positionListener.accept(worldPos, modelPos, localPos);
      }
   }

   public static void faceRotation(PoseStack poseStack, Entity animatable, float partialTick) {
      poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()) - 90.0F));
      poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot())));
   }

   public static Matrix4f translateMatrix(Matrix4f matrix, Vector3f vector) {
      return matrix.translateLocal(vector);
   }

   public static IntIntPair getTextureDimensions(Identifier texture) {
      GpuTexture gpuTexture = Minecraft.getInstance().getTextureManager().getTexture(texture).getTexture();
      return IntIntPair.of(gpuTexture.getWidth(0), gpuTexture.getHeight(0));
   }

   public static void fixInvertedFlatCube(GeoCube cube, Vector3f normal) {
      if (normal.x() < 0.0F && cube.size().x() == 0.0) {
         normal.mul(-1.0F, 1.0F, 1.0F);
      }

      if (normal.y() < 0.0F && cube.size().y() == 0.0) {
         normal.mul(1.0F, -1.0F, 1.0F);
      }

      if (normal.z() < 0.0F && cube.size().z() == 0.0) {
         normal.mul(1.0F, 1.0F, -1.0F);
      }
   }

   public static void optionalRotateZYX(PoseStack poseStack, double z, double y, double x) {
      if (z != 0.0 || y != 0.0 || x != 0.0) {
         Quaternionf quat = new Quaternionf();
         if (x == 0.0 && y == 0.0) {
            quat.rotationZ((float)z);
         } else if (x == 0.0 && z == 0.0) {
            quat.rotationY((float)y);
         } else if (y == 0.0 && z == 0.0) {
            quat.rotationX((float)x);
         } else {
            quat.rotationZYX((float)z, (float)y, (float)x);
         }

         poseStack.mulPose(quat);
      }
   }

   public static ItemStackRenderState createRenderStateForItem(ItemStack itemStack, ItemModelResolver itemModelResolver, ItemDisplayContext displayContext) {
      return createRenderStateForItem(itemStack, itemModelResolver, displayContext, null);
   }

   public static ItemStackRenderState createRenderStateForItem(
      ItemStack stack, ItemModelResolver itemModelResolver, ItemDisplayContext displayContext, @Nullable Entity owner
   ) {
      ItemStackRenderState renderState = new ItemStackRenderState();
      if (owner instanceof LivingEntity livingEntity) {
         itemModelResolver.updateForLiving(renderState, stack, displayContext, livingEntity);
      } else if (owner != null) {
         itemModelResolver.updateForNonLiving(renderState, stack, displayContext, owner);
      } else {
         itemModelResolver.updateForTopItem(renderState, stack, displayContext, null, null, 0);
      }

      return renderState;
   }

   public static BlockModelRenderState createRenderStateForBlock(BlockState blockState, BlockModelResolver blockModelResolver) {
      return createRenderStateForBlock(blockState, blockModelResolver, BlockDisplayContext.create());
   }

   public static BlockModelRenderState createRenderStateForBlock(
      BlockState blockState, BlockModelResolver blockModelResolver, BlockDisplayContext displayContext
   ) {
      BlockModelRenderState renderState = new BlockModelRenderState();
      blockModelResolver.update(renderState, blockState, displayContext);
      return renderState;
   }

   public static Identifier getEmissiveResource(Identifier textureLocation) {
      return textureLocation.withPath(path -> path.replace(".png", "_glowmask.png"));
   }

   public static @Nullable GeoReplacedEntityRenderer<?, ?, ?> getReplacedEntityRenderer(EntityType<?> entityType) {
      return Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(entityType) instanceof GeoReplacedEntityRenderer<?, ?, ?> replacedEntityRenderer
         ? replacedEntityRenderer
         : null;
   }

   public static @Nullable GeoItemRenderer<?> getGeckoLibItemRenderer(Item item) {
      return GeoRenderProvider.of(item).getGeoItemRenderer();
   }

   public static @Nullable GeoEntityRenderer<?, ?> getGeckoLibEntityRenderer(EntityType<?> entityType) {
      return Minecraft.getInstance().getEntityRenderDispatcher().renderers.get(entityType) instanceof GeoEntityRenderer<?, ?> geoEntityRenderer
         ? geoEntityRenderer
         : null;
   }

   public static @Nullable GeoBlockRenderer<?, ?> getGeckoLibBlockRenderer(BlockEntityType<?> blockEntityType) {
      return Minecraft.getInstance().getBlockEntityRenderDispatcher().renderers.get(blockEntityType) instanceof GeoBlockRenderer<?, ?> geoBlockRenderer
         ? geoBlockRenderer
         : null;
   }

   public static @Nullable GeoArmorRenderer<?, ?> getGeckoLibArmorRenderer(Item item) {
      ItemStack stack = item.getDefaultInstance();
      Equippable equippable = (Equippable)stack.getOrDefault(DataComponents.EQUIPPABLE, null);
      return equippable == null ? null : getGeckoLibArmorRenderer(stack, equippable.slot());
   }

   public static @Nullable GeoArmorRenderer<?, ?> getGeckoLibArmorRenderer(ItemStack stack, EquipmentSlot slot) {
      return GeoRenderProvider.of(stack).getGeoArmorRenderer(stack, slot);
   }

   public static @Nullable GeoAnimatable getReplacedAnimatable(EntityType<?> entityType) {
      GeoReplacedEntityRenderer<?, ?, ?> replacedEntityRenderer = getReplacedEntityRenderer(entityType);
      return replacedEntityRenderer == null ? null : replacedEntityRenderer.getAnimatable();
   }

   private RenderUtil() {
   }
}
