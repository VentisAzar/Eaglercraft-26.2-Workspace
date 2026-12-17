package cc.cassian.mru.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record ItemLikeEntry<T extends ItemLike>(Identifier mru$id, T value) implements ItemLike, Identifiable {
   public Item asItem() {
      return this.value.asItem();
   }

   public T get() {
      return this.value();
   }

   public Identifier identifier() {
      return this.mru$id;
   }

   @Override
   public Identifier mru$identifier() {
      return this.mru$id;
   }

   public Identifier id() {
      return this.mru$identifier();
   }

   public String getNamespace() {
      return this.mru$identifier().getNamespace();
   }

   public String getPath() {
      return this.mru$identifier().getPath();
   }

   public boolean isVanilla() {
      return this.mru$id().getNamespace().equals("minecraft");
   }

   public boolean is(ItemStack heldItem) {
      return heldItem.is(this.value.asItem());
   }

   public ResourceKey<Block> blockKey() {
      return ResourceKey.create(Registries.BLOCK, this.mru$id());
   }

   public ResourceKey<Item> itemKey() {
      return ResourceKey.create(Registries.ITEM, this.mru$id());
   }

   public BlockItemId blockItemId() {
      return new BlockItemId(this.blockKey(), this.itemKey());
   }

   public BlockState defaultBlockState() {
      if (this.value() instanceof Block block) {
         return block.defaultBlockState();
      } else {
         throw new IllegalStateException("Cannot call defaultBlockState on %s, as it is not a Block.".formatted(this.mru$id));
      }
   }

   public ItemStack getDefaultInstance() {
      return this.value().asItem().getDefaultInstance();
   }

   @Override
   public String toString() {
      return this.mru$identifier().toString();
   }
}
