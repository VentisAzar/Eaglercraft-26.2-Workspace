package net.fabricmc.fabric.api.registry;

import net.fabricmc.fabric.api.util.Block2ObjectMap;
import net.fabricmc.fabric.impl.content.registry.FlammableBlockRegistryImpl;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public interface FlammableBlockRegistry extends Block2ObjectMap<FlammableBlockRegistry.Entry> {
   static FlammableBlockRegistry getDefaultInstance() {
      return getInstance(Blocks.FIRE);
   }

   static FlammableBlockRegistry getInstance(Block block) {
      return FlammableBlockRegistryImpl.getInstance(block);
   }

   default void add(Block block, int igniteOdds, int burnOdds) {
      this.add(block, new FlammableBlockRegistry.Entry(igniteOdds, burnOdds));
   }

   default void add(TagKey<Block> tag, int igniteOdds, int burnOdds) {
      this.add(tag, new FlammableBlockRegistry.Entry(igniteOdds, burnOdds));
   }

   final class Entry {
      private final int igniteOdds;
      private final int burnOdds;

      public Entry(int igniteOdds, int burnOdds) {
         this.igniteOdds = igniteOdds;
         this.burnOdds = burnOdds;
      }

      public int getIgniteOdds() {
         return this.igniteOdds;
      }

      public int getBurnOdds() {
         return this.burnOdds;
      }

      @Override
      public boolean equals(Object o) {
         return !(o instanceof FlammableBlockRegistry.Entry other) ? false : other.igniteOdds == this.igniteOdds && other.burnOdds == this.burnOdds;
      }

      @Override
      public int hashCode() {
         return this.igniteOdds * 11 + this.burnOdds;
      }
   }
}
