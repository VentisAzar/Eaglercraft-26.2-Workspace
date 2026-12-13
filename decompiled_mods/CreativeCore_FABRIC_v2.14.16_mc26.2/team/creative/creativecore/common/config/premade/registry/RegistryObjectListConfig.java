package team.creative.creativecore.common.config.premade.registry;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import team.creative.creativecore.common.util.type.itr.FunctionIterator;

public class RegistryObjectListConfig<T> implements Iterable<T> {
   public final Registry<T> registry;
   private final List<RegistryObjectListConfig<T>.RegistryHolder> content = new ArrayList<>();

   public RegistryObjectListConfig(Registry<T> registry) {
      this.registry = registry;
   }

   public void add(Identifier identifier) {
      if (!this.contains(identifier)) {
         this.content.add(new RegistryObjectListConfig.RegistryHolder(identifier));
      }
   }

   @Override
   public Iterator<T> iterator() {
      return new FunctionIterator<>(this.content, x -> (T)x.get());
   }

   public Iterable<Identifier> identifiers() {
      return new FunctionIterator<>(this.content, x -> x.identifier);
   }

   public boolean contains(Identifier location) {
      for (int i = 0; i < this.content.size(); i++) {
         if (this.content.get(i).identifier.equals(location)) {
            return true;
         }
      }

      return false;
   }

   public Identifier getLocation(int index) {
      return this.content.get(index).identifier;
   }

   public int size() {
      return this.content.size();
   }

   public class RegistryHolder {
      public final Identifier identifier;
      private T cache;

      public RegistryHolder(Identifier identifier) {
         this.identifier = identifier;
      }

      @Override
      public int hashCode() {
         return this.identifier.hashCode();
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof RegistryObjectListConfig.RegistryHolder h ? h.identifier.equals(this.identifier) : super.equals(obj);
      }

      public T get() {
         if (this.cache == null) {
            this.cache = (T)RegistryObjectListConfig.this.registry.getValue(this.identifier);
         }

         return this.cache;
      }
   }
}
