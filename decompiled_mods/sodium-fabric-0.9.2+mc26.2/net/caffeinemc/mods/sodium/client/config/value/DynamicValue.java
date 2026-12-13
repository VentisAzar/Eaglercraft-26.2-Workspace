package net.caffeinemc.mods.sodium.client.config.value;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.client.config.structure.Config;
import net.minecraft.resources.Identifier;

public class DynamicValue<V> implements DependentValue<V>, ConfigState {
   private final Set<Identifier> dependencies;
   private Identifier parentOption = null;
   private final Function<ConfigState, V> provider;
   private Config state;
   private V valueCache;

   public DynamicValue(Function<ConfigState, V> provider, Identifier[] dependencies) {
      this.provider = provider;
      this.dependencies = Set.of(dependencies);
   }

   @Override
   public V get(Config state) {
      if (this.valueCache != null) {
         return this.valueCache;
      }

      this.state = state;
      this.valueCache = this.provider.apply(this);
      this.state = null;
      return this.valueCache;
   }

   @Override
   public Collection<Identifier> getDependencies() {
      return this.dependencies;
   }

   public void allowReadingParentOption(Identifier id) {
      this.parentOption = id;
   }

   public void invalidateCache() {
      this.valueCache = null;
   }

   private boolean getReadType(Identifier id) {
      if (!this.dependencies.contains(id)) {
         if (id.equals(this.parentOption)) {
            return true;
         } else {
            throw new IllegalStateException("Attempted to read option value that is not a declared dependency");
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean readBooleanOption(Identifier id) {
      boolean readType = this.getReadType(id);
      return this.state.readBooleanOption(id, readType);
   }

   @Override
   public int readIntOption(Identifier id) {
      boolean readType = this.getReadType(id);
      return this.state.readIntOption(id, readType);
   }

   @Override
   public <E extends Enum<E>> E readEnumOption(Identifier id, Class<E> enumClass) {
      boolean readType = this.getReadType(id);
      return this.state.readEnumOption(id, enumClass, readType);
   }
}
