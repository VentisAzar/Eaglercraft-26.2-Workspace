package dev.isxander.controlify.gui.guide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.chat.Component;

public record PrecomputedLines(List<PrecomputedLines.PrecomputedLine> lines, int width, int height) {
   public static final PrecomputedLines EMPTY = new PrecomputedLines(List.of(), 0, 0);

   public static class Builder {
      private final List<PrecomputedLines.PrecomputedLine> lines = new ArrayList<>(5);
      private int width = 0;
      private int height = 0;

      public PrecomputedLines.Builder addLine(Component text, int width, int height, int backgroundLeft, int backgroundRight) {
         this.lines.add(new PrecomputedLines.PrecomputedLine(text, width, height, backgroundLeft, backgroundRight));
         this.width = Math.max(this.width, width);
         this.height += height;
         return this;
      }

      public PrecomputedLines build() {
         return new PrecomputedLines(Collections.unmodifiableList(this.lines), this.width, this.height);
      }
   }

   public record PrecomputedLine(Component text, int width, int height, int backgroundLeft, int backgroundRight) {
   }
}
