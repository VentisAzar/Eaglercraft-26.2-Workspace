package com.geckolib.service;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public interface GeckoLibEvents {
   <T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> void fireCompileBlockRenderLayers(GeoBlockRenderer<T, R> var1);

   <T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> void fireCompileBlockRenderState(GeoBlockRenderer<T, R> var1, R var2, T var3);

   <T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> boolean fireBlockPreRender(RenderPassInfo<R> var1, SubmitNodeCollector var2);

   <T extends Item & GeoItem, R extends HumanoidRenderState> void fireCompileArmorRenderLayers(GeoArmorRenderer<T, R> var1);

   <T extends Item & GeoItem, O extends GeoArmorRenderer.RenderData, R extends HumanoidRenderState> void fireCompileArmorRenderState(
      GeoArmorRenderer<T, R> var1, R var2, T var3, O var4
   );

   <T extends Item & GeoItem, R extends HumanoidRenderState> boolean fireArmorPreRender(RenderPassInfo<R> var1, SubmitNodeCollector var2);

   <T extends Entity & GeoAnimatable, R extends EntityRenderState> void fireCompileEntityRenderLayers(GeoEntityRenderer<T, R> var1);

   <T extends Entity & GeoAnimatable, R extends EntityRenderState> void fireCompileEntityRenderState(GeoEntityRenderer<T, R> var1, R var2, T var3);

   <T extends Entity & GeoAnimatable, R extends EntityRenderState> boolean fireEntityPreRender(RenderPassInfo<R> var1, SubmitNodeCollector var2);

   <T extends GeoAnimatable, E extends Entity, R extends EntityRenderState> void fireCompileReplacedEntityRenderLayers(GeoReplacedEntityRenderer<T, E, R> var1);

   <T extends GeoAnimatable, E extends Entity, R extends EntityRenderState> void fireCompileReplacedEntityRenderState(
      GeoReplacedEntityRenderer<T, E, R> var1, R var2, T var3, E var4
   );

   <T extends GeoAnimatable, E extends Entity, R extends EntityRenderState> boolean fireReplacedEntityPreRender(
      RenderPassInfo<R> var1, SubmitNodeCollector var2
   );

   <T extends Item & GeoAnimatable> void fireCompileItemRenderLayers(GeoItemRenderer<T> var1);

   <T extends Item & GeoAnimatable, O extends GeoItemRenderer.RenderData, R extends GeoRenderState> void fireCompileItemRenderState(
      GeoItemRenderer<T> var1, R var2, T var3, O var4
   );

   <T extends Item & GeoAnimatable> boolean fireItemPreRender(RenderPassInfo<GeoRenderState> var1, SubmitNodeCollector var2);

   <T extends GeoAnimatable, E, R extends GeoRenderState> void fireCompileObjectRenderLayers(GeoObjectRenderer<T, E, R> var1);

   <T extends GeoAnimatable, E, R extends GeoRenderState> void fireCompileObjectRenderState(GeoObjectRenderer<T, E, R> var1, R var2, T var3, @Nullable E var4);

   <T extends GeoAnimatable, E, R extends GeoRenderState> boolean fireObjectPreRender(RenderPassInfo<R> var1, SubmitNodeCollector var2);
}
