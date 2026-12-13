package net.caffeinemc.mods.sodium.client.render.chunk.lists;

import java.util.Arrays;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteArrayIterator;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.caffeinemc.mods.sodium.client.util.iterator.ReversibleByteArrayIterator;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class ChunkRenderList {
   private final RenderRegion region;
   private final byte[] sectionsWithGeometry = new byte[256];
   private final long[] sectionsWithGeometryMap = new long[4];
   private final long[] prevSectionsWithGeometryMap = new long[4];
   private int sectionsWithGeometryCount = 0;
   private int prevSectionsWithGeometryCount = 0;
   private int lastRelativeCameraSectionX;
   private int lastRelativeCameraSectionY;
   private int lastRelativeCameraSectionZ;
   private final byte[] sectionsWithSprites = new byte[256];
   private int sectionsWithSpritesCount = 0;
   private final byte[] sectionsWithEntities = new byte[256];
   private int sectionsWithEntitiesCount = 0;
   private int size;
   private int lastVisibleFrame;
   private static final int SORTING_HISTOGRAM_SIZE = 18;

   public ChunkRenderList(RenderRegion region) {
      this.region = region;
   }

   public void reset(int frame) {
      this.prevSectionsWithGeometryCount = this.sectionsWithGeometryCount;
      Arrays.fill(this.sectionsWithGeometryMap, 0L);
      this.sectionsWithGeometryCount = 0;
      this.sectionsWithSpritesCount = 0;
      this.sectionsWithEntitiesCount = 0;
      this.size = 0;
      this.lastVisibleFrame = frame;
   }

   public void prepareForRender(SectionPos cameraPos, SortItemsProvider sortItemsProvider) {
      int relativeCameraSectionX = Mth.clamp(cameraPos.getX() - this.region.getChunkX(), -1, 8);
      int relativeCameraSectionY = Mth.clamp(cameraPos.getY() - this.region.getChunkY(), -1, 4);
      int relativeCameraSectionZ = Mth.clamp(cameraPos.getZ() - this.region.getChunkZ(), -1, 8);
      if (this.prevSectionsWithGeometryCount != this.sectionsWithGeometryCount
         || relativeCameraSectionX != this.lastRelativeCameraSectionX
         || relativeCameraSectionY != this.lastRelativeCameraSectionY
         || relativeCameraSectionZ != this.lastRelativeCameraSectionZ
         || !Arrays.equals(this.sectionsWithGeometryMap, this.prevSectionsWithGeometryMap)) {
         this.region.clearAllCachedBatches();
         this.prevSectionsWithGeometryCount = this.sectionsWithGeometryCount;
         System.arraycopy(this.sectionsWithGeometryMap, 0, this.prevSectionsWithGeometryMap, 0, this.sectionsWithGeometryMap.length);
         this.lastRelativeCameraSectionX = relativeCameraSectionX;
         this.lastRelativeCameraSectionY = relativeCameraSectionY;
         this.lastRelativeCameraSectionZ = relativeCameraSectionZ;
      }
   }

   public void add(int localSectionIndex) {
      if (this.size >= 256) {
         throw new ArrayIndexOutOfBoundsException("Render list is full");
      }

      this.size++;
      int flags = this.region.getSectionFlags(localSectionIndex);
      if ((flags >>> 0 & 1) == 1) {
         this.sectionsWithGeometryMap[localSectionIndex >> 6] = this.sectionsWithGeometryMap[localSectionIndex >> 6] | 1L << (localSectionIndex & 63);
         this.sectionsWithGeometry[this.sectionsWithGeometryCount] = (byte)localSectionIndex;
         this.sectionsWithGeometryCount++;
      }

      this.sectionsWithSprites[this.sectionsWithSpritesCount] = (byte)localSectionIndex;
      this.sectionsWithSpritesCount += flags >>> 2 & 1;
      this.sectionsWithEntities[this.sectionsWithEntitiesCount] = (byte)localSectionIndex;
      this.sectionsWithEntitiesCount += flags >>> 1 & 1;
   }

   public @Nullable ByteIterator sectionsWithGeometryIterator(boolean reverse) {
      return this.sectionsWithGeometryCount == 0 ? null : new ReversibleByteArrayIterator(this.sectionsWithGeometry, this.sectionsWithGeometryCount, reverse);
   }

   public @Nullable ByteIterator sectionsWithSpritesIterator() {
      return this.sectionsWithSpritesCount == 0 ? null : new ByteArrayIterator(this.sectionsWithSprites, this.sectionsWithSpritesCount);
   }

   public @Nullable ByteIterator sectionsWithEntitiesIterator() {
      return this.sectionsWithEntitiesCount == 0 ? null : new ByteArrayIterator(this.sectionsWithEntities, this.sectionsWithEntitiesCount);
   }

   public int getSectionsWithGeometryCount() {
      return this.sectionsWithGeometryCount;
   }

   public int getSectionsWithSpritesCount() {
      return this.sectionsWithSpritesCount;
   }

   public int getSectionsWithEntitiesCount() {
      return this.sectionsWithEntitiesCount;
   }

   public int getLastVisibleFrame() {
      return this.lastVisibleFrame;
   }

   public RenderRegion getRegion() {
      return this.region;
   }

   public int size() {
      return this.size;
   }
}
