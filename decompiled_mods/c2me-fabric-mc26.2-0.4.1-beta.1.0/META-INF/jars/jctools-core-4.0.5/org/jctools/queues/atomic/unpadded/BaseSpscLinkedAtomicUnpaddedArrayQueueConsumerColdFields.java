package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;

abstract class BaseSpscLinkedAtomicUnpaddedArrayQueueConsumerColdFields<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueuePrePad<E> {
   protected long consumerMask;
   protected AtomicReferenceArray<E> consumerBuffer;
}
