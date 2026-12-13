package com.geckolib.renderer;

import com.geckolib.GeckoLibClientServices;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.DefaultedEntityGeoModel;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.GeoRenderLayersContainer;
import com.geckolib.util.ClientUtil;
import com.geckolib.util.MiscUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jspecify.annotations.Nullable;

public class GeoEntityRenderer<T extends Entity & GeoAnimatable, R extends EntityRenderState> extends EntityRenderer<T, R> implements GeoRenderer<T, Void, R> {
   protected final GeoRenderLayersContainer<T, Void, R> renderLayers = new GeoRenderLayersContainer<>(this);
   protected final GeoModel<T> model;
   protected final ItemModelResolver itemModelResolver;
   protected float scaleWidth = 1.0F;
   protected float scaleHeight = 1.0F;

   public GeoEntityRenderer(Context context, EntityType<? extends T> entityType) {
      this(context, new DefaultedEntityGeoModel<>(BuiltInRegistries.ENTITY_TYPE.getKey(entityType)));
   }

   public GeoEntityRenderer(Context context, GeoModel<T> model) {
      super(context);
      this.model = model;
      this.itemModelResolver = context.getItemModelResolver();
   }

   public double getNameRenderCutoffDistance(T animatable) {
      return 32.0;
   }

   protected float getDeathMaxRotation(GeoRenderState renderState) {
      return 90.0F;
   }

   protected <S extends LivingEntityRenderState> S convertRenderStateToLiving(R renderState) {
      return (S)((LivingEntityRenderState)renderState);
   }

   @Override
   public GeoModel<T> getGeoModel() {
      return this.model;
   }

   @Override
   public List<GeoRenderLayer<T, Void, R>> getRenderLayers() {
      return this.renderLayers.getRenderLayers();
   }

   public GeoEntityRenderer<T, R> withRenderLayer(Function<? super GeoEntityRenderer<T, R>, GeoRenderLayer<T, Void, R>> renderLayer) {
      return this.withRenderLayer(renderLayer.apply(this));
   }

   public GeoEntityRenderer<T, R> withRenderLayer(GeoRenderLayer<T, Void, R> renderLayer) {
      this.renderLayers.addLayer(renderLayer);
      return this;
   }

   public GeoEntityRenderer<T, R> withScale(float scale) {
      return this.withScale(scale, scale);
   }

   public GeoEntityRenderer<T, R> withScale(float scaleWidth, float scaleHeight) {
      this.scaleWidth = scaleWidth;
      this.scaleHeight = scaleHeight;
      return this;
   }

   @OverrideOnly
   public long getInstanceId(T animatable, @Nullable Void ignored) {
      return animatable.getId();
   }

   public int getRenderColor(T animatable, @Nullable Void relatedObject, float partialTick) {
      int color = GeoRenderer.super.getRenderColor(animatable, relatedObject, partialTick);
      Player player = ClientUtil.getClientPlayer();
      if (animatable.isInvisible() && player != null && !animatable.isInvisibleTo(player)) {
         color = ARGB.color(Mth.ceil(ARGB.alpha(color) * 38 / 255.0F), color);
      }

      return color;
   }

