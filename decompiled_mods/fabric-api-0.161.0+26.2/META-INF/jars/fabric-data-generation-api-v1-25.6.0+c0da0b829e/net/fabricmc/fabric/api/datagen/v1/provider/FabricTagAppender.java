package net.fabricmc.fabric.api.datagen.v1.provider;

import java.util.Collection;
import java.util.stream.Stream;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;

public interface FabricTagAppender<T> {
   default TagAppender<T> setReplace(boolean replace) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagAppender<T> forceAddTag(TagKey<T> tag) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagAppender<T> remove(ResourceKey<T> element) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagAppender<T> remove(ResourceKey<T>... elements) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagAppender<T> removeAll(Collection<ResourceKey<T>> elements) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagAppender<T> removeAll(Stream<ResourceKey<T>> elements) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagAppender<T> removeTag(TagKey<T> tag) {
      throw new AssertionError("Implemented via mixin");
   }

   default TagBuilder getBuilder() {
      return null;
   }
}
