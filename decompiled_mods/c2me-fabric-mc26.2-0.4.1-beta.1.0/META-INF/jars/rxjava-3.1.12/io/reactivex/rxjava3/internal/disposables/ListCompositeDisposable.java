package io.reactivex.rxjava3.internal.disposables;

import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.disposables.DisposableContainer;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public final class ListCompositeDisposable implements Disposable, DisposableContainer {
   List<Disposable> resources;
   volatile boolean disposed;

   public ListCompositeDisposable() {
   }

   public ListCompositeDisposable(Disposable... resources) {
      Objects.requireNonNull(resources, "resources is null");
      this.resources = new LinkedList<>();

      for (Disposable d : resources) {
         Objects.requireNonNull(d, "Disposable item is null");
         this.resources.add(d);
      }
   }

   public ListCompositeDisposable(Iterable<? extends Disposable> resources) {
      Objects.requireNonNull(resources, "resources is null");
      this.resources = new LinkedList<>();

      for (Disposable d : resources) {
         Objects.requireNonNull(d, "Disposable item is null");
         this.resources.add(d);
      }
   }

   @Override
   public void dispose() {
      if (!this.disposed) {
         List<Disposable> set;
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
   public boolean add(Disposable d) {
      Objects.requireNonNull(d, "d is null");
      if (!this.disposed) {
         synchronized (this) {
            if (!this.disposed) {
               List<Disposable> set = this.resources;
               if (set == null) {
                  set = new LinkedList<>();
                  this.resources = set;
               }

               set.add(d);
               return true;
            }
         }
      }

      d.dispose();
      return false;
   }

   public boolean addAll(Disposable... ds) {
      Objects.requireNonNull(ds, "ds is null");
      if (!this.disposed) {
         synchronized (this) {
            if (!this.disposed) {
               List<Disposable> set = this.resources;
               if (set == null) {
                  set = new LinkedList<>();
                  this.resources = set;
               }

               for (Disposable d : ds) {
                  Objects.requireNonNull(d, "d is null");
                  set.add(d);
               }

               return true;
            }
         }
      }

      for (Disposable d : ds) {
         d.dispose();
      }

      return false;
   }

   @Override
   public boolean remove(Disposable d) {
      if (this.delete(d)) {
         d.dispose();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean delete(Disposable d) {
      Objects.requireNonNull(d, "Disposable item is null");
      if (this.disposed) {
         return false;
      }

      synchronized (this) {
         if (this.disposed) {
            return false;
         }

         List<Disposable> set = this.resources;
         return set != null && set.remove(d);
      }
   }

   public void clear() {
      if (!this.disposed) {
         List<Disposable> set;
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

   void dispose(List<Disposable> set) {
      if (set != null) {
         List<Throwable> errors = null;

         for (Disposable o : set) {
            try {
               o.dispose();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               if (errors == null) {
                  errors = new ArrayList<>();
               }

               errors.add(ex);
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
