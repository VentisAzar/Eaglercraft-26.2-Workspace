package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.MessagePassingQueueUtil;
import org.jctools.queues.atomic.AtomicQueueUtil;

public class MpscUnboundedAtomicUnpaddedArrayQueue<E> extends BaseMpscLinkedAtomicUnpaddedArrayQueue<E> {
   public MpscUnboundedAtomicUnpaddedArrayQueue(int chunkSize) {
      super(chunkSize);
   }

   @Override
   protected long availableInQueue(long pIndex, long cIndex) {
      return 2147483647L;
   }

   @Override
   public int capacity() {
      return -1;
   }

   @Override
   public int drain(MessagePassingQueue.Consumer<E> c) {
      return this.drain(c, 4096);
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      return MessagePassingQueueUtil.fillUnbounded(this, s);
   }

   @Override
   protected int getNextBufferSize(AtomicReferenceArray<E> buffer) {
      return AtomicQueueUtil.length(buffer);
   }

   @Override
   protected long getCurrentBufferCapacity(long mask) {
      return mask;
   }
}
