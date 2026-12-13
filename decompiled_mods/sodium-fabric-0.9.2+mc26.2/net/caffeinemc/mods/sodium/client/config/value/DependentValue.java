package net.caffeinemc.mods.sodium.client.config.value;

import java.util.Collection;
import java.util.Set;
import net.caffeinemc.mods.sodium.client.config.structure.Config;
import net.minecraft.resources.Identifier;

public interface DependentValue<V> {
   V get(Config var1);

   default Collection<Identifier> getDependencies() {
      return Set.of();
   }
}
