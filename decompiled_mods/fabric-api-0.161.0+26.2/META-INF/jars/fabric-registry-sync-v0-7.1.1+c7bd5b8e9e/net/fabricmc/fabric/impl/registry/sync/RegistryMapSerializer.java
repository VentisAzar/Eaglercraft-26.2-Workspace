package net.fabricmc.fabric.impl.registry.sync;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public class RegistryMapSerializer {
   public static final int VERSION = 1;

   public static Map<Identifier, Object2IntMap<Identifier>> fromNbt(CompoundTag nbt) {
      CompoundTag mainNbt = (CompoundTag)nbt.getCompound("registries").orElseThrow();
      Map<Identifier, Object2IntMap<Identifier>> map = new LinkedHashMap<>();

      for (String registryId : mainNbt.keySet()) {
         Object2IntMap<Identifier> idMap = new Object2IntLinkedOpenHashMap();
         CompoundTag idNbt = (CompoundTag)mainNbt.getCompound(registryId).orElseThrow();

         for (String id : idNbt.keySet()) {
            idMap.put(Identifier.parse(id), idNbt.getIntOr(id, 0));
         }

         map.put(Identifier.parse(registryId), idMap);
      }

      return map;
   }

   public static CompoundTag toNbt(Map<Identifier, Object2IntMap<Identifier>> map) {
      CompoundTag mainNbt = new CompoundTag();
      map.forEach((registryId, idMap) -> {
         CompoundTag registryNbt = new CompoundTag();
         Iterator i$ = idMap.object2IntEntrySet().iterator();

         while (i$.hasNext()) {
            Entry<Identifier> idPair = (Entry<Identifier>)i$.next();
            registryNbt.putInt(((Identifier)idPair.getKey()).toString(), idPair.getIntValue());
         }

         mainNbt.put(registryId.toString(), registryNbt);
      });
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("version", 1);
      nbt.put("registries", mainNbt);
      return nbt;
   }
}
