package com.geckolib.renderer;

import com.geckolib.GeckoLibClientServices;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedGeoModel;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.GeoRenderLayersContainer;
import com.google.common.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public class GeoArmorRenderer<T extends Item & GeoItem, R extends HumanoidRenderState> implements GeoRenderer<T, GeoArmorRenderer.RenderData, R> {
   public static final DataTicket<Boolean> IS_GECKOLIB_WEARER = DataTicket.create("geoarmorrenderer_is_geckolib_wearer", new TypeToken<Boolean>() {});
   public static final DataTicket<HumanoidModel<? extends HumanoidRenderState>> BASE_MODEL = DataTicket.create(
      "geoarmorrenderer_base_model", new TypeToken<HumanoidModel<? extends HumanoidRenderState>>() {}
   );
   public static final DataTicket<EquipmentSlot> CURRENT_SLOT = DataTicket.create("geoarmorrenderer_current_slot", new TypeToken<EquipmentSlot>() {});
   protected static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   protected final GeoRenderLayersContainer<T, GeoArmorRenderer.RenderData, R> renderLayers = new GeoRenderLayersContainer<>(this);
   protected final GeoModel<T> model;
   protected float scaleWidth = 1.0F;
   protected float scaleHeight = 1.0F;

   public <I extends T> GeoArmorRenderer(I armorItem) {
      this(new DefaultedGeoModel<T>(BuiltInRegistries.ITEM.getKey(armorItem)) {
         @Override
         protected String subtype() {
            return "armor";
         }
      });
   }

   public GeoArmorRenderer(GeoModel<T> model) {
      this.model = model;
   }

   public List<GeoArmorRenderer.ArmorSegment> getSegmentsForSlot(R renderState, EquipmentSlot slot) {
      return switch (slot) {
         case HEAD -> List.of(GeoArmorRenderer.ArmorSegment.HEAD);
         case CHEST -> List.of(GeoArmorRenderer.ArmorSegment.CHEST, GeoArmorRenderer.ArmorSegment.LEFT_ARM, GeoArmorRenderer.ArmorSegment.RIGHT_ARM);
         case LEGS -> List.of(GeoArmorRenderer.ArmorSegment.LEFT_LEG, GeoArmorRenderer.ArmorSegment.RIGHT_LEG);
         case FEET -> List.of(GeoArmorRenderer.ArmorSegment.LEFT_FOOT, GeoArmorRenderer.ArmorSegment.RIGHT_FOOT);
         default -> List.of();
      };
   }

   public String getBoneNameForSegment(R renderState, GeoArmorRenderer.ArmorSegment segment) {
      return switch (segment) {
         case HEAD -> "armorHead";
         case CHEST -> "armorBody";
         case LEFT_ARM -> "armorLeftArm";
         case RIGHT_ARM -> "armorRightArm";
         case LEFT_LEG -> "armorLeftLeg";
         case RIGHT_LEG -> "armorRightLeg";
         case LEFT_FOOT -> "armorLeftBoot";
         case RIGHT_FOOT -> "armorRightBoot";
      };
   }

   @Override
   public GeoModel<T> getGeoModel() {
      return this.model;
   }

   @Override
   public List<GeoRenderLayer<T, GeoArmorRenderer.RenderData, R>> getRenderLayers() {
      return this.renderLayers.getRenderLayers();
   }

   public GeoArmorRenderer<T, R> withRenderLayer(Function<? super GeoArmorRenderer<T, R>, GeoRenderLayer<T, GeoArmorRenderer.RenderData, R>> renderLayer) {
      return this.withRenderLayer(renderLayer.apply(this));
   }

   public GeoArmorRenderer<T, R> withRenderLayer(GeoRenderLayer<T, GeoArmorRenderer.RenderData, R> renderLayer) {
      this.renderLayers.addLayer(renderLayer);
      return this;
   }

   public GeoArmorRenderer<T, R> withScale(float scale) {
      return this.withScale(scale, scale);
   }

   public GeoArmorRenderer<T, R> withScale(float scaleWidth, float scaleHeight) {
      this.scaleWidth = scaleWidth;
      this.scaleHeight = scaleHeight;
      return this;
   }

   public int getRenderColor(T animatable, GeoArmorRenderer.RenderData stackAndSlot, float partialTick) {
      return GeckoLibClientServices.ITEM_RENDERING.getDyedItemColor(stackAndSlot.itemStack(), -1);
   }

   public @Nullable RenderType getRenderType(R renderState, Identifier texture) {
      return RenderTypes.armorCutoutNoCull(texture);
   }

   @OverrideOnly
   public long getInstanceId(T animatable, GeoArmorRenderer.RenderData stackAndSlot) {
      long stackId = GeoItem.getId(stackAndSlot.itemStack());
      if (stackId == Long.MAX_VALUE) {
         int id = stackAndSlot.entity().getId() * 13;
         return (long)id * id * id * -(stackAndSlot.slot().ordinal() + 1);
      } else {
         return -stackId;
      }
   }

   @Internal
   public void captureDefaultRenderState(T animatable, GeoArmorRenderer.RenderData renderData, R renderState, float partialTick) {
      GeoRenderer.super.captureDefaultRenderState(animatable, renderData, renderState, partialTick);
      renderState.addGeckolibData(CURRENT_SLOT, renderData.slot());
      renderState.addGeckolibData(BASE_MODEL, renderData.baseModel);
      renderState.addGeckolibData(IS_GECKOLIB_WEARER, renderData.entity() instanceof GeoAnimatable);
      renderState.addGeckolibData(DataTickets.POSITION, renderData.entity().position());
      renderState.addGeckolibData(DataTickets.HAS_GLINT, renderData.itemStack().hasFoil());
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
      GeoRenderer.super.scaleModelForRender(renderPassInfo, this.scaleWidth * widthScale, this.scaleHeight * heightScale);
   }

   @Override
   public void adjustRenderPose(RenderPassInfo<R> renderPassInfo) {
      renderPassInfo.poseStack().translate(0.0F, 1.5F, 0.0F);
      renderPassInfo.poseStack().scale(-1.0F, -1.0F, 1.0F);
   }

   @Override
   public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
      R renderState = (R)renderPassInfo.renderState();
      EquipmentSlot slot = Objects.requireNonNull((EquipmentSlot)renderState.getGeckolibData(CURRENT_SLOT));
      HumanoidModel baseModel = Objects.requireNonNull((HumanoidModel)renderState.getGeckolibData(BASE_MODEL));
      List<GeoArmorRenderer.ArmorSegment> segments = this.getSegmentsForSlot(renderState, slot);
      if (!segments.isEmpty()) {
         baseModel.setupAnim(renderState);

         for (GeoArmorRenderer.ArmorSegment segment : segments) {
            snapshots.get(this.getBoneNameForSegment(renderState, segment))
               .ifPresent(
                  snapshot -> {
                     ModelPart modelPart = segment.modelPartGetter.apply(baseModel);
                     Vector3f bonePos = segment.modelPartMatcher.apply(new Vector3f(modelPart.x, modelPart.y, modelPart.z));
                     snapshot.setRotX(-modelPart.xRot)
                        .setRotY(-modelPart.yRot)
                        .setRotZ(modelPart.zRot)
                        .setTranslateX(bonePos.x)
                        .setTranslateY(bonePos.y)
                        .setTranslateZ(bonePos.z);
                  }
               );
         }
      }
   }

   @Override
   public void submitRenderTasks(RenderPassInfo<R> renderPassInfo, OrderedSubmitNodeCollector renderTasks, @Nullable RenderType renderType) {
      if (renderType != null) {
         int packedLight = renderPassInfo.packedLight();
         int packedOverlay = renderPassInfo.packedOverlay();
         int renderColor = renderPassInfo.renderColor();
         R renderState = (R)renderPassInfo.renderState();
         EquipmentSlot slot = Objects.requireNonNull((EquipmentSlot)renderState.getGeckolibData(CURRENT_SLOT));
         BakedGeoModel model = renderPassInfo.model();
         if (model.isMissingno()) {
            this.submitMissingModelRender(renderPassInfo, renderTasks);
         } else {
            renderTasks.submitCustomGeometry(
               renderPassInfo.poseStack(),
               renderType,
               (pose, vertexConsumer) -> {
                  PoseStack poseStack = renderPassInfo.poseStack();
                  poseStack.pushPose();
                  poseStack.last().set(pose);
                  renderPassInfo.renderPosed(
                     () -> {
                        for (GeoArmorRenderer.ArmorSegment segment : this.getSegmentsForSlot(renderState, slot)) {
                           renderPassInfo.model()
                              .getBone(this.getBoneNameForSegment(renderState, segment))
                              .ifPresent(bone -> bone.positionAndRender(renderPassInfo, vertexConsumer, packedLight, packedOverlay, renderColor));
                        }
                     }
                  );
                  poseStack.popPose();
               }
            );
         }
      }
   }

   @Override
   public void fireCompileRenderLayersEvent() {
      GeckoLibClientServices.EVENTS.fireCompileArmorRenderLayers(this);
   }

   public void fireCompileRenderStateEvent(T animatable, GeoArmorRenderer.RenderData relatedObject, R renderState, float partialTick) {
      GeckoLibClientServices.EVENTS.fireCompileArmorRenderState(this, renderState, animatable, relatedObject);
   }

   @Override
   public boolean firePreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      return GeckoLibClientServices.EVENTS.fireArmorPreRender(renderPassInfo, renderTasks);
   }

   @Internal
   public static <R extends HumanoidRenderState, A extends HumanoidModel<R>> boolean tryRenderGeoArmorPiece(
      BiFunction<R, EquipmentSlot, A> modelFunction,
      PoseStack poseStack,
      SubmitNodeCollector renderTasks,
      ItemStack stack,
      EquipmentSlot slot,
      int packedLight,
      R entityRenderState
   ) {
      GeoArmorRenderer.StackForRender stackForRender = GeoArmorRenderer.StackForRender.find(stack, slot, entityRenderState, modelFunction);
      if (stackForRender == null) {
         return false;
      } else {
         EnumMap<EquipmentSlot, R> perSlotData;
         if ((perSlotData = (EnumMap<EquipmentSlot, R>)entityRenderState.getGeckolibData(DataTickets.PER_SLOT_RENDER_DATA)) != null
            && perSlotData.containsKey(slot)) {
            R perSlotRenderState = (R)perSlotData.get(slot);
            stackForRender.renderer
               .performRenderPass(perSlotRenderState, poseStack, renderTasks, Minecraft.getInstance().levelRenderer.levelRenderState.cameraRenderState, null);
            return true;
         } else {
            return false;
         }
      }
   }

   @Internal
   public static <R extends HumanoidRenderState, A extends HumanoidModel<R>> void captureRenderStates(
      R baseRenderState, LivingEntity entity, float partialTick, BiFunction<R, EquipmentSlot, A> modelFunction, Function<EquipmentSlot, R> renderStateSupplier
   ) {
      List<GeoArmorRenderer.StackForRender> relevantSlots = getRelevantSlotsForRendering(entity, baseRenderState, modelFunction);
      if (relevantSlots != null) {
         EnumMap<EquipmentSlot, R> slotRenderData = new EnumMap<>(EquipmentSlot.class);

         for (GeoArmorRenderer.StackForRender entry : relevantSlots) {
            GeoArmorRenderer.RenderData renderData = new GeoArmorRenderer.RenderData(entry.stack, entry.slot, entity, entry.baseModel);
            R slotRenderState = (R)renderStateSupplier.apply(entry.slot);
            entry.renderer.fillRenderState((T)entry.stack.getItem(), renderData, slotRenderState, partialTick);
            slotRenderData.put(entry.slot, slotRenderState);
         }

         baseRenderState.addGeckolibData(DataTickets.PER_SLOT_RENDER_DATA, slotRenderData);
      }
   }

   @Internal
   private static <R extends HumanoidRenderState, A extends HumanoidModel<R>> @Nullable List<GeoArmorRenderer.StackForRender> getRelevantSlotsForRendering(
      LivingEntity entity, R entityRenderState, BiFunction<R, EquipmentSlot, A> modelFunction
   ) {
      List<GeoArmorRenderer.StackForRender> relevantSlots = null;

      for (int i = 0; i < ARMOR_SLOTS.length; i++) {
         EquipmentSlot slot = ARMOR_SLOTS[i];
         GeoArmorRenderer.StackForRender stackForRender = GeoArmorRenderer.StackForRender.find(
            entity.getItemBySlot(slot), slot, entityRenderState, modelFunction
         );
         if (stackForRender != null) {
            if (relevantSlots == null) {
               relevantSlots = new ObjectArrayList(ARMOR_SLOTS.length - i);
            }

            relevantSlots.add(stackForRender);
         }
      }

      return relevantSlots;
   }

   @Deprecated
   @Internal
   public R createRenderState(T animatable, GeoArmorRenderer.RenderData relatedObject) {
      return (R)(new HumanoidRenderState());
   }

   public enum ArmorSegment {
      HEAD(EquipmentSlot.HEAD, model -> model.head, pos -> pos.mul(1.0F, -1.0F, 1.0F)),
      CHEST(EquipmentSlot.CHEST, model -> model.body, pos -> pos.mul(1.0F, -1.0F, 1.0F)),
      LEFT_ARM(EquipmentSlot.CHEST, model -> model.leftArm, pos -> pos.set(pos.x - 5.0F, 2.0F - pos.y, pos.z)),
      RIGHT_ARM(EquipmentSlot.CHEST, model -> model.rightArm, pos -> pos.set(pos.x + 5.0F, 2.0F - pos.y, pos.z)),
      LEFT_LEG(EquipmentSlot.LEGS, model -> model.leftLeg, pos -> pos.set(pos.x - 2.0F, 12.0F - pos.y, pos.z)),
      RIGHT_LEG(EquipmentSlot.LEGS, model -> model.rightLeg, pos -> pos.set(pos.x + 2.0F, 12.0F - pos.y, pos.z)),
      LEFT_FOOT(EquipmentSlot.FEET, model -> model.leftLeg, pos -> pos.set(pos.x - 2.0F, 12.0F - pos.y, pos.z)),
      RIGHT_FOOT(EquipmentSlot.FEET, model -> model.rightLeg, pos -> pos.set(pos.x + 2.0F, 12.0F - pos.y, pos.z));

      public final EquipmentSlot equipmentSlot;
      public final Function<HumanoidModel<?>, ModelPart> modelPartGetter;
      public final UnaryOperator<Vector3f> modelPartMatcher;

      ArmorSegment(EquipmentSlot slot, Function<HumanoidModel<?>, ModelPart> modelPartGetter, UnaryOperator<Vector3f> modelPartMatcher) {
         this.equipmentSlot = slot;
         this.modelPartGetter = modelPartGetter;
         this.modelPartMatcher = modelPartMatcher;
      }
   }

   public record RenderData(ItemStack itemStack, EquipmentSlot slot, LivingEntity entity, HumanoidModel<?> baseModel) {
   }

   @Internal
   private record StackForRender(ItemStack stack, EquipmentSlot slot, GeoArmorRenderer renderer, HumanoidModel<?> baseModel) {
      private static <S extends HumanoidRenderState, A extends HumanoidModel<S>> GeoArmorRenderer.@Nullable StackForRender find(
         ItemStack stack, EquipmentSlot slot, S entityRenderState, BiFunction<S, EquipmentSlot, A> modelFunction
      ) {
         Equippable equippable = (Equippable)stack.get(DataComponents.EQUIPPABLE);
         GeoRenderProvider geckolibRenderers;
         if (equippable != null
            && HumanoidArmorLayer.shouldRender(equippable, slot)
            && (geckolibRenderers = GeoRenderProvider.of(stack)) != GeoRenderProvider.DEFAULT) {
            A baseModel = (A)modelFunction.apply(entityRenderState, slot);
            GeoArmorRenderer<?, ?> armorRenderer = geckolibRenderers.getGeoArmorRenderer(stack, slot);
            return armorRenderer == null ? null : new GeoArmorRenderer.StackForRender(stack, slot, armorRenderer, baseModel);
         } else {
            return null;
         }
      }
   }
}
