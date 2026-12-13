package com.seibel.distanthorizons.api.interfaces.config;

import java.util.function.Consumer;

public interface IDhApiConfigValue<T> {
   T getValue();

   T getTrueValue();

   T getApiValue();

   @Deprecated
   boolean setValue(T var1);

   boolean setValue(T var1, String var2);

   boolean clearValue();

   boolean getCanBeOverrodeByApi();

   T getDefaultValue();

   T getMaxValue();

   T getMinValue();

   void addChangeListener(Consumer<T> var1);
}
