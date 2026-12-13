package mezz.jei.gui.search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import mezz.jei.common.config.SearchMode;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

public class SearchSyntaxHighlighter {
   private static final int PREFIX_COLOR = -11141121;
   private static final int PREFIXED_CONTENT_COLOR = -11141291;
   private static final int OPERATOR_COLOR = -22016;
   private static final int DEFAULT_CONTENT_COLOR = -1;
   private static final int NO_MATCH_COLOR = -65536;
   private final BooleanSupplier filterEmpty;
   private final Supplier<String> textSupplier;
   private final ISearchCompletionProvider completionProvider;
   private String lastText = "";
   private boolean lastEmpty;
   private Set<Character> lastPrefixes = Set.of();
   private int @Nullable [] lastColors;

   public SearchSyntaxHighlighter(BooleanSupplier filterEmpty, Supplier<String> textSupplier, ISearchCompletionProvider completionProvider) {
      this.filterEmpty = filterEmpty;
      this.textSupplier = textSupplier;
      this.completionProvider = completionProvider;
   }

   public FormattedCharSequence format(String text, int offset) {
      if (text.isEmpty()) {
         return FormattedCharSequence.EMPTY;
      }

      int[] colors = this.getColors();
      if (offset >= colors.length) {
         return FormattedCharSequence.EMPTY;
      }

      List<FormattedCharSequence> parts = new ArrayList<>();
      int end = Math.min(offset + text.length(), colors.length);
      int i = offset;

      while (i < end) {
         int color = colors[i];
         int j = i + 1;

         while (j < end && colors[j] == color) {
            j++;
         }

         String segment = text.substring(i - offset, j - offset);
         parts.add(FormattedCharSequence.forward(segment, Style.EMPTY.withColor(color)));
         i = j;
      }

      return FormattedCharSequence.composite(parts);
   }

   private int[] getColors() {
      String fullText = this.textSupplier.get();
      boolean empty = this.filterEmpty.getAsBoolean();
      Set<Character> prefixes = this.getEnabledPrefixes();
      if (fullText.equals(this.lastText) && this.lastEmpty == empty && prefixes.equals(this.lastPrefixes) && this.lastColors != null) {
         return this.lastColors;
      }

      int length = fullText.length();
      int[] colors = new int[length];
      if (empty) {
         Arrays.fill(colors, -65536);
      } else {
         Arrays.fill(colors, -1);
      }

      if (!empty) {
         for (Token token : SearchTokenizer.tokenize(fullText)) {
            this.colorToken(fullText, token, colors, prefixes);
         }
      }

      this.lastText = fullText;
      this.lastEmpty = empty;
      this.lastPrefixes = prefixes;
      return this.lastColors = colors;
   }

   private void colorToken(String fullText, Token token, int[] colors, Set<Character> prefixes) {
      int start = token.start();
      int end = token.end();
      if (token.operator()) {
         fill(colors, start, end, -22016);
      } else {
         int pos = start;
         if (pos < end && fullText.charAt(pos) == '-') {
            colors[pos++] = -22016;
         }

         if (pos < end && prefixes.contains(fullText.charAt(pos))) {
            colors[pos++] = -11141121;
            int color;
            if (pos < end && fullText.charAt(pos) == '"') {
               color = -1;
            } else {
               color = -11141291;
            }

            fill(colors, pos, end, color);
         } else if (pos < end && fullText.charAt(pos) == '"') {
            fill(colors, pos, end, -1);
         } else {
            if (pos < end) {
               fill(colors, pos, end, -1);
            }
         }
      }
   }

   private static void fill(int[] colors, int start, int end, int color) {
      for (int i = start; i < end; i++) {
         colors[i] = color;
      }
   }

   private Set<Character> getEnabledPrefixes() {
      Set<Character> prefixes = new HashSet<>();

      for (PrefixInfo<IListElementInfo<?>, IListElement<?>> info : this.completionProvider.getAllPrefixInfos()) {
         if (info.getMode() != SearchMode.DISABLED) {
            char prefix = info.getPrefix();
            if (prefix != 0) {
               prefixes.add(prefix);
            }
         }
      }

      return prefixes;
   }
}
