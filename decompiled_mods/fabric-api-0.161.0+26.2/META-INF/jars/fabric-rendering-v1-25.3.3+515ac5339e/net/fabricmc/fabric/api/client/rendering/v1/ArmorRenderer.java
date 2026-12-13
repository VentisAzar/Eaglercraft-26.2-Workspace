package net.fabricmc.fabric.api.client.rendering.v1;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.impl.client.rendering.ArmorRendererRegistryImpl;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ArmorRenderer {
   static void register(ArmorRenderer.Factory factory, ItemLike... items) {
      ArmorRendererRegistryImpl.register(factory, items);
   }

   static void register(ArmorRenderer renderer, ItemLike... items) {
      ArmorRendererRegistryImpl.register(renderer, items);
   }

   static <S, D> void submitTransformCopyingModel(
      Model<? super S> sourceModel,
      S sourceModelState,
      Model<? super D> delegateModel,
      D delegateModelState,
      boolean setDelegateAngles,
      OrderedSubmitNodeCollector nodeCollector,
      PoseStack poseStack,
      RenderType renderType,
      int light,
      int overlay,
      int tintedColor,
      @Nullable TextureAtlasSprite sprite,
      int outlineColor,
      @Nullable CrumblingOverlay crumblingOverlay
   ) {
      nodeCollector.submitModel(
         TransformCopyingModel.create(sourceModel, delegateModel, setDelegateAngles),
         Pair.of(sourceModelState, delegateModelState),
         poseStack,
         renderType,
         light,
         overlay,
         tintedColor,
         sprite,
         outlineColor,
         crumblingOverlay
      );
   }

   static <S, D> void submitTransformCopyingModel(
      Model<? super S> sourceModel,
      S sourceModelState,
      Model<? super D> delegateModel,
      D delegateModelState,
      boolean setDelegateAngles,
      OrderedSubmitNodeCollector nodeCollector,
      PoseStack poseStack,
      RenderType renderType,
      int light,
      int overlay,
      int outlineColor,
      @Nullable CrumblingOverlay crumblingOverlay
   ) {
      nodeCollector.submitModel(
         TransformCopyingModel.create(sourceModel, delegateModel, setDelegateAngles),
         Pair.of(sourceModelState, delegateModelState),
         poseStack,
         renderType,
         light,
         overlay,
         outlineColor,
         crumblingOverlay
      );
   }

   void render(
      PoseStack var1, SubmitNodeCollector var2, ItemStack var3, HumanoidRenderState var4, EquipmentSlot var5, int var6, HumanoidModel<HumanoidRenderState> var7
   );

   default boolean shouldRenderDefaultHeadItem(LivingEntity entity, ItemStack stack) {
      return true;
   }

   @FunctionalInterface
   interface Factory {
      ArmorRenderer createArmorRenderer(Context var1);
   }
}
