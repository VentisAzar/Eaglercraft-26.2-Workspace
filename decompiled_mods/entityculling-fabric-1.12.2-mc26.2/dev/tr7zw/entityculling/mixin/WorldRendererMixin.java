package dev.tr7zw.entityculling.mixin;

import dev.tr7zw.entityculling.EntityCullingModBase;
import dev.tr7zw.entityculling.access.Cullable;
import dev.tr7zw.entityculling.util.NMSCullingHelper;
import dev.tr7zw.transition.mc.GeneralUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelExtractor.class)
public class WorldRendererMixin {
   private EntityRenderDispatcher entityCulling$entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
   private List<Runnable> lateRenders = new ArrayList<>();
   private double aabbExpansion = 0.5;

   @Inject(at = @At("HEAD"), method = "extractEntity", cancellable = true)
   private void extractEntityRedir(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> ci) {
      if (!EntityCullingModBase.instance.config.skipEntityCulling) {
         Cullable cullable = (Cullable)entity;
         if (cullable.isCulled() && !cullable.isForcedVisible() && !NMSCullingHelper.ignoresCulling(entity)) {
            EntityCullingModBase.instance.skippedEntities++;
            EntityRenderState state = new EntityRenderState();
            state.entityType = EntityTypes.INTERACTION;
            state = processNametag(entity, partialTick, state);
            state.x = Mth.lerp(partialTick, entity.xOld, entity.getX());
            state.y = Mth.lerp(partialTick, entity.yOld, entity.getY());
            state.z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
            state.isInvisible = true;
            ci.setReturnValue(state);
            if (EntityCullingModBase.instance.debugCollector.isRunning()) {
               EntityCullingModBase.instance.debugCollector.addEntity(entity, false, false);
            }
         } else {
            EntityCullingModBase.instance.renderedEntities++;
            cullable.setOutOfCamera(false);
            if (EntityCullingModBase.instance.debugCollector.isRunning()) {
               EntityCullingModBase.instance.debugCollector.addEntity(entity, true, NMSCullingHelper.ignoresCulling(entity));
            }
         }
      }
   }

   private static EntityRenderState processNametag(Entity entity, float partialTick, EntityRenderState state) {
      if (EntityCullingModBase.instance.config.renderNametagsThroughWalls && entity.shouldShowName() && !entity.isDiscrete()) {
         if (entity instanceof LivingEntity living) {
            EntityRenderer<? super LivingEntity, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
            double d = GeneralUtil.getCameraEntity().distanceToSqr(entity);
            double nameTagDistance = 64.0;
            nameTagDistance = living.getAttributeValue(Attributes.NAME_TAG_DISTANCE);
            if (renderer instanceof LivingEntityRendererAccessor accessor && accessor.invokeShouldShowName(living, d)) {
               Entity checkEntity = entity;
               Component display;
               if (d < 100.0 && (display = checkEntity.belowNameDisplay()) != null) {
                  AvatarRenderState avatarState = new AvatarRenderState();
                  avatarState.entityType = EntityTypes.PLAYER;
                  avatarState.scoreText = display;
                  avatarState.isInvisibleToPlayer = true;
                  state = avatarState;
               }

               if (d < nameTagDistance * nameTagDistance) {
                  state.nameTag = entity.getDisplayName();
                  state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTick));
               }
            }
         } else {
            state.nameTag = entity.getDisplayName();
            state.nameTagAttachment = entity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTick));
         }
      }

      return state;
   }

   @Inject(at = @At("HEAD"), method = "extractVisibleEntities")
   private void extractVisibleEntities(Camera camera, Frustum frustum, DeltaTracker deltaTracker, LevelRenderState levelRenderState, CallbackInfo ci) {
      EntityCullingModBase.instance.frustum = frustum;
   }
}
