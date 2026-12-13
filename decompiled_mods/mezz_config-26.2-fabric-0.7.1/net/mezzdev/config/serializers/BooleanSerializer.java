package net.mezzdev.config.serializers;

import java.util.List;
import java.util.Optional;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public final class BooleanSerializer implements IConfigValueSerializer<Boolean> {
   public static final BooleanSerializer INSTANCE = new BooleanSerializer();

   private BooleanSerializer() {
   }

   @Override
   public Class<Boolean> getValueClass() {
      return Boolean.class;
   }

   public String serialize(Boolean value) {
      return value.toString();
   }

   public DeserializeResult<Boolean> deserialize(String string) {
      string = string.trim();
      if ("true".equalsIgnoreCase(string)) {
         return DeserializeResult.success(true);
      } else {
         return "false".equalsIgnoreCase(string) ? DeserializeResult.success(false) : DeserializeResult.failure("string must be 'true' or 'false'");
      }
   }

   @Override
   public String getValidValuesDescription() {
      return "[true, false]";
   }

   public boolean isValid(@Nullable Boolean value) {
      return value != null;
   }

   @Override
   public Optional<List<Boolean>> getAllValidValues() {
      return Optional.of(List.of(true, false));
   }
}
