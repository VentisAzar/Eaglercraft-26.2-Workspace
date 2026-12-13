package dev.architectury.registry.registries.fabric;

import com.google.common.base.Suppliers;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrarBuilder;
import dev.architectury.registry.registries.RegistrarManager;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.architectury.registry.registries.options.DefaultIdRegistrarOption;
import dev.architectury.registry.registries.options.RegistrarOption;
import dev.architectury.registry.registries.options.StandardRegistrarOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Nullable;

public class RegistrarManagerImpl {
   private static final Multimap<RegistrarManagerImpl.RegistryEntryId<?>, Consumer<?>> LISTENERS = HashMultimap.create();
   private static final Set<ResourceKey<?>> LISTENED_REGISTRIES = new HashSet<>();

   private static void listen(ResourceKey<?> resourceKey, Identifier id, Consumer<?> listener) {
      if (LISTENED_REGISTRIES.add(resourceKey)) {
         Registry<?> registry = Objects.requireNonNull(
            (Registry<?>)BuiltInRegistries.REGISTRY.getValue(resourceKey.identifier()), "Registry " + resourceKey + " not found!"
         );
         RegistryEntryAddedCallback.event(registry).register((RegistryEntryAddedCallback)(rawId, entryId, object) -> {
            RegistrarManagerImpl.RegistryEntryId<?> registryEntryId = new RegistrarManagerImpl.RegistryEntryId(resourceKey, entryId);

            for (Consumer<?> consumer : LISTENERS.get(registryEntryId)) {
               ((Consumer<Object>)consumer).accept(object);
            }

            LISTENERS.removeAll(registryEntryId);
         });
      }

      LISTENERS.put(new RegistrarManagerImpl.RegistryEntryId(resourceKey, id), listener);
   }

   public static RegistrarManager.RegistryProvider _get(String modId) {
      return new RegistrarManagerImpl.RegistryProviderImpl(modId);
   }

   public static class RegistrarBuilderWrapper<T> implements RegistrarBuilder<T> {
      private final String modId;
      private final Class<T> type;
      private final Identifier registryId;
      private final List<Consumer<FabricRegistryBuilder<T, ? extends MappedRegistry<T>>>> apply = new ArrayList<>();
      @Nullable
      private Identifier defaultId;

      public RegistrarBuilderWrapper(String modId, Class<T> type, Identifier registryId) {
         this.modId = modId;
         this.type = type;
         this.registryId = registryId;
      }

      @Override
      public Registrar<T> build() {
         FabricRegistryBuilder<T, ? extends MappedRegistry<T>> builder = this.defaultId == null
            ? FabricRegistryBuilder.create(this.type, this.registryId)
            : FabricRegistryBuilder.createDefaulted(this.type, this.registryId, this.defaultId);
         this.apply.forEach(consumer -> consumer.accept(builder));
         return RegistrarManager.get(this.modId).get(builder.buildAndRegister());
      }

      @Override
      public RegistrarBuilder<T> option(RegistrarOption option) {
         if (option == StandardRegistrarOption.SYNC_TO_CLIENTS) {
            this.apply.add(builder -> builder.attribute(RegistryAttribute.SYNCED));
         } else if (option instanceof DefaultIdRegistrarOption opt) {
            this.defaultId = opt.defaultId();
         }

         return this;
      }
   }

   public static class RegistrarImpl<T> implements Registrar<T> {
      private final String modId;
      private final Registry<T> delegate;

      public RegistrarImpl(String modId, Registry<T> delegate) {
         this.modId = modId;
         this.delegate = delegate;
      }

