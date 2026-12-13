package com.seibel.distanthorizons.coreapi.DependencyInjection;

import com.seibel.distanthorizons.api.interfaces.override.IDhApiOverrideable;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IOverrideInjector;
import com.seibel.distanthorizons.coreapi.util.StringUtil;
import java.util.HashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class OverrideInjector implements IOverrideInjector<IDhApiOverrideable> {
   public static final OverrideInjector INSTANCE = new OverrideInjector();
   private final HashMap<Class<? extends IDhApiOverrideable>, OverridePriorityListContainer> overrideContainerByInterface = new HashMap<>();
   private final String corePackagePath;
   private final ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock();

   public OverrideInjector() {
      String thisPackageName = this.getClass().getPackage().getName();
      int secondPackageEndingIndex = StringUtil.nthIndexOf(thisPackageName, ".", 3);
      this.corePackagePath = thisPackageName.substring(0, secondPackageEndingIndex);
   }

   public OverrideInjector(String newCorePackagePath) {
      this.corePackagePath = newCorePackagePath;
   }

   @Override
   public void bind(Class<? extends IDhApiOverrideable> dependencyInterface, IDhApiOverrideable dependencyImplementation) throws IllegalStateException, IllegalArgumentException {
      this.readWriteLock.writeLock().lock();

      try {
         OverridePriorityListContainer overrideContainer = this.overrideContainerByInterface.get(dependencyInterface);
         if (overrideContainer == null) {
            overrideContainer = new OverridePriorityListContainer();
            this.overrideContainerByInterface.put(dependencyInterface, overrideContainer);
         }

         if (dependencyImplementation.getPriority() == -1) {
            String packageName = dependencyImplementation.getClass().getPackage().getName();
            if (!packageName.startsWith(this.corePackagePath)) {
               throw new IllegalArgumentException("Only Distant Horizons internal objects can use the Override Priority [-1]. Please use a higher number.");
            }
         } else if (dependencyImplementation.getPriority() < 0) {
            throw new IllegalArgumentException(
               "Invalid priority value [" + dependencyImplementation.getPriority() + "], override priorities must be [" + 0 + "] or greater."
            );
         }

         IDhApiOverrideable existingOverride = overrideContainer.getOverrideWithPriority(dependencyImplementation.getPriority());
         if (existingOverride != null) {
            overrideContainer.removeOverride(existingOverride);
         }

         overrideContainer.addOverride(dependencyImplementation);
      } finally {
         this.readWriteLock.writeLock().unlock();
      }
   }

   @Override
   public void unbind(Class<? extends IDhApiOverrideable> dependencyInterface, IDhApiOverrideable dependencyImplementation) {
      this.readWriteLock.writeLock().lock();

      try {
         OverridePriorityListContainer overrideContainer = this.overrideContainerByInterface.get(dependencyInterface);
         if (overrideContainer != null) {
            overrideContainer.removeOverride(dependencyImplementation);
         }
      } finally {
         this.readWriteLock.writeLock().unlock();
      }
   }

   @Override
   public void unbindAll(Class<? extends IDhApiOverrideable> dependencyInterface) {
      this.readWriteLock.writeLock().lock();

      try {
         OverridePriorityListContainer overrideContainer = this.overrideContainerByInterface.get(dependencyInterface);
         if (overrideContainer != null) {
            overrideContainer.clear();
         }
      } finally {
         this.readWriteLock.writeLock().unlock();
      }
   }

   @Override
   public <T extends IDhApiOverrideable> T get(Class<T> interfaceClass) throws ClassCastException {
      this.readWriteLock.readLock().lock();

      try {
         OverridePriorityListContainer overrideContainer = this.overrideContainerByInterface.get(interfaceClass);
         return (T)(overrideContainer != null ? overrideContainer.getOverrideWithHighestPriority() : null);
      } finally {
         this.readWriteLock.readLock().unlock();
      }
   }

   @Override
   public <T extends IDhApiOverrideable> T get(Class<T> interfaceClass, int priority) throws ClassCastException {
      this.readWriteLock.readLock().lock();

      try {
         OverridePriorityListContainer overrideContainer = this.overrideContainerByInterface.get(interfaceClass);
         return (T)(overrideContainer != null ? overrideContainer.getOverrideWithPriority(priority) : null);
      } finally {
         this.readWriteLock.readLock().unlock();
      }
   }

   @Override
   public void clear() {
      this.readWriteLock.writeLock().lock();

      try {
         this.overrideContainerByInterface.clear();
      } finally {
         this.readWriteLock.writeLock().unlock();
      }
   }
}
