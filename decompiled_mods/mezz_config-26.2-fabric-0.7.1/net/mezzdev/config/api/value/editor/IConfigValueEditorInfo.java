package net.mezzdev.config.api.value.editor;

import java.util.List;
import net.mezzdev.config.api.schema.category.IConfigEditorCategory;
import net.mezzdev.config.api.value.change.IConfigValueBatchChangeListener;
import net.mezzdev.config.api.value.change.IConfigValueChangeListener;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigValueEditorInfo<T> {
   T getPendingValue();

   T getDefaultValue();

   String getName();

   String getLocalizationKey();

   default String getDescriptionLocalizationKey() {
      return this.getLocalizationKey() + ".description";
   }

   ConfigValueEditMode getEditMode();

   ConfigValueRestartRequirement getRestartRequirement();

   @Unmodifiable List<? extends IConfigEditorCategory> getEditorCategories();

   Runnable addPendingListener(IConfigValueChangeListener<T> var1);

   Runnable addPendingBatchListener(IConfigValueBatchChangeListener var1);

   IConfigValueSerializer<T> getSerializer();
}
