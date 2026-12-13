package com.ibm.asyncutil.iteration;

import com.ibm.asyncutil.util.StageSupport;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class AsyncTrampoline {
   private AsyncTrampoline() {
   }

   public static <T> CompletionStage<T> asyncWhile(Predicate<? super T> shouldContinue, Function<? super T, ? extends CompletionStage<T>> fn, T initialValue) {
      return AsyncTrampoline.TrampolineInternal.trampoline(shouldContinue, fn, initialValue);
   }

   public static CompletionStage<Void> asyncWhile(Supplier<? extends CompletionStage<Boolean>> fn) {
      return StageSupport.voided(asyncWhile(b -> b, b -> fn.get(), true));
   }

   public static <T> CompletionStage<T> asyncDoWhile(Function<? super T, ? extends CompletionStage<T>> fn, T initialValue, Predicate<? super T> shouldContinue) {
      return fn.apply(initialValue).thenCompose(t -> asyncWhile(shouldContinue, fn, (T)t));
   }

   private static class TrampolineInternal<T> extends CompletableFuture<T> {
      private final Predicate<? super T> shouldContinue;
      private final Function<? super T, ? extends CompletionStage<T>> f;

      private TrampolineInternal(Predicate<? super T> shouldContinue, Function<? super T, ? extends CompletionStage<T>> f) {
         this.shouldContinue = shouldContinue;
         this.f = f;
      }

      private static <T> CompletionStage<T> trampoline(Predicate<? super T> shouldContinue, Function<? super T, ? extends CompletionStage<T>> f, T initialValue) {
         AsyncTrampoline.TrampolineInternal<T> trampolineInternal = new AsyncTrampoline.TrampolineInternal<>(shouldContinue, f);
         trampolineInternal.unroll(initialValue, null, null);
         return trampolineInternal;
      }

      private void unroll(T completed, Thread previousThread, AsyncTrampoline.TrampolineInternal.PassBack<T> previousPassBack) {
         Thread currentThread = Thread.currentThread();
         if (currentThread.equals(previousThread) && previousPassBack.isRunning) {
            previousPassBack.item = completed;
         } else {
            AsyncTrampoline.TrampolineInternal.PassBack<T> currentPassBack = new AsyncTrampoline.TrampolineInternal.PassBack<>();
            T c = completed;

            do {
               try {
                  if (!this.shouldContinue.test(c)) {
                     this.complete(c);
                     return;
                  }

                  this.f.apply(c).whenComplete((next, ex) -> {
                     if (ex != null) {
                        this.completeExceptionally(ex);
                     } else {
                        this.unroll((T)next, currentThread, currentPassBack);
                     }
                  });
               } catch (Throwable e) {
                  this.completeExceptionally(e);
                  return;
               }
            } while ((c = currentPassBack.poll()) != AsyncTrampoline.TrampolineInternal.PassBack.NIL);

            currentPassBack.isRunning = false;
         }
      }

      private static class PassBack<T> {
         private static final Object NIL = new Object();
         boolean isRunning = true;
         T item = (T)NIL;

         private PassBack() {
         }

         T poll() {
            T c = this.item;
            this.item = (T)NIL;
            return c;
         }
      }
   }
}