   public int getPackedOverlay(T animatable, @Nullable Void relatedObject, float u, float partialTick) {
      return !(animatable instanceof LivingEntity entity)
         ? OverlayTexture.NO_OVERLAY
         : OverlayTexture.pack(OverlayTexture.u(u), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
   }

   public boolean shouldShowName(T animatable, double distToCameraSq) {
      if (!(animatable instanceof LivingEntity)) {
         return super.shouldShowName(animatable, distToCameraSq);
      }

      if (animatable.isDiscrete()) {
         double nameRenderCutoff = this.getNameRenderCutoffDistance(animatable);
         if (distToCameraSq >= nameRenderCutoff * nameRenderCutoff) {
            return false;
         }
      }

      if (!(animatable instanceof Mob)
         || animatable.shouldShowName()
         || animatable.hasCustomName() && animatable == this.entityRenderDispatcher.crosshairPickEntity) {
         Minecraft minecraft = Minecraft.getInstance();
         Player player = ClientUtil.getClientPlayer();
         boolean visibleToClient = player != null && !animatable.isInvisibleTo(player);
         Team entityTeam = animatable.getTeam();
         if (player != null && entityTeam != null) {
            Team playerTeam = ClientUtil.getClientPlayer().getTeam();

            return switch (entityTeam.getNameTagVisibility()) {
               case ALWAYS -> visibleToClient;
               case NEVER -> false;
               case HIDE_FOR_OTHER_TEAMS -> playerTeam == null
                  ? visibleToClient
                  : entityTeam.isAlliedTo(playerTeam) && (entityTeam.canSeeFriendlyInvisibles() || visibleToClient);
               case HIDE_FOR_OWN_TEAM -> playerTeam == null ? visibleToClient : !entityTeam.isAlliedTo(playerTeam) && visibleToClient;
               default -> throw new MatchException(null, null);
            };
         } else {
            return !Minecraft.getInstance().gui.hud.isHidden() && animatable != minecraft.getCameraEntity() && visibleToClient && !animatable.isVehicle();
         }
      } else {
         return false;
      }
   }

   protected float calculateYRot(T animatable, float yHeadRot, float partialTick) {
      if (animatable.getVehicle() instanceof LivingEntity vehicle) {
         float vehicleRotation = Mth.rotLerp(partialTick, vehicle.yBodyRotO, vehicle.yBodyRot);
         float var9 = Mth.clamp(Mth.wrapDegrees(-vehicleRotation), -85.0F, 85.0F);
         vehicleRotation = yHeadRot - vehicleRotation;
         if (Math.abs(var9) > 50.0F) {
            vehicleRotation += var9 * 0.2F;
         }

         return vehicleRotation;
      } else {
         return animatable instanceof LivingEntity livingEntity
            ? Mth.rotLerp(partialTick, livingEntity.yBodyRotO, livingEntity.yBodyRot)
            : animatable.getVisualRotationYInDegrees();
      }
   }

   public @Nullable RenderType getRenderType(R renderState, Identifier texture) {
      if (renderState.isInvisible && !(Boolean)renderState.getOrDefaultGeckolibData(DataTickets.INVISIBLE_TO_PLAYER, false)) {
         return RenderTypes.entityTranslucentCullItemTarget(texture);
      } else if (!renderState.isInvisible) {
         return GeoRenderer.super.getRenderType(renderState, texture);
      } else {
         return renderState.appearsGlowing() ? RenderTypes.outline(texture) : null;
      }
   }

   @Internal
   public void captureDefaultRenderState(T animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
      GeoRenderer.super.captureDefaultRenderState(animatable, relatedObject, renderState, partialTick);
      renderState.addGeckolibData(DataTickets.VELOCITY, animatable.getDeltaMovement());
      renderState.addGeckolibData(DataTickets.BLOCKPOS, animatable.blockPosition());
      renderState.addGeckolibData(DataTickets.SPRINTING, animatable.isSprinting());
      renderState.addGeckolibData(DataTickets.IS_CROUCHING, animatable.isCrouching());
      renderState.addGeckolibData(DataTickets.POSITION, animatable.position());
      renderState.addGeckolibData(
         DataTickets.IS_MOVING,
         (animatable instanceof LivingEntity livingEntity ? livingEntity.walkAnimation.speed() : animatable.getDeltaMovement().lengthSqr())
            >= this.getMotionAnimThreshold(animatable)
      );
      if (animatable instanceof LivingEntity livingEntity) {
         renderState.addGeckolibData(DataTickets.SWINGING_ARM, livingEntity.swinging);
         renderState.addGeckolibData(DataTickets.IS_DEAD_OR_DYING, livingEntity.isDeadOrDying());
      }

      if (!(renderState instanceof LivingEntityRenderState)) {
         renderState.addGeckolibData(
            DataTickets.INVISIBLE_TO_PLAYER,
            animatable.isInvisible() && (ClientUtil.getClientPlayer() == null || animatable.isInvisibleTo(ClientUtil.getClientPlayer()))
         );
         renderState.addGeckolibData(DataTickets.IS_SHAKING, animatable.isFullyFrozen());
         renderState.addGeckolibData(DataTickets.ENTITY_POSE, animatable.getPose());
         renderState.addGeckolibData(DataTickets.ENTITY_PITCH, animatable.getXRot(partialTick));
         renderState.addGeckolibData(DataTickets.ENTITY_YAW, this.calculateYRot(animatable, 0.0F, partialTick));
         renderState.addGeckolibData(DataTickets.ENTITY_BODY_YAW, (Float)renderState.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0.0F));
      }
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
      float nativeScale = renderPassInfo.renderState() instanceof LivingEntityRenderState livingRenderState ? livingRenderState.scale : 1.0F;
      GeoRenderer.super.scaleModelForRender(renderPassInfo, widthScale * this.scaleWidth * nativeScale, heightScale * this.scaleHeight * nativeScale);
   }

