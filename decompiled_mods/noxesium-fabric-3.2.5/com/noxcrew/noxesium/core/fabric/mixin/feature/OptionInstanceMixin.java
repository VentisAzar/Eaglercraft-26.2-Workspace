package com.noxcrew.noxesium.core.fabric.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.fabric.feature.SyncGuiScale;
import com.noxcrew.noxesium.core.fabric.feature.ZoomModule;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.OptionInstance.ValueUpdateListener;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(OptionInstance.class)
public abstract class OptionInstanceMixin<T> {
   @ModifyReturnValue(method = "createButton(Lnet/minecraft/client/Options;)Lnet/minecraft/client/gui/components/AbstractWidget;", at = @At("RETURN"))
   private AbstractWidget disableFovSliderWhenZoomLocked(AbstractWidget widget) {
      Options options = Minecraft.getInstance().options;
      if (options == null) {
         return widget;
      }

      if (this == options.fov()) {
         ZoomModule zoom = (ZoomModule)NoxesiumApi.getInstance().getFeatureOrNull(ZoomModule.class);
         if (zoom != null && zoom.shouldLockClientFov()) {
            widget.active = false;
         }
      }

      return widget;
   }

   @WrapOperation(
      method = "set",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/OptionInstance;onValueUpdate:Lnet/minecraft/client/OptionInstance$ValueUpdateListener;")
   )
   private ValueUpdateListener<? super T> updateNoxesiumOptions(OptionInstance<T> instance, Operation<ValueUpdateListener<? super T>> original) {
      Options options = Minecraft.getInstance().options;
      if (instance == options.notificationDisplayTime()
         || instance == options.chatVisibility()
         || instance == options.chatWidth()
         || instance == options.chatHeightUnfocused()
         || instance == options.fov()
         || instance == options.fovEffectScale()) {
         NoxesiumApi.getInstance().getFeatureOptional(SyncGuiScale.class).ifPresent(SyncGuiScale::syncGuiScale);
      }

      return (ValueUpdateListener<? super T>)original.call(new Object[]{instance});
   }

   @ModifyReturnValue(method = "get", at = @At("RETURN"))
   private T overridePrioritizeChunkUpdates(T original) {
      Options options = Minecraft.getInstance().options;
      if (options == null) {
         return original;
      } else {
         return (T)(this == options.prioritizeChunkUpdates()
               && GameComponents.getInstance().noxesium$hasComponent(CommonGameComponentTypes.DISABLE_DEFERRED_CHUNK_UPDATES)
            ? PrioritizeChunkUpdates.NEARBY
            : original);
      }
   }
}
