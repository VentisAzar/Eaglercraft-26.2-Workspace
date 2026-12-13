package net.mezzdev.config.value;

public interface ConfigValueOwner {
   <T> T getEffectiveValue(ConfigValue<T> var1);

   <T> T getPendingValue(ConfigValue<T> var1);

   <T> boolean setValue(ConfigValue<T> var1, T var2);

   void markDirty();
}
