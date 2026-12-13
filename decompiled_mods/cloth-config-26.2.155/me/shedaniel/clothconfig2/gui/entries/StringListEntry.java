package me.shedaniel.clothconfig2.gui.entries;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.Internal;

public class StringListEntry extends TextFieldListEntry<String> {
   @Deprecated
   @Internal
   public StringListEntry(Component fieldName, String value, Component resetButtonKey, Supplier<String> defaultValue, Consumer<String> saveConsumer) {
      super(fieldName, value, resetButtonKey, defaultValue);
      this.saveCallback = saveConsumer;
   }

   @Deprecated
   @Internal
   public StringListEntry(
      Component fieldName,
      String value,
      Component resetButtonKey,
      Supplier<String> defaultValue,
      Consumer<String> saveConsumer,
      Supplier<Optional<Component[]>> tooltipSupplier
   ) {
      this(fieldName, value, resetButtonKey, defaultValue, saveConsumer, tooltipSupplier, false);
   }

   @Deprecated
   @Internal
   public StringListEntry(
      Component fieldName,
      String value,
      Component resetButtonKey,
      Supplier<String> defaultValue,
      Consumer<String> saveConsumer,
      Supplier<Optional<Component[]>> tooltipSupplier,
      boolean requiresRestart
   ) {
      super(fieldName, value, resetButtonKey, defaultValue, tooltipSupplier, requiresRestart);
      this.saveCallback = saveConsumer;
   }

   public String getValue() {
      return this.textFieldWidget.getValue();
   }
}
