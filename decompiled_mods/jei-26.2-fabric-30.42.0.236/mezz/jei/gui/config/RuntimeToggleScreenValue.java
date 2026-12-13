package mezz.jei.gui.config;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.gui.api.ConfigValueApplyMode;
import net.mezzdev.config.gui.api.IConfigScreenValue;

final class RuntimeToggleScreenValue implements IConfigScreenValue<Boolean> {
   private final String name;
   private final String localizationKey;
   private final boolean defaultValue;
   private final BooleanSupplier valueSupplier;
   private final Consumer<Boolean> valueSetter;
   private final Function<Consumer<Boolean>, Runnable> listenerRegistrar;
   private final IConfigValueSerializer<Boolean> serializer;

   RuntimeToggleScreenValue(
      String name,
      String localizationKey,
      boolean defaultValue,
      BooleanSupplier valueSupplier,
      Consumer<Boolean> valueSetter,
      Function<Consumer<Boolean>, Runnable> listenerRegistrar,
      IConfigValueSerializer<Boolean> serializer
   ) {
      this.name = name;
      this.localizationKey = localizationKey;
      this.defaultValue = defaultValue;
      this.valueSupplier = valueSupplier;
      this.valueSetter = valueSetter;
      this.listenerRegistrar = listenerRegistrar;
      this.serializer = serializer;
   }

   public String getName() {
      return this.name;
   }

   public String getLocalizationKey() {
      return this.localizationKey;
   }

   public Boolean getValue() {
      return this.valueSupplier.getAsBoolean();
   }

   public Boolean getDefaultValue() {
      return this.defaultValue;
   }

   public boolean set(Boolean value) {
      if (value != null && this.serializer.isValid(value)) {
         if (this.valueSupplier.getAsBoolean() == value) {
            return false;
         }

         this.valueSetter.accept(value);
         return this.valueSupplier.getAsBoolean() == value;
      } else {
         throw new IllegalArgumentException("Invalid value for " + this.name + ": " + value);
      }
   }

   public Runnable addListener(Consumer<Boolean> listener) {
      return this.listenerRegistrar.apply(listener);
   }

   public ConfigValueApplyMode getApplyMode() {
      return ConfigValueApplyMode.IMMEDIATE;
   }

   public IConfigValueSerializer<Boolean> getSerializer() {
      return this.serializer;
   }
}
