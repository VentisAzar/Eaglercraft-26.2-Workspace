package com.geckolib.renderer.layer.builtin;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import org.jspecify.annotations.Nullable;

public abstract class BlockAndItemGeoLayer<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRenderLayer<T, O, R> {
   public static final DataTicket<List<BlockAndItemGeoLayer.RenderData>> CONTENTS = DataTicket.create(
      "blockanditemgeolayer_contents", new TypeToken<List<BlockAndItemGeoLayer.RenderData>>() {}
   );
   protected ItemModelResolver itemModelResolver;
   protected BlockModelResolver blockModelResolver;

   public BlockAndItemGeoLayer(Context context, GeoRenderer<T, O, R> renderer) {
      super(renderer);
      this.itemModelResolver = context.getItemModelResolver();
      this.blockModelResolver = context.getBlockModelResolver();
   }

   protected abstract List<BlockAndItemGeoLayer.RenderData> getRelevantBones(T var1, @Nullable O var2, R var3, float var4);

   @Override
   public abstract void addRenderData(T var1, @Nullable O var2, R var3, float var4);

   @Override
   public void addPerBoneRender(RenderPassInfo<R> renderPassInfo, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
      if (renderPassInfo.willRender()) {
         R renderState = renderPassInfo.renderState();
         BakedGeoModel model = renderPassInfo.model();

         for (BlockAndItemGeoLayer.RenderData renderData : renderPassInfo.renderState().getOrDefaultGeckolibData(CONTENTS, List.of())) {
            model.getBone(renderData.boneName)
               .ifPresentOrElse(
                  bone -> this.createPerBoneRender(bone, renderData, consumer, renderState),
                  () -> GeckoLibConstants.LOGGER.error("Unable to find bone for ItemArmorGeoLayer: {}, skipping", renderData.boneName)
               );
         }
      }
   }

   private void createPerBoneRender(GeoBone bone, BlockAndItemGeoLayer.RenderData renderData, BiConsumer<GeoBone, PerBoneRender<R>> consumer, R renderState) {
      renderData.modelState()
         .ifLeft(
            stack -> {
               if (!stack.isEmpty()) {
                  consumer.accept(
                     bone,
                     (renderPassInfo, bone2, renderTasks) -> this.submitItemStackRender(
                        renderPassInfo.poseStack(),
                        bone2,
                        stack,
                        renderData.displayContext,
                        renderPassInfo.renderState(),
                        renderTasks,
                        renderPassInfo.packedLight()
                     )
                  );
               }
            }
         )
         .ifRight(
            blockState -> {
               if (!blockState.isEmpty()) {
                  consumer.accept(
                     bone,
                     (renderPassInfo, bone2, renderTasks) -> this.submitBlockRender(
                        renderPassInfo.poseStack(), bone2, blockState, renderPassInfo.renderState(), renderTasks, renderPassInfo.packedLight()
                     )
                  );
               }
            }
         );
   }

   protected void submitItemStackRender(
      PoseStack poseStack,
      GeoBone bone,
      ItemStackRenderState stackState,
      ItemDisplayContext displayContext,
      R renderState,
      SubmitNodeCollector renderTasks,
      int packedLight
   ) {
      stackState.submit(
         poseStack, renderTasks, packedLight, OverlayTexture.NO_OVERLAY, renderState instanceof EntityRenderState entityState ? entityState.outlineColor : 0
      );
   }

   protected void submitBlockRender(
      PoseStack poseStack, GeoBone bone, BlockModelRenderState blockState, R renderState, SubmitNodeCollector renderTasks, int packedLight
   ) {
      poseStack.pushPose();
      poseStack.translate(-0.25F, -0.25F, -0.25F);
      poseStack.scale(0.5F, 0.5F, 0.5F);
      blockState.submit(
         poseStack, renderTasks, packedLight, OverlayTexture.NO_OVERLAY, renderState instanceof EntityRenderState entityState ? entityState.outlineColor : 0
      );
      poseStack.popPose();
   }

   public record RenderData(String boneName, ItemDisplayContext displayContext, Either<ItemStackRenderState, BlockModelRenderState> modelState) {
      public static BlockAndItemGeoLayer.RenderData item(String boneName, ItemDisplayContext displayContext, ItemStackRenderState modelState) {
         return new BlockAndItemGeoLayer.RenderData(boneName, displayContext, Either.left(modelState));
      }

      public static BlockAndItemGeoLayer.RenderData block(String boneName, BlockModelRenderState modelState) {
         return new BlockAndItemGeoLayer.RenderData(boneName, ItemDisplayContext.NONE, Either.right(modelState));
      }
   }
}
