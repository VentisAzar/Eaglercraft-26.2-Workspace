package net.mezzdev.config.api;

import java.nio.file.Path;
import java.util.Comparator;
import net.mezzdev.config.api.schema.builder.IConfigSchemaBuilder;
import net.mezzdev.config.api.sorting.ISortingConfig;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigRegistration {
   IConfigSchemaBuilder createClientSchemaBuilder(String var1, String var2);

   IConfigSchemaBuilder createClientSchemaBuilder(Path var1, String var2);

   IConfigSchemaBuilder createServerSchemaBuilder(String var1, String var2);

   IConfigSchemaBuilder createClientPerWorldSchemaBuilder(String var1, String var2);

   ISortingConfig<String> createSortingConfig(String var1, Comparator<String> var2, boolean var3);

   <T> ISortingConfig<T> createSortingConfig(String var1, IConfigValueSerializer<T> var2, Comparator<T> var3, boolean var4);
}
