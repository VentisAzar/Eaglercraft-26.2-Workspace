package org.jctools.queues.atomic.unpadded;

import org.jctools.queues.MessagePassingQueue;
import org.jctools.queues.MessagePassingQueueUtil;
import org.jctools.queues.atomic.LinkedQueueAtomicNode;

public class MpscLinkedAtomicUnpaddedQueue<E> extends BaseLinkedAtomicUnpaddedQueue<E> {
   public MpscLinkedAtomicUnpaddedQueue() {
      LinkedQueueAtomicNode<E> node = this.newNode();
      this.spConsumerNode(node);
      this.xchgProducerNode(node);
   }

   @Override
   public boolean offer(E e) {
      if (null == e) {
         throw new NullPointerException();
      }

      LinkedQueueAtomicNode<E> nextNode = this.newNode(e);
      LinkedQueueAtomicNode<E> prevProducerNode = this.xchgProducerNode(nextNode);
      prevProducerNode.soNext(nextNode);
      return true;
   }

   @Override
   public boolean remove(Object o) {
      if (null == o) {
         return false;
      }

      LinkedQueueAtomicNode<E> originalConsumerNode = this.lpConsumerNode();
      LinkedQueueAtomicNode<E> prevConsumerNode = originalConsumerNode;

      for (LinkedQueueAtomicNode<E> currConsumerNode = this.getNextConsumerNode(originalConsumerNode);
         currConsumerNode != null;
         currConsumerNode = this.getNextConsumerNode(currConsumerNode)
      ) {
         if (o.equals(currConsumerNode.lpValue())) {
            LinkedQueueAtomicNode<E> nextNode = this.getNextConsumerNode(currConsumerNode);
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

      LinkedQueueAtomicNode<E> tail = this.newNode(s.get());
      LinkedQueueAtomicNode<E> head = tail;

      for (int i = 1; i < limit; i++) {
         LinkedQueueAtomicNode<E> temp = this.newNode(s.get());
         tail.spNext(temp);
         tail = temp;
      }

      LinkedQueueAtomicNode<E> oldPNode = this.xchgProducerNode(tail);
      oldPNode.soNext(head);
      return limit;
   }

   @Override
   public void fill(MessagePassingQueue.Supplier<E> s, MessagePassingQueue.WaitStrategy wait, MessagePassingQueue.ExitCondition exit) {
      MessagePassingQueueUtil.fill(this, s, wait, exit);
   }

   private LinkedQueueAtomicNode<E> getNextConsumerNode(LinkedQueueAtomicNode<E> currConsumerNode) {
      LinkedQueueAtomicNode<E> nextNode = currConsumerNode.lvNext();
      if (nextNode == null && currConsumerNode != this.lvProducerNode()) {
         nextNode = this.spinWaitForNextNode(currConsumerNode);
      }

      return nextNode;
   }
}
