package com.mr_toad.lib.api.helper.registry.common;

import com.mr_toad.lib.core.ToadLib;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import org.jetbrains.annotations.NotNull;

public record ValueHolder<O>(O obj) implements Supplier<O>, Comparable<O> {
   public Holder<@NotNull O> direct() {
      return Holder.direct(this.get());
   }

   public Stream<O> stream() {
      return Stream.of(this.get());
   }

   @Override
   public O get() {
      return this.obj();
   }

   @Override
   public int compareTo(@NotNull O o) {
      if (this.get() instanceof Comparable c) {
         return c.compareTo(o);
      } else {
         ToadLib.LOGGER.error("'{}' not implements 'Comparable'!", this.get());
         return -1;
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof ValueHolder<?> other ? Objects.equals(this.get(), other.get()) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.get().hashCode();
   }

   @NotNull
   @Override
   public String toString() {
      return "VH[" + this.get() + "]";
   }
}
