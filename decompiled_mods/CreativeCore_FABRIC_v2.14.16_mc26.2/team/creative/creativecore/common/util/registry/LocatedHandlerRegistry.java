package team.creative.creativecore.common.util.registry;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.resources.Identifier;
import team.creative.creativecore.common.util.type.itr.FunctionIterator;

public class LocatedHandlerRegistry<T> implements ICreativeRegistry<T> {
   private final HashMap<Identifier, T> handlers = new LinkedHashMap<>();
   private final HashMap<T, Identifier> handlersInv = new LinkedHashMap<>();
   private T defaultHandler;
   private boolean allowOverwrite = false;

   public LocatedHandlerRegistry(T handler) {
      this.defaultHandler = handler;
   }

   public LocatedHandlerRegistry<T> allowOverwrite() {
      this.allowOverwrite = true;
      return this;
   }

   public T getDefault() {
      return this.defaultHandler;
   }

   public void register(Identifier id, T handler) {
      if (!this.allowOverwrite && this.handlers.containsKey(id)) {
         throw new IllegalArgumentException("'" + id + "' already exists");
      }

      this.handlers.put(id, handler);
      this.handlersInv.put(handler, id);
   }

   public void registerDefault(Identifier id, T handler) {
      this.defaultHandler = handler;
      this.register(id, handler);
   }

   public Identifier getLocation(T type) {
      return this.handlersInv.get(type);
   }

   public T get(Identifier id) {
      return this.handlers.getOrDefault(id, this.defaultHandler);
   }

   public T getOrThrow(Identifier id) {
      T handler = this.handlers.get(id);
      if (handler == null) {
         throw new IllegalArgumentException("'" + id + "' does not exist");
      } else {
         return handler;
      }
   }

   public boolean contains(Identifier id) {
      return this.handlers.containsKey(id);
   }

   public Collection<Identifier> keys() {
      return this.handlers.keySet();
   }

   public Set<Entry<Identifier, T>> entrySet() {
      return this.handlers.entrySet();
   }

   public Collection<T> values() {
      return this.handlers.values();
   }

   @Override
   public T get(String id) {
      return this.get(Identifier.parse(id));
   }

   @Override
   public String name(T value) {
      return this.getLocation(value).toString();
   }

   @Override
   public Iterable<String> names() {
      return new FunctionIterator<>(this.keys(), x -> x.toString());
   }
}
