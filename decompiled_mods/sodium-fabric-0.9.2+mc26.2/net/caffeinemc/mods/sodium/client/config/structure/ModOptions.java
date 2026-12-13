package net.caffeinemc.mods.sodium.client.config.structure;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collection;
import java.util.List;
import net.caffeinemc.mods.sodium.api.config.option.FlagHook;
import net.caffeinemc.mods.sodium.client.config.search.SearchIndex;
import net.caffeinemc.mods.sodium.client.config.search.Searchable;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.minecraft.resources.Identifier;

public record ModOptions(
   String configId,
   String name,
   String version,
   ColorTheme theme,
   Identifier icon,
   boolean iconMonochrome,
   ImmutableList<Page> pages,
   List<OptionOverride> overrides,
   List<OptionOverlay> overlays,
   Collection<FlagHook> flagHooks
) implements Searchable {
   @Override
   public void registerTextSources(SearchIndex index) {
      UnmodifiableIterator var2 = this.pages.iterator();

      while (var2.hasNext()) {
         Page page = (Page)var2.next();
         page.registerTextSources(index, this);
      }
   }
}
