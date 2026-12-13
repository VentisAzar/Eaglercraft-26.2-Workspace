package io.reactivex.rxjava3.disposables;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.OpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CompositeDisposable implements Disposable, DisposableContainer {
   OpenHashSet<Disposable> resources;
   volatile boolean disposed;

   public CompositeDisposable() {
   }

   public CompositeDisposable(@NonNull Disposable... disposables) {
      Objects.requireNonNull(disposables, "disposables is null");
      this.resources = new OpenHashSet<>(disposables.length + 1);

      for (Disposable d : disposables) {
         Objects.requireNonNull(d, "A Disposable in the disposables array is null");
         this.resources.add(d);
      }
   }

   public CompositeDisposable(@NonNull Iterable<? extends Disposable> disposables) {
      Objects.requireNonNull(disposables, "disposables is null");
      this.resources = new OpenHashSet<>();

      for (Disposable d : disposables) {
         Objects.requireNonNull(d, "A Disposable item in the disposables sequence is null");
         this.resources.add(d);
      }
   }

   @Override
   public void dispose() {
      if (!this.disposed) {
         OpenHashSet<Disposable> set;
         synchronized (this) {
            if (this.disposed) {
               return;
            }

            this.disposed = true;
            set = this.resources;
            this.resources = null;
         }

         this.dispose(set);
      }
   }

   @Override
   public boolean isDisposed() {
      return this.disposed;
   }

   @Override
   public boolean add(@NonNull Disposable disposable) {
      Objects.requireNonNull(disposable, "disposable is null");
      if (!this.disposed) {
         synchronized (this) {
            if (!this.disposed) {
               OpenHashSet<Disposable> set = this.resources;
               if (set == null) {
                  set = new OpenHashSet<>();
                  this.resources = set;
               }

               set.add(disposable);
               return true;
            }
         }
      }

      disposable.dispose();
      return false;
   }

   public boolean addAll(@NonNull Disposable... disposables) {
      Objects.requireNonNull(disposables, "disposables is null");
      if (!this.disposed) {
         synchronized (this) {
            if (!this.disposed) {
               OpenHashSet<Disposable> set = this.resources;
               if (set == null) {
                  set = new OpenHashSet<>(disposables.length + 1);
                  this.resources = set;
               }

               for (Disposable d : disposables) {
                  Objects.requireNonNull(d, "A Disposable in the disposables array is null");
                  set.add(d);
               }

               return true;
            }
         }
      }

      for (Disposable d : disposables) {
         d.dispose();
      }

      return false;
   }

   @Override
   public boolean remove(@NonNull Disposable disposable) {
      if (this.delete(disposable)) {
         disposable.dispose();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean delete(@NonNull Disposable disposable) {
      Objects.requireNonNull(disposable, "disposable is null");
      if (this.disposed) {
         return false;
      }

      synchronized (this) {
         if (this.disposed) {
            return false;
         }

         OpenHashSet<Disposable> set = this.resources;
         return set != null && set.remove(disposable);
      }
   }

   public void clear() {
      if (!this.disposed) {
         OpenHashSet<Disposable> set;
         synchronized (this) {
            if (this.disposed) {
               return;
            }

            set = this.resources;
            this.resources = null;
         }

         this.dispose(set);
      }
   }

   public int size() {
      if (this.disposed) {
         return 0;
      }

      synchronized (this) {
         if (this.disposed) {
            return 0;
         }

         OpenHashSet<Disposable> set = this.resources;
         return set != null ? set.size() : 0;
      }
   }

   void dispose(@Nullable OpenHashSet<Disposable> set) {
      if (set != null) {
         List<Throwable> errors = null;
         Object[] array = set.keys();

         for (Object o : array) {
            if (o instanceof Disposable) {
               try {
                  ((Disposable)o).dispose();
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  if (errors == null) {
                     errors = new ArrayList<>();
                  }

                  errors.add(ex);
               }
            }
         }

         if (errors != null) {
            if (errors.size() == 1) {
               throw ExceptionHelper.wrapOrThrow(errors.get(0));
            } else {
               throw new CompositeException(errors);
            }
         }
      }
   }
}
