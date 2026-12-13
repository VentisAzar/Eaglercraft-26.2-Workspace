package com.noxcrew.noxesium.core.fabric.feature;

import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import com.noxcrew.noxesium.core.fabric.mixin.feature.zoom.CameraExt;
import com.noxcrew.noxesium.core.feature.EasingType;
import java.util.Optional;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;

public class ZoomModule extends NoxesiumFeature {
   private double previousFov = -1.0;
   private double currentFov = -1.0;
   private double startFov = -1.0;
   private double targetFov = -1.0;
   private float currentZoom = 1.0F;
   private float previousZoom = 1.0F;
   private float startZoom = 1.0F;
   private float targetZoom = 1.0F;
   private int transitionTicksTotal = 0;
   private int transitionTicksRemaining = 0;
   private EasingType easingType = EasingType.LINEAR;
   private boolean lockClientFov = false;
   private boolean keepHandStationary = true;
   private boolean resetting = false;
   private boolean intendEditFov = false;

   public ZoomModule() {
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)ignored -> {
         if (this.isRegistered()) {
            this.tick();
         }
      });
   }

   public float getZoom(float tickDelta) {
      return Mth.lerp(tickDelta, this.previousZoom, this.currentZoom);
   }

   public Double getFov(float tickDelta) {
      return !(this.previousFov <= -1.0) && !(this.startFov <= -1.0) ? Mth.lerp(tickDelta, this.previousFov, this.currentFov) : null;
   }

   public boolean shouldLockClientFov() {
      return this.isRegistered() && this.lockClientFov;
   }

   public boolean isKeepHandStationary() {
      return this.keepHandStationary;
   }

   public void applyZoom(float zoom, int transitionTicks, EasingType easingType, boolean keepHandStationary, Float targetFov) {
      this.keepHandStationary = keepHandStationary;
      this.intendEditFov = targetFov != null;
      this.resetting = false;
      if (transitionTicks <= 0) {
         if (targetFov != null) {
            this.startFov = targetFov.floatValue();
            this.currentFov = this.startFov;
            this.targetFov = this.startFov;
            this.lockClientFov = true;
         } else {
            this.startFov = -1.0;
            this.currentFov = -1.0;
            this.targetFov = -1.0;
            this.lockClientFov = false;
         }

         this.currentZoom = zoom;
         this.startZoom = zoom;
         this.targetZoom = zoom;
         this.transitionTicksTotal = 0;
         this.transitionTicksRemaining = 0;
         this.easingType = easingType;
      } else {
         if (targetFov != null) {
            if (this.startFov == -1.0) {
               GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
               this.startFov = ((Integer)Minecraft.getInstance().options.fov().get()).intValue();
               this.startFov = this.startFov * ((CameraExt)gameRenderer.mainCamera()).getFovModifier();
               this.previousFov = this.startFov;
               this.currentFov = this.startFov;
            } else {
               this.startFov = this.currentFov;
            }

            this.targetFov = targetFov.floatValue();
            this.lockClientFov = true;
         } else if (this.currentFov > -1.0) {
            GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
            float fov = ((Integer)Minecraft.getInstance().options.fov().get()).intValue();
            fov *= ((CameraExt)gameRenderer.mainCamera()).getFovModifier();
            this.startFov = this.currentFov;
            this.targetFov = fov;
            this.lockClientFov = true;
         }

         this.startZoom = this.currentZoom;
         this.targetZoom = zoom;
         this.transitionTicksTotal = transitionTicks;
         this.transitionTicksRemaining = transitionTicks;
         this.easingType = easingType;
      }
   }

   public void reset(Optional<Integer> resetTicks, EasingType easingType) {
      if (resetTicks.isPresent() && resetTicks.get() > 0) {
         this.resetting = true;
         GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
         float fov = ((Integer)Minecraft.getInstance().options.fov().get()).intValue();
         fov *= ((CameraExt)gameRenderer.mainCamera()).getFovModifier();
         this.applyZoom(1.0F, resetTicks.get(), easingType, this.keepHandStationary, fov);
      } else {
         this.currentZoom = 1.0F;
         this.startZoom = 1.0F;
         this.targetZoom = 1.0F;
         this.transitionTicksTotal = 0;
         this.transitionTicksRemaining = 0;
         this.startFov = -1.0;
         this.currentFov = -1.0;
         this.targetFov = -1.0;
         this.resetting = false;
         this.lockClientFov = false;
         this.intendEditFov = false;
         this.keepHandStationary = false;
         this.easingType = EasingType.LINEAR;
      }
   }

   private void tick() {
      this.previousZoom = this.currentZoom;
      this.previousFov = this.currentFov;
      if (this.transitionTicksRemaining-- > 0 && this.transitionTicksTotal > 0) {
         float total = this.transitionTicksTotal;
         float elapsed = this.transitionTicksTotal - this.transitionTicksRemaining;
         float eased = (float)this.easingType.apply(elapsed / total);
         this.currentZoom = this.startZoom + (this.targetZoom - this.startZoom) * eased;
         if (this.startFov > -1.0) {
            this.currentFov = this.startFov + (this.targetFov - this.startFov) * eased;
         }
      } else {
         this.currentZoom = this.targetZoom;
         this.currentFov = this.targetFov;
         if (!this.intendEditFov) {
            this.startFov = -1.0;
            this.currentFov = -1.0;
            this.targetFov = -1.0;
            this.lockClientFov = false;
         }

         if (this.resetting) {
            this.reset(Optional.empty(), EasingType.LINEAR);
         }
      }
   }
}
