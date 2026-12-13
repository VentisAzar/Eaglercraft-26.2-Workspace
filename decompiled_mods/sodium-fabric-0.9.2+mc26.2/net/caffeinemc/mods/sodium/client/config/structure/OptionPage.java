package net.caffeinemc.mods.sodium.client.config.structure;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import net.caffeinemc.mods.sodium.client.config.search.SearchIndex;
import net.minecraft.network.chat.Component;

public record OptionPage(Component name, ImmutableList<OptionGroup> groups) implements Page {
   @Override
   public void registerTextSources(SearchIndex index, ModOptions modOptions) {
      UnmodifiableIterator var3 = this.groups().iterator();

      while (var3.hasNext()) {
         OptionGroup group = (OptionGroup)var3.next();
         group.registerTextSources(index, modOptions, this);
      }
   }
}
