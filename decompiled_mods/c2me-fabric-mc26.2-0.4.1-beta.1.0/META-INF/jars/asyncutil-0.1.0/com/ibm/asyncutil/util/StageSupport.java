package com.ibm.asyncutil.util;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.function.BiFunction;
import java.util.function.Function;

public class StageSupport {
   private StageSupport() {
   }

   public static CompletionStage<Void> voidStage() {
      return CompletedStage.VOID;
   }

   public static <T> CompletionStage<Void> voided(CompletionStage<T> stage) {
      return stage.thenApply(ig -> null);
   }

   public static <T> CompletionStage<T> completedStage(T t) {
      return CompletedStage.of(t);
   }

   public static <T> CompletionStage<T> exceptionalStage(Throwable ex) {
      return CompletedStage.exception(ex);
   }

   public static <T, R extends AutoCloseable> CompletionStage<T> tryWith(CompletionStage<R> resource, Function<? super R, ? extends T> fn) {
      return resource.thenApply(r -> {
         try {
            return fn.apply(r);
         } catch (RuntimeException rte) {
            throw rte;
         } catch (Throwable ex) {
            throw new CompletionException(ex);
         }
      });
   }

   public static <T, R extends AutoCloseable> CompletionStage<T> tryComposeWith(
      CompletionStage<R> resource, Function<? super R, ? extends CompletionStage<T>> fn
   ) {
      return resource.thenCompose(r -> {
         CompletableFuture<T> ret = new CompletableFuture<>();

         try {
            fn.apply(r).whenComplete((t, actionEx) -> {
               try {
                  r.close();
                  if (actionEx != null) {
                     ret.completeExceptionally(actionEx);
                  } else {
                     ret.complete((T)t);
                  }
               } catch (Exception closeEx) {
                  if (actionEx != null) {
                     actionEx.addSuppressed(closeEx);
                     ret.completeExceptionally(actionEx);
                  } else {
                     ret.completeExceptionally(closeEx);
                  }
               }
            });
         } catch (Throwable actionException) {
            try {
               r.close();
            } catch (Exception closeException) {
               actionException.addSuppressed(closeException);
            }

            ret.completeExceptionally(actionException);
         }

         return ret;
      });
   }

   public static <T, R extends AsyncCloseable> CompletionStage<T> tryWith(R resource, Function<? super R, ? extends T> fn) {
      try {
         T t = (T)fn.apply(resource);

         try {
            return resource.close().thenApply(ig -> t);
         } catch (Throwable ex) {
            return exceptionalStage(ex);
         }
      } catch (Throwable var6) {
         Throwable ex = var6;

         try {
            return resource.close().handle((ig, closeEx) -> {
               if (closeEx != null) {
                  ex.addSuppressed(closeEx);
               }

               throw ex;
            });
         } catch (Throwable closeEx) {
            var6.addSuppressed(closeEx);
            return exceptionalStage(var6);
         }
      }
   }

   public static <T, R extends AsyncCloseable> CompletionStage<T> tryComposeWith(R resource, Function<? super R, ? extends CompletionStage<T>> fn) {
      try {
         CompletionStage<T> stage = (CompletionStage<T>)fn.apply(resource);
         CompletableFuture<T> ret = new CompletableFuture<>();
         stage.whenComplete((t, exx) -> {
            try {
               resource.close().whenComplete((ig, closeEx) -> {
                  if (exx != null) {
                     if (closeEx != null) {
                        exx.addSuppressed(closeEx);
                     }

                     ret.completeExceptionally(exx);
                  } else if (closeEx != null) {
                     ret.completeExceptionally(closeEx);
                  } else {
                     ret.complete((T)t);
                  }
               });
            } catch (Throwable closeEx) {
               if (exx != null) {
                  exx.addSuppressed(closeEx);
                  ret.completeExceptionally(exx);
               } else {
                  ret.completeExceptionally(closeEx);
               }
            }
         });
         return ret;
      } catch (Throwable var6) {
         Throwable ex = var6;
         CompletableFuture<T> ret = new CompletableFuture<>();

         try {
            resource.close().whenComplete((ig, closeEx) -> {
               if (closeEx != null) {
                  ex.addSuppressed(closeEx);
               }

               ret.completeExceptionally(ex);
            });
         } catch (Throwable closeEx) {
            var6.addSuppressed(closeEx);
            ret.completeExceptionally(var6);
         }

         return ret;
      }
   }

   public static <T, U> CompletionStage<U> thenComposeOrRecover(CompletionStage<T> stage, BiFunction<? super T, Throwable, ? extends CompletionStage<U>> fn) {
      CompletableFuture<U> ret = new CompletableFuture();
      stage.whenComplete((t, throwable) -> {
         try {
            fn.apply(t, throwable).whenComplete((u, ex2) -> {
               if (ex2 != null) {
                  ret.completeExceptionally(ex2);
               }

               ret.complete((U)u);
            });
         } catch (Throwable e) {
            ret.completeExceptionally(e);
         }
      });
      return ret;
   }
}
