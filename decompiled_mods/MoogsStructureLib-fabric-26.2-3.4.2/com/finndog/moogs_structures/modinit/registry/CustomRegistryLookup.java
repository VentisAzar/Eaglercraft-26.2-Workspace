package com.finndog.moogs_structures.modinit.registry;

import java.util.Collection;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public interface CustomRegistryLookup<T> extends Iterable<T> {
   boolean containsKey(Identifier var1);

   boolean containsValue(T var1);

   @Nullable
   T get(Identifier var1);

   @Nullable
   Identifier getKey(T var1);

   Collection<T> getValues();

   Collection<Identifier> getKeys();
}
