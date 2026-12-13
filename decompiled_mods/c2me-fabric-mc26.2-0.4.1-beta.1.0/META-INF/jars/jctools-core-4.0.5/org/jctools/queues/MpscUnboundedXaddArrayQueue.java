package org.jctools.queues;

import org.jctools.util.PortableJvmInfo;

public class MpscUnboundedXaddArrayQueue<E> extends MpUnboundedXaddArrayQueue<MpscUnboundedXaddChunk<E>, E> {
   public MpscUnboundedXaddArrayQueue(int chunkSize, int maxPooledChunks) {
      super(chunkSize, maxPooledChunks);
   }

   public MpscUnboundedXaddArrayQueue(int chunkSize) {
      this(chunkSize, 2);
   }

   final MpscUnboundedXaddChunk<E> newChunk(long index, MpscUnboundedXaddChunk<E> prev, int chunkSize, boolean pooled) {
      return new MpscUnboundedXaddChunk<>(index, prev, chunkSize, pooled);
   }

   @Override
   public boolean offer(E e) {
      if (null == e) {
         throw new NullPointerException();
      }

      int chunkMask = this.chunkMask;
      int chunkShift = this.chunkShift;
      long pIndex = this.getAndIncrementProducerIndex();
      int piChunkOffset = (int)(pIndex & chunkMask);
      long piChunkIndex = pIndex >> chunkShift;
      MpscUnboundedXaddChunk<E> pChunk = this.lvProducerChunk();
      if (pChunk.lvIndex() != piChunkIndex) {
         pChunk = this.producerChunkForIndex(pChunk, piChunkIndex);
      }

      pChunk.soElement(piChunkOffset, e);
      return true;
   }

   private MpscUnboundedXaddChunk<E> pollNextBuffer(MpscUnboundedXaddChunk<E> cChunk, long cIndex) {
      MpscUnboundedXaddChunk<E> next = this.spinForNextIfNotEmpty(cChunk, cIndex);
      if (next == null) {
         return null;
      }

      this.moveToNextConsumerChunk(cChunk, next);
      assert next.lvIndex() == cIndex >> this.chunkShift;
      return next;
   }

   private MpscUnboundedXaddChunk<E> spinForNextIfNotEmpty(MpscUnboundedXaddChunk<E> cChunk, long cIndex) {
      MpscUnboundedXaddChunk<E> next = cChunk.lvNext();
      if (next == null) {
         if (this.lvProducerIndex() == cIndex) {
            return null;
         }

         long ccChunkIndex = cChunk.lvIndex();
         if (this.lvProducerChunkIndex() == ccChunkIndex) {
            next = this.appendNextChunks(cChunk, ccChunkIndex, 1L);
         }

         while (next == null) {
            next = cChunk.lvNext();
         }
      }

      return next;
   }

   @Override
   public E poll() {
      int chunkMask = this.chunkMask;
      long cIndex = this.lpConsumerIndex();
      int ciChunkOffset = (int)(cIndex & chunkMask);
      MpscUnboundedXaddChunk<E> cChunk = this.lvConsumerChunk();
      if (ciChunkOffset == 0 && cIndex != 0L) {
         cChunk = this.pollNextBuffer(cChunk, cIndex);
         if (cChunk == null) {
            return null;
         }
      }

      E e = cChunk.lvElement(ciChunkOffset);
      if (e == null) {
         if (this.lvProducerIndex() == cIndex) {
            return null;
         }

         e = cChunk.spinForElement(ciChunkOffset, false);
      }

      cChunk.soElement(ciChunkOffset, null);
      this.soConsumerIndex(cIndex + 1L);
      return e;
   }

   @Override
   public E peek() {
      int chunkMask = this.chunkMask;
      long cIndex = this.lpConsumerIndex();
      int ciChunkOffset = (int)(cIndex & chunkMask);
      MpscUnboundedXaddChunk<E> cChunk = this.lpConsumerChunk();
      if (ciChunkOffset == 0 && cIndex != 0L) {
         cChunk = this.spinForNextIfNotEmpty(cChunk, cIndex);
         if (cChunk == null) {
            return null;
         }
      }

      E e = cChunk.lvElement(ciChunkOffset);
      if (e == null) {
         if (this.lvProducerIndex() == cIndex) {
            return null;
         }

         e = cChunk.spinForElement(ciChunkOffset, false);
      }

      return e;
   }

