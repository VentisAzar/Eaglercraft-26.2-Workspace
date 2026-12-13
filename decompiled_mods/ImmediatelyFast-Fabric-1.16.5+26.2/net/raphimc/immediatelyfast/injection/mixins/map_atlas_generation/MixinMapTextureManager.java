package net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlas;
import net.raphimc.immediatelyfast.injection.interfaces.IMapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MapTextureManager.class)
public abstract class MixinMapTextureManager implements IMapTextureManager {
   @Unique
   private final Int2ObjectMap<MapAtlas> immediatelyFast$atlases = new Int2ObjectOpenHashMap();
   @Unique
   private final Int2IntMap immediatelyFast$mapIdToAtlasLocation = new Int2IntOpenHashMap();

   @Inject(method = "resetData", at = @At("RETURN"))
   private void resetAtlases(CallbackInfo ci) {
      ObjectIterator var2 = this.immediatelyFast$atlases.values().iterator();

      while (var2.hasNext()) {
         MapAtlas atlas = (MapAtlas)var2.next();
         atlas.close();
      }

      this.immediatelyFast$atlases.clear();
      this.immediatelyFast$mapIdToAtlasLocation.clear();
   }

   @Inject(method = "getOrCreateMapInstance", at = @At("HEAD"))
   private void ensureHasAtlasLocation(MapId id, MapItemSavedData data, CallbackInfoReturnable<?> cir) {
      if (ImmediatelyFast.runtimeConfig.map_atlas_generation) {
         this.immediatelyFast$mapIdToAtlasLocation.computeIfAbsent(id.id(), var1x -> {
            Iterator i$ = this.immediatelyFast$atlases.values().iterator();

            while (i$.hasNext()) {
               MapAtlas atlas = (MapAtlas)i$.next();
               int location = atlas.getNextLocation();
               if (location != -1) {
                  return location;
               }
            }

            MapAtlas atlas = new MapAtlas(this.immediatelyFast$atlases.size());
            this.immediatelyFast$atlases.put(atlas.getId(), atlas);
            return atlas.getNextLocation();
         });
      }
   }

   @Override
   public MapAtlas immediatelyFast$getAtlas(int id) {
      return (MapAtlas)this.immediatelyFast$atlases.get(id);
   }

   @Override
   public int immediatelyFast$getAtlasLocation(int mapId) {
      return this.immediatelyFast$mapIdToAtlasLocation.getOrDefault(mapId, -1);
   }

   @Override
   public Collection<MapAtlas> immediatelyFast$getAtlases() {
      return this.immediatelyFast$atlases.values();
   }
}
