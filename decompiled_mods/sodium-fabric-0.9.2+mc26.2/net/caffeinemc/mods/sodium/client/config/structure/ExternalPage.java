package net.caffeinemc.mods.sodium.client.config.structure;

import com.google.common.collect.ImmutableList;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.config.search.SearchIndex;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public record ExternalPage(Component name, Consumer<Screen> currentScreenConsumer) implements Page {
   @Override
   public ImmutableList<OptionGroup> groups() {
      return ImmutableList.of();
   }

   @Override
   public void registerTextSources(SearchIndex index, ModOptions modOptions) {
   }
}
