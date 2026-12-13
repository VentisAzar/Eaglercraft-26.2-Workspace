package net.fabricmc.fabric.impl.registry.sync.trackers;

import com.google.common.base.Joiner;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.event.registry.RegistryIdRemapCallback;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Int2ObjectMapTracker<V, OV> implements RegistryEntryAddedCallback<V>, RegistryIdRemapCallback<V> {
   private static final Logger LOGGER = LoggerFactory.getLogger(Int2ObjectMapTracker.class);
   private final String name;
   private final Int2ObjectMap<OV> mappers;
   private Map<Identifier, OV> removedMapperCache = (Map<Identifier, OV>)(new HashMap<>());

   private Int2ObjectMapTracker(String name, Int2ObjectMap<OV> mappers) {
      this.name = name;
      this.mappers = mappers;
   }

   public static <V, OV> void register(Registry<V> registry, String name, Int2ObjectMap<OV> mappers) {
      Int2ObjectMapTracker<V, OV> updater = new Int2ObjectMapTracker<>(name, mappers);
      RegistryEntryAddedCallback.event(registry).register(updater);
      RegistryIdRemapCallback.event(registry).register(updater);
   }

   @Override
   public void onEntryAdded(int rawId, Identifier id, V object) {
      if (this.removedMapperCache.containsKey(id)) {
         this.mappers.put(rawId, this.removedMapperCache.get(id));
      }
   }

   @Override
   public void onRemap(RegistryIdRemapCallback.RemapState<V> state) {
      Int2ObjectMap<OV> oldMappers = new Int2ObjectOpenHashMap(this.mappers);
      Int2IntMap remapMap = state.getRawIdChangeMap();
      List<String> errors = null;
      this.mappers.clear();
      IntIterator var5 = oldMappers.keySet().iterator();

      while (var5.hasNext()) {
         int i = (Integer)var5.next();
         int newI = remapMap.getOrDefault(i, Integer.MIN_VALUE);
         if (newI >= 0) {
            if (this.mappers.containsKey(newI)) {
               if (errors == null) {
                  errors = new ArrayList<>();
               }

               errors.add(
                  " - Map contained two equal IDs " + newI + " (" + state.getIdFromOld(i) + "/" + i + " -> " + state.getIdFromNew(newI) + "/" + newI + ")!"
               );
            } else {
               this.mappers.put(newI, oldMappers.get(i));
            }
         } else {
            LOGGER.warn(
               "[fabric-registry-sync] Int2ObjectMap "
                  + this.name
                  + " is dropping mapping for integer ID "
                  + i
                  + " ("
                  + state.getIdFromOld(i)
                  + ") - should not happen!"
            );
            this.removedMapperCache.put(state.getIdFromOld(i), (OV)oldMappers.get(i));
         }
      }

      if (errors != null) {
         throw new RuntimeException("Errors while remapping Int2ObjectMap " + this.name + " found:\n" + Joiner.on('\n').join(errors));
      }
   }
}
