package mezz.jei.gui.search;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.IntSupplier;
import mezz.jei.common.config.SearchMode;
import mezz.jei.common.gui.elements.ScalableDrawable;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;
import mezz.jei.gui.input.GuiTextFieldFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

public class SearchCompletionOverlay {
   private static final int LINE_HEIGHT = 11;
   private static final int MIN_ROW_HEIGHT = 14;
   private static final int ROW_SPACING = 2;
   private static final int SYMBOL_COLUMN_WIDTH = 20;
   private static final int PADDING = 3;
   private static final int BORDER = 1;
   private static final int MAX_OVERLAY_WIDTH = 200;
   private static final int MAX_OVERLAY_WIDTH_DYNAMIC = 320;
   private static final int DYNAMIC_CANDIDATE_BATCH_SIZE = 100;
   private static final int SCREEN_MARGIN = 4;
   private static final int SELECTED_COLOR = -12566368;
   private static final int SYMBOL_COLOR = -256;
   private static final int DYNAMIC_SYMBOL_COLOR = -8323200;
   private static final int DESCRIPTION_COLOR = -5592406;
   private static final int SCROLLBAR_WIDTH = 2;
   private static final int SCROLLBAR_TRACK_COLOR = -12566464;
   private static final int SCROLLBAR_THUMB_COLOR = -8355712;
   private final ISearchCompletionProvider completionProvider;
   private final ScalableDrawable background;
   private final IntSupplier maxVisibleRows;
   private final List<CompletionCandidate> filteredCandidates = new ArrayList<>();
   private final Map<PrefixInfo<IListElementInfo<?>, IListElement<?>>, List<String>> dynamicStrings = new IdentityHashMap<>();
   private boolean visible = false;
   private int selectedIndex = 0;
   private int scrollOffset = 0;
   private @Nullable String lastText;
   private int lastCursorPos = -1;
   private long lastCompletionRevision = Long.MIN_VALUE;
   private int lastPrefixModesHash;
   private int dynamicCandidateLimit = 100;
   private boolean dynamicCandidatesTruncated;
   private @Nullable String candidateLimitText;
   private int candidateLimitCursorPos = -1;
   private long candidateLimitCompletionRevision = Long.MIN_VALUE;
   private int candidateLimitPrefixModesHash;
   private @Nullable String dismissedText;
   private int dismissedCursorPos = -1;
   private int lastMouseX = Integer.MIN_VALUE;
   private int lastMouseY = Integer.MIN_VALUE;
   private @Nullable ImmutableRect2i overlayArea;
   private @Nullable ImmutableRect2i searchFieldArea;
   private final List<SearchCompletionOverlay.RowLayout> rowLayouts = new ArrayList<>();

   public SearchCompletionOverlay(ISearchCompletionProvider completionProvider, ScalableDrawable background, IntSupplier maxVisibleRows) {
      this.completionProvider = completionProvider;
      this.background = background;
      this.maxVisibleRows = maxVisibleRows;
   }

   public void update(String text, int cursorPos) {
      this.update(text, cursorPos, false);
   }

