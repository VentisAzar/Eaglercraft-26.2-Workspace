package net.mezzdev.config.serializers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.mezzdev.config.api.value.serializer.ConfigValueRange;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public final class LongSerializer implements IConfigValueSerializer<Long> {
   private final ConfigValueRange<Long> range;

   public LongSerializer(long min, long max) {
      if (min > max) {
         throw new IllegalArgumentException("min must be less than or equal to max.");
      }

      this.range = new ConfigValueRange<>(min, max);
   }

   @Override
   public Class<Long> getValueClass() {
      return Long.class;
   }

   @Override
   public Optional<ConfigValueRange<Long>> getRange() {
      return Optional.of(this.range);
   }

   public String serialize(Long value) {
      return value.toString();
   }

   public DeserializeResult<Long> deserialize(String string) {
      string = string.trim();

      try {
         long value = Long.parseLong(string);
         if (!this.isValid(value)) {
            String errorMessage = "Invalid long. Must be: " + this.getValidValuesDescription();
            return DeserializeResult.failure(errorMessage);
         } else {
            return DeserializeResult.success(value);
         }
      } catch (NumberFormatException e) {
         String errorMessage = "Unable to parse long: '%s' with error:\n%s".formatted(string, e.getMessage());
         return DeserializeResult.failure(errorMessage);
      }
   }

   @Override
   public String getValidValuesDescription() {
      long min = this.range.min();
      long max = this.range.max();
      if (min == Long.MIN_VALUE && max == Long.MAX_VALUE) {
         return "Any long";
      } else {
         return max == Long.MAX_VALUE ? "Any long greater than or equal to %s".formatted(min) : "A long in the range [%s, %s] (inclusive)".formatted(min, max);
      }
   }

   public boolean isValid(@Nullable Long value) {
      return value != null && value >= this.range.min() && value <= this.range.max();
   }

   @Override
   public Optional<List<Long>> getAllValidValues() {
      long min = this.range.min();
      long max = this.range.max();
      List<Long> values = new ArrayList<>();
      long value = min;

      while (true) {
         values.add(value);
         if (value == max) {
            if (values.size() < 20) {
               return Optional.of(List.copyOf(values));
            }

            return Optional.empty();
         }

         if (values.size() >= 20 || value == Long.MAX_VALUE) {
            return Optional.empty();
         }

         value++;
      }
   }
}
