package com.geckolib.event;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface GeoRenderEvent<T extends GeoAnimatable, O, R extends GeoRenderState> {
   GeoRenderer<T, O, R> getRenderer();

   R getRenderState();

   default <D> @Nullable D getRenderData(DataTicket<D> dataTicket) {
      GeoRenderState renderState = this.getRenderState();
      return renderState.getGeckolibData(dataTicket);
   }

   default boolean hasData(DataTicket<?> dataTicket) {
      return this.getRenderState().hasGeckolibData(dataTicket);
   }

   default float getPartialTick() {
      return this.getRenderState().getPartialTick();
   }

   default int packedLight() {
      return this.getRenderState().getPackedLight();
   }

   default Class<? extends GeoAnimatable> getAnimatableClass() {
      return Objects.requireNonNull(this.getRenderData(DataTickets.ANIMATABLE_CLASS));
   }

   interface Armor<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> extends GeoRenderEvent<T, GeoArmorRenderer.RenderData, R> {
      GeoArmorRenderer<T, R> getRenderer();

      interface CompileRenderLayers<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> extends GeoRenderEvent.Armor<T, R> {
         @Internal
         default R getRenderState() {
            throw new IllegalAccessError("Attempted to access render state of a CompileRenderLayers event. There is no render state for this event.");
         }

         default void addLayer(Function<GeoArmorRenderer<T, R>, GeoRenderLayer<T, GeoArmorRenderer.RenderData, R>> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }

         default void addLayer(GeoRenderLayer<T, GeoArmorRenderer.RenderData, R> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }
      }

      interface CompileRenderState<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> extends GeoRenderEvent.Armor<T, R> {
         T getAnimatable();

         GeoArmorRenderer.RenderData getRenderData();

         default <D> void addData(DataTicket<D> dataTicket, D data) {
            ((HumanoidRenderState)this.getRenderState()).addGeckolibData(dataTicket, data);
         }
      }

      interface Pre<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> extends GeoRenderEvent.Armor<T, R> {
         RenderPassInfo<R> getRenderPassInfo();

         PoseStack getPoseStack();

         BakedGeoModel getModel();

         SubmitNodeCollector getRenderTasks();

         CameraRenderState getCameraState();
      }
   }

   interface Block<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> extends GeoRenderEvent<T, Void, R> {
      GeoBlockRenderer<T, R> getRenderer();

      interface CompileRenderLayers<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> extends GeoRenderEvent.Block<T, R> {
         @Internal
         default R getRenderState() {
            throw new IllegalAccessError("Attempted to access render state of a CompileRenderLayers event. There is no render state for this event.");
         }

         default void addLayer(Function<GeoBlockRenderer<T, R>, GeoRenderLayer<T, Void, R>> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }

         default void addLayer(GeoRenderLayer<T, Void, R> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }
      }

      interface CompileRenderState<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> extends GeoRenderEvent.Block<T, R> {
         T getAnimatable();

         default <D> void addData(DataTicket<D> dataTicket, D data) {
            ((BlockEntityRenderState)this.getRenderState()).addGeckolibData(dataTicket, data);
         }
      }

      interface Pre<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> extends GeoRenderEvent.Block<T, R> {
         RenderPassInfo<R> getRenderPassInfo();

         PoseStack getPoseStack();

         BakedGeoModel getModel();

         SubmitNodeCollector getRenderTasks();

         CameraRenderState getCameraState();
      }
   }

   interface Entity<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState> extends GeoRenderEvent<T, Void, R> {
      GeoEntityRenderer<T, R> getRenderer();

      interface CompileRenderLayers<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState>
         extends GeoRenderEvent.Entity<T, R> {
         @Internal
         default R getRenderState() {
            throw new IllegalAccessError("Attempted to access render state of a CompileRenderLayers event. There is no render state for this event.");
         }

         default void addLayer(Function<GeoEntityRenderer<T, R>, GeoRenderLayer<T, Void, R>> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }

         default void addLayer(GeoRenderLayer<T, Void, R> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }
      }

      interface CompileRenderState<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState>
         extends GeoRenderEvent.Entity<T, R> {
         T getAnimatable();

         default <D> void addData(DataTicket<D> dataTicket, D data) {
            ((EntityRenderState)this.getRenderState()).addGeckolibData(dataTicket, data);
         }
      }

      interface Pre<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState> extends GeoRenderEvent.Entity<T, R> {
         RenderPassInfo<R> getRenderPassInfo();

         PoseStack getPoseStack();

         BakedGeoModel getModel();

         SubmitNodeCollector getRenderTasks();

         CameraRenderState getCameraState();
      }
   }

   interface Item<T extends net.minecraft.world.item.Item & GeoAnimatable> extends GeoRenderEvent<T, GeoItemRenderer.RenderData, GeoRenderState> {
      GeoItemRenderer<T> getRenderer();

      interface CompileRenderLayers<T extends net.minecraft.world.item.Item & GeoAnimatable> extends GeoRenderEvent.Item<T> {
         @Internal
         @Override
         default GeoRenderState getRenderState() {
            throw new IllegalAccessError("Attempted to access render state of a CompileRenderLayers event. There is no render state for this event.");
         }

         default void addLayer(Function<GeoItemRenderer<T>, GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState>> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }

         default void addLayer(GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }
      }

      interface CompileRenderState<T extends net.minecraft.world.item.Item & GeoAnimatable> extends GeoRenderEvent.Item<T> {
         T getAnimatable();

         GeoItemRenderer.RenderData getRenderData();

         default ItemStack getItemStack() {
            return this.getRenderData().itemStack();
         }

         default ItemDisplayContext getRenderPerspective() {
            return this.getRenderData().renderPerspective();
         }

         default <D> void addData(DataTicket<D> dataTicket, D data) {
            this.getRenderState().addGeckolibData(dataTicket, data);
         }
      }

      interface Pre<T extends net.minecraft.world.item.Item & GeoAnimatable> extends GeoRenderEvent.Item<T> {
         RenderPassInfo<GeoRenderState> getRenderPassInfo();

         PoseStack getPoseStack();

         BakedGeoModel getModel();

         SubmitNodeCollector getRenderTasks();

         CameraRenderState getCameraState();
      }
   }

   interface Object<T extends GeoAnimatable, E, R extends GeoRenderState> extends GeoRenderEvent<T, E, R> {
      GeoObjectRenderer<T, E, R> getRenderer();

      interface CompileRenderLayers<T extends GeoAnimatable, E, R extends GeoRenderState> extends GeoRenderEvent.Object<T, E, R> {
         @Internal
         @Override
         default R getRenderState() {
            throw new IllegalAccessError("Attempted to access render state of a CompileRenderLayers event. There is no render state for this event.");
         }

         default void addLayer(Function<GeoObjectRenderer<T, E, R>, GeoRenderLayer<T, E, R>> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }

         default void addLayer(GeoRenderLayer<T, E, R> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }
      }

      interface CompileRenderState<T extends GeoAnimatable, E, R extends GeoRenderState> extends GeoRenderEvent.Object<T, E, R> {
         T getAnimatable();

         default <D> void addData(DataTicket<D> dataTicket, D data) {
            this.getRenderState().addGeckolibData(dataTicket, data);
         }

         @Nullable E getRelatedObject();
      }

      interface Pre<T extends GeoAnimatable, E, R extends GeoRenderState> extends GeoRenderEvent.Object<T, E, R> {
         RenderPassInfo<R> getRenderPassInfo();

         PoseStack getPoseStack();

         BakedGeoModel getModel();

         SubmitNodeCollector getRenderTasks();

         CameraRenderState getCameraState();
      }
   }

   interface ReplacedEntity<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState> extends GeoRenderEvent<T, E, R> {
      GeoReplacedEntityRenderer<T, E, R> getRenderer();

      interface CompileRenderLayers<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState>
         extends GeoRenderEvent.ReplacedEntity<T, E, R> {
         @Internal
         default R getRenderState() {
            throw new IllegalAccessError("Attempted to access render state of a CompileRenderLayers event. There is no render state for this event.");
         }

         default void addLayer(Function<GeoReplacedEntityRenderer<T, E, R>, GeoRenderLayer<T, E, R>> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }

         default void addLayer(GeoRenderLayer<T, E, R> renderLayer) {
            this.getRenderer().withRenderLayer(renderLayer);
         }
      }

      interface CompileRenderState<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState>
         extends GeoRenderEvent.ReplacedEntity<T, E, R> {
         GeoAnimatable getAnimatable();

         net.minecraft.world.entity.Entity getReplacedEntity();

         default <D> void addData(DataTicket<D> dataTicket, D data) {
            ((EntityRenderState)this.getRenderState()).addGeckolibData(dataTicket, data);
         }
      }

      interface Pre<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState>
         extends GeoRenderEvent.ReplacedEntity<T, E, R> {
         RenderPassInfo<R> getRenderPassInfo();

         PoseStack getPoseStack();

         BakedGeoModel getModel();

         SubmitNodeCollector getRenderTasks();

         CameraRenderState getCameraState();
      }
   }
}
