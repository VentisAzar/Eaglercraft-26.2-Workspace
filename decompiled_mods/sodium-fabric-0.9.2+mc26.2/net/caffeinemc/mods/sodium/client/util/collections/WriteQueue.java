package net.caffeinemc.mods.sodium.client.util.collections;

import org.jspecify.annotations.NonNull;

public interface WriteQueue<E> {
   void ensureCapacity(int var1);

   void enqueue(@NonNull E var1);

   boolean isEmpty();
}
