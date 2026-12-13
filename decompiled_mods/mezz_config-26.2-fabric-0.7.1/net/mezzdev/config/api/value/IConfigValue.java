package net.mezzdev.config.api.value;

import net.mezzdev.config.api.value.change.IConfigValueBatchChangeListener;
import net.mezzdev.config.api.value.change.IConfigValueChangeListener;
import net.mezzdev.config.api.value.editor.IConfigValueEditorInfo;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigValue<T> {
   T get();

   boolean set(T var1);

   Runnable addListener(IConfigValueChangeListener<T> var1);

   Runnable addBatchListener(IConfigValueBatchChangeListener var1);

   IConfigValueEditorInfo<T> getEditorInfo();
}
