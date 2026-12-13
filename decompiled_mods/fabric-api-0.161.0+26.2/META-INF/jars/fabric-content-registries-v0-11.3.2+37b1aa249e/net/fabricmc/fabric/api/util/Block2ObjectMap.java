package net.fabricmc.fabric.api.util;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Block2ObjectMap<V> {
   V get(Block var1);

   void add(Block var1, V var2);

   void add(TagKey<Block> var1, V var2);

   void remove(Block var1);

   void remove(TagKey<Block> var1);

   void clear(Block var1);

   void clear(TagKey<Block> var1);
}
