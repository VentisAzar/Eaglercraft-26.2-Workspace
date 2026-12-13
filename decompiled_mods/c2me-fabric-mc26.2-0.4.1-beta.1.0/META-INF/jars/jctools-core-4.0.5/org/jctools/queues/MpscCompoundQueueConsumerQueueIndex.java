package org.jctools.queues;

abstract class MpscCompoundQueueConsumerQueueIndex<E> extends MpscCompoundQueueMidPad<E> {
   int consumerQueueIndex;

   MpscCompoundQueueConsumerQueueIndex(int capacity, int queueParallelism) {
      super(capacity, queueParallelism);
   }
}
