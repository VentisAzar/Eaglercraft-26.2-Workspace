package com.anthonyhilyard.iceberg.renderer;

import com.anthonyhilyard.iceberg.util.EntityCollector;
import com.anthonyhilyard.iceberg.util.IGuiRenderStateAccess;
import com.anthonyhilyard.iceberg.util.ItemUtil;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector4f;

public class CustomItemRenderer {
   private final Minecraft minecraft;
   private RenderTarget renderTarget;
   private final ProjectionMatrixBuffer projectionMatrixBuffer;
   private final Projection projection = new Projection();
   private final SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
   private boolean isClosed = false;
   private static ArmorStand armorStand = null;
   private static Wolf wolf = null;
   private static Horse horse = null;
   private static Entity cachedSpawnEntity = null;
   private static Pair<Item, DataComponentMap> cachedArmorStandItem = null;
   private static Pair<Item, DataComponentMap> cachedHorseArmorItem = null;
   private static Pair<Item, DataComponentMap> cachedWolfArmorItem = null;
   private static Pair<Item, DataComponentMap> cachedEntityItem = null;
   private final BlockModelRenderState blockRenderState = new BlockModelRenderState();
   private static long frameCounter = 0L;
   private final List<TextureTarget> targetPool = new ArrayList<>();
   private int maxTargetPoolCount = 10;
   private int targetPoolIndex = 0;
   private long lastRenderedFrame = -1L;
   private static final List<Item> horseArmor = List.of(
      Items.COPPER_HORSE_ARMOR,
      Items.IRON_HORSE_ARMOR,
      Items.LEATHER_HORSE_ARMOR,
      Items.GOLDEN_HORSE_ARMOR,
      Items.DIAMOND_HORSE_ARMOR,
      Items.NETHERITE_HORSE_ARMOR
   );

   public CustomItemRenderer(Minecraft mc) {
      this.minecraft = mc;
      this.projectionMatrixBuffer = new ProjectionMatrixBuffer("iceberg_custom_item");
   }

   public static void onRenderTickStart() {
      frameCounter++;
   }

   private TextureTarget acquireRenderTarget(int fboWidth, int fboHeight, boolean useDepth) {
      if (frameCounter != this.lastRenderedFrame) {
         this.targetPoolIndex = 0;
         this.lastRenderedFrame = frameCounter;
      }

      if (this.targetPoolIndex >= this.targetPool.size()) {
         this.targetPool.add(this.getTextureTarget(fboWidth, fboHeight, useDepth));
      }

      TextureTarget target = this.targetPool.get(this.targetPoolIndex);
      if (target.height != fboHeight || target.width != fboWidth) {
         target.destroyBuffers();
         target = this.getTextureTarget(fboWidth, fboHeight, useDepth);
         this.targetPool.set(this.targetPoolIndex, target);
      }

      this.targetPoolIndex = (this.targetPoolIndex + 1) % this.maxTargetPoolCount;
      return target;
   }

   private TextureTarget getTextureTarget(int fboWidth, int fboHeight, boolean useDepth) {
      return new TextureTarget("Iceberg Item Renderer #" + this.targetPoolIndex, fboWidth, fboHeight, useDepth, GpuFormat.RGBA8_UNORM);
   }

   public int getMaxTargetPoolCount() {
      return this.maxTargetPoolCount;
   }

   public void setMaxTargetPoolCount(int count) {
      this.maxTargetPoolCount = count;
   }

   public void renderDetailModelIntoGUI(ItemStack stack, int x, int y, Quaternionf rotation, GuiGraphicsExtractor graphics) {
      this.drawAndBlit(graphics, stack, x, y, 1.0F, rotation, true);
   }

   public void renderItemModelIntoGUIWithAlpha(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, float alpha) {
      this.drawAndBlit(graphics, stack, x, y, alpha, null, false);
   }

   public void renderItemIntoGUI(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, float alpha, Quaternionf rotation) {
      this.drawAndBlit(graphics, stack, x, y, alpha, rotation, false);
   }

