package net.caffeinemc.mods.sodium.client.gui.widgets;

import java.util.List;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.search.SearchQuerySession;
import net.caffeinemc.mods.sodium.client.config.search.TextSource;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.gui.ButtonTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.NonNull;

public class SearchWidget extends AbstractParentWidget {
   private static final int MAX_ORDER_DIST_ERROR = 2;
   private static final ButtonTheme CLEAR_BUTTON_THEME = new ButtonTheme(-1, -1, -5592406, 1610612736, 1073741824, 1073741824);
   private final Consumer<List<Option.OptionNameSource>> onSearchResults;
   private final SearchQuerySession searchQuerySession;
   private String query = "";
   private EditBox searchBox;
   private FlatButtonWidget clearButton;
   private int lastRebuildWidth = -1;

   public SearchWidget(Consumer<List<Option.OptionNameSource>> onSearchResults, Dim2i dim) {
      super(dim);
      this.onSearchResults = onSearchResults;
      this.searchQuerySession = ConfigManager.CONFIG.startSearchQuery();
   }

   public void updateWidgetWidth(int width) {
      if (width != this.lastRebuildWidth) {
         this.lastRebuildWidth = width;
         this.rebuildForWidth(width);
      }
   }

   private void rebuildForWidth(int width) {
      this.clearChildren();
      int x = this.getX();
      int y = this.getY();
      int searchBoxWidth = width - 20;
      this.clearButton = new FlatButtonWidget(
         new Dim2i(x + searchBoxWidth, y, 20, 20), Component.literal("×"), this::clearSearch, true, false, CLEAR_BUTTON_THEME
      );
      this.searchBox = new EditBox(this.font, x + 5, y + 10 - 9 / 2, searchBoxWidth - 20, 20, Component.translatable("sodium.options.search"));
      this.searchBox.setMaxLength(200);
      this.searchBox.setBordered(false);
      this.searchBox.setResponder(this::triggerSearch);
      this.searchBox.setHint(Component.translatable("sodium.options.search.hint").withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
      this.addChild(this.searchBox);
      this.addChild(this.clearButton);
      this.updateClearButtonVisibility();
   }

   private void updateClearButtonVisibility() {
      this.clearButton.setVisible(!this.query.isEmpty());
   }

   private void clearSearch() {
      this.searchBox.setValue("");
      this.query = "";
      this.updateClearButtonVisibility();
      this.search();
      this.setFocused(null);
   }

   private void triggerSearch(String text) {
      if (!text.equals(this.query)) {
         this.query = text.stripLeading();
         this.updateClearButtonVisibility();
         this.search();
      }
   }

   private void search() {
      List<? extends TextSource> results = this.searchQuerySession.getSearchResults(this.query);

      for (int i = 0; i < results.size(); i++) {
         TextSource result = results.get(i);
         result.setResultIndex(i);
         if (!(result instanceof Option.OptionNameSource)) {
            throw new UnsupportedOperationException("Unsupported search text source type: " + result.getClass().getName());
         }
      }

      List<Option.OptionNameSource> typedResults = results;
      this.improveGrouping(typedResults);
      this.onSearchResults.accept(typedResults);
   }

   private void improveGrouping(List<Option.OptionNameSource> searchResults) {
      int length = searchResults.size();

      for (int i = 1; i < length - 1; i++) {
         Option.OptionNameSource prev = searchResults.get(i - 1);
         Option.OptionNameSource curr = searchResults.get(i);
         Option.OptionNameSource next = searchResults.get(i + 1);
         if (Math.abs(i - prev.getResultIndex()) <= 2 && Math.abs(i + 1 - next.getResultIndex()) <= 2) {
            int prevCurrScore = this.getGroupScore(prev, curr);
            int prevNextScore = this.getGroupScore(prev, next);
            if (prevNextScore > prevCurrScore) {
               searchResults.set(i, next);
               searchResults.set(i + 1, curr);
            }
         }
      }
   }

   private int getGroupScore(Option.OptionNameSource a, Option.OptionNameSource b) {
      if (a.getModOptions() != b.getModOptions()) {
         return 0;
      } else if (a.getPage() != b.getPage()) {
         return 1;
      } else {
         return a.getOptionGroup() != b.getOptionGroup() ? 2 : 3;
      }
   }

   @Override
   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      graphics.fill(this.getX(), this.getY(), this.getX() + this.lastRebuildWidth, this.getLimitY(), -1879048192);
      this.searchBox.extractRenderState(graphics, mouseX, mouseY, delta);
      this.clearButton.extractRenderState(graphics, mouseX, mouseY, delta);
      super.extractRenderState(graphics, mouseX, mouseY, delta);
   }

   public boolean keyPressed(KeyEvent event) {
      if (event.isEscape() && this.getFocused() == this.searchBox) {
         this.clearSearch();
         return true;
      } else {
         return super.keyPressed(event);
      }
   }

   public boolean charTyped(CharacterEvent event) {
      return this.searchBox.charTyped(event);
   }

   public boolean isSearching() {
      return this.searchBox.isFocused();
   }

   @Override
   public void setFocused(boolean focused) {
      super.setFocused(focused);
      if (focused) {
         this.setFocused(this.searchBox);
      }
   }
}
