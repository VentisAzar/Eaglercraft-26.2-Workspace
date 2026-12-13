package com.ishland.c2me.base.common.util;

import java.util.Iterator;
import java.util.List;
import net.minecraft.core.IdMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record ListIndexedIterable<T>(List<T> delegate) implements IdMap<T> {
   public int getId(T entry) {
      return this.delegate.indexOf(entry);
   }

   @Nullable
   public T byId(int index) {
      return this.delegate.get(index);
   }

   public int size() {
      return this.delegate.size();
   }

   @NotNull
   public Iterator<T> iterator() {
      return this.delegate.iterator();
   }
}
