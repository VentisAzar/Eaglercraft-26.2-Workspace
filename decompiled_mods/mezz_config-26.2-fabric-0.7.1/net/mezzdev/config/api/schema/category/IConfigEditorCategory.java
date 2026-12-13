package net.mezzdev.config.api.schema.category;

import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigEditorCategory {
   String getName();

   String getLocalizationKey();

   default String getDescriptionLocalizationKey() {
      return this.getLocalizationKey() + ".description";
   }
}
