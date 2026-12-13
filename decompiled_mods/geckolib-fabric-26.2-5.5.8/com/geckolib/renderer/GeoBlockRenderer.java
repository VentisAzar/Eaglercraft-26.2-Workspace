package com.geckolib.renderer;

import com.geckolib.GeckoLibClientServices;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedBlockGeoModel;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.GeoRenderLayersContainer;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jspecify.annotations.Nullable;

public class GeoBlockRenderer<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState>
   implements GeoRenderer<T, Void, R>,
   BlockEntityRenderer<T, R> {
   protected static final EnumProperty<Direction>[] SUPPORTED_DIRECTION_PROPERTIES = new EnumProperty[]{
      BlockStateProperties.FACING, BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.VERTICAL_DIRECTION, BlockStateProperties.FACING_HOPPER
   };
   public static final DataTicket<Direction> DIRECTION_FACING = DataTicket.create("geoblockrenderer_direction_facing", new TypeToken<Direction>() {});
   protected final GeoRenderLayersContainer<T, Void, R> renderLayers = new GeoRenderLayersContainer<>(this);
   protected final GeoModel<T> model;
   protected final BlockModelResolver blockModelResolver;
   protected float scaleWidth = 1.0F;
   protected float scaleHeight = 1.0F;

   public GeoBlockRenderer(Context context, BlockEntityType<? extends T> blockEntityType) {
      this(context, new DefaultedBlockGeoModel<>(Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntityType))));
   }

   public GeoBlockRenderer(Context context, GeoModel<T> model) {
      this.model = model;
      this.blockModelResolver = context.blockModelResolver();
   }

   protected Direction getBlockStateDirection(T blockEntity) {
      BlockState blockState = blockEntity.getBlockState();

      for (EnumProperty<Direction> property : SUPPORTED_DIRECTION_PROPERTIES) {
         if (blockState.hasProperty(property)) {
            return (Direction)blockState.getValue(property);
         }
      }

      return Direction.NORTH;
   }

   protected void tryRotateByBlockstate(RenderPassInfo<R> renderPassInfo, PoseStack poseStack) {
      Direction facing = renderPassInfo.getOrDefaultGeckolibData(DIRECTION_FACING, Direction.NORTH);
      switch (facing) {
         case SOUTH:
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            break;
         case WEST:
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            break;
         case EAST:
            poseStack.mulPose(Axis.YN.rotationDegrees(90.0F));
            break;
         case UP:
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            break;
         case DOWN:
            poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
      }
   }

   @Override
   public GeoModel<T> getGeoModel() {
      return this.model;
   }

   @Override
   public List<GeoRenderLayer<T, Void, R>> getRenderLayers() {
      return this.renderLayers.getRenderLayers();
   }

   public GeoBlockRenderer<T, R> withRenderLayer(Function<? super GeoBlockRenderer<T, R>, GeoRenderLayer<T, Void, R>> renderLayer) {
      return this.withRenderLayer(renderLayer.apply(this));
   }

   public GeoBlockRenderer<T, R> withRenderLayer(GeoRenderLayer<T, Void, R> renderLayer) {
      this.renderLayers.addLayer(renderLayer);
      return this;
   }

   public GeoBlockRenderer<T, R> withScale(float scale) {
      return this.withScale(scale, scale);
   }

   public GeoBlockRenderer<T, R> withScale(float scaleWidth, float scaleHeight) {
      this.scaleWidth = scaleWidth;
      this.scaleHeight = scaleHeight;
      return this;
   }

   @OverrideOnly
   public long getInstanceId(T animatable, @Nullable Void ignored) {
      return animatable.getBlockPos().hashCode();
   }

   @Internal
   public void captureDefaultRenderState(T animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
      GeoRenderer.super.captureDefaultRenderState(animatable, relatedObject, renderState, partialTick);
      renderState.addGeckolibData(DIRECTION_FACING, this.getBlockStateDirection(animatable));
      renderState.addGeckolibData(DataTickets.POSITION, Vec3.atCenterOf(animatable.getBlockPos()));
   }

   @Override
   public void preRenderPass(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      renderPassInfo.poseStack().translate(0.5, 0.0, 0.5);
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
      GeoRenderer.super.scaleModelForRender(renderPassInfo, this.scaleWidth * widthScale, this.scaleHeight * heightScale);
   }

   @Override
   public void adjustRenderPose(RenderPassInfo<R> renderPassInfo) {
      this.tryRotateByBlockstate(renderPassInfo, renderPassInfo.poseStack());
   }

   @Internal
   public void submit(R renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraRenderState) {
      GeoRenderer.super.performRenderPass(renderState, poseStack, renderTasks, cameraRenderState);
   }

   @Internal
   public R createRenderState() {
      return (R)(new BlockEntityRenderState());
   }

   public void extractRenderState(T blockEntity, R renderState, float partialTick, Vec3 cameraPos, @Nullable CrumblingOverlay damageOverlayState) {
      super.extractRenderState(blockEntity, renderState, partialTick, cameraPos, damageOverlayState);
      this.fillRenderState(blockEntity, null, renderState, partialTick);
   }

   @Override
   public void fireCompileRenderLayersEvent() {
      GeckoLibClientServices.EVENTS.fireCompileBlockRenderLayers(this);
   }

   public void fireCompileRenderStateEvent(T animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
      GeckoLibClientServices.EVENTS.fireCompileBlockRenderState(this, renderState, animatable);
   }

   @Override
   public boolean firePreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      return GeckoLibClientServices.EVENTS.fireBlockPreRender(renderPassInfo, renderTasks);
   }

   @Deprecated
   @Internal
   public final R createRenderState(T animatable, @Nullable Void relatedObject) {
      return (R)(new BlockEntityRenderState());
   }
}
