package net.fabricmc.fabric.impl.client.keymapping;

import java.util.Comparator;
import net.minecraft.client.KeyMapping.Category;

public class CategoryComparator implements Comparator<Category> {
   public static final CategoryComparator INSTANCE = new CategoryComparator();

   public int compare(Category o1, Category o2) {
      boolean o1Vanilla = o1.id().getNamespace().equals("minecraft");
      boolean o2Vanilla = o2.id().getNamespace().equals("minecraft");
      if (o1Vanilla && o2Vanilla) {
         return 0;
      }

      if (o1Vanilla) {
         return -1;
      }

      if (o2Vanilla) {
         return 1;
      }

      int c = o1.id().getNamespace().compareTo(o2.id().getNamespace());
      return c != 0 ? c : o1.id().getPath().compareTo(o2.id().getPath());
   }
}
