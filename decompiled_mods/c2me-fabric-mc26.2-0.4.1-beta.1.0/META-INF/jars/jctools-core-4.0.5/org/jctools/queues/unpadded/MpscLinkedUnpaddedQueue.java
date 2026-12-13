package org.jctools.queues.unpadded;

import org.jctools.queues.LinkedQueueNode;
import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.MessagePassingQueueUtil;
import org.jctools.util.UnsafeAccess;

public class MpscLinkedUnpaddedQueue<E> extends BaseLinkedUnpaddedQueue<E> {
   public MpscLinkedUnpaddedQueue() {
      LinkedQueueNode<E> node = this.newNode();
      this.spConsumerNode(node);
      this.xchgProducerNode(node);
   }

   @Override
   public boolean offer(E e) {
      if (null == e) {
         throw new NullPointerException();
      }

      LinkedQueueNode<E> nextNode = this.newNode(e);
      LinkedQueueNode<E> prevProducerNode = this.xchgProducerNode(nextNode);
      prevProducerNode.soNext(nextNode);
      return true;
   }

   @Override
   public boolean remove(Object o) {
      if (null == o) {
         return false;
      }

      LinkedQueueNode<E> originalConsumerNode = this.lpConsumerNode();
      LinkedQueueNode<E> prevConsumerNode = originalConsumerNode;

      for (LinkedQueueNode<E> currConsumerNode = this.getNextConsumerNode(originalConsumerNode);
         currConsumerNode != null;
         currConsumerNode = this.getNextConsumerNode(currConsumerNode)
      ) {
         if (o.equals(currConsumerNode.lpValue())) {
            LinkedQueueNode<E> nextNode = this.getNextConsumerNode(currConsumerNode);
            if (nextNode != null) {
               prevConsumerNode.soNext(nextNode);
            } else {
               prevConsumerNode.soNext(null);
               if (!this.casProducerNode(currConsumerNode, prevConsumerNode)) {
                  nextNode = this.spinWaitForNextNode(currConsumerNode);
                  prevConsumerNode.soNext(nextNode);
               }
            }

            currConsumerNode.soNext(null);
            currConsumerNode.spValue(null);
            return true;
         }

         prevConsumerNode = currConsumerNode;
      }

      return false;
   }

   @Override
   public int fill(MessagePassingQueue.Supplier<E> s) {
      return MessagePassingQueueUtil.fillUnbounded(this, s);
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

      LinkedQueueNode<E> tail = this.newNode(s.get());
      LinkedQueueNode<E> head = tail;

      for (int i = 1; i < limit; i++) {
         LinkedQueueNode<E> temp = this.newNode(s.get());
         tail.spNext(temp);
         tail = temp;
      }

      LinkedQueueNode<E> oldPNode = this.xchgProducerNode(tail);
      oldPNode.soNext(head);
      return limit;
   }

   @Override
   public void fill(MessagePassingQueue.Supplier<E> s, MessagePassingQueue.WaitStrategy wait, MessagePassingQueue.ExitCondition exit) {
      MessagePassingQueueUtil.fill(this, s, wait, exit);
   }

   private LinkedQueueNode<E> xchgProducerNode(LinkedQueueNode<E> newVal) {
      if (UnsafeAccess.SUPPORTS_GET_AND_SET_REF) {
         return (LinkedQueueNode<E>)UnsafeAccess.UNSAFE.getAndSetObject(this, P_NODE_OFFSET, newVal);
      }

      LinkedQueueNode<E> oldVal;
      do {
         oldVal = this.lvProducerNode();
      } while (!UnsafeAccess.UNSAFE.compareAndSwapObject(this, P_NODE_OFFSET, oldVal, newVal));

      return oldVal;
   }

   private LinkedQueueNode<E> getNextConsumerNode(LinkedQueueNode<E> currConsumerNode) {
      LinkedQueueNode<E> nextNode = currConsumerNode.lvNext();
      if (nextNode == null && currConsumerNode != this.lvProducerNode()) {
         nextNode = this.spinWaitForNextNode(currConsumerNode);
      }

      return nextNode;
   }
}
