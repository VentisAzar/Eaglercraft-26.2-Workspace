package net.fabricmc.fabric.mixin.datagen;

import java.util.Collection;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagAppender;
import net.fabricmc.fabric.impl.datagen.TagBuilderHooks;
import net.minecraft.data.tags.BlockItemTagAppender;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockItemTagAppender.class)
abstract class BlockItemTagAppenderMixin<T> implements FabricTagAppender<T> {
   @Shadow
   @Final
   TagAppender<T> original;

   public BlockItemTagAppender<T> setReplace(boolean replace) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         builder.fabric_setReplace(replace);
      }

      return (BlockItemTagAppender<T>)this;
   }

   public BlockItemTagAppender<T> forceAddTag(TagKey<T> tag) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         builder.fabric_forceAddTag(tag.location());
      }

      return (BlockItemTagAppender<T>)this;
   }

   public BlockItemTagAppender<T> remove(ResourceKey<T> element) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         builder.fabric_removeElement(element.identifier());
      }

      return (BlockItemTagAppender<T>)this;
   }

   public BlockItemTagAppender<T> remove(ResourceKey<T>... elements) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         Stream.of(elements).forEach(element -> builder.fabric_removeElement(element.identifier()));
      }

      return (BlockItemTagAppender<T>)this;
   }

   public BlockItemTagAppender<T> removeAll(Collection<ResourceKey<T>> elements) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         elements.forEach(element -> builder.fabric_removeElement(element.identifier()));
      }

      return (BlockItemTagAppender<T>)this;
   }

   public BlockItemTagAppender<T> removeAll(Stream<ResourceKey<T>> elements) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         elements.forEach(element -> builder.fabric_removeElement(element.identifier()));
      }

      return (BlockItemTagAppender<T>)this;
   }

   public BlockItemTagAppender<T> removeTag(TagKey<T> tag) {
      if (this.original.getBuilder() instanceof TagBuilderHooks builder) {
         builder.fabric_removeTag(tag.location());
      }

      return (BlockItemTagAppender<T>)this;
   }
}
