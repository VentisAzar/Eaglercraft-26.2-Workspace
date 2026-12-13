package cc.cassian.mru.fabric.datagen;

import cc.cassian.mru.util.CommonUtils;
import cc.cassian.mru.util.Identifiable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider.BlockTagsProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public abstract class MultiversionedBlockTagsProvider extends BlockTagsProvider {
   public MultiversionedBlockTagsProvider(FabricPackOutput output, CompletableFuture<Provider> registryLookupFuture) {
      super(output, registryLookupFuture);
   }

   protected MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder tagBuilder(TagKey<Block> tag) {
      return new MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder(tag);
   }

   public static TagKey<Block> conventionTag(String id) {
      return CommonUtils.blockTag("c", id);
   }

   public class MultiversionedBlockTagBuilder {
      private TagBuilder rawBuilder;

      public MultiversionedBlockTagBuilder(TagKey<Block> tag) {
         this.rawBuilder = MultiversionedBlockTagsProvider.this.getOrCreateRawBuilder(tag);
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(Block block) {
         this.rawBuilder = this.rawBuilder.addElement(BuiltInRegistries.BLOCK.getKey(block));
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(Supplier<Block> block) {
         this.add(block.get());
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(ResourceKey<Block> block) {
         this.add(block.mru$identifier());
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(Holder<Block> block) {
         this.add((Block)block.value());
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(Identifiable block) {
         if (block instanceof TagKey) {
            this.rawBuilder = this.rawBuilder.addOptionalTag(block.mru$identifier());
         } else {
            this.rawBuilder = this.rawBuilder.addElement(block.mru$identifier());
         }

         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(BlockItemId item) {
         this.rawBuilder = this.rawBuilder.addElement(item.block().mru$identifier());
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder addOptionalTag(TagKey<Block> blockTagKey) {
         this.rawBuilder = this.rawBuilder.addOptionalTag(blockTagKey.location());
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder addOptionalTag(BlockItemTagId blockItemTagId) {
         return this.addOptionalTag(blockItemTagId.block());
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(Block... blocks) {
         for (Block block : blocks) {
            this.rawBuilder = this.rawBuilder.addElement(BuiltInRegistries.BLOCK.getKey(block));
         }

         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder addOptional(Identifier item) {
         this.rawBuilder = this.rawBuilder.addOptionalElement(item);
         return this;
      }

      public MultiversionedBlockTagsProvider.MultiversionedBlockTagBuilder add(Identifier item) {
         this.rawBuilder = this.rawBuilder.addElement(item);
         return this;
      }
   }
}
