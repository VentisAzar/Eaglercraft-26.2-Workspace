package com.noxcrew.noxesium.core.fabric.mixin.component;

import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.component.RemoteNoxesiumComponentHolder;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityComponentMixin implements RemoteNoxesiumComponentHolder {
   @Unique
   private Map<NoxesiumComponentType<?>, Object> noxesium$components = null;

   public void noxesium$reloadComponents() {
      this.noxesium$components = null;
   }

   @Nullable
   public <T> T noxesium$getComponent(NoxesiumComponentType<T> component) {
      return (T)(this.noxesium$components != null ? this.noxesium$components.get(component) : null);
   }

   public boolean noxesium$hasComponent(NoxesiumComponentType<?> component) {
      return this.noxesium$components != null && this.noxesium$components.containsKey(component);
   }

   public void noxesium$loadComponent(NoxesiumComponentType<?> component, Object value) {
      if (value == null) {
         this.noxesium$unsetComponent(component);
      } else {
         if (this.noxesium$components == null) {
            this.noxesium$components = new ConcurrentHashMap<>();
         }

         this.noxesium$components.put(component, value);
      }
   }

   public void noxesium$unsetComponent(NoxesiumComponentType<?> component) {
      if (this.noxesium$components != null) {
         this.noxesium$components.remove(component);
         if (this.noxesium$components.isEmpty()) {
            this.noxesium$components = null;
         }
      }
   }
}
