package com.terraformersmc.cinderscapes.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record CreativeModeTabEntries(@Nullable ItemLike relativeItem, ArrayList<ItemLike> items) {
   CreativeModeTabEntries(ArrayList<ItemLike> items) {
      this(null, items);
   }

   static CreativeModeTabEntries empty(@Nullable ItemLike relativeItem) {
      return new CreativeModeTabEntries(relativeItem, new ArrayList<>(64));
   }

   static CreativeModeTabEntries empty() {
      return new CreativeModeTabEntries(new ArrayList<>(64));
   }

   void addItem(ItemStack item) {
      this.items.add(item.getItem());
   }

   void addItem(ItemLike item) {
      this.items.add(item);
   }

   Stream<ItemLike> getItemStream() {
      return this.items.stream();
   }

   @UnmodifiableView Collection<ItemStack> getStackCollection() {
      return this.items.stream().<ItemStack>map(ItemStack::new).toList();
   }
}
