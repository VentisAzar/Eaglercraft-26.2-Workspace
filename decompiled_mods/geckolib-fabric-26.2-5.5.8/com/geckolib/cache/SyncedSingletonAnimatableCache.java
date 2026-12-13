package com.geckolib.cache;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.SingletonGeoAnimatable;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public final class SyncedSingletonAnimatableCache {
   private static final IdentityHashMap<SingletonGeoAnimatable, String> ANIMATABLE_IDENTITIES = new IdentityHashMap<>();
   private static final Map<String, GeoAnimatable> SYNCED_ANIMATABLES = new Object2ObjectOpenHashMap();

   @Internal
   public static void registerSyncedAnimatable(SingletonGeoAnimatable animatable) {
      synchronized (SYNCED_ANIMATABLES) {
         GeoAnimatable existing = SYNCED_ANIMATABLES.put(getOrCreateId(animatable), animatable);
         if (existing == null) {
            GeckoLibConstants.LOGGER.debug("Registered SyncedAnimatable for {}", animatable.getClass());
         }
      }
   }

   @Internal
   public static @Nullable GeoAnimatable getSyncedAnimatable(String syncedAnimatableId) {
      synchronized (SYNCED_ANIMATABLES) {
         GeoAnimatable animatable = SYNCED_ANIMATABLES.get(syncedAnimatableId);
         if (animatable == null) {
            GeckoLibConstants.LOGGER.error("Attempting to retrieve unregistered synced animatable! ({})", syncedAnimatableId);
         }

         return animatable;
      }
   }

   public static String getOrCreateId(SingletonGeoAnimatable animatable) {
      synchronized (SYNCED_ANIMATABLES) {
         return ANIMATABLE_IDENTITIES.computeIfAbsent(animatable, var1 -> {
            String baseId = animatable.getClass().getName();
            int i = 0;

            while (SYNCED_ANIMATABLES.containsKey(baseId + i)) {
               i++;
            }

            return baseId + i;
         });
      }
   }
}
