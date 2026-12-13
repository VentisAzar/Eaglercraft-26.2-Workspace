package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceArray;

abstract class BaseSpscLinkedAtomicUnpaddedArrayQueueProducerColdFields<E> extends BaseSpscLinkedAtomicUnpaddedArrayQueueProducerFields<E> {
   protected long producerBufferLimit;
   protected long producerMask;
   protected AtomicReferenceArray<E> producerBuffer;
}
