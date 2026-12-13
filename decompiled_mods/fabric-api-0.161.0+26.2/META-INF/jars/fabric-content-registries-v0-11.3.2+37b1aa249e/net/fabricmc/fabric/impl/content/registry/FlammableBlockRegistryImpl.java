package net.fabricmc.fabric.impl.content.registry;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TagsLoaded;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class FlammableBlockRegistryImpl implements FlammableBlockRegistry {
   private static final FlammableBlockRegistry.Entry REMOVED = new FlammableBlockRegistry.Entry(0, 0);
   private static final Map<Block, FlammableBlockRegistryImpl> REGISTRIES = new HashMap<>();
   private final Map<Block, FlammableBlockRegistry.Entry> registeredEntriesBlock = new HashMap<>();
   private final Map<TagKey<Block>, FlammableBlockRegistry.Entry> registeredEntriesTag = new HashMap<>();
   private volatile Map<Block, FlammableBlockRegistry.Entry> computedEntries = null;
   private final Block key;

   private FlammableBlockRegistryImpl(Block key) {
      this.key = key;
      CommonLifecycleEvents.TAGS_LOADED.register((TagsLoaded)(registries, client) -> this.computedEntries = null);
   }

   private Map<Block, FlammableBlockRegistry.Entry> getEntryMap() {
      Map<Block, FlammableBlockRegistry.Entry> ret = this.computedEntries;
      if (ret == null) {
         ret = new IdentityHashMap<>();

         for (TagKey<Block> tag : this.registeredEntriesTag.keySet()) {
            FlammableBlockRegistry.Entry entry = this.registeredEntriesTag.get(tag);

            for (Holder<Block> block : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
               ret.put((Block)block.value(), entry);
            }
         }

         ret.putAll(this.registeredEntriesBlock);
         this.computedEntries = ret;
      }

      return ret;
   }

   public FlammableBlockRegistry.Entry get(Block block) {
      FlammableBlockRegistry.Entry entry = this.getEntryMap().get(block);
      return entry != null ? entry : ((FireBlockHooks)this.key).fabric_getVanillaEntry(block.defaultBlockState());
   }

   public FlammableBlockRegistry.Entry getFabric(Block block) {
      return this.getEntryMap().get(block);
   }

   public void add(Block block, FlammableBlockRegistry.Entry value) {
      this.registeredEntriesBlock.put(block, value);
      this.computedEntries = null;
   }

   public void add(TagKey<Block> tag, FlammableBlockRegistry.Entry value) {
      this.registeredEntriesTag.put(tag, value);
      this.computedEntries = null;
   }

   @Override
   public void remove(Block block) {
      this.add(block, REMOVED);
   }

   @Override
   public void remove(TagKey<Block> tag) {
      this.add(tag, REMOVED);
   }

   @Override
   public void clear(Block block) {
      this.registeredEntriesBlock.remove(block);
      this.computedEntries = null;
   }

   @Override
   public void clear(TagKey<Block> tag) {
      this.registeredEntriesTag.remove(tag);
      this.computedEntries = null;
   }

   public static FlammableBlockRegistryImpl getInstance(Block block) {
      if (!(block instanceof FireBlockHooks)) {
         throw new RuntimeException("Not a hookable fire block: " + block);
      } else {
         return REGISTRIES.computeIfAbsent(block, FlammableBlockRegistryImpl::new);
      }
   }
}