   private void drawAndBlit(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, float alpha, Quaternionf rotation, boolean renderEntities) {
      if (!this.isClosed && !stack.isEmpty()) {
         TrackingItemStackRenderState itemState = new TrackingItemStackRenderState();
         this.minecraft.getItemModelResolver().updateForTopItem(itemState, stack, ItemDisplayContext.GUI, this.minecraft.level, this.minecraft.player, 0);
         if (!itemState.isEmpty()) {
            int fboSize = 96;
            this.renderTarget = this.acquireRenderTarget(fboSize, fboSize, true);
            RenderPass clearPass = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(
                  () -> "Item",
                  this.renderTarget.getColorTextureView(),
                  Optional.of(new Vector4f(0.0F, 0.0F, 0.0F, 0.0F)),
                  this.renderTarget.getDepthTextureView(),
                  OptionalDouble.of(0.0)
               );
            if (clearPass != null) {
               clearPass.close();
            }

            RenderSystem.outputColorTextureOverride = this.renderTarget.getColorTextureView();
            RenderSystem.outputDepthTextureOverride = this.renderTarget.getDepthTextureView();
            RenderSystem.backupProjectionMatrix();
            Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
            modelViewStack.pushMatrix();
            modelViewStack.identity();
            this.projection.setupOrtho(-1000.0F, 1000.0F, 16.0F, 16.0F, true);
            RenderSystem.setProjectionMatrix(this.projectionMatrixBuffer.getBuffer(this.projection), ProjectionType.ORTHOGRAPHIC);
            PoseStack poseStack = new PoseStack();
            poseStack.translate(8.0, 8.0, 150.0);
            poseStack.scale(16.0F, -16.0F, 16.0F);
            if (rotation != null) {
               poseStack.mulPose(rotation);
            }

            boolean isSpinning = rotation != null;
            boolean is3D = itemState.usesBlockLight() || isSpinning;
            boolean renderedEntity = false;
            if (renderEntities && this.tryEntityRenderers(stack, poseStack, rotation)) {
               renderedEntity = true;
               is3D = true;
            }

            if (!renderedEntity && rotation != null) {
               poseStack.scale(0.8F, 0.8F, 0.8F);
            }

            if (!is3D) {
               this.minecraft.gameRenderer.lighting().setupFor(Entry.ITEMS_FLAT);
            }

            if (!renderedEntity) {
               itemState.submit(poseStack, this.submitNodeStorage, 15728880, OverlayTexture.NO_OVERLAY, 0);
            }

            this.minecraft.gameRenderer.featureRenderDispatcher().renderAllFeatures(this.submitNodeStorage);
            if (!is3D) {
               this.minecraft.gameRenderer.lighting().setupFor(Entry.ITEMS_3D);
            }

            modelViewStack.popMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
            int color = ARGB.color((int)(alpha * 255.0F), 255, 255, 255);
            GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            ((IGuiRenderStateAccess)graphics)
               .getGuiRenderState()
               .addGuiElement(
                  new BlitRenderState(
                     RenderPipelines.GUI_TEXTURED,
                     TextureSetup.singleTexture(this.renderTarget.getColorTextureView(), sampler),
                     new Matrix3x2f(graphics.pose()),
                     x,
                     y,
                     x + 16,
                     y + 16,
                     0.0F,
                     1.0F,
                     1.0F,
                     0.0F,
                     color,
                     null
                  )
               );
         }
      }
   }

   private boolean tryEntityRenderers(ItemStack stack, PoseStack poseStack, Quaternionf rotation) {
      boolean renderedEntity = false;
      if (ItemUtil.getEquipmentSlot(stack).isArmor() && this.renderArmor(stack, poseStack)) {
         renderedEntity = true;
      }

      if (!renderedEntity
         && this.minecraft.level != null
         && EntityCollector.itemCreatesEntity(stack, Entity.class, this.minecraft.level.registryAccess())
         && this.updateEntity(stack)) {
         poseStack.pushPose();
         poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
         poseStack.mulPose(Axis.YP.rotationDegrees(225.0F));
         float entityWidth = cachedSpawnEntity.getBbWidth();
         float entityHeight = cachedSpawnEntity.getBbHeight();
         float maxDimension = Math.max(entityWidth, entityHeight);
         float scale = maxDimension != 0.0F ? 0.5F / maxDimension : 1.0F;
         poseStack.scale(scale, scale, scale);
         poseStack.translate(0.0F, -entityHeight / 2.0F, 0.0F);
         this.renderEntityModel(cachedSpawnEntity, poseStack, 15728880);
         poseStack.popPose();
         renderedEntity = true;
      }

      if (!renderedEntity && stack.getItem() instanceof BlockItem blockItem) {
         poseStack.pushPose();
         poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
         poseStack.mulPose(Axis.YP.rotationDegrees(225.0F));
         BlockState blockState = blockItem.getBlock().defaultBlockState();
         if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            poseStack.scale(0.4F, 0.4F, 0.4F);
            poseStack.translate(-0.5F, -1.0F, -0.5F);
            BlockState bottomState = (BlockState)blockState.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
            this.renderBlockState(bottomState, poseStack, this.submitNodeStorage, 15728880, OverlayTexture.NO_OVERLAY);
            poseStack.pushPose();
            poseStack.translate(0.0F, 1.0F, 0.0F);
            BlockState topState = (BlockState)blockState.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
            this.renderBlockState(topState, poseStack, this.submitNodeStorage, 15728880, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
         } else {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            this.renderBlockState(blockState, poseStack, this.submitNodeStorage, 15728880, OverlayTexture.NO_OVERLAY);
         }

         if (blockItem.getBlock() instanceof EntityBlock entityBlock) {
            this.renderBlockEntity(stack, poseStack, entityBlock, blockState);
         }

         poseStack.popPose();
         renderedEntity = true;
      }

      return renderedEntity;
   }

