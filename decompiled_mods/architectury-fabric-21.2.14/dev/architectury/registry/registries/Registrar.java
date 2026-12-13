package dev.architectury.registry.registries;

import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Nullable;

public interface Registrar<T> extends Iterable<T> {
   RegistrySupplier<T> delegate(Identifier var1);

   default <R extends T> RegistrySupplier<R> wrap(R obj) {
      Identifier id = this.getId((T)obj);
      if (id == null) {
         throw new IllegalArgumentException("Cannot wrap an object without an id: " + obj);
      } else {
         return this.delegate(id);
      }
   }

   <E extends T> RegistrySupplier<E> register(Identifier var1, Supplier<E> var2);

   @Nullable
   Identifier getId(T var1);

   int getRawId(T var1);

   Optional<ResourceKey<T>> getKey(T var1);

   @Nullable
   T get(Identifier var1);

   @Nullable
   T byRawId(int var1);

   boolean contains(Identifier var1);

   boolean containsValue(T var1);

   Set<Identifier> getIds();

   Set<Entry<ResourceKey<T>, T>> entrySet();

   ResourceKey<? extends Registry<T>> key();

   @Nullable
   Holder<T> getHolder(ResourceKey<T> var1);

   @Nullable
   default Holder<T> getHolder(Identifier id) {
      return this.getHolder(ResourceKey.create(this.key(), id));
   }

   default <R extends T> void listen(RegistrySupplier<R> supplier, Consumer<R> callback) {
      this.listen(supplier.getId(), obj -> callback.accept((R)obj));
   }

   void listen(Identifier var1, Consumer<T> var2);

   Registry<T> asVanillaRegistry();
}
