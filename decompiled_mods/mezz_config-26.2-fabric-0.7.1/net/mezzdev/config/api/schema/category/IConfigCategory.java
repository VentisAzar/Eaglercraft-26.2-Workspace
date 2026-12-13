package net.mezzdev.config.api.schema.category;

import java.util.List;
import net.mezzdev.config.api.value.IConfigValue;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigCategory extends IConfigEditorCategory {
   @Unmodifiable List<? extends IConfigValue<?>> getConfigValues();
}
