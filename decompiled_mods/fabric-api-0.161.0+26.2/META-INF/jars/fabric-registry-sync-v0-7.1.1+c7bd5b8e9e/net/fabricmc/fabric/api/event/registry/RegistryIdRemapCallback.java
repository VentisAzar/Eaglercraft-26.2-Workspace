package net.fabricmc.fabric.api.event.registry;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.impl.registry.sync.ListenableRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

@FunctionalInterface
public interface RegistryIdRemapCallback<T> {
   void onRemap(RegistryIdRemapCallback.RemapState<T> var1);

   static <T> Event<RegistryIdRemapCallback<T>> event(Registry<T> registry) {
      return ListenableRegistry.<T>get(registry).fabric_getRemapEvent();
   }

   interface RemapState<T> {
      Int2IntMap getRawIdChangeMap();

      Identifier getIdFromOld(int var1);

      Identifier getIdFromNew(int var1);
   }
}
