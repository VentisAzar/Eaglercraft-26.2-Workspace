package io.reactivex.rxjava3.internal.queue;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import java.util.concurrent.atomic.AtomicReference;

public final class MpscLinkedQueue<T> implements SimplePlainQueue<T> {
   private final AtomicReference<MpscLinkedQueue.LinkedQueueNode<T>> producerNode = new AtomicReference<>();
   private final AtomicReference<MpscLinkedQueue.LinkedQueueNode<T>> consumerNode = new AtomicReference<>();

   public MpscLinkedQueue() {
      MpscLinkedQueue.LinkedQueueNode<T> node = new MpscLinkedQueue.LinkedQueueNode<>();
      this.spConsumerNode(node);
      this.xchgProducerNode(node);
   }

   @Override
   public boolean offer(final T e) {
      if (null == e) {
         throw new NullPointerException("Null is not a valid element");
      }

      MpscLinkedQueue.LinkedQueueNode<T> nextNode = new MpscLinkedQueue.LinkedQueueNode<>(e);
      MpscLinkedQueue.LinkedQueueNode<T> prevProducerNode = this.xchgProducerNode(nextNode);
      prevProducerNode.soNext(nextNode);
      return true;
   }

   @Nullable
   @Override
   public T poll() {
      MpscLinkedQueue.LinkedQueueNode<T> currConsumerNode = this.lpConsumerNode();
      MpscLinkedQueue.LinkedQueueNode<T> nextNode = currConsumerNode.lvNext();
      if (nextNode != null) {
         T nextValue = nextNode.getAndNullValue();
         this.spConsumerNode(nextNode);
         currConsumerNode.soNext(null);
         return nextValue;
      }

      if (currConsumerNode == this.lvProducerNode()) {
         return null;
      }

      while ((nextNode = currConsumerNode.lvNext()) == null) {
      }

      T nextValue = nextNode.getAndNullValue();
      this.spConsumerNode(nextNode);
      currConsumerNode.soNext(null);
      return nextValue;
   }

   @Override
   public boolean offer(T v1, T v2) {
      this.offer(v1);
      this.offer(v2);
      return true;
   }

   @Override
   public void clear() {
      while (this.poll() != null && !this.isEmpty()) {
      }
   }

   MpscLinkedQueue.LinkedQueueNode<T> lvProducerNode() {
      return this.producerNode.get();
   }

   MpscLinkedQueue.LinkedQueueNode<T> xchgProducerNode(MpscLinkedQueue.LinkedQueueNode<T> node) {
      return this.producerNode.getAndSet(node);
   }

   MpscLinkedQueue.LinkedQueueNode<T> lvConsumerNode() {
      return this.consumerNode.get();
   }

   MpscLinkedQueue.LinkedQueueNode<T> lpConsumerNode() {
      return this.consumerNode.get();
   }

   void spConsumerNode(MpscLinkedQueue.LinkedQueueNode<T> node) {
      this.consumerNode.lazySet(node);
   }

   @Override
   public boolean isEmpty() {
      return this.lvConsumerNode() == this.lvProducerNode();
   }

   static final class LinkedQueueNode<E> extends AtomicReference<MpscLinkedQueue.LinkedQueueNode<E>> {
      private static final long serialVersionUID = 2404266111789071508L;
      private E value;

      LinkedQueueNode() {
      }

      LinkedQueueNode(E val) {
         this.spValue(val);
      }

      public E getAndNullValue() {
         E temp = this.lpValue();
         this.spValue(null);
         return temp;
      }

      public E lpValue() {
         return this.value;
      }

      public void spValue(E newValue) {
         this.value = newValue;
      }

      public void soNext(MpscLinkedQueue.LinkedQueueNode<E> n) {
         this.lazySet(n);
      }

      public MpscLinkedQueue.LinkedQueueNode<E> lvNext() {
         return this.get();
      }
   }
}
