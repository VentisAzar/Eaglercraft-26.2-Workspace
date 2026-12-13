package me.flashyreese.mods.reeses_sodium_options.client.gui.state;

import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;

public interface OptionStateStore {
   OptionUiState optionUiState(Identifier var1);

   OptionLayoutState optionLayoutState(Identifier var1);

   boolean searchActive();

   List<SearchResultEntry> searchResults();

   Set<Identifier> collapsedOptionGroups();
}
