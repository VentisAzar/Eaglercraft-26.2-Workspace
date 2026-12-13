package dev.isxander.controlify.gui.screen;

import java.util.ArrayList;
import java.util.List;

final class RadialMenuPages {
   static final int PAGE_SIZE = 8;

   static <T> List<List<T>> partition(List<T> items) {
      if (items.isEmpty()) {
         return List.of(List.of());
      }

      List<List<T>> pages = new ArrayList<>((items.size() + 8 - 1) / 8);

      for (int start = 0; start < items.size(); start += 8) {
         pages.add(List.copyOf(items.subList(start, Math.min(start + 8, items.size()))));
      }

      return List.copyOf(pages);
   }

   private RadialMenuPages() {
   }
}
