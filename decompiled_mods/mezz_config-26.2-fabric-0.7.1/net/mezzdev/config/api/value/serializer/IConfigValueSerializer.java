package net.mezzdev.config.api.value.serializer;

import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.Unmodifiable;

public interface IConfigValueSerializer<T> {
   Class<? extends T> getValueClass();

   String serialize(T var1);

   IDeserializeResult<T> deserialize(String var1);

   boolean isValid(T var1);

   default Optional<ConfigValueRange<T>> getRange() {
      return Optional.empty();
   }

   default @Unmodifiable Optional<List<T>> getAllValidValues() {
      return Optional.empty();
   }

   String getValidValuesDescription();
}
