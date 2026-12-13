package net.mezzdev.config.api.value.change;

import java.util.List;

@FunctionalInterface
public interface IConfigValueBatchChangeListener {
   void onConfigValuesChanged(List<? extends IAppliedConfigValueChange<?>> var1);
}