   @Override
   public void adjustRenderPose(RenderPassInfo<R> renderPassInfo) {
      R renderState = (R)renderPassInfo.renderState();
      LivingEntityRenderState livingRenderState = renderState instanceof LivingEntityRenderState state ? state : null;
      PoseStack poseStack = renderPassInfo.poseStack();
      if (livingRenderState != null && renderState.getGeckolibData(DataTickets.ENTITY_POSE) == Pose.SLEEPING) {
         Direction bedDirection = livingRenderState.bedOrientation;
         if (bedDirection != null) {
            float eyePosOffset = livingRenderState.eyeHeight - 0.1F;
            poseStack.translate(-bedDirection.getStepX() * eyePosOffset, 0.0F, -bedDirection.getStepZ() * eyePosOffset);
         }
      }

      this.applyRotations(renderPassInfo, poseStack, livingRenderState != null ? livingRenderState.scale : 1.0F);
      poseStack.translate(0.0F, 0.01F, 0.0F);
   }

   @Internal
   public void submit(R renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState) {
      GeoRenderer.super.performRenderPass(renderState, poseStack, renderTasks, cameraState);
   }

   @Override
   public void postRenderPass(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      super.submit((EntityRenderState)renderPassInfo.renderState(), renderPassInfo.poseStack(), renderTasks, renderPassInfo.cameraState());
   }

