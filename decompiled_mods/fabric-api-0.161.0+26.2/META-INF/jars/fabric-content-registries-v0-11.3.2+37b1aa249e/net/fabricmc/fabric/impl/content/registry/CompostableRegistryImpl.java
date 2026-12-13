package net.fabricmc.fabric.impl.content.registry;

import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;

public class CompostableRegistryImpl implements CompostableRegistry {
   public Float get(ItemLike item) {
      return ComposterBlock.COMPOSTABLES.getOrDefault(item.asItem(), 0.0F);
   }

   public void add(ItemLike item, Float chance) {
      ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
   }

   public void add(TagKey<Item> tag, Float chance) {
      throw new UnsupportedOperationException("Tags currently not supported!");
   }

   @Override
   public void remove(ItemLike item) {
      ComposterBlock.COMPOSTABLES.removeFloat(item.asItem());
   }

   @Override
   public void remove(TagKey<Item> tag) {
      throw new UnsupportedOperationException("Tags currently not supported!");
   }

   @Override
   public void clear(ItemLike item) {
      throw new UnsupportedOperationException("CompostingChanceRegistry operates directly on the vanilla map - clearing not supported!");
   }

   @Override
   public void clear(TagKey<Item> tag) {
      throw new UnsupportedOperationException("CompostingChanceRegistry operates directly on the vanilla map - clearing not supported!");
   }
}
