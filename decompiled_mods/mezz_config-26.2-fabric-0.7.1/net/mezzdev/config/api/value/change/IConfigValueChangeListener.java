package net.mezzdev.config.api.value.change;

@FunctionalInterface
public interface IConfigValueChangeListener<T> {
   void onConfigValueChanged(IAppliedConfigValueChange<T> var1);
}
