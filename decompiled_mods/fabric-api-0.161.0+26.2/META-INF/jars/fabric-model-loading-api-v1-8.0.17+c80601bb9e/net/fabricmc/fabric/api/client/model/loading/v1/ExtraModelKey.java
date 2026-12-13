package net.fabricmc.fabric.api.client.model.loading.v1;

import java.util.function.Supplier;
import org.jetbrains.annotations.Contract;

public final class ExtraModelKey<T> {
   private final Supplier<String> name;

   private ExtraModelKey(Supplier<String> debugName) {
      this.name = debugName;
   }

   @Contract("-> new")
   public static <T> ExtraModelKey<T> create() {
      return new ExtraModelKey<>(() -> "unnamed");
   }

   @Contract("_ -> new")
   public static <T> ExtraModelKey<T> create(Supplier<String> name) {
      return new ExtraModelKey<>(name);
   }

   @Override
   public String toString() {
      return "ExtraModelKey(" + this.name.get() + ")";
   }
}