   private void update(String text, int cursorPos, boolean force) {
      if (text.equals(this.dismissedText) && cursorPos == this.dismissedCursorPos) {
         this.hide();
      } else {
         this.dismissedText = null;
         this.dismissedCursorPos = -1;
         if (text.isBlank() && !text.isEmpty()) {
            this.filteredCandidates.clear();
            this.hide();
            this.lastText = null;
            this.lastCursorPos = -1;
         } else {
            Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfos = this.completionProvider.getAllPrefixInfos();
            long completionRevision = this.completionProvider.getCompletionRevision();
            int prefixModesHash = getPrefixModesHash(prefixInfos);
            if (!text.equals(this.candidateLimitText)
               || cursorPos != this.candidateLimitCursorPos
               || completionRevision != this.candidateLimitCompletionRevision
               || prefixModesHash != this.candidateLimitPrefixModesHash) {
               this.dynamicCandidateLimit = 100;
               this.candidateLimitText = text;
               this.candidateLimitCursorPos = cursorPos;
               this.candidateLimitCompletionRevision = completionRevision;
               this.candidateLimitPrefixModesHash = prefixModesHash;
            }

            if (force
               || !text.equals(this.lastText)
               || cursorPos != this.lastCursorPos
               || completionRevision != this.lastCompletionRevision
               || prefixModesHash != this.lastPrefixModesHash) {
               if (completionRevision != this.lastCompletionRevision) {
                  this.dynamicStrings.clear();
               }

               this.lastText = text;
               this.lastCursorPos = cursorPos;
               this.lastCompletionRevision = completionRevision;
               this.lastPrefixModesHash = prefixModesHash;
               List<Token> tokens = SearchTokenizer.tokenize(text);
               String currentToken = extractCurrentToken(tokens, text, cursorPos);
               boolean hasPredicateBefore = hasPredicateBefore(tokens, cursorPos);
               this.filteredCandidates.clear();
               this.dynamicCandidatesTruncated = false;
               if (text.isEmpty()) {
                  this.addPrefixCandidates(prefixInfos, currentToken);
                  this.selectedIndex = 0;
               } else if (!currentToken.isEmpty()) {
                  PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo = this.findPrefixInfo(prefixInfos, currentToken.charAt(0));
                  if (prefixInfo == null || prefixInfo.getMode() == SearchMode.DISABLED) {
                     this.addStaticCandidates(prefixInfos, currentToken, hasPredicateBefore);
                     this.addNoPrefixDynamicCandidates(prefixInfos, currentToken);
                  } else if (prefixInfo.supportsDynamicCompletion()) {
                     this.addDynamicCandidates(prefixInfo, currentToken);
                  } else {
                     this.addStaticCandidates(prefixInfos, currentToken, hasPredicateBefore);
                  }
               } else {
                  this.addStaticCandidates(prefixInfos, currentToken, hasPredicateBefore);
               }

               if (this.filteredCandidates.isEmpty()) {
                  this.hide();
               } else {
                  this.visible = true;
                  if (this.selectedIndex >= this.filteredCandidates.size()) {
                     this.selectedIndex = 0;
                  }
               }
            }
         }
      }
   }

   private static int getPrefixModesHash(Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfos) {
      int hash = 1;

      for (PrefixInfo<IListElementInfo<?>, IListElement<?>> info : prefixInfos) {
         hash = 31 * hash + info.getPrefix();
         hash = 31 * hash + info.getMode().hashCode();
      }

      return hash;
   }

   private @Nullable PrefixInfo<IListElementInfo<?>, IListElement<?>> findPrefixInfo(
      Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfos, char prefix
   ) {
      for (PrefixInfo<IListElementInfo<?>, IListElement<?>> info : prefixInfos) {
         if (info.getPrefix() == prefix) {
            return info;
         }
      }

      return null;
   }

   private void addStaticCandidates(Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfos, String currentToken, boolean hasPredicateBefore) {
      this.addPrefixCandidates(prefixInfos, currentToken);
      this.addNotOperatorIfMatches(currentToken);
      if (hasPredicateBefore && currentToken.isEmpty()) {
         this.filteredCandidates
            .add(new CompletionCandidate("|", "|", Component.translatable("jei.search.completion.operator.or"), CandidateCategory.OPERATOR));
      }
   }

   private void addPrefixCandidates(Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfos, String currentToken) {
      for (PrefixInfo<IListElementInfo<?>, IListElement<?>> info : prefixInfos) {
         if (info.getMode() != SearchMode.DISABLED) {
            char prefix = info.getPrefix();
            if (prefix != 0) {
               String prefixStr = String.valueOf(prefix);
               if (prefixStr.startsWith(currentToken)) {
                  this.filteredCandidates.add(new CompletionCandidate(prefixStr, prefixStr, info.getDescription(), CandidateCategory.PREFIX));
               }
            }
         }
      }
   }

   private void addNotOperatorIfMatches(String currentToken) {
      String symbol = "-";
      if (symbol.startsWith(currentToken)) {
         this.filteredCandidates
            .add(new CompletionCandidate(symbol, symbol, Component.translatable("jei.search.completion.operator.not"), CandidateCategory.OPERATOR));
      }
   }

   private void addDynamicCandidates(PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo, String currentToken) {
      String query = stripMatchingQuotes(currentToken.substring(1));
      String queryLower = query.toLowerCase(Locale.ENGLISH);
      String prefixStr = String.valueOf(prefixInfo.getPrefix());
      boolean quoteWrapper = currentToken.length() > 1 && currentToken.charAt(1) == '"';
      int count = 0;

      for (String s : this.getDynamicStrings(prefixInfo)) {
         if (s.toLowerCase(Locale.ENGLISH).startsWith(queryLower)) {
            String insertion;
            if (quoteWrapper) {
               insertion = prefixStr + "\"" + s + "\"";
            } else {
               insertion = prefixStr + s;
            }

            if (!insertion.equals(currentToken)) {
               if (count >= this.dynamicCandidateLimit) {
                  this.dynamicCandidatesTruncated = true;
                  break;
               }

               this.filteredCandidates.add(new CompletionCandidate(insertion, s, prefixInfo.getDescription(), CandidateCategory.DYNAMIC));
               count++;
            }
         }
      }
   }

