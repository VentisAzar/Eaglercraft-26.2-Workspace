package com.geckolib.event;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.event.armor.CompileArmorRenderLayersEvent;
import com.geckolib.event.armor.CompileArmorRenderStateEvent;
import com.geckolib.event.armor.GeoArmorPreRenderEvent;
import com.geckolib.event.block.CompileBlockRenderLayersEvent;
import com.geckolib.event.block.CompileBlockRenderStateEvent;
import com.geckolib.event.block.GeoBlockPreRenderEvent;
import com.geckolib.event.entity.CompileEntityRenderLayersEvent;
import com.geckolib.event.entity.CompileEntityRenderStateEvent;
import com.geckolib.event.entity.GeoEntityPreRenderEvent;
import com.geckolib.event.item.CompileItemRenderLayersEvent;
import com.geckolib.event.item.CompileItemRenderStateEvent;
import com.geckolib.event.item.GeoItemPreRenderEvent;
import com.geckolib.event.object.CompileObjectRenderLayersEvent;
import com.geckolib.event.object.CompileObjectRenderStateEvent;
import com.geckolib.event.object.GeoObjectPreRenderEvent;
import com.geckolib.event.replacedentity.CompileReplacedEntityRenderLayersEvent;
import com.geckolib.event.replacedentity.CompileReplacedEntityRenderStateEvent;
import com.geckolib.event.replacedentity.GeoReplacedEntityPreRenderEvent;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.service.GeckoLibEvents;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public class GeckoLibEventsFabric implements GeckoLibEvents {
   @Override
   public <T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> void fireCompileBlockRenderLayers(GeoBlockRenderer<T, R> renderer) {
      ((CompileBlockRenderLayersEvent.Listener)CompileBlockRenderLayersEvent.EVENT.invoker()).handle(new CompileBlockRenderLayersEvent<>(renderer));
   }

   @Override
   public <T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> void fireCompileBlockRenderState(
      GeoBlockRenderer<T, R> renderer, R renderState, T animatable
   ) {
      ((CompileBlockRenderStateEvent.Listener)CompileBlockRenderStateEvent.EVENT.invoker())
         .handle(new CompileBlockRenderStateEvent<>(renderer, renderState, animatable));
   }

   @Override
   public <T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> boolean fireBlockPreRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks
   ) {
      return ((GeoBlockPreRenderEvent.Listener)GeoBlockPreRenderEvent.EVENT.invoker()).handle(new GeoBlockPreRenderEvent<>(renderPassInfo, renderTasks));
   }

   @Override
   public <T extends Item & GeoItem, R extends HumanoidRenderState> void fireCompileArmorRenderLayers(GeoArmorRenderer<T, R> renderer) {
      ((CompileArmorRenderLayersEvent.Listener)CompileArmorRenderLayersEvent.EVENT.invoker()).handle(new CompileArmorRenderLayersEvent<>(renderer));
   }

   @Override
   public <T extends Item & GeoItem, O extends GeoArmorRenderer.RenderData, R extends HumanoidRenderState> void fireCompileArmorRenderState(
      GeoArmorRenderer<T, R> renderer, R renderState, T animatable, O renderData
   ) {
      ((CompileArmorRenderStateEvent.Listener)CompileArmorRenderStateEvent.EVENT.invoker())
         .handle(new CompileArmorRenderStateEvent<>(renderer, renderState, animatable, renderData));
   }

   @Override
   public <T extends Item & GeoItem, R extends HumanoidRenderState> boolean fireArmorPreRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks
   ) {
      return ((GeoArmorPreRenderEvent.Listener)GeoArmorPreRenderEvent.EVENT.invoker()).handle(new GeoArmorPreRenderEvent<>(renderPassInfo, renderTasks));
   }

   @Override
   public <T extends Entity & GeoAnimatable, R extends EntityRenderState> void fireCompileEntityRenderLayers(GeoEntityRenderer<T, R> renderer) {
      ((CompileEntityRenderLayersEvent.Listener)CompileEntityRenderLayersEvent.EVENT.invoker()).handle(new CompileEntityRenderLayersEvent<>(renderer));
   }

   @Override
   public <T extends Entity & GeoAnimatable, R extends EntityRenderState> void fireCompileEntityRenderState(
      GeoEntityRenderer<T, R> renderer, R renderState, T animatable
   ) {
      ((CompileEntityRenderStateEvent.Listener)CompileEntityRenderStateEvent.EVENT.invoker())
         .handle(new CompileEntityRenderStateEvent<>(renderer, renderState, animatable));
   }

   @Override
   public <T extends Entity & GeoAnimatable, R extends EntityRenderState> boolean fireEntityPreRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks
   ) {
      return ((GeoEntityPreRenderEvent.Listener)GeoEntityPreRenderEvent.EVENT.invoker()).handle(new GeoEntityPreRenderEvent<>(renderPassInfo, renderTasks));
   }

   @Override
   public <T extends GeoAnimatable, E extends Entity, R extends EntityRenderState> void fireCompileReplacedEntityRenderLayers(
      GeoReplacedEntityRenderer<T, E, R> renderer
   ) {
      ((CompileReplacedEntityRenderLayersEvent.Listener)CompileReplacedEntityRenderLayersEvent.EVENT.invoker())
         .handle(new CompileReplacedEntityRenderLayersEvent<>(renderer));
   }

   @Override
   public <T extends GeoAnimatable, E extends Entity, R extends EntityRenderState> void fireCompileReplacedEntityRenderState(
      GeoReplacedEntityRenderer<T, E, R> renderer, R renderState, T animatable, E entity
   ) {
      ((CompileReplacedEntityRenderStateEvent.Listener)CompileReplacedEntityRenderStateEvent.EVENT.invoker())
         .handle(new CompileReplacedEntityRenderStateEvent<>(renderer, renderState, animatable, entity));
   }

   @Override
   public <T extends GeoAnimatable, E extends Entity, R extends EntityRenderState> boolean fireReplacedEntityPreRender(
      RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks
   ) {
      return ((GeoReplacedEntityPreRenderEvent.Listener)GeoReplacedEntityPreRenderEvent.EVENT.invoker())
         .handle(new GeoReplacedEntityPreRenderEvent<>(renderPassInfo, renderTasks));
   }

   @Override
   public <T extends Item & GeoAnimatable> void fireCompileItemRenderLayers(GeoItemRenderer<T> renderer) {
      ((CompileItemRenderLayersEvent.Listener)CompileItemRenderLayersEvent.EVENT.invoker()).handle(new CompileItemRenderLayersEvent<>(renderer));
   }

   @Override
   public <T extends Item & GeoAnimatable, O extends GeoItemRenderer.RenderData, R extends GeoRenderState> void fireCompileItemRenderState(
      GeoItemRenderer<T> renderer, R renderState, T animatable, O renderData
   ) {
      ((CompileItemRenderStateEvent.Listener)CompileItemRenderStateEvent.EVENT.invoker())
         .handle(new CompileItemRenderStateEvent<>(renderer, renderState, animatable, renderData));
   }

   @Override
   public <T extends Item & GeoAnimatable> boolean fireItemPreRender(RenderPassInfo<GeoRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      return ((GeoItemPreRenderEvent.Listener)GeoItemPreRenderEvent.EVENT.invoker()).handle(new GeoItemPreRenderEvent<>(renderPassInfo, renderTasks));
   }

   @Override
   public <T extends GeoAnimatable, E, R extends GeoRenderState> void fireCompileObjectRenderLayers(GeoObjectRenderer<T, E, R> renderer) {
      ((CompileObjectRenderLayersEvent.Listener)CompileObjectRenderLayersEvent.EVENT.invoker()).handle(new CompileObjectRenderLayersEvent<>(renderer));
   }

   @Override
   public <T extends GeoAnimatable, E, R extends GeoRenderState> void fireCompileObjectRenderState(
      GeoObjectRenderer<T, E, R> renderer, R renderState, T animatable, @Nullable E relatedObject
   ) {
      ((CompileObjectRenderStateEvent.Listener)CompileObjectRenderStateEvent.EVENT.invoker())
         .handle(new CompileObjectRenderStateEvent<>(renderer, renderState, animatable, relatedObject));
   }

   @Override
   public <T extends GeoAnimatable, E, R extends GeoRenderState> boolean fireObjectPreRender(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      return ((GeoObjectPreRenderEvent.Listener)GeoObjectPreRenderEvent.EVENT.invoker()).handle(new GeoObjectPreRenderEvent<>(renderPassInfo, renderTasks));
   }
}