   private void renderBlockState(BlockState blockState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords) {
      this.blockRenderState.clear();
      BlockStateModel model = this.minecraft.getModelManager().getBlockStateModelSet().get(blockState);
      List<BlockStateModelPart> parts = this.blockRenderState.setupModel(new Matrix4f(), model.hasMaterialFlag(1));
      model.collectParts(this.blockRenderState.scratchRandomSource(1L), parts);
      this.blockRenderState.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, 0);
   }

   private boolean renderArmor(ItemStack stack, PoseStack poseStack) {
      if (horseArmor.contains(stack.getItem()) && this.updateHorseArmor(stack)) {
         poseStack.pushPose();
         poseStack.scale(0.28F, 0.28F, 0.28F);
         poseStack.translate(0.0F, -1.2F, 0.0F);
         this.renderEntityModel(horse, poseStack, 15728880);
         poseStack.popPose();
         return true;
      }

      if (stack.getItem() == Items.WOLF_ARMOR && this.updateWolfArmor(stack)) {
         poseStack.pushPose();
         poseStack.scale(0.65F, 0.65F, 0.65F);
         poseStack.translate(0.0F, -0.5F, 0.0F);
         this.renderEntityModel(wolf, poseStack, 15728880);
         poseStack.popPose();
         return true;
      }

      if (this.updateArmorStand(stack)) {
         poseStack.pushPose();
         float scale = 0.5F;
         float yOffset = -1.0F;
         switch (ItemUtil.getEquipmentSlot(stack)) {
            case HEAD:
               scale = 0.85F;
               yOffset = -1.75F;
               break;
            case CHEST:
               scale = 0.65F;
               yOffset = -1.15F;
               break;
            case LEGS:
               scale = 0.7F;
               yOffset = -0.7F;
               break;
            case FEET:
               scale = 0.85F;
               yOffset = -0.2F;
         }

         poseStack.scale(scale, scale, scale);
         poseStack.translate(0.0F, yOffset, 0.0F);
         poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
         this.renderEntityModel(armorStand, poseStack, 15728880);
         poseStack.popPose();
         return true;
      } else {
         return false;
      }
   }

   private <T extends Entity, S extends EntityRenderState> void renderEntityModel(T entity, PoseStack poseStack, int packedLight) {
      EntityRenderDispatcher dispatcher = this.minecraft.getEntityRenderDispatcher();
      EntityRenderer<T, S> renderer = (EntityRenderer<T, S>)(EntityRenderer<?, ?>)dispatcher.getRenderer(entity);
      if (renderer != null) {
         S state = (S)renderer.createRenderState(entity, 1.0F);
         state.lightCoords = packedLight;
         poseStack.pushPose();
         poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));

         try {
            renderer.submit(state, poseStack, this.submitNodeStorage, null);
         } catch (Exception var8) {
         }

         poseStack.popPose();
      }
   }

   private <T extends BlockEntity, S extends BlockEntityRenderState> boolean renderBlockEntity(
      ItemStack itemStack, PoseStack poseStack, EntityBlock entityBlock, BlockState blockState
   ) {
      try {
         BlockEntity blockEntity = entityBlock.newBlockEntity(BlockPos.ZERO, blockState);
         if (blockEntity != null) {
            blockEntity.applyComponentsFromItemStack(itemStack);
            BlockEntityRenderer<T, S> renderer = (BlockEntityRenderer<T, S>)(BlockEntityRenderer<?, ?>)this.minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
            if (renderer != null) {
               S state = (S)renderer.createRenderState();
               float partialTicks = this.minecraft.getDeltaTracker().getGameTimeDeltaTicks();
               renderer.extractRenderState((T)blockEntity, state, partialTicks, Vec3.ZERO, null);
               renderer.submit(state, poseStack, this.submitNodeStorage, null);
               return true;
            }
         }
      } catch (Exception var9) {
      }

      return false;
   }

   private Entity getEntityFromItem(ItemStack itemStack) {
      Entity collectedEntity = null;
      List<Entity> collectedEntities = this.minecraft.level == null
         ? List.of()
         : EntityCollector.collectEntitiesFromItem(itemStack, this.minecraft.level.registryAccess());
      if (!collectedEntities.isEmpty()) {
         collectedEntity = collectedEntities.get(0);
      }

      if (collectedEntity != null) {
         collectedEntity.setId(1);
      }

      return collectedEntity;
   }

   private boolean updateEntity(ItemStack itemStack) {
      Pair<Item, DataComponentMap> entityItem = Pair.of(itemStack.getItem(), itemStack.getComponents());
      if (cachedSpawnEntity == null || cachedEntityItem == null || !cachedEntityItem.equals(entityItem)) {
         cachedSpawnEntity = this.getEntityFromItem(itemStack);
         cachedEntityItem = entityItem;
      }

      return cachedSpawnEntity != null;
   }

   private boolean updateArmorStand(ItemStack itemStack) {
      EquipmentSlot equipmentSlot = ItemUtil.getEquipmentSlot(itemStack);
      if (!equipmentSlot.isArmor()) {
         return false;
      }

      if (armorStand == null && this.minecraft.level != null) {
         armorStand = (ArmorStand)EntityTypes.ARMOR_STAND.create(this.minecraft.level, EntitySpawnReason.COMMAND);
         if (armorStand != null) {
            armorStand.setInvisible(true);
            armorStand.setId(1);
         }
      }

      if (armorStand == null) {
         return false;
      }

      Pair<Item, DataComponentMap> currentItem = Pair.of(itemStack.getItem(), itemStack.getComponents());
      if (!currentItem.equals(cachedArmorStandItem)) {
         for (EquipmentSlot slot : EquipmentSlot.values()) {
            armorStand.setItemSlot(slot, ItemStack.EMPTY);
         }

         armorStand.setItemSlot(equipmentSlot, itemStack);
         cachedArmorStandItem = currentItem;
      }

      return true;
   }

   private boolean updateHorseArmor(ItemStack horseArmorItem) {
      if (horse == null && this.minecraft.level != null) {
         horse = (Horse)EntityTypes.HORSE.create(this.minecraft.level, EntitySpawnReason.COMMAND);
         if (horse != null) {
            horse.setInvisible(true);
            horse.setId(1);
         }
      }

      if (horse == null) {
         return false;
      }

      Pair<Item, DataComponentMap> currentItem = Pair.of(horseArmorItem.getItem(), horseArmorItem.getComponents());
      if (!currentItem.equals(cachedHorseArmorItem)) {
         horse.setItemSlot(EquipmentSlot.BODY, horseArmorItem);
         cachedHorseArmorItem = currentItem;
      }

      return true;
   }

   private boolean updateWolfArmor(ItemStack wolfArmorItem) {
      if (wolf == null && this.minecraft.level != null) {
         wolf = (Wolf)EntityTypes.WOLF.create(this.minecraft.level, EntitySpawnReason.COMMAND);
         if (wolf != null) {
            wolf.setInvisible(true);
            wolf.setId(1);
         }
      }

      if (wolf == null) {
         return false;
      }

      Pair<Item, DataComponentMap> currentItem = Pair.of(wolfArmorItem.getItem(), wolfArmorItem.getComponents());
      if (!currentItem.equals(cachedWolfArmorItem)) {
         wolf.setItemSlot(EquipmentSlot.BODY, wolfArmorItem);
         cachedWolfArmorItem = currentItem;
      }

      return true;
   }

   public void close() {
      if (!this.isClosed) {
         this.isClosed = true;

         for (TextureTarget target : this.targetPool) {
            target.destroyBuffers();
         }

         this.targetPool.clear();
         this.renderTarget = null;
         this.projectionMatrixBuffer.close();
      }
   }
}
