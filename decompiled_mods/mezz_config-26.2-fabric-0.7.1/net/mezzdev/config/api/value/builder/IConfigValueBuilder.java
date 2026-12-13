package net.mezzdev.config.api.value.builder;

import java.util.function.Function;
import net.mezzdev.config.api.schema.builder.IConfigEditorCategoryBuilder;
import net.mezzdev.config.api.value.IConfigValue;
import net.mezzdev.config.api.value.editor.ConfigValueEditMode;
import net.mezzdev.config.api.value.editor.ConfigValueRestartRequirement;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigValueBuilder<T> {
   IConfigValueBuilder<T> setEditMode(ConfigValueEditMode var1);

   IConfigValueBuilder<T> setRestartRequirement(ConfigValueRestartRequirement var1);

   IConfigValueBuilder<T> addEditorCategory(IConfigEditorCategoryBuilder var1);

   IConfigValueBuilder<T> addLegacyName(String var1);

   IConfigValueBuilder<T> addLegacyValue(String var1, String var2);

   <U> IConfigValueBuilder<T> addLegacyValueMigration(String var1, String var2, IConfigValueSerializer<U> var3, Function<U, T> var4);

   IConfigValue<T> build();
}