   protected void applyRotations(RenderPassInfo<R> renderPassInfo, PoseStack poseStack, float nativeScale) {
      R renderState = (R)renderPassInfo.renderState();
      float rotationYaw = (Float)renderState.getOrDefaultGeckolibData(DataTickets.ENTITY_BODY_YAW, 0.0F);
      if ((Boolean)renderState.getOrDefaultGeckolibData(DataTickets.IS_SHAKING, false)) {
         rotationYaw += (float)(Math.cos(renderState.ageInTicks * 3.25) * Math.PI * 0.4);
      }

      boolean sleeping = renderState.getGeckolibData(DataTickets.ENTITY_POSE) == Pose.SLEEPING;
      if (!sleeping) {
         poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - rotationYaw));
      }

      if (renderState instanceof LivingEntityRenderState livingRenderState) {
         if (livingRenderState.deathTime > 0.0F) {
            poseStack.mulPose(
               Axis.ZP.rotationDegrees(Math.min(Mth.sqrt((livingRenderState.deathTime - 1.0F) / 20.0F * 1.6F), 1.0F) * this.getDeathMaxRotation(renderState))
            );
         } else if (livingRenderState.isAutoSpinAttack) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F - livingRenderState.xRot));
            poseStack.mulPose(Axis.YP.rotationDegrees(renderState.ageInTicks * -75.0F));
         } else if (sleeping) {
            Direction bedOrientation = livingRenderState.bedOrientation;
            poseStack.mulPose(Axis.YP.rotationDegrees(bedOrientation != null ? MiscUtil.getDirectionAngle(bedOrientation) : rotationYaw));
            poseStack.mulPose(Axis.ZP.rotationDegrees(this.getDeathMaxRotation(renderState)));
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
         } else if (livingRenderState.isUpsideDown) {
            poseStack.translate(0.0F, (livingRenderState.boundingBoxHeight + 0.1F) / nativeScale, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
         }
      }
   }

   public R createRenderState(T animatable, @Nullable Void relatedObject) {
      return (R)(animatable instanceof LivingEntity ? new LivingEntityRenderState() : new EntityRenderState());
   }

   @Internal
   public final R createRenderState(T entity, float partialTick) {
      R renderState = this.createRenderState(entity, null);
      this.extractRenderState(entity, renderState, partialTick);
      this.finalizeRenderState(entity, renderState);
      GeckoLibClientServices.ITEM_RENDERING.handleEntityRenderStateExtraction(this, entity, renderState);
      return renderState;
   }

   @OverrideOnly
   public void extractRenderState(T entity, R entityRenderState, float partialTick) {
      super.extractRenderState(entity, entityRenderState, partialTick);
      if (entityRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
         this.extractLivingEntityRenderState((LivingEntity)entity, livingEntityRenderState, partialTick, this.itemModelResolver);
      }

      this.fillRenderState(entity, null, entityRenderState, partialTick);
   }

   protected void extractLivingEntityRenderState(
      LivingEntity entity, LivingEntityRenderState renderState, float partialTick, ItemModelResolver itemModelResolver
   ) {
      Minecraft minecraft = Minecraft.getInstance();
      float lerpHeadYRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
      Component customName = entity.getCustomName();
      ItemStack helmetStack = entity.getItemBySlot(EquipmentSlot.HEAD);
      renderState.bodyRot = LivingEntityRenderer.solveBodyRot(entity, lerpHeadYRot, partialTick);
      renderState.yRot = Mth.wrapDegrees(lerpHeadYRot - renderState.bodyRot);
      renderState.xRot = entity.getXRot(partialTick);
      renderState.isUpsideDown = customName != null && LivingEntityRenderer.isUpsideDownName(customName.getString());
      if (renderState.isUpsideDown) {
         renderState.xRot *= -1.0F;
         renderState.yRot *= -1.0F;
      }

      if (!entity.isPassenger() && entity.isAlive()) {
         renderState.walkAnimationPos = entity.walkAnimation.position(partialTick);
         renderState.walkAnimationSpeed = entity.walkAnimation.speed(partialTick);
      } else {
         renderState.walkAnimationPos = 0.0F;
         renderState.walkAnimationSpeed = 0.0F;
      }

      if (entity.getVehicle() instanceof LivingEntity vehicle) {
         renderState.wornHeadAnimationPos = vehicle.walkAnimation.position(partialTick);
      } else {
         renderState.wornHeadAnimationPos = renderState.walkAnimationPos;
      }

      renderState.scale = entity.getScale();
      renderState.ageScale = entity.getAgeScale();
      renderState.pose = entity.getPose();
      renderState.bedOrientation = entity.getBedOrientation();
      if (renderState.bedOrientation != null) {
         renderState.eyeHeight = entity.getEyeHeight(Pose.STANDING);
      }

      renderState.isFullyFrozen = entity.isFullyFrozen();
      renderState.isBaby = entity.isBaby();
      renderState.isInWater = entity.isInWater();
      renderState.isAutoSpinAttack = entity.isAutoSpinAttack();
      renderState.hasRedOverlay = entity.hurtTime > 0 || entity.deathTime > 0;
      if (helmetStack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock skullBlock) {
         renderState.wornHeadType = skullBlock.getType();
         renderState.wornHeadProfile = (ResolvableProfile)helmetStack.get(DataComponents.PROFILE);
         renderState.headItem.clear();
      } else {
         renderState.wornHeadType = null;
         renderState.wornHeadProfile = null;
         if (!HumanoidArmorLayer.shouldRender(helmetStack, EquipmentSlot.HEAD)) {
            this.itemModelResolver.updateForLiving(renderState.headItem, helmetStack, ItemDisplayContext.HEAD, entity);
         } else {
            renderState.headItem.clear();
         }
      }

      renderState.deathTime = entity.deathTime > 0 ? entity.deathTime + partialTick : 0.0F;
      renderState.isInvisibleToPlayer = renderState.isInvisible && minecraft.player != null && entity.isInvisibleTo(minecraft.player);
   }

   @Override
   public void fireCompileRenderLayersEvent() {
      GeckoLibClientServices.EVENTS.fireCompileEntityRenderLayers(this);
   }

   public void fireCompileRenderStateEvent(T animatable, @Nullable Void relatedObject, R renderState, float partialTick) {
      GeckoLibClientServices.EVENTS.fireCompileEntityRenderState(this, renderState, animatable);
   }

   @Override
   public boolean firePreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      return GeckoLibClientServices.EVENTS.fireEntityPreRender(renderPassInfo, renderTasks);
   }

   @Deprecated
   @Internal
   public final @Nullable R createRenderState() {
      return null;
   }
}
