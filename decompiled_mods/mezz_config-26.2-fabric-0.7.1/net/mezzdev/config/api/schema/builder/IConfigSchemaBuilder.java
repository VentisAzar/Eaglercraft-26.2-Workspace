package net.mezzdev.config.api.schema.builder;

import java.nio.file.Path;
import java.util.List;
import net.mezzdev.config.api.migration.IConfigMigrator;
import net.mezzdev.config.api.schema.IConfigSchema;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigSchemaBuilder {
   IConfigCategoryBuilder addCategory(String var1);

   IConfigEditorCategoryBuilder addEditorCategory(String var1);

   IConfigSchemaBuilder setLegacySources(List<Path> var1);

   IConfigSchemaBuilder setLegacyMigration(List<Path> var1, IConfigMigrator var2);

   IConfigSchema build();
}
