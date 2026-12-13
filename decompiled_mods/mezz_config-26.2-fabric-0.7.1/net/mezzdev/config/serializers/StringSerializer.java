package net.mezzdev.config.serializers;

import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public final class StringSerializer implements IConfigValueSerializer<String> {
   public static final StringSerializer INSTANCE = new StringSerializer();

   private StringSerializer() {
   }

   @Override
   public Class<String> getValueClass() {
      return String.class;
   }

   public String serialize(String value) {
      return value;
   }

   public DeserializeResult<String> deserialize(String string) {
      return DeserializeResult.success(string);
   }

   public boolean isValid(@Nullable String value) {
      return value != null;
   }

   @Override
   public String getValidValuesDescription() {
      return "Any string";
   }
}
