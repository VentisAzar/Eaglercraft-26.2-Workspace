package com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection;

import java.util.ArrayList;

public interface IDependencyInjector<BindableType extends IBindable> {
   void bind(Class<? extends BindableType> var1, BindableType var2) throws IllegalStateException, IllegalArgumentException;

   boolean checkIfClassImplements(Class<?> var1, Class<?> var2);

   boolean checkIfClassExtends(Class<?> var1, Class<?> var2);

   <T extends BindableType> T get(Class<T> var1) throws ClassCastException;

   <T extends BindableType> ArrayList<T> getAll(Class<T> var1) throws ClassCastException;

   <T extends BindableType> T get(Class<T> var1, boolean var2) throws ClassCastException;

   void clear();

   void runDelayedSetup();
}
