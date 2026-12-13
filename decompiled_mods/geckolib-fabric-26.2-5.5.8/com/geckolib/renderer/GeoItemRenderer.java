package com.geckolib.renderer;

import com.geckolib.GeckoLibClientServices;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedItemGeoModel;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.GeoRenderLayersContainer;
import com.geckolib.util.ClientUtil;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.platform.Lighting.Entry;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class GeoItemRenderer<T extends Item & GeoAnimatable> implements GeoRenderer<T, GeoItemRenderer.RenderData, GeoRenderState> {
   public static final DataTicket<Item> CURRENT_ITEM = DataTicket.create("geoitemrenderer_current_item", new TypeToken<Item>() {});
   protected final GeoRenderLayersContainer<T, GeoItemRenderer.RenderData, GeoRenderState> renderLayers = new GeoRenderLayersContainer<>(this);
   protected final GeoModel<T> model;
   protected float scaleWidth = 1.0F;
   protected float scaleHeight = 1.0F;
   protected boolean useEntityGuiLighting = false;

   public <I extends T> GeoItemRenderer(I item) {
      this(new DefaultedItemGeoModel<>(BuiltInRegistries.ITEM.getKey(item)));
   }

   public GeoItemRenderer(GeoModel<T> model) {
      this(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels(), model);
   }

   public GeoItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet, GeoModel<T> model) {
      this.model = model;
   }

   public GeoItemRenderer<T> useAlternateGuiLighting() {
      this.useEntityGuiLighting = true;
      return this;
   }

   public void setupLightingForGuiRender() {
      if (this.useEntityGuiLighting) {
         Minecraft.getInstance().gameRenderer.lighting().setupFor(Entry.ENTITY_IN_UI);
      } else {
         Minecraft.getInstance().gameRenderer.lighting().setupFor(Entry.ITEMS_3D);
      }
   }

   @Override
   public GeoModel<T> getGeoModel() {
      return this.model;
   }

   @Override
   public List<GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState>> getRenderLayers() {
      return this.renderLayers.getRenderLayers();
   }

   public GeoItemRenderer<T> withRenderLayer(Function<? super GeoItemRenderer<T>, GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState>> renderLayer) {
      return this.withRenderLayer(renderLayer.apply(this));
   }

   public GeoItemRenderer<T> withRenderLayer(GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState> renderLayer) {
      this.renderLayers.addLayer(renderLayer);
      return this;
   }

   public GeoItemRenderer<T> withScale(float scale) {
      return this.withScale(scale, scale);
   }

   public GeoItemRenderer<T> withScale(float scaleWidth, float scaleHeight) {
      this.scaleWidth = scaleWidth;
      this.scaleHeight = scaleHeight;
      return this;
   }

   @Internal
   public long getInstanceId(T animatable, GeoItemRenderer.RenderData renderData) {
      return GeoItem.getId(renderData.itemStack);
   }

   @Internal
   public void captureDefaultRenderState(T animatable, GeoItemRenderer.RenderData renderData, GeoRenderState renderState, float partialTick) {
      GeoRenderer.super.captureDefaultRenderState(animatable, renderData, renderState, partialTick);
      ItemStack stack = renderData.itemStack;
      renderState.addGeckolibData(CURRENT_ITEM, animatable);
      renderState.addGeckolibData(DataTickets.ITEM_RENDER_PERSPECTIVE, renderData.renderPerspective);
      renderState.addGeckolibData(DataTickets.IS_ENCHANTED, stack.isEnchanted());
      renderState.addGeckolibData(DataTickets.IS_STACKABLE, stack.isStackable());
      renderState.addGeckolibData(
         DataTickets.MAX_USE_DURATION, ClientUtil.getClientPlayer() != null ? stack.getUseDuration(ClientUtil.getClientPlayer()) : 72000
      );
      renderState.addGeckolibData(DataTickets.MAX_DURABILITY, stack.getMaxDamage());
      renderState.addGeckolibData(DataTickets.REMAINING_DURABILITY, stack.isDamageableItem() ? stack.getMaxDamage() - stack.getDamageValue() : 1);
      animatable.getAnimatableInstanceCache()
         .getManagerForId(renderState.getOrDefaultGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, -1L))
         .setAnimatableData(DataTickets.ITEM_RENDER_PERSPECTIVE, renderData.renderPerspective);
   }

   @Override
   public void preRenderPass(RenderPassInfo<GeoRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      GeoRenderState renderState = renderPassInfo.renderState();
      renderState.getGeckolibData(DataTickets.ANIMATABLE_MANAGER)
         .setAnimatableData(DataTickets.ITEM_RENDER_PERSPECTIVE, renderState.getGeckolibData(DataTickets.ITEM_RENDER_PERSPECTIVE));
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<GeoRenderState> renderPassInfo, float widthScale, float heightScale) {
      GeoRenderer.super.scaleModelForRender(renderPassInfo, this.scaleWidth * widthScale, this.scaleHeight * heightScale);
   }

   @Override
   public void adjustRenderPose(RenderPassInfo<GeoRenderState> renderPassInfo) {
      renderPassInfo.poseStack().translate(0.5F, 0.51F, 0.5F);
   }

   public void submit(GeoRenderState renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, int outlineColor) {
      renderState.addGeckolibData(DataTickets.OUTLINE_COLOR, outlineColor);
      this.performRenderPass(renderState, poseStack, renderTasks, Minecraft.getInstance().levelRenderer.levelRenderState.cameraRenderState, null);
   }

   public GeoRenderState createRenderState(T animatable, GeoItemRenderer.RenderData relatedObject) {
      return new GeoRenderState.Impl();
   }

   @Override
   public void fireCompileRenderLayersEvent() {
      GeckoLibClientServices.EVENTS.fireCompileItemRenderLayers(this);
   }

   public void fireCompileRenderStateEvent(T animatable, GeoItemRenderer.RenderData renderData, GeoRenderState renderState, float partialTick) {
      GeckoLibClientServices.EVENTS.fireCompileItemRenderState(this, renderState, animatable, renderData);
   }

   @Override
   public boolean firePreRenderEvent(RenderPassInfo<GeoRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      return GeckoLibClientServices.EVENTS.fireItemPreRender(renderPassInfo, renderTasks);
   }

   public record RenderData(
      ItemStack itemStack,
      ItemStackRenderState vanillaRenderState,
      ItemDisplayContext renderPerspective,
      @Nullable ClientLevel level,
      @Nullable ItemOwner itemOwner
   ) {
   }
}
