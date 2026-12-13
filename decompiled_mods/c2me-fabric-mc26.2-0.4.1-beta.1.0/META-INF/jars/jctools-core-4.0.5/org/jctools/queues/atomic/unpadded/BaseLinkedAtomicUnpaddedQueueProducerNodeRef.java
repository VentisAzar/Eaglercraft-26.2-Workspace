package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import org.jctools.queues.atomic.LinkedQueueAtomicNode;

abstract class BaseLinkedAtomicUnpaddedQueueProducerNodeRef<E> extends BaseLinkedAtomicUnpaddedQueuePad0<E> {
   private static final AtomicReferenceFieldUpdater<BaseLinkedAtomicUnpaddedQueueProducerNodeRef, LinkedQueueAtomicNode> P_NODE_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
      BaseLinkedAtomicUnpaddedQueueProducerNodeRef.class, LinkedQueueAtomicNode.class, "producerNode"
   );
   private volatile LinkedQueueAtomicNode<E> producerNode;

   final void spProducerNode(LinkedQueueAtomicNode<E> newValue) {
      P_NODE_UPDATER.lazySet(this, newValue);
   }

   final void soProducerNode(LinkedQueueAtomicNode<E> newValue) {
      P_NODE_UPDATER.lazySet(this, newValue);
   }

   final LinkedQueueAtomicNode<E> lvProducerNode() {
      return this.producerNode;
   }

   final boolean casProducerNode(LinkedQueueAtomicNode<E> expect, LinkedQueueAtomicNode<E> newValue) {
      return P_NODE_UPDATER.compareAndSet(this, expect, newValue);
   }

   final LinkedQueueAtomicNode<E> lpProducerNode() {
      return this.producerNode;
   }

   protected final LinkedQueueAtomicNode<E> xchgProducerNode(LinkedQueueAtomicNode<E> newValue) {
      return P_NODE_UPDATER.getAndSet(this, newValue);
   }
}