   private void addNoPrefixDynamicCandidates(Collection<PrefixInfo<IListElementInfo<?>, IListElement<?>>> prefixInfos, String currentToken) {
      String query = stripMatchingQuotes(currentToken);
      String queryLower = query.toLowerCase(Locale.ENGLISH);
      boolean quoteWrapper = currentToken.startsWith("\"");
      Map<String, CompletionCandidate> uniqueCandidates = new LinkedHashMap<>();

      label40:
      for (PrefixInfo<IListElementInfo<?>, IListElement<?>> info : prefixInfos) {
         if (info.getMode() == SearchMode.ENABLED && info.supportsDynamicCompletion()) {
            for (String s : this.getDynamicStrings(info)) {
               if (s.toLowerCase(Locale.ENGLISH).startsWith(queryLower) && !uniqueCandidates.containsKey(s)) {
                  if (uniqueCandidates.size() >= this.dynamicCandidateLimit) {
                     this.dynamicCandidatesTruncated = true;
                     break label40;
                  }

                  String insertion;
                  if (quoteWrapper) {
                     insertion = "\"" + s + "\"";
                  } else {
                     insertion = s;
                  }

                  uniqueCandidates.put(s, new CompletionCandidate(insertion, s, info.getDescription(), CandidateCategory.DYNAMIC));
               }
            }
         }
      }

      this.filteredCandidates.addAll(uniqueCandidates.values());
   }

   private List<String> getDynamicStrings(PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo) {
      return this.dynamicStrings.computeIfAbsent(prefixInfo, info -> {
         Set<String> uniqueStrings = new TreeSet<>();

         for (IListElementInfo<?> elementInfo : this.completionProvider.getAllElementInfos()) {
            uniqueStrings.addAll(info.getStrings(elementInfo));
         }

         return List.copyOf(uniqueStrings);
      });
   }

   private static int findTokenBoundary(List<Token> tokens, int cursorPos, boolean start) {
      for (Token token : tokens) {
         if (cursorPos >= token.start() && cursorPos <= token.end()) {
            if (start) {
               return token.start();
            }

            return token.end();
         }
      }

      return cursorPos;
   }

   private static String extractCurrentToken(List<Token> tokens, String text, int cursorPos) {
      if (cursorPos <= 0) {
         return "";
      }

      int start = findTokenBoundary(tokens, cursorPos, true);
      String token = text.substring(start, cursorPos);
      if (token.startsWith("-") && token.length() > 1) {
         token = token.substring(1);
      }

      return token;
   }

   private static boolean hasPredicateBefore(List<Token> tokens, int cursorPos) {
      boolean foundPredicate = false;

      for (Token token : tokens) {
         if (cursorPos >= token.start() && cursorPos < token.end()) {
            return foundPredicate;
         }

         if (!token.operator()) {
            foundPredicate = true;
         }
      }

      return foundPredicate;
   }