   @Override
   public E relaxedPoll() {
      int chunkMask = this.chunkMask;
      long cIndex = this.lpConsumerIndex();
      int ciChunkOffset = (int)(cIndex & chunkMask);
      MpscUnboundedXaddChunk<E> cChunk = this.lpConsumerChunk();
      E e;
      if (ciChunkOffset == 0 && cIndex != 0L) {
         MpscUnboundedXaddChunk<E> next = cChunk.lvNext();
         if (next == null) {
            return null;
         }

         e = next.lvElement(0);
         if (e == null) {
            return null;
         }

         this.moveToNextConsumerChunk(cChunk, next);
         cChunk = next;
      } else {
         e = cChunk.lvElement(ciChunkOffset);
         if (e == null) {
            return null;
         }
      }

      cChunk.soElement(ciChunkOffset, null);
      this.soConsumerIndex(cIndex + 1L);
      return e;
   }

   @Override
   public E relaxedPeek() {
      int chunkMask = this.chunkMask;
      long cIndex = this.lpConsumerIndex();
      int cChunkOffset = (int)(cIndex & chunkMask);
      MpscUnboundedXaddChunk<E> cChunk = this.lpConsumerChunk();
      if (cChunkOffset == 0 && cIndex != 0L) {
         cChunk = cChunk.lvNext();
         if (cChunk == null) {
            return null;
         }
      }

      return cChunk.lvElement(cChunkOffset);
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      long result = 0L;
      int capacity = this.chunkMask + 1;
      int offerBatch = Math.min(PortableJvmInfo.RECOMENDED_OFFER_BATCH, capacity);

      do {
         int filled = this.fill(s, offerBatch);
         if (filled == 0) {
            return (int)result;
         }

         result += filled;
      } while (result <= capacity);

      return (int)result;
   }

   @Override
   public int drain(MessagePassingQueue.Consumer<E> c, int limit) {
      if (null == c) {
         throw new IllegalArgumentException("c is null");
      }

      if (limit < 0) {
         throw new IllegalArgumentException("limit is negative: " + limit);
      }

      if (limit == 0) {
         return 0;
      }

      int chunkMask = this.chunkMask;
      long cIndex = this.lpConsumerIndex();
      MpscUnboundedXaddChunk<E> cChunk = this.lpConsumerChunk();

      for (int i = 0; i < limit; i++) {
         int consumerOffset = (int)(cIndex & chunkMask);
         E e;
         if (consumerOffset == 0 && cIndex != 0L) {
            MpscUnboundedXaddChunk<E> next = cChunk.lvNext();
            if (next == null) {
               return i;
            }

            e = next.lvElement(0);
            if (e == null) {
               return i;
            }

            this.moveToNextConsumerChunk(cChunk, next);
            cChunk = next;
         } else {
            e = cChunk.lvElement(consumerOffset);
            if (e == null) {
               return i;
            }
         }

         cChunk.soElement(consumerOffset, null);
         long nextConsumerIndex = cIndex + 1L;
         this.soConsumerIndex(nextConsumerIndex);
         c.accept(e);
         cIndex = nextConsumerIndex;
      }

      return limit;
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s, int limit) {
      if (null == s) {
         throw new IllegalArgumentException("supplier is null");
      }

      if (limit < 0) {
         throw new IllegalArgumentException("limit is negative:" + limit);
      }

      if (limit == 0) {
         return 0;
      }

      int chunkShift = this.chunkShift;
      int chunkMask = this.chunkMask;
      long pIndex = this.getAndAddProducerIndex(limit);
      MpscUnboundedXaddChunk<E> pChunk = null;

      for (int i = 0; i < limit; i++) {
         int pChunkOffset = (int)(pIndex & chunkMask);
         long chunkIndex = pIndex >> chunkShift;
         if (pChunk == null || pChunk.lvIndex() != chunkIndex) {
            pChunk = this.producerChunkForIndex(pChunk, chunkIndex);
         }

         pChunk.soElement(pChunkOffset, s.get());
         pIndex++;
      }

      return limit;
   }
}
