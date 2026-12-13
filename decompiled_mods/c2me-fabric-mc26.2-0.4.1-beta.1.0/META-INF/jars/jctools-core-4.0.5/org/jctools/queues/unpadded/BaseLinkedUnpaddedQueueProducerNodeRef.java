package org.jctools.queues.unpadded;

import org.jctools.queues.LinkedQueueNode;
import org.jctools.util.UnsafeAccess;

abstract class BaseLinkedUnpaddedQueueProducerNodeRef<E> extends BaseLinkedUnpaddedQueuePad0<E> {
   static final long P_NODE_OFFSET = UnsafeAccess.fieldOffset(BaseLinkedUnpaddedQueueProducerNodeRef.class, "producerNode");
   private volatile LinkedQueueNode<E> producerNode;

   final void spProducerNode(LinkedQueueNode<E> newValue) {
      UnsafeAccess.UNSAFE.putObject(this, P_NODE_OFFSET, newValue);
   }

   final void soProducerNode(LinkedQueueNode<E> newValue) {
      UnsafeAccess.UNSAFE.putOrderedObject(this, P_NODE_OFFSET, newValue);
   }

   final LinkedQueueNode<E> lvProducerNode() {
      return this.producerNode;
   }

   final boolean casProducerNode(LinkedQueueNode<E> expect, LinkedQueueNode<E> newValue) {
      return UnsafeAccess.UNSAFE.compareAndSwapObject(this, P_NODE_OFFSET, expect, newValue);
   }

   final LinkedQueueNode<E> lpProducerNode() {
      return this.producerNode;
   }
}
