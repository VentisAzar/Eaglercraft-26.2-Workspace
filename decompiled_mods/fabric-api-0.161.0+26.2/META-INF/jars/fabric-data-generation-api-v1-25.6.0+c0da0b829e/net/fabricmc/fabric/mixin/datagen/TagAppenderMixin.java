package net.fabricmc.fabric.mixin.datagen;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagAppender;
import net.fabricmc.fabric.impl.datagen.TagBuilderHooks;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(TagAppender.class)
interface TagAppenderMixin<T> extends FabricTagAppender<T> {
   @Mixin(targets = "net.minecraft.data.tags.TagAppender$1")
   abstract class TagAppender1Mixin<T> implements TagAppenderMixin<T> {
      @Shadow
      @Final
      TagBuilder val$builder;

      @Override
      public TagAppender<T> setReplace(boolean replace) {
         ((TagBuilderHooks)this.val$builder).fabric_setReplace(replace);
         return (TagAppender<T>)this;
      }

      @Override
      public TagAppender<T> forceAddTag(TagKey<T> tag) {
         ((TagBuilderHooks)this.val$builder).fabric_forceAddTag(tag.location());
         return (TagAppender<T>)this;
      }

      @Override
      public TagAppender<T> remove(ResourceKey<T> element) {
         ((TagBuilderHooks)this.val$builder).fabric_removeElement(element.identifier());
         return (TagAppender<T>)this;
      }

      @Override
      public TagAppender<T> remove(ResourceKey<T>... elements) {
         return this.removeAll(Arrays.stream(elements));
      }

      @Override
      public TagAppender<T> removeAll(Collection<ResourceKey<T>> elements) {
         elements.forEach(element -> ((TagBuilderHooks)this.val$builder).fabric_removeElement(element.identifier()));
         return (TagAppender<T>)this;
      }

      @Override
      public TagAppender<T> removeAll(Stream<ResourceKey<T>> elements) {
         elements.forEach(element -> ((TagBuilderHooks)this.val$builder).fabric_removeElement(element.identifier()));
         return (TagAppender<T>)this;
      }

      @Override
      public TagAppender<T> removeTag(TagKey<T> tag) {
         ((TagBuilderHooks)this.val$builder).fabric_removeTag(tag.location());
         return (TagAppender<T>)this;
      }

      @Override
      public TagBuilder getBuilder() {
         return this.val$builder;
      }
   }
}
