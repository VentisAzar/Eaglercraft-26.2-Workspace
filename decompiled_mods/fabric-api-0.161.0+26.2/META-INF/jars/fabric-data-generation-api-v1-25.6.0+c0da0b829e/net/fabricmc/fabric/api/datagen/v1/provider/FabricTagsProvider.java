package net.fabricmc.fabric.api.datagen.v1.provider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.BlockItemTagAppender;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public abstract class FabricTagsProvider<T> extends TagsProvider<T> {
   private final FabricPackOutput output;
   private final Map<Identifier, FabricTagsProvider<T>.AliasGroupBuilder> aliasGroupBuilders = new HashMap<>();

   public FabricTagsProvider(FabricPackOutput output, ResourceKey<? extends Registry<T>> registryKey, CompletableFuture<Provider> registryLookupFuture) {
      super(output, registryKey, registryLookupFuture);
      this.output = output;
   }

   protected abstract void addTags(Provider var1);

   protected TagAppender<T> builder(TagKey<T> tag) {
      TagBuilder tagBuilder = this.getOrCreateRawBuilder(tag);
      return TagAppender.forBuilder(tagBuilder);
   }

   protected FabricTagsProvider<T>.AliasGroupBuilder aliasGroup(Identifier groupId) {
      return this.aliasGroupBuilders.computeIfAbsent(groupId, key -> new FabricTagsProvider.AliasGroupBuilder());
   }

   protected FabricTagsProvider<T>.AliasGroupBuilder aliasGroup(String group) {
      Identifier groupId = Identifier.fromNamespaceAndPath(this.output.getModId(), group);
      return this.aliasGroupBuilders.computeIfAbsent(groupId, key -> new FabricTagsProvider.AliasGroupBuilder());
   }

   public Map<Identifier, FabricTagsProvider<T>.AliasGroupBuilder> getAliasGroupBuilders() {
      return Collections.unmodifiableMap(this.aliasGroupBuilders);
   }

   public final class AliasGroupBuilder {
      private final List<TagKey<T>> tags = new ArrayList<>();

      private AliasGroupBuilder() {
      }

      public List<TagKey<T>> getTags() {
         return Collections.unmodifiableList(this.tags);
      }

      public FabricTagsProvider<T>.AliasGroupBuilder add(TagKey<T> tag) {
         if (tag.registry() != FabricTagsProvider.this.registryKey) {
            throw new IllegalArgumentException("Tag " + tag + " isn't from the registry " + FabricTagsProvider.this.registryKey);
         }

         this.tags.add(tag);
         return this;
      }

      @SafeVarargs
      public final FabricTagsProvider<T>.AliasGroupBuilder add(TagKey<T>... tags) {
         for (TagKey<T> tag : tags) {
            this.add(tag);
         }

         return this;
      }

      public FabricTagsProvider<T>.AliasGroupBuilder add(Identifier tag) {
         this.tags.add(TagKey.create(FabricTagsProvider.this.registryKey, tag));
         return this;
      }

      public FabricTagsProvider<T>.AliasGroupBuilder add(Identifier... tags) {
         for (Identifier tag : tags) {
            this.tags.add(TagKey.create(FabricTagsProvider.this.registryKey, tag));
         }

         return this;
      }
   }

   public abstract static class BlockEntityTypeTagsProvider extends FabricTagsProvider<BlockEntityType<?>> {
      public BlockEntityTypeTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
         super(output, Registries.BLOCK_ENTITY_TYPE, registryLookupFuture);
      }
   }

   public abstract static class BlockTagsProvider extends FabricTagsProvider<Block> {
      public BlockTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
         super(output, Registries.BLOCK, registryLookupFuture);
      }

      protected BlockItemTagAppender<Block> builder(TagKey<Block> tag) {
         return new BlockItemTagAppender<Block>(super.builder((TagKey<T>)tag)) {
            protected ResourceKey<Block> convertElement(BlockItemId element) {
               return element.block();
            }
         };
      }
   }

   public abstract static class EntityTypeTagsProvider extends FabricTagsProvider<EntityType<?>> {
      public EntityTypeTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
         super(output, Registries.ENTITY_TYPE, registryLookupFuture);
      }
   }

   public abstract static class FluidTagsProvider extends FabricTagsProvider<Fluid> {
      public FluidTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
         super(output, Registries.FLUID, registryLookupFuture);
      }
   }

   public abstract static class ItemTagsProvider extends FabricTagsProvider<Item> {
      private final @Nullable Function<TagKey<Block>, TagBuilder> blockTagBuilderProvider;

      public ItemTagsProvider(
         FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture, FabricTagsProvider.@Nullable BlockTagsProvider blockTagsProvider
      ) {
         super(output, Registries.ITEM, registryLookupFuture);
         Function var10001;
         if (blockTagsProvider == null) {
            var10001 = null;
         } else {
            FabricTagsProvider.BlockTagsProvider var4 = blockTagsProvider;
            var10001 = x$0 -> var4.getOrCreateRawBuilder(x$0);
         }

         this.blockTagBuilderProvider = var10001;
      }

      public ItemTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
         this(output, registryLookupFuture, null);
      }

      public void copy(TagKey<Block> blockTag, TagKey<Item> itemTag) {
         TagBuilder blockTagBuilder = Objects.requireNonNull(this.blockTagBuilderProvider, "Pass Block tags provider via constructor to use copy")
            .apply(blockTag);
         TagBuilder itemTagBuilder = this.getOrCreateRawBuilder(itemTag);
         blockTagBuilder.build().forEach(itemTagBuilder::add);
      }

      protected BlockItemTagAppender<Item> builder(TagKey<Item> tag) {
         return new BlockItemTagAppender<Item>(super.builder((TagKey<T>)tag)) {
            protected ResourceKey<Item> convertElement(BlockItemId element) {
               return element.item();
            }
         };
      }
   }
}