      @Override
      public RegistrySupplier<T> delegate(final Identifier id) {
         final Supplier<T> value = Suppliers.memoize(() -> this.get(id));
         final RegistrarManagerImpl.RegistrarImpl<T> registrar = this;
         return new RegistrySupplier<T>() {
            @Nullable
            Holder<T> holder = null;

            @Nullable
            @Override
            public Holder<T> asHolder() {
               return this.holder != null ? this.holder : (this.holder = registrar.getHolder(this.getId()));
            }

            @Override
            public RegistrarManager getRegistrarManager() {
               return RegistrarManager.get(RegistrarImpl.this.modId);
            }

            @Override
            public Registrar<T> getRegistrar() {
               return registrar;
            }

            @Override
            public Identifier getRegistryId() {
               return RegistrarImpl.this.delegate.key().identifier();
            }

            @Override
            public Identifier getId() {
               return id;
            }

            @Override
            public boolean isPresent() {
               return RegistrarImpl.this.contains(id);
            }

            @Override
            public T get() {
               return value.get();
            }

            @Override
            public int hashCode() {
               return com.google.common.base.Objects.hashCode(new Object[]{this.getRegistryId(), this.getId()});
            }

            @Override
            public boolean equals(Object obj) {
               if (this == obj) {
                  return true;
               } else {
                  return !(obj instanceof RegistrySupplier<?> other)
                     ? false
                     : other.getRegistryId().equals(this.getRegistryId()) && other.getId().equals(this.getId());
               }
            }

            @Override
            public String toString() {
               return this.getRegistryId() + "@" + id.toString();
            }
         };
      }

      @Override
      public <E extends T> RegistrySupplier<E> register(Identifier id, Supplier<E> supplier) {
         Registry.register(this.delegate, id, supplier.get());
         return this.delegate(id);
      }

      @Nullable
      @Override
      public Identifier getId(T obj) {
         return this.delegate.getKey(obj);
      }

      @Override
      public int getRawId(T obj) {
         return this.delegate.getId(obj);
      }

      @Override
      public Optional<ResourceKey<T>> getKey(T obj) {
         return this.delegate.getResourceKey(obj);
      }

      @Nullable
      @Override
      public T get(Identifier id) {
         return (T)this.delegate.getValue(id);
      }

      @Override
      public T byRawId(int rawId) {
         return (T)this.delegate.byId(rawId);
      }

      @Override
      public boolean contains(Identifier id) {
         return this.delegate.keySet().contains(id);
      }

      @Override
      public boolean containsValue(T obj) {
         return this.delegate.getResourceKey(obj).isPresent();
      }

      @Override
      public Set<Identifier> getIds() {
         return this.delegate.keySet();
      }

      @Override
      public Set<Entry<ResourceKey<T>, T>> entrySet() {
         return this.delegate.entrySet();
      }

      @Override
      public ResourceKey<? extends Registry<T>> key() {
         return this.delegate.key();
      }

      @Nullable
      @Override
      public Holder<T> getHolder(ResourceKey<T> key) {
         return (Holder<T>)this.delegate.get(key).orElse(null);
      }

      @Override
      public Iterator<T> iterator() {
         return this.delegate.iterator();
      }

      @Override
      public void listen(Identifier id, Consumer<T> callback) {
         if (this.contains(id)) {
            callback.accept(this.get(id));
         } else {
            RegistrarManagerImpl.listen(this.key(), id, callback);
         }
      }

      @Override
      public Registry<T> asVanillaRegistry() {
         return this.delegate;
      }
   }

   public static class RegistryEntryId<T> {
      private final ResourceKey<T> registryKey;
      private final Identifier id;

      public RegistryEntryId(ResourceKey<T> registryKey, Identifier id) {
         this.registryKey = registryKey;
         this.id = id;
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         } else {
            return !(o instanceof RegistrarManagerImpl.RegistryEntryId<?> that)
               ? false
               : Objects.equals(this.registryKey, that.registryKey) && Objects.equals(this.id, that.id);
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.registryKey, this.id);
      }
   }

   public static class RegistryProviderImpl implements RegistrarManager.RegistryProvider {
      private final String modId;

      public RegistryProviderImpl(String modId) {
         this.modId = modId;
      }

      @Override
      public <T> Registrar<T> get(ResourceKey<Registry<T>> key) {
         return new RegistrarManagerImpl.RegistrarImpl<>(
            this.modId, Objects.requireNonNull((Registry<T>)BuiltInRegistries.REGISTRY.getValue(key.identifier()), "Registry " + key + " not found!")
         );
      }

      @Override
      public <T> Registrar<T> get(Registry<T> registry) {
         return new RegistrarManagerImpl.RegistrarImpl<>(this.modId, registry);
      }

      @Override
      public <T> void forRegistry(ResourceKey<Registry<T>> key, Consumer<Registrar<T>> consumer) {
         consumer.accept(this.get(key));
      }

      @Override
      public <T> RegistrarBuilder<T> builder(Class<T> type, Identifier registryId) {
         return new RegistrarManagerImpl.RegistrarBuilderWrapper<>(this.modId, type, registryId);
      }
   }
}
