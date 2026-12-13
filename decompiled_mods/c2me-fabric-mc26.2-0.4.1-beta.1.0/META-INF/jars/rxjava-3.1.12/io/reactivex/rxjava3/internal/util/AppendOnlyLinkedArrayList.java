package io.reactivex.rxjava3.internal.util;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.functions.BiPredicate;
import io.reactivex.rxjava3.functions.Predicate;
import org.reactivestreams.Subscriber;

public class AppendOnlyLinkedArrayList<T> {
   final int capacity;
   final Object[] head;
   Object[] tail;
   int offset;

   public AppendOnlyLinkedArrayList(int capacity) {
      this.capacity = capacity;
      this.head = new Object[capacity + 1];
      this.tail = this.head;
   }

   public void add(T value) {
      int c = this.capacity;
      int o = this.offset;
      if (o == c) {
         Object[] next = new Object[c + 1];
         this.tail[c] = next;
         this.tail = next;
         o = 0;
      }

      this.tail[o] = value;
      this.offset = o + 1;
   }

   public void setFirst(T value) {
      this.head[0] = value;
   }

   public void forEachWhile(AppendOnlyLinkedArrayList.NonThrowingPredicate<? super T> consumer) {
      Object[] a = this.head;

      for (int c = this.capacity; a != null; a = (Object[])a[c]) {
         for (int i = 0; i < c; i++) {
            Object o = a[i];
            if (o == null) {
               break;
            }

            if (consumer.test((T)o)) {
               return;
            }
         }
      }
   }

   public <U> boolean accept(Subscriber<? super U> subscriber) {
      Object[] a = this.head;

      for (int c = this.capacity; a != null; a = (Object[])a[c]) {
         for (int i = 0; i < c; i++) {
            Object o = a[i];
            if (o == null) {
               break;
            }

            if (NotificationLite.acceptFull(o, subscriber)) {
               return true;
            }
         }
      }

      return false;
   }

   public <U> boolean accept(Observer<? super U> observer) {
      Object[] a = this.head;

      for (int c = this.capacity; a != null; a = (Object[])a[c]) {
         for (int i = 0; i < c; i++) {
            Object o = a[i];
            if (o == null) {
               break;
            }

            if (NotificationLite.acceptFull(o, observer)) {
               return true;
            }
         }
      }

      return false;
   }

   public <S> void forEachWhile(S state, BiPredicate<? super S, ? super T> consumer) throws Throwable {
      Object[] a = this.head;
      int c = this.capacity;

      while (true) {
         for (int i = 0; i < c; i++) {
            Object o = a[i];
            if (o == null) {
               return;
            }

            if (consumer.test(state, (T)o)) {
               return;
            }
         }

         a = (Object[])a[c];
      }
   }

   public interface NonThrowingPredicate<T> extends Predicate<T> {
      @Override
      boolean test(T t);
   }
}
