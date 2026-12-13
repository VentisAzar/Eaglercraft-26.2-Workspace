package com.geckolib.renderer.internal;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer.BakingContext;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

@Internal
public class GeckolibItemSpecialRenderer<T extends Item & GeoAnimatable> implements SpecialModelRenderer<GeckolibItemSpecialRenderer.RenderData<T>> {
   public void submit(
      GeckolibItemSpecialRenderer.@Nullable RenderData<T> renderData,
      PoseStack poseStack,
      SubmitNodeCollector renderTasks,
      int packedLight,
      int packedOverlay,
      boolean hasGlint,
      int outlineColor
   ) {
      if (renderData != null) {
         renderData.renderState.addGeckolibData(DataTickets.HAS_GLINT, hasGlint);
         renderData.renderState.addGeckolibData(DataTickets.PACKED_OVERLAY, packedOverlay);
         renderData.renderState.addGeckolibData(DataTickets.PACKED_LIGHT, packedLight);
         renderData.renderer.submit(renderData.renderState, poseStack, renderTasks, outlineColor);
      }
   }

   public void getExtents(Consumer<Vector3fc> consumer) {
      consumer.accept(new Vector3f(0.0F, 0.0F, 0.0F));
   }

   public GeckolibItemSpecialRenderer.@Nullable RenderData<T> extractArgument(
      ItemStack itemStack, ItemStackRenderState renderState, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable ItemOwner itemOwner
   ) {
      T item = this.makeCovariantItem(itemStack.getItem());
      if (item == null) {
         return null;
      }

      GeoItemRenderer<T> renderer = (GeoItemRenderer<T>)GeoRenderProvider.of(item).getGeoItemRenderer();
      return renderer == null
         ? null
         : new GeckolibItemSpecialRenderer.RenderData<>(
            item, this.buildRenderState(item, itemStack, renderer, renderState, context, level, itemOwner), renderer
         );
   }

   @Deprecated
   public GeckolibItemSpecialRenderer.@Nullable RenderData<T> extractArgument(ItemStack itemStack) {
      return this.extractArgument(itemStack, new ItemStackRenderState(), ItemDisplayContext.FIXED, null, null);
   }

   private @Nullable T makeCovariantItem(Item item) {
      return (T)(item instanceof GeoAnimatable ? item : null);
   }

   private GeoRenderState buildRenderState(
      T animatable,
      ItemStack itemStack,
      GeoItemRenderer<T> renderer,
      ItemStackRenderState renderState,
      ItemDisplayContext context,
      @Nullable ClientLevel level,
      @Nullable ItemOwner itemOwner
   ) {
      GeoItemRenderer.RenderData renderData = new GeoItemRenderer.RenderData(itemStack, renderState, context, level, itemOwner);
      return renderer.fillRenderState(
         animatable,
         renderData,
         renderer.createRenderState(animatable, renderData),
         Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)
      );
   }

   public record RenderData<T extends Item & GeoAnimatable>(T item, GeoRenderState renderState, GeoItemRenderer<T> renderer) {
   }

   public static class Unbaked<T extends Item & GeoAnimatable>
      implements net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<GeckolibItemSpecialRenderer.RenderData<T>> {
      public static final MapCodec<GeckolibItemSpecialRenderer.Unbaked<?>> MAP_CODEC = MapCodec.unit(GeckolibItemSpecialRenderer.Unbaked::new);

      public @Nullable SpecialModelRenderer<GeckolibItemSpecialRenderer.RenderData<T>> bake(BakingContext context) {
         return new GeckolibItemSpecialRenderer();
      }

      public MapCodec<? extends net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<GeckolibItemSpecialRenderer.RenderData<T>>> type() {
         return MAP_CODEC;
      }
   }
}
