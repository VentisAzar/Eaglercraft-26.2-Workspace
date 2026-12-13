package com.geckolib.util;

import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class RenderStateUtil {
   public static HumanoidRenderState makeMinimalArmorRenderingClone(HumanoidRenderState newRenderState, EntityRenderState oldRenderState) {
      newRenderState.getDataMap().putAll(oldRenderState.getDataMap());
      newRenderState.entityType = oldRenderState.entityType;
      newRenderState.x = oldRenderState.x;
      newRenderState.y = oldRenderState.y;
      newRenderState.z = oldRenderState.z;
      newRenderState.ageInTicks = oldRenderState.ageInTicks;
      newRenderState.eyeHeight = oldRenderState.eyeHeight;
      newRenderState.distanceToCameraSq = oldRenderState.distanceToCameraSq;
      newRenderState.isInvisible = oldRenderState.isInvisible;
      newRenderState.isDiscrete = oldRenderState.isDiscrete;
      newRenderState.displayFireAnimation = oldRenderState.displayFireAnimation;
      newRenderState.lightCoords = oldRenderState.lightCoords;
      newRenderState.outlineColor = oldRenderState.outlineColor;
      if (oldRenderState instanceof LivingEntityRenderState livingEntityState) {
         newRenderState.bodyRot = livingEntityState.bodyRot;
         newRenderState.yRot = livingEntityState.yRot;
         newRenderState.xRot = livingEntityState.xRot;
         newRenderState.deathTime = livingEntityState.deathTime;
         newRenderState.walkAnimationPos = livingEntityState.walkAnimationPos;
         newRenderState.walkAnimationSpeed = livingEntityState.walkAnimationSpeed;
         newRenderState.scale = livingEntityState.scale;
         newRenderState.ageScale = livingEntityState.ageScale;
         newRenderState.isUpsideDown = livingEntityState.isUpsideDown;
         newRenderState.isFullyFrozen = livingEntityState.isFullyFrozen;
         newRenderState.isBaby = livingEntityState.isBaby;
         newRenderState.isInWater = livingEntityState.isInWater;
         newRenderState.isAutoSpinAttack = livingEntityState.isAutoSpinAttack;
         newRenderState.hasRedOverlay = livingEntityState.hasRedOverlay;
         newRenderState.isInvisibleToPlayer = livingEntityState.isInvisibleToPlayer;
         newRenderState.bedOrientation = livingEntityState.bedOrientation;
         newRenderState.pose = livingEntityState.pose;
         if (livingEntityState instanceof ArmedEntityRenderState armedState) {
            newRenderState.mainArm = armedState.mainArm;
            newRenderState.rightArmPose = armedState.rightArmPose;
            newRenderState.leftArmPose = armedState.leftArmPose;
            if (armedState instanceof HumanoidRenderState humanoidState) {
               newRenderState.swimAmount = humanoidState.swimAmount;
               newRenderState.attackTime = humanoidState.attackTime;
               newRenderState.speedValue = humanoidState.speedValue;
               newRenderState.maxCrossbowChargeDuration = humanoidState.maxCrossbowChargeDuration;
               newRenderState.ticksUsingItem = humanoidState.ticksUsingItem;
               newRenderState.attackArm = humanoidState.attackArm;
               newRenderState.useItemHand = humanoidState.useItemHand;
               newRenderState.isCrouching = humanoidState.isCrouching;
               newRenderState.isFallFlying = humanoidState.isFallFlying;
               newRenderState.isVisuallySwimming = humanoidState.isVisuallySwimming;
               newRenderState.isPassenger = humanoidState.isPassenger;
               newRenderState.isUsingItem = humanoidState.isUsingItem;
               newRenderState.elytraRotX = humanoidState.elytraRotX;
               newRenderState.elytraRotY = humanoidState.elytraRotY;
               newRenderState.elytraRotZ = humanoidState.elytraRotZ;
               newRenderState.headEquipment = humanoidState.headEquipment;
               newRenderState.chestEquipment = humanoidState.chestEquipment;
               newRenderState.legsEquipment = humanoidState.legsEquipment;
               newRenderState.feetEquipment = humanoidState.feetEquipment;
            }
         }
      }

      return newRenderState;
   }

   private RenderStateUtil() {
   }
}
