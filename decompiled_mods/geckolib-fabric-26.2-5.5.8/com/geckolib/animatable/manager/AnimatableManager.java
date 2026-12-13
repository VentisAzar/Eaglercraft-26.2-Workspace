package com.geckolib.animatable.manager;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.constant.dataticket.DataTicket;
import com.google.common.base.Suppliers;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class AnimatableManager<T extends GeoAnimatable> {
   protected final Map<String, AnimationController<T>> animationControllers;
   protected final Supplier<Map<DataTicket<?>, Object>> animatableInstanceData = Suppliers.memoize(Reference2ObjectOpenHashMap::new);
   protected double firstRenderTick = Double.MAX_VALUE;

   public AnimatableManager(GeoAnimatable animatable) {
      AnimatableManager.ControllerRegistrar registrar = new AnimatableManager.ControllerRegistrar(new ObjectArrayList(1));
      animatable.registerControllers(registrar);
      this.animationControllers = registrar.build();
   }

   public Map<String, AnimationController<T>> getAnimationControllers() {
      return this.animationControllers;
   }

   public void addController(AnimationController<T> controller) {
      this.getAnimationControllers().put(controller.getName(), controller);
   }

   public void removeController(String name) {
      this.getAnimationControllers().remove(name);
   }

   public <D> void setAnimatableData(DataTicket<D> dataTicket, D data) {
      this.animatableInstanceData.get().put(dataTicket, data);
   }

   public <D> @Nullable D getAnimatableData(DataTicket<D> dataTicket) {
      return (D)this.animatableInstanceData.get().get(dataTicket);
   }

   public void tryTriggerAnimation(String animName) {
      for (AnimationController<?> controller : this.getAnimationControllers().values()) {
         if (controller.triggerAnimation(animName)) {
            return;
         }
      }
   }

   public void tryTriggerAnimation(String controllerName, String animName) {
      AnimationController<?> controller = this.getAnimationControllers().get(controllerName);
      if (controller != null) {
         controller.triggerAnimation(animName);
      }
   }

   public void stopTriggeredAnimation(@Nullable String animName) {
      for (AnimationController<?> controller : this.getAnimationControllers().values()) {
         if ((animName == null || controller.isTriggeredAnimation(animName)) && controller.stopTriggeredAnimation()) {
            return;
         }
      }
   }

   public void stopTriggeredAnimation(String controllerName, @Nullable String animName) {
      AnimationController<?> controller = this.getAnimationControllers().get(controllerName);
      if (controller != null && (animName == null || controller.isTriggeredAnimation(animName))) {
         controller.stopTriggeredAnimation();
      }
   }

   public void markRenderedAt(double animatableTick) {
      if (animatableTick < this.firstRenderTick) {
         this.firstRenderTick = animatableTick;
      }
   }

   public double getFirstRenderTick() {
      return this.firstRenderTick;
   }

   public record ControllerRegistrar(List<AnimationController<? extends GeoAnimatable>> controllers) {
      public AnimatableManager.ControllerRegistrar add(AnimationController<?>... controllers) {
         this.controllers().addAll(Arrays.asList((AnimationController<? extends GeoAnimatable>[])controllers));
         return this;
      }

      public AnimatableManager.ControllerRegistrar add(AnimationController<?> controller) {
         this.controllers().add((AnimationController<? extends GeoAnimatable>)controller);
         return this;
      }

      public AnimatableManager.ControllerRegistrar remove(String name) {
         this.controllers().removeIf(controller -> controller.getName().equals(name));
         return this;
      }

      @Internal
      private <T extends GeoAnimatable> Map<String, AnimationController<T>> build() {
         Object2ObjectArrayMap<String, AnimationController<?>> map = new Object2ObjectArrayMap(this.controllers().size());
         this.controllers().forEach(controller -> map.put(controller.getName(), controller));
         return (Map<String, AnimationController<T>>)map;
      }
   }
}
