package dev.imb11.sounds.api;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public class TagList<T> {
   private final List<Either<ResourceKey<T>, TagKey<T>>> _list;

   public TagList(List<Either<ResourceKey<T>, TagKey<T>>> list) {
      this._list = list;
   }

   public static <T> Codec<TagList<T>> getCodec(ResourceKey<? extends Registry<T>> registryKey) {
      return Codec.list(Codec.either(ResourceKey.codec(registryKey), TagKey.hashedCodec(registryKey))).xmap(TagList::new, TagList::getInternalList);
   }

   public List<Either<ResourceKey<T>, TagKey<T>>> getInternalList() {
      return this._list;
   }

   public void add(Either<ResourceKey<T>, TagKey<T>> either) {
      this._list.add(either);
      this._list
         .sort(
            (o1, o2) -> {
               if (o1.left().isPresent() && o2.right().isPresent()) {
                  return -1;
               } else if (o1.right().isPresent() && o2.left().isPresent()) {
                  return 1;
               } else {
                  return o1.left().isPresent() && o2.left().isPresent()
                     ? ((ResourceKey)o1.left().get()).identifier().compareTo(((ResourceKey)o2.left().get()).identifier())
                     : ((TagKey)o1.right().get()).location().compareTo(((TagKey)o2.right().get()).location());
               }
            }
         );
   }

   public boolean isValid(T value) {
      for (Either<ResourceKey<T>, TagKey<T>> either : this._list) {
         if (either.left().isPresent()) {
            ResourceKey<T> key = (ResourceKey<T>)either.left().get();
            Registry<T> registry = (Registry<T>)BuiltInRegistries.REGISTRY.getValue(key.registry());
            assert registry != null;
            Identifier entry = registry.getKey(value);
            if (((ResourceKey)either.left().get()).identifier().equals(entry)) {
               return true;
            }
         } else if (either.right().isPresent()) {
            TagKey<T> tagKey = (TagKey<T>)either.right().get();
            Registry<T> registry = (Registry<T>)BuiltInRegistries.REGISTRY.getValue(tagKey.registry().identifier());
            assert registry != null;
            Holder<T> entry = registry.wrapAsHolder(value);
            if (entry.is(tagKey)) {
               return true;
            }
         }
      }

      return false;
   }
}
