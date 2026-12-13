package com.noxcrew.noxesium.api.nms.component;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializerRegistry;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializers;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistry;
import java.util.Optional;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

public class NoxesiumComponentHelper {
   @Nullable
   public static <T> T getNoxesiumComponent(
      NoxesiumRegistry<NoxesiumComponentType<?>> registry, DataComponentHolder componentHolder, NoxesiumComponentType<T> type
   ) {
      ComponentSerializers<T> codec = ComponentSerializerRegistry.getSerializers(registry, type);
      if (codec == null) {
         return null;
      }

      CustomData customData = (CustomData)componentHolder.get(DataComponents.CUSTOM_DATA);
      if (customData == null) {
         return null;
      }

      CompoundTag tag = customData.copyTag();
      Optional<CompoundTag> noxesiumData = tag.getCompound("NoxesiumData");
      if (noxesiumData.isEmpty()) {
         return null;
      }

      Tag value = noxesiumData.get().get(type.id().asString());
      if (value == null) {
         return null;
      }

      DataResult<Pair<T, Tag>> result = codec.serializers().codec().decode(NbtOps.INSTANCE, value);
      if (result.hasResultOrPartial()) {
         Optional<Pair<T, Tag>> partial = result.resultOrPartial();
         if (partial.isPresent()) {
            return (T)partial.get().getFirst();
         }
      }

      return null;
   }

   public static <T> boolean hasNoxesiumComponent(DataComponentHolder componentHolder, NoxesiumComponentType<T> type) {
      CustomData customData = (CustomData)componentHolder.get(DataComponents.CUSTOM_DATA);
      if (customData == null) {
         return false;
      }

      CompoundTag tag = customData.copyTag();
      Optional<CompoundTag> noxesiumData = tag.getCompound("NoxesiumData");
      return noxesiumData.<Boolean>map(compoundTag -> compoundTag.contains(type.id().asString())).orElse(false);
   }

   public static <T> void setNoxesiumComponent(
      NoxesiumRegistry<NoxesiumComponentType<?>> registry, ItemStack componentHolder, NoxesiumComponentType<T> type, @Nullable T value
   ) {
      ComponentSerializers<T> codec = ComponentSerializerRegistry.getSerializers(registry, type);
      if (codec != null) {
         if (value == null) {
            CustomData customData = (CustomData)componentHolder.get(DataComponents.CUSTOM_DATA);
            if (customData != null) {
               CompoundTag tag = customData.copyTag();
               Optional<CompoundTag> noxesiumDataOptional = tag.getCompound("NoxesiumData");
               if (!noxesiumDataOptional.isEmpty()) {
                  if (noxesiumDataOptional.get().contains(type.id().asString())) {
                     CompoundTag noxesiumData = (CompoundTag)tag.getCompound("NoxesiumData").get();
                     noxesiumData.remove(type.id().asString());
                     if (noxesiumData.isEmpty()) {
                        tag.remove("NoxesiumData");
                        if (tag.isEmpty()) {
                           componentHolder.remove(DataComponents.CUSTOM_DATA);
                           return;
                        }
                     } else {
                        tag.put("NoxesiumData", noxesiumData);
                     }

                     componentHolder.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                  }
               }
            }
         } else {
            DataResult<Tag> result = codec.serializers().codec().encodeStart(NbtOps.INSTANCE, value);
            if (result.hasResultOrPartial()) {
               Tag encoded = (Tag)result.resultOrPartial().orElse(null);
               if (encoded == null) {
                  return;
               }

               CustomData customData = (CustomData)componentHolder.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
               CompoundTag tag = customData.copyTag();
               CompoundTag noxesiumData = tag.getCompoundOrEmpty("NoxesiumData");
               noxesiumData.put(type.id().asString(), encoded);
               tag.put("NoxesiumData", noxesiumData);
               componentHolder.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
         }
      }
   }
}