   private static String stripMatchingQuotes(String s) {
      if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
         return s.substring(1, s.length() - 1);
      } else {
         return s.startsWith("\"") ? s.substring(1) : s;
      }
   }

   public boolean isVisible() {
      return this.visible;
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.visible && this.overlayArea != null && this.overlayArea.contains(mouseX, mouseY);
   }

   public void close() {
      this.hide();
      this.lastText = null;
      this.dismissedText = null;
      this.dismissedCursorPos = -1;
   }

   public void dismiss(String text, int cursorPos) {
      this.hide();
      this.dismissedText = text;
      this.dismissedCursorPos = cursorPos;
   }

   public void moveSelection(int delta) {
      if (!this.filteredCandidates.isEmpty()) {
         if (delta > 0) {
            this.loadMoreCandidatesIfNeeded(this.selectedIndex + delta);
         }

         int count = this.filteredCandidates.size();
         this.selectedIndex = Math.floorMod(this.selectedIndex + delta, count);
      }
   }

   public void scroll(int delta) {
      if (delta != 0 && !this.rowLayouts.isEmpty()) {
         int visibleRowCount = this.rowLayouts.size();
         if (delta > 0) {
            int requestedLastVisibleIndex = this.scrollOffset + delta + visibleRowCount - 1;
            this.loadMoreCandidatesIfNeeded(requestedLastVisibleIndex);
         }

         int maxScroll = Math.max(0, this.filteredCandidates.size() - visibleRowCount);
         int newScrollOffset = Math.clamp(this.scrollOffset + delta, 0, maxScroll);
         int selectedRow = Math.clamp(this.selectedIndex - this.scrollOffset, 0, visibleRowCount - 1);
         this.scrollOffset = newScrollOffset;
         this.selectedIndex = Math.min(this.scrollOffset + selectedRow, this.filteredCandidates.size() - 1);
      }
   }

   private void loadMoreCandidatesIfNeeded(int navigatedIndex) {
      int remainingCandidates = this.filteredCandidates.size() - navigatedIndex - 1;
      if (remainingCandidates <= this.maxVisibleRows.getAsInt()) {
         this.loadMoreCandidates();
      }
   }

   private void loadMoreCandidates() {
      if (this.dynamicCandidatesTruncated && this.lastText != null && this.dynamicCandidateLimit != Integer.MAX_VALUE) {
         if (this.dynamicCandidateLimit > 2147483547) {
            this.dynamicCandidateLimit = Integer.MAX_VALUE;
         } else {
            this.dynamicCandidateLimit += 100;
         }

         String text = this.lastText;
         int cursorPos = this.lastCursorPos;
         this.update(text, cursorPos, true);
      }
   }

   public void accept(GuiTextFieldFilter searchField) {
      if (!this.filteredCandidates.isEmpty() && this.selectedIndex >= 0 && this.selectedIndex < this.filteredCandidates.size()) {
         CompletionCandidate candidate = this.filteredCandidates.get(this.selectedIndex);
         String text = searchField.getValue();
         int cursorPos = searchField.getCursorPosition();
         List<Token> tokens = SearchTokenizer.tokenize(text);
         int tokenStart;
         int tokenEnd;
         if (candidate.category() == CandidateCategory.OPERATOR) {
            tokenStart = cursorPos;
            tokenEnd = cursorPos;
         } else {
            tokenStart = findTokenBoundary(tokens, cursorPos, true);
            tokenEnd = findTokenBoundary(tokens, cursorPos, false);
         }

         String insertion = candidate.insertion();
         if (candidate.category() != CandidateCategory.OPERATOR && tokenStart < text.length() && text.charAt(tokenStart) == '-') {
            insertion = "-" + insertion;
         }

         String newText = text.substring(0, tokenStart) + insertion + text.substring(tokenEnd);
         int newCursorPos = tokenStart + insertion.length();
         searchField.setValue(newText);
         searchField.setCursorPosition(newCursorPos);
         if (candidate.category() != CandidateCategory.DYNAMIC && candidate.category() != CandidateCategory.OPERATOR) {
            this.update(newText, newCursorPos);
         } else {
            this.dismiss(newText, newCursorPos);
         }
      }
   }

   public boolean handleMouseClicked(double mouseX, double mouseY, GuiTextFieldFilter searchField) {
      if (this.visible && this.overlayArea != null) {
         if (!this.overlayArea.contains(mouseX, mouseY)) {
            return false;
         }

         int overlayY = this.overlayArea.getY();

         for (int i = 0; i < this.rowLayouts.size(); i++) {
            SearchCompletionOverlay.RowLayout row = this.rowLayouts.get(i);
            int rowY = overlayY + 1 + row.y();
            if (mouseY >= rowY && mouseY < rowY + row.height()) {
               this.selectedIndex = this.scrollOffset + i;
               this.accept(searchField);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public void updateBounds(ImmutableRect2i searchFieldArea) {
      this.searchFieldArea = searchFieldArea;
   }

   private int calculateRowLayouts(int visibleRowCount, int descAreaWidth, Font font) {
      this.rowLayouts.clear();
      int totalHeight = 0;

      for (int i = 0; i < visibleRowCount; i++) {
         int candidateIndex = this.scrollOffset + i;
         if (candidateIndex >= this.filteredCandidates.size()) {
            break;
         }

         CompletionCandidate candidate = this.filteredCandidates.get(candidateIndex);
         int rowHeight = 14;
         if (candidate.category() != CandidateCategory.DYNAMIC) {
            Component description = candidate.description();
            List<FormattedText> wrappedLines = wrapDescription(font, description, descAreaWidth);
            rowHeight = Math.max(14, wrappedLines.size() * 11 + 2);
            this.rowLayouts.add(new SearchCompletionOverlay.RowLayout(totalHeight, rowHeight, wrappedLines));
         } else {
            this.rowLayouts.add(new SearchCompletionOverlay.RowLayout(totalHeight, rowHeight, List.of()));
         }

         totalHeight += rowHeight;
      }

      return totalHeight;
   }

   private static List<FormattedText> wrapDescription(Font font, Component description, int maxWidth) {
      return maxWidth <= 0 ? List.of(description) : font.getSplitter().splitLines(description, maxWidth, Style.EMPTY);
   }

   private int calculateOverlayWidth(Font font, int screenWidth) {
      int fieldWidth;
      if (this.searchFieldArea != null) {
         fieldWidth = this.searchFieldArea.getWidth();
      } else {
         fieldWidth = 120;
      }

      boolean hasDynamic = this.filteredCandidates.stream().anyMatch(c -> c.category() == CandidateCategory.DYNAMIC);
      int availableScreenWidth = Math.max(0, screenWidth - 8);
      int maxWidth;
      if (hasDynamic) {
         maxWidth = Math.min(320, availableScreenWidth);
      } else {
         maxWidth = Math.min(200, availableScreenWidth);
      }

      int minContentWidth = fieldWidth;

      for (CompletionCandidate candidate : this.filteredCandidates) {
         int symbolW = font.width(candidate.displayName());
         int descW = 0;
         if (candidate.category() != CandidateCategory.DYNAMIC) {
            descW = font.width(candidate.description());
         }

         int rowWidth = 9 + Math.max(symbolW, 20) + descW;
         if (rowWidth > minContentWidth) {
            minContentWidth = rowWidth;
         }
      }

      return Math.min(minContentWidth, maxWidth);
   }

   public void updateLayout(int mouseX, int mouseY) {
      if (this.visible && this.searchFieldArea != null && !this.filteredCandidates.isEmpty()) {
         Minecraft minecraft = Minecraft.getInstance();
         Font font = minecraft.font;
         int screenWidth = minecraft.getWindow().getGuiScaledWidth();
         int screenHeight = minecraft.getWindow().getGuiScaledHeight();
         int overlayWidth = this.calculateOverlayWidth(font, screenWidth);
         int descAreaWidth = overlayWidth - 9 - 20;
         int availableHeightAbove = this.searchFieldArea.getY() - 4;
         int availableHeightBelow = screenHeight - (this.searchFieldArea.getY() + this.searchFieldArea.getHeight()) - 4;
         int maxAvailableHeight = Math.max(availableHeightAbove, availableHeightBelow);
         int maxRowsByHeight = (maxAvailableHeight - 2) / 14;
         int visibleRowCount = Math.min(Math.min(this.maxVisibleRows.getAsInt(), maxRowsByHeight), this.filteredCandidates.size());
         if (visibleRowCount <= 0) {
            this.overlayArea = null;
            this.rowLayouts.clear();
         } else {
            int maxScroll = Math.max(0, this.filteredCandidates.size() - visibleRowCount);
            if (this.scrollOffset > maxScroll) {
               this.scrollOffset = maxScroll;
            }

            if (this.selectedIndex < this.scrollOffset) {
               this.scrollOffset = this.selectedIndex;
            } else if (this.selectedIndex >= this.scrollOffset + visibleRowCount) {
               this.scrollOffset = this.selectedIndex - visibleRowCount + 1;
            }

            int totalHeight = this.calculateRowLayouts(visibleRowCount, descAreaWidth, font);
            int overlayHeight = totalHeight + 2;
            int x = this.searchFieldArea.getX();
            if (x + overlayWidth > screenWidth - 4) {
               x = screenWidth - overlayWidth - 4;
            }

            if (x < 4) {
               x = 4;
            }

            int y = this.searchFieldArea.getY() - overlayHeight;
            if (y < 0) {
               y = this.searchFieldArea.getY() + this.searchFieldArea.getHeight();
               if (y + overlayHeight > screenHeight - 4) {
                  int availableBelow = screenHeight - 4 - y - 2;
                  int fitRows = availableBelow / 14;
                  if (fitRows <= 0) {
                     this.overlayArea = null;
                     this.rowLayouts.clear();
                     return;
                  }

                  visibleRowCount = Math.min(fitRows, visibleRowCount);
                  totalHeight = this.calculateRowLayouts(visibleRowCount, descAreaWidth, font);
                  overlayHeight = totalHeight + 2;
               }
            }

            this.overlayArea = new ImmutableRect2i(x, y, overlayWidth, overlayHeight);
            boolean mouseMoved = mouseX != this.lastMouseX || mouseY != this.lastMouseY;
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
            if (mouseMoved && this.overlayArea.contains(mouseX, mouseY)) {
               for (int i = 0; i < this.rowLayouts.size(); i++) {
                  SearchCompletionOverlay.RowLayout row = this.rowLayouts.get(i);
                  int rowY = y + 1 + row.y();
                  if (mouseY >= rowY && mouseY < rowY + row.height()) {
                     this.selectedIndex = this.scrollOffset + i;
                     break;
                  }
               }
            }
         }
      } else {
         this.overlayArea = null;
         this.rowLayouts.clear();
      }
   }

   private void hide() {
      this.visible = false;
      this.lastMouseX = Integer.MIN_VALUE;
      this.lastMouseY = Integer.MIN_VALUE;
   }

   public void draw(GuiGraphicsExtractor guiGraphics) {
      if (this.visible && this.overlayArea != null && !this.filteredCandidates.isEmpty()) {
         Minecraft minecraft = Minecraft.getInstance();
         Font font = minecraft.font;
         int x = this.overlayArea.getX();
         int y = this.overlayArea.getY();
         int overlayWidth = this.overlayArea.getWidth();
         int overlayHeight = this.overlayArea.getHeight();
         int visibleRowCount = this.rowLayouts.size();
         this.background.draw(guiGraphics, this.overlayArea);

         for (int i = 0; i < this.rowLayouts.size(); i++) {
            int candidateIndex = this.scrollOffset + i;
            if (candidateIndex >= this.filteredCandidates.size()) {
               break;
            }

            CompletionCandidate candidate = this.filteredCandidates.get(candidateIndex);
            SearchCompletionOverlay.RowLayout row = this.rowLayouts.get(i);
            int rowY = y + 1 + row.y();
            boolean selected = candidateIndex == this.selectedIndex;
            if (selected) {
               guiGraphics.fill(x + 1, rowY, x + overlayWidth - 1, rowY + row.height(), -12566368);
            }

            String symbol = candidate.displayName();
            int symbolY = rowY + (row.height() - 11) / 2 + 1;
            int symbolColor;
            if (candidate.category() == CandidateCategory.DYNAMIC) {
               symbolColor = -8323200;
            } else {
               symbolColor = -256;
            }

            int maxSymbolWidth = overlayWidth - 6;
            String truncatedSymbol = font.plainSubstrByWidth(symbol, maxSymbolWidth);
            guiGraphics.text(font, truncatedSymbol, x + 3, symbolY, symbolColor, true);
            if (candidate.category() != CandidateCategory.DYNAMIC && !row.wrappedLines().isEmpty()) {
               int rightEdge = x + overlayWidth - 3;
               Language language = Language.getInstance();
               int descY = rowY + (row.height() - row.wrappedLines().size() * 11) / 2 + 1;

               for (FormattedText line : row.wrappedLines()) {
                  FormattedCharSequence charSequence = language.getVisualOrder(line);
                  int lineWidth = font.width(charSequence);
                  int descX = rightEdge - lineWidth;
                  guiGraphics.text(font, charSequence, descX, descY, -5592406, true);
                  descY += 11;
               }
            }
         }

         if (this.filteredCandidates.size() > visibleRowCount) {
            int scrollbarX = x + overlayWidth - 1 - 2;
            int scrollbarY = y + 1;
            int scrollbarH = overlayHeight - 2;
            guiGraphics.fill(scrollbarX, scrollbarY, scrollbarX + 2, scrollbarY + scrollbarH, -12566464);
            double ratio = (double)this.scrollOffset / (this.filteredCandidates.size() - visibleRowCount);
            int thumbH = Math.max(14, (int)((double)scrollbarH * visibleRowCount / this.filteredCandidates.size()));
            int thumbY = scrollbarY + (int)((scrollbarH - thumbH) * ratio);
            guiGraphics.fill(scrollbarX, thumbY, scrollbarX + 2, thumbY + thumbH, -8355712);
         }
      }
   }

   private record RowLayout(int y, int height, List<FormattedText> wrappedLines) {
   }
}
