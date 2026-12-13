package org.jctools.queues.unpadded;

import org.jctools.queues.LinkedArrayQueueUtil;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.MessagePassingQueueUtil;

public class MpscUnboundedUnpaddedArrayQueue<E> extends BaseMpscLinkedUnpaddedArrayQueue<E> {
   public MpscUnboundedUnpaddedArrayQueue(int chunkSize) {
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
   protected int getNextBufferSize(E[] buffer) {
      return LinkedArrayQueueUtil.length(buffer);
   }

   @Override
   protected long getCurrentBufferCapacity(long mask) {
      return mask;
   }
}
