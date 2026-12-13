package com.seibel.distanthorizons.core.api.external.methods.data;

import com.seibel.distanthorizons.api.interfaces.data.IDhApiTerrainDataCache;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.lang.ref.SoftReference;
import java.util.concurrent.locks.ReentrantLock;
import org.jetbrains.annotations.Nullable;

public class DhApiTerrainDataCache implements IDhApiTerrainDataCache {
   private final ReentrantLock modificationLock = new ReentrantLock();
   private final Long2ReferenceOpenHashMap<SoftReference<FullDataSourceV2>> posToFullDataRef = new Long2ReferenceOpenHashMap();
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();

   public void add(long pos, FullDataSourceV2 dataSource) {
      try {
         this.modificationLock.lock();
         this.posToFullDataRef.put(pos, new SoftReference<>(dataSource));
      } finally {
         this.modificationLock.unlock();
      }
   }

   @Nullable
   public FullDataSourceV2 get(long pos) {
      try {
         this.modificationLock.lock();
         SoftReference<FullDataSourceV2> ref = (SoftReference<FullDataSourceV2>)this.posToFullDataRef.get(pos);
         return ref != null ? ref.get() : null;
      } finally {
         this.modificationLock.unlock();
      }
   }

   @Override
   public void clear() {
      try {
         this.modificationLock.lock();
         LongSet keySet = this.posToFullDataRef.keySet();
         LongIterator var2 = keySet.iterator();

         while (var2.hasNext()) {
            long pos = (Long)var2.next();
            SoftReference<FullDataSourceV2> dataRef = (SoftReference<FullDataSourceV2>)this.posToFullDataRef.get(pos);
            if (dataRef != null) {
               FullDataSourceV2 dataSource = dataRef.get();
               if (dataSource != null) {
                  try {
                     dataSource.close();
                  } catch (Exception e) {
                     LOGGER.warn("Unable to close data source, error: [" + e.getMessage() + "].", e);
                  }
               }
            }
         }

         this.posToFullDataRef.clear();
      } finally {
         this.modificationLock.unlock();
      }
   }

   @Override
   public void close() {
      this.clear();
   }

   @Override
   public String toString() {
      return "Size: " + this.posToFullDataRef.size();
   }
}
