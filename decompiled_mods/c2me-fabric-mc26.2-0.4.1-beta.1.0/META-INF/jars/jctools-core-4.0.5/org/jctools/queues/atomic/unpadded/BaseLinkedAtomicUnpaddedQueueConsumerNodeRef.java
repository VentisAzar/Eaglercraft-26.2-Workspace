package org.jctools.queues.atomic.unpadded;

import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;
import org.jctools.queues.atomic.LinkedQueueAtomicNode;

abstract class BaseLinkedAtomicUnpaddedQueueConsumerNodeRef<E> extends BaseLinkedAtomicUnpaddedQueuePad1<E> {
   private static final AtomicReferenceFieldUpdater<BaseLinkedAtomicUnpaddedQueueConsumerNodeRef, LinkedQueueAtomicNode> C_NODE_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
      BaseLinkedAtomicUnpaddedQueueConsumerNodeRef.class, LinkedQueueAtomicNode.class, "consumerNode"
   );
   private volatile LinkedQueueAtomicNode<E> consumerNode;

   final void spConsumerNode(LinkedQueueAtomicNode<E> newValue) {
      C_NODE_UPDATER.lazySet(this, newValue);
   }

   final LinkedQueueAtomicNode<E> lvConsumerNode() {
      return this.consumerNode;
   }

   final LinkedQueueAtomicNode<E> lpConsumerNode() {
      return this.consumerNode;
   }
}
