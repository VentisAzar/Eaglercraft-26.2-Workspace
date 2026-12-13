package cc.cassian.mru.fabric.datagen;

import cc.cassian.mru.util.CommonUtils;
import cc.cassian.mru.util.Identifiable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider.BlockTagsProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider.ItemTagsProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public abstract class MultiversionedItemTagsProvider extends ItemTagsProvider {
   public MultiversionedItemTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture, BlockTagsProvider blockTagsProvider) {
      super(output, registryLookupFuture, blockTagsProvider);
   }

   public MultiversionedItemTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
      super(output, registryLookupFuture);
   }

   protected MultiversionedItemTagsProvider.MultiversionedItemTagBuilder tagBuilder(TagKey<Item> tag) {
      return new MultiversionedItemTagsProvider.MultiversionedItemTagBuilder(tag);
   }

   public static TagKey<Item> conventionTag(String id) {
      return CommonUtils.itemTag("c", id);
   }

   public class MultiversionedItemTagBuilder {
      private TagBuilder rawBuilder;

      public MultiversionedItemTagBuilder(TagKey<Item> tag) {
         this.rawBuilder = MultiversionedItemTagsProvider.this.getOrCreateRawBuilder(tag);
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Item item) {
         this.rawBuilder = this.rawBuilder.addElement(BuiltInRegistries.ITEM.getKey(item));
         return this;
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Supplier<Item> item) {
         return this.add(item.get());
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Holder<Item> item) {
         return this.add((Item)item.value());
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Identifiable item) {
         if (item instanceof TagKey) {
            this.rawBuilder = this.rawBuilder.addOptionalTag(item.mru$identifier());
         } else {
            this.rawBuilder = this.rawBuilder.addElement(item.mru$identifier());
         }

         return this;
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Identifiable... item) {
         for (Identifiable identifiable : item) {
            this.rawBuilder = this.rawBuilder.addElement(identifiable.mru$identifier());
         }

         return this;
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(BlockItemId item) {
         return this.add(item.item().mru$identifier());
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder addOptionalTag(BlockItemTagId itemTagKey) {
         return this.addOptionalTag(itemTagKey.item());
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(ResourceKey<Item> itemTagKey) {
         return this.add(itemTagKey.mru$identifier());
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder addOptionalTag(TagKey<Item> itemTagKey) {
         this.rawBuilder = this.rawBuilder.addOptionalTag(itemTagKey.location());
         return this;
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Item... items) {
         for (Item item : items) {
            this.rawBuilder = this.rawBuilder.addElement(BuiltInRegistries.ITEM.getKey(item));
         }

         return this;
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder addOptional(Identifier item) {
         this.rawBuilder = this.rawBuilder.addOptionalElement(item);
         return this;
      }

      public MultiversionedItemTagsProvider.MultiversionedItemTagBuilder add(Identifier item) {
         this.rawBuilder = this.rawBuilder.addElement(item);
         return this;
      }
   }
}
