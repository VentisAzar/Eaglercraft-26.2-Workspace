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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public class BlockEntityComponentMixin implements NoxesiumComponentHolder {
   @Unique
   private Map<NoxesiumComponentType<?>, CachedComponentData<?>> noxesium$componentCache = null;

   @Nullable
   public <T> T noxesium$getComponent(NoxesiumComponentType<T> component) {
      if (this.noxesium$componentCache != null) {
         CachedComponentData<?> cache = this.noxesium$componentCache.get(component);
         if (cache != null) {
            return (T)cache.load();
         }
      }

      return null;
   }

   public boolean noxesium$hasComponent(NoxesiumComponentType<?> component) {
      return this.noxesium$componentCache != null && this.noxesium$componentCache.containsKey(component);
   }

   @Inject(method = "loadWithComponents", at = @At("RETURN"))
   public void onLoadFromTag(ValueInput valueInput, CallbackInfo ci) {
      this.noxesium$componentCache = null;
      Optional<CompoundTag> noxesiumData = valueInput.read("NoxesiumData", CompoundTag.CODEC);
      if (noxesiumData.isPresent()) {
         for (Entry<String, Tag> entry : noxesiumData.get().entrySet()) {
            String key = entry.getKey();
            Tag value = entry.getValue();
            NoxesiumComponentType<?> type = (NoxesiumComponentType<?>)NoxesiumRegistries.BLOCK_ENTITY_COMPONENTS.getByKey(Key.key(key));
            if (type != null) {
               ComponentSerializers<?> serializer = ComponentSerializerRegistry.getSerializers(NoxesiumRegistries.BLOCK_ENTITY_COMPONENTS, type);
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
