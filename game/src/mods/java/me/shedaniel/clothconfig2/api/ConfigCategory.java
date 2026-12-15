package me.shedaniel.clothconfig2.api;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public interface ConfigCategory {
   Component getCategoryKey();

   @Deprecated
   List<Object> getEntries();

   ConfigCategory addEntry(AbstractConfigListEntry var1);

   ConfigCategory setCategoryBackground(Identifier var1);

   void setBackground(@Nullable Identifier var1);

   @Nullable
   Identifier getBackground();

   @Nullable
   Supplier<Optional<FormattedText[]>> getDescription();

   void setDescription(@Nullable Supplier<Optional<FormattedText[]>> var1);

   default void setDescription(@Nullable FormattedText[] description) {
      this.setDescription(() -> Optional.ofNullable(description));
   }

   void removeCategory();
}
