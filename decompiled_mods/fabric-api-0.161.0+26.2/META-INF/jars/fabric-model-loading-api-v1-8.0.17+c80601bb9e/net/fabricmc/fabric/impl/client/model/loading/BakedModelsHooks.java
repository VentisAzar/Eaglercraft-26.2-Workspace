package net.fabricmc.fabric.impl.client.model.loading;

import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import org.jspecify.annotations.Nullable;

public interface BakedModelsHooks {
   @Nullable Map<ExtraModelKey<?>, ?> fabric_getExtraModels();

   void fabric_setExtraModels(@Nullable Map<ExtraModelKey<?>, ?> var1);
}
