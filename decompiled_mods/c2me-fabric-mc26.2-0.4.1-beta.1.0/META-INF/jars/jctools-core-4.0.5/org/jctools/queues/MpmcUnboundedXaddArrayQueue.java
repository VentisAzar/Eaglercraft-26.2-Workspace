package org.jctools.queues;

public class MpmcUnboundedXaddArrayQueue<E> extends MpUnboundedXaddArrayQueue<MpmcUnboundedXaddChunk<E>, E> {
   public MpmcUnboundedXaddArrayQueue(int chunkSize, int maxPooledChunks) {
      super(chunkSize, maxPooledChunks);
   }

   public MpmcUnboundedXaddArrayQueue(int chunkSize) {
      this(chunkSize, 2);
   }

   final MpmcUnboundedXaddChunk<E> newChunk(long index, MpmcUnboundedXaddChunk<E> prev, int chunkSize, boolean pooled) {
      return new MpmcUnboundedXaddChunk<>(index, prev, chunkSize, pooled);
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
      MpmcUnboundedXaddChunk<E> pChunk = this.lvProducerChunk();
      if (pChunk.lvIndex() != piChunkIndex) {
         pChunk = this.producerChunkForIndex(pChunk, piChunkIndex);
      }

      boolean isPooled = pChunk.isPooled();
      if (isPooled) {
         pChunk.spinForElement(piChunkOffset, true);
      }

      pChunk.soElement(piChunkOffset, e);
      if (isPooled) {
         pChunk.soSequence(piChunkOffset, piChunkIndex);
      }

      return true;
   }

   @Override
   public E poll() {
      int chunkMask = this.chunkMask;
      int chunkShift = this.chunkShift;
      boolean pooled = false;
      E e = null;
      MpmcUnboundedXaddChunk<E> next = null;
      long pIndex = -1L;

      MpmcUnboundedXaddChunk<E> cChunk;
      int ciChunkOffset;
      boolean isFirstElementOfNewChunk;
      long ciChunkIndex;
      while (true) {
         isFirstElementOfNewChunk = false;
         long cIndex = this.lvConsumerIndex();
         cChunk = this.lvConsumerChunk();
         ciChunkOffset = (int)(cIndex & chunkMask);
         ciChunkIndex = cIndex >> chunkShift;
         long ccChunkIndex = cChunk.lvIndex();
         if (ciChunkOffset == 0 && cIndex != 0L) {
            if (ciChunkIndex - ccChunkIndex == 1L) {
               isFirstElementOfNewChunk = true;
               next = cChunk.lvNext();
               if (next == null && cIndex >= pIndex && cIndex == (pIndex = this.lvProducerIndex())) {
                  return null;
               }

               if (this.casConsumerIndex(cIndex, cIndex + 1L)) {
                  break;
               }
            }
         } else if (ccChunkIndex <= ciChunkIndex) {
            assert !isFirstElementOfNewChunk && ccChunkIndex <= ciChunkIndex;
            pooled = cChunk.isPooled();
            if (ccChunkIndex == ciChunkIndex) {
               if (pooled) {
                  long sequence = cChunk.lvSequence(ciChunkOffset);
                  if (sequence == ciChunkIndex) {
                     if (!this.casConsumerIndex(cIndex, cIndex + 1L)) {
                        continue;
                     }
                     break;
                  }

                  if (sequence > ciChunkIndex) {
                     continue;
                  }
               } else {
                  e = cChunk.lvElement(ciChunkOffset);
                  if (e != null) {
                     if (!this.casConsumerIndex(cIndex, cIndex + 1L)) {
                        continue;
                     }
                     break;
                  }
               }
            }

            if (cIndex >= pIndex && cIndex == (pIndex = this.lvProducerIndex())) {
               return null;
            }
         }
      }

      if (isFirstElementOfNewChunk) {
         e = this.switchToNextConsumerChunkAndPoll(cChunk, next, ciChunkIndex);
      } else {
         if (pooled) {
            e = cChunk.lvElement(ciChunkOffset);
         }

         assert !cChunk.isPooled() || cChunk.isPooled() && cChunk.lvSequence(ciChunkOffset) == ciChunkIndex;
         cChunk.soElement(ciChunkOffset, null);
      }

      return e;
   }

   private E switchToNextConsumerChunkAndPoll(MpmcUnboundedXaddChunk<E> cChunk, MpmcUnboundedXaddChunk<E> next, long expectedChunkIndex) {
      if (next == null) {
         long ccChunkIndex = expectedChunkIndex - 1L;
         assert cChunk.lvIndex() == ccChunkIndex;
         if (this.lvProducerChunkIndex() == ccChunkIndex) {
            next = this.appendNextChunks(cChunk, ccChunkIndex, 1L);
         }
      }

      while (next == null) {
         next = cChunk.lvNext();
      }

      E e = next.spinForElement(0, false);
      boolean pooled = next.isPooled();
      if (pooled) {
         next.spinForSequence(0, expectedChunkIndex);
      }

      next.soElement(0, null);
      this.moveToNextConsumerChunk(cChunk, next);
      return e;
   }

