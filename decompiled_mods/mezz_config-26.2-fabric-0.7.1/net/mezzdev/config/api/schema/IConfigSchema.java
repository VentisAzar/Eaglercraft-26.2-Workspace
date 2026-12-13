package net.mezzdev.config.api.schema;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.mezzdev.config.api.schema.category.IConfigCategory;
import net.mezzdev.config.api.schema.category.IConfigEditorCategory;
import net.mezzdev.config.api.schema.update.IConfigBatchUpdater;
import net.mezzdev.config.api.value.change.IAppliedConfigValueChange;
import net.mezzdev.config.api.value.change.IConfigValueBatchChangeListener;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigSchema {
   String getId();

   String getModId();

   ConfigSchemaType getType();

   boolean isActive();

   Optional<Path> getPath();

   @Unmodifiable List<? extends IConfigCategory> getCategories();

   @Unmodifiable List<? extends IConfigEditorCategory> getEditorCategories();

   @Unmodifiable List<? extends IAppliedConfigValueChange<?>> batchUpdate(Consumer<IConfigBatchUpdater> var1);

   Runnable addBatchListener(IConfigValueBatchChangeListener var1);

   Runnable addPendingBatchListener(IConfigValueBatchChangeListener var1);
}
