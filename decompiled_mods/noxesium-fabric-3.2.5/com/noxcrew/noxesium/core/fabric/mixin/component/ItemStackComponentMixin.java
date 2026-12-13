package com.noxcrew.noxesium.core.fabric.mixin.component;

import com.noxcrew.noxesium.api.component.NoxesiumComponentHolder;
import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializerRegistry;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializers;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.core.fabric.component.CachedComponentData;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.kyori.adventure.key.Key;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackComponentMixin implements NoxesiumComponentHolder {
   @Unique
   private Map<NoxesiumComponentType<?>, CachedComponentData<?>> noxesium$componentCache = null;
   @Unique
   private boolean noxesium$loaded = false;

   @Unique
   private void noxesium$loadComponentsIfMissing() {
      if (!this.noxesium$loaded) {
         this.noxesium$loaded = true;
         ItemStack itemStack = (ItemStack)this;
         CustomData customData = (CustomData)itemStack.get(DataComponents.CUSTOM_DATA);
         if (customData == null) {
            return;
         }

         CompoundTag tag = customData.copyTag();
         Optional<CompoundTag> noxesiumData = tag.getCompound("NoxesiumData");
         if (noxesiumData.isPresent()) {
            for (Entry<String, Tag> entry : noxesiumData.get().entrySet()) {
               String key = entry.getKey();
               Tag value = entry.getValue();
               NoxesiumComponentType<?> type = (NoxesiumComponentType<?>)NoxesiumRegistries.ITEM_COMPONENTS.getByKey(Key.key(key));
               if (type != null) {
                  ComponentSerializers<?> serializer = ComponentSerializerRegistry.getSerializers(NoxesiumRegistries.ITEM_COMPONENTS, type);
                  if (serializer != null) {
                     if (this.noxesium$componentCache == null) {
                        this.noxesium$componentCache = new HashMap<>();
                     }

                     this.noxesium$componentCache.put(type, new CachedComponentData(value, serializer.serializers().codec()));
                  }
               }
            }
         }
      }
   }

   @Unique
   public void noxesium$reloadComponents() {
      this.noxesium$componentCache = null;
      this.noxesium$loaded = false;
   }

   @Nullable
   public <T> T noxesium$getComponent(NoxesiumComponentType<T> component) {
      this.noxesium$loadComponentsIfMissing();
      if (this.noxesium$componentCache != null) {
         CachedComponentData<?> cache = this.noxesium$componentCache.get(component);
         if (cache != null) {
            return (T)cache.load();
         }
      }

      return null;
   }

   public boolean noxesium$hasComponent(NoxesiumComponentType<?> component) {
      this.noxesium$loadComponentsIfMissing();
      return this.noxesium$componentCache != null && this.noxesium$componentCache.containsKey(component);
   }

   @Inject(method = "applyComponents(Lnet/minecraft/core/component/DataComponentMap;)V", at = @At("RETURN"))
   public void onApplyComponents(DataComponentMap dataComponentMap, CallbackInfo ci) {
      if (dataComponentMap.has(DataComponents.CUSTOM_DATA)) {
         this.noxesium$reloadComponents();
      }
   }

   @Inject(method = "set", at = @At("RETURN"))
   public <T> void onSetComponent(DataComponentType<T> dataComponentType, T object, CallbackInfoReturnable<T> cir) {
      if (dataComponentType == DataComponents.CUSTOM_DATA) {
         this.noxesium$reloadComponents();
      }
   }
}