   @Override
   public E peek() {
      int chunkMask = this.chunkMask;
      int chunkShift = this.chunkShift;

      long cIndex;
      E e;
      do {
         e = null;
         cIndex = this.lvConsumerIndex();
         MpmcUnboundedXaddChunk<E> cChunk = this.lvConsumerChunk();
         int ciChunkOffset = (int)(cIndex & chunkMask);
         long ciChunkIndex = cIndex >> chunkShift;
         boolean firstElementOfNewChunk = ciChunkOffset == 0 && cIndex != 0L;
         if (firstElementOfNewChunk) {
            long expectedChunkIndex = ciChunkIndex - 1L;
            if (expectedChunkIndex != cChunk.lvIndex()) {
               continue;
            }

            MpmcUnboundedXaddChunk<E> next = cChunk.lvNext();
            if (next == null) {
               continue;
            }

            cChunk = next;
         }

         if (cChunk.isPooled() ? cChunk.lvSequence(ciChunkOffset) == ciChunkIndex : cChunk.lvIndex() == ciChunkIndex) {
            e = cChunk.lvElement(ciChunkOffset);
         }
      } while (e == null && cIndex != this.lvProducerIndex() || e != null && cIndex != this.lvConsumerIndex());

      return e;
   }

   // $VF: Could not resugar all assert statements!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Override
   public E relaxedPoll() {
      int chunkMask = this.chunkMask;
      int chunkShift = this.chunkShift;
      long cIndex = this.lvConsumerIndex();
      MpmcUnboundedXaddChunk<E> cChunk = this.lvConsumerChunk();
      int ciChunkOffset = (int)(cIndex & chunkMask);
      long ciChunkIndex = cIndex >> chunkShift;
      boolean firstElementOfNewChunk = ciChunkOffset == 0 && cIndex != 0L;
      if (firstElementOfNewChunk) {
         long expectedChunkIndex = ciChunkIndex - 1L;
         long ccChunkIndex = cChunk.lvIndex();
         MpmcUnboundedXaddChunk<E> next;
         if (expectedChunkIndex == ccChunkIndex && (next = cChunk.lvNext()) != null) {
            E e = null;
            boolean pooled = next.isPooled();
            if (pooled) {
               if (next.lvSequence(0) != ciChunkIndex) {
                  return null;
               }
            } else {
               e = next.lvElement(0);
               if (e == null) {
                  return null;
               }
            }

            if (!this.casConsumerIndex(cIndex, cIndex + 1L)) {
               return null;
            }

            if (pooled) {
               e = next.lvElement(0);
            }

            assert e != null;
            next.soElement(0, null);
            this.moveToNextConsumerChunk(cChunk, next);
            return e;
         } else {
            return null;
         }
      } else {
         boolean pooled = cChunk.isPooled();
         E e = null;
         if (pooled) {
            long sequence = cChunk.lvSequence(ciChunkOffset);
            if (sequence != ciChunkIndex) {
               return null;
            }
         } else {
            long ccChunkIndex = cChunk.lvIndex();
            if (ccChunkIndex != ciChunkIndex || (e = cChunk.lvElement(ciChunkOffset)) == null) {
               return null;
            }
         }

         if (!this.casConsumerIndex(cIndex, cIndex + 1L)) {
            return null;
         }

         if (pooled) {
            e = cChunk.lvElement(ciChunkOffset);
            assert e != null;
         }

         if ($assertionsDisabled || !pooled || pooled && cChunk.lvSequence(ciChunkOffset) == ciChunkIndex) {
            cChunk.soElement(ciChunkOffset, null);
            return e;
         } else {
            throw new AssertionError();
         }
      }
   }

   @Override
   public E relaxedPeek() {
      int chunkMask = this.chunkMask;
      int chunkShift = this.chunkShift;
      long cIndex = this.lvConsumerIndex();
      int ciChunkOffset = (int)(cIndex & chunkMask);
      long ciChunkIndex = cIndex >> chunkShift;
      MpmcUnboundedXaddChunk<E> consumerBuffer = this.lvConsumerChunk();
      int chunkSize = chunkMask + 1;
      boolean firstElementOfNewChunk = ciChunkOffset == 0 && cIndex >= chunkSize;
      if (firstElementOfNewChunk) {
         long expectedChunkIndex = ciChunkIndex - 1L;
         if (expectedChunkIndex != consumerBuffer.lvIndex()) {
            return null;
         }

         MpmcUnboundedXaddChunk<E> next = consumerBuffer.lvNext();
         if (next == null) {
            return null;
         }

         consumerBuffer = next;
      }

      if (consumerBuffer.isPooled()) {
         if (consumerBuffer.lvSequence(ciChunkOffset) != ciChunkIndex) {
            return null;
         }
      } else if (consumerBuffer.lvIndex() != ciChunkIndex) {
         return null;
      }

      E e = consumerBuffer.lvElement(ciChunkOffset);
      return cIndex != this.lvConsumerIndex() ? null : e;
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
      long producerSeq = this.getAndAddProducerIndex(limit);
      MpmcUnboundedXaddChunk<E> producerBuffer = null;

      for (int i = 0; i < limit; i++) {
         int pOffset = (int)(producerSeq & chunkMask);
         long chunkIndex = producerSeq >> chunkShift;
         if (producerBuffer == null || producerBuffer.lvIndex() != chunkIndex) {
            producerBuffer = this.producerChunkForIndex(producerBuffer, chunkIndex);
            if (producerBuffer.isPooled()) {
               chunkIndex = producerBuffer.lvIndex();
            }
         }

         if (producerBuffer.isPooled()) {
            while (producerBuffer.lvElement(pOffset) != null) {
            }
         }

         producerBuffer.soElement(pOffset, s.get());
         if (producerBuffer.isPooled()) {
            producerBuffer.soSequence(pOffset, chunkIndex);
         }

         producerSeq++;
      }

      return limit;
   }
}
