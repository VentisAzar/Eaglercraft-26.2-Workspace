package DistantHorizons.libraries.tukaani.xz.index;

import DistantHorizons.libraries.tukaani.xz.CorruptedInputException;
import DistantHorizons.libraries.tukaani.xz.MemoryLimitException;
import DistantHorizons.libraries.tukaani.xz.SeekableInputStream;
import DistantHorizons.libraries.tukaani.xz.UnsupportedOptionsException;
import DistantHorizons.libraries.tukaani.xz.common.DecoderUtil;
import DistantHorizons.libraries.tukaani.xz.common.StreamFlags;
import java.io.EOFException;
import java.io.IOException;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;

public final class IndexDecoder extends IndexBase {
   private final StreamFlags streamFlags;
   private final long streamPadding;
   private final int memoryUsage;
   private final long[] unpadded;
   private final long[] uncompressed;
   private long largestBlockSize = 0L;
   private int recordOffset = 0;
   private long compressedOffset = 0L;
   private long uncompressedOffset = 0L;

   public IndexDecoder(SeekableInputStream in, StreamFlags streamFooterFlags, long streamPadding, int memoryLimit) throws IOException {
      super(new CorruptedInputException("XZ Index is corrupt"));
      this.streamFlags = streamFooterFlags;
      this.streamPadding = streamPadding;
      long endPos = in.position() + streamFooterFlags.backwardSize - 4L;
      CRC32 crc32 = new CRC32();
      CheckedInputStream inChecked = new CheckedInputStream(in, crc32);
      if (inChecked.read() != 0) {
         throw new CorruptedInputException("XZ Index is corrupt");
      }

      try {
         long count = DecoderUtil.decodeVLI(inChecked);
         if (count >= streamFooterFlags.backwardSize / 2L) {
            throw new CorruptedInputException("XZ Index is corrupt");
         }

         if (count > 2147483647L) {
            throw new UnsupportedOptionsException("XZ Index has over 2147483647 Records");
         }

         this.memoryUsage = 1 + (int)((16L * count + 1023L) / 1024L);
         if (memoryLimit >= 0 && this.memoryUsage > memoryLimit) {
            throw new MemoryLimitException(this.memoryUsage, memoryLimit);
         }

         this.unpadded = new long[(int)count];
         this.uncompressed = new long[(int)count];
         int record = 0;

         for (int i = (int)count; i > 0; i--) {
            long unpaddedSize = DecoderUtil.decodeVLI(inChecked);
            long uncompressedSize = DecoderUtil.decodeVLI(inChecked);
            if (in.position() > endPos) {
               throw new CorruptedInputException("XZ Index is corrupt");
            }

            this.unpadded[record] = this.blocksSum + unpaddedSize;
            this.uncompressed[record] = this.uncompressedSum + uncompressedSize;
            record++;
            super.add(unpaddedSize, uncompressedSize);
            assert record == this.recordCount;
            if (this.largestBlockSize < uncompressedSize) {
               this.largestBlockSize = uncompressedSize;
            }
         }
      } catch (EOFException e) {
         throw new CorruptedInputException("XZ Index is corrupt");
      }

      int indexPaddingSize = this.getIndexPaddingSize();
      if (in.position() + indexPaddingSize != endPos) {
         throw new CorruptedInputException("XZ Index is corrupt");
      }

      while (indexPaddingSize-- > 0) {
         if (inChecked.read() != 0) {
            throw new CorruptedInputException("XZ Index is corrupt");
         }
      }

      long value = crc32.getValue();

      for (int i = 0; i < 4; i++) {
         if ((value >>> i * 8 & 255L) != in.read()) {
            throw new CorruptedInputException("XZ Index is corrupt");
         }
      }
   }

   public void setOffsets(IndexDecoder prev) {
      this.recordOffset = prev.recordOffset + (int)prev.recordCount;
      this.compressedOffset = prev.compressedOffset + prev.getStreamSize() + prev.streamPadding;
      assert (this.compressedOffset & 3L) == 0L;
      this.uncompressedOffset = prev.uncompressedOffset + prev.uncompressedSum;
   }

   public int getMemoryUsage() {
      return this.memoryUsage;
   }

   public StreamFlags getStreamFlags() {
      return this.streamFlags;
   }

   public int getRecordCount() {
      return (int)this.recordCount;
   }

   public long getUncompressedSize() {
      return this.uncompressedSum;
   }

   public long getLargestBlockSize() {
      return this.largestBlockSize;
   }

   public boolean hasUncompressedOffset(long pos) {
      return pos >= this.uncompressedOffset && pos < this.uncompressedOffset + this.uncompressedSum;
   }

   public boolean hasRecord(int blockNumber) {
      return blockNumber >= this.recordOffset && blockNumber < this.recordOffset + this.recordCount;
   }

   public void locateBlock(BlockInfo info, long target) {
      assert target >= this.uncompressedOffset;
      target -= this.uncompressedOffset;
      assert target < this.uncompressedSum;
      int left = 0;
      int right = this.unpadded.length - 1;

      while (left < right) {
         int i = left + (right - left) / 2;
         if (this.uncompressed[i] <= target) {
            left = i + 1;
         } else {
            right = i;
         }
      }

      this.setBlockInfo(info, this.recordOffset + left);
   }

   public void setBlockInfo(BlockInfo info, int blockNumber) {
      assert blockNumber >= this.recordOffset;
      assert blockNumber - this.recordOffset < this.recordCount;
      info.index = this;
      info.blockNumber = blockNumber;
      int pos = blockNumber - this.recordOffset;
      if (pos == 0) {
         info.compressedOffset = 0L;
         info.uncompressedOffset = 0L;
      } else {
         info.compressedOffset = this.unpadded[pos - 1] + 3L & -4L;
         info.uncompressedOffset = this.uncompressed[pos - 1];
      }

      info.unpaddedSize = this.unpadded[pos] - info.compressedOffset;
      info.uncompressedSize = this.uncompressed[pos] - info.uncompressedOffset;
      info.compressedOffset = info.compressedOffset + this.compressedOffset + 12L;
      info.uncompressedOffset = info.uncompressedOffset + this.uncompressedOffset;
   }
}
