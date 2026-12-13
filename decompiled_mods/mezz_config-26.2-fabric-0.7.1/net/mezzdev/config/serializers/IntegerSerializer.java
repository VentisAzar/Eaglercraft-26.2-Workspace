package net.mezzdev.config.serializers;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.mezzdev.config.api.value.serializer.ConfigValueRange;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public final class IntegerSerializer implements IConfigValueSerializer<Integer> {
   private final ConfigValueRange<Integer> range;

   public IntegerSerializer(int min, int max) {
      if (min > max) {
         throw new IllegalArgumentException("min must be less than or equal to max.");
      }

      this.range = new ConfigValueRange<>(min, max);
   }

   @Override
   public Class<Integer> getValueClass() {
      return Integer.class;
   }

   @Override
   public Optional<ConfigValueRange<Integer>> getRange() {
      return Optional.of(this.range);
   }

   public String serialize(Integer value) {
      return value.toString();
   }

   public DeserializeResult<Integer> deserialize(String string) {
      string = string.trim();

      try {
         int value = Integer.parseInt(string);
         if (!this.isValid(value)) {
            String errorMessage = "Invalid integer. Must be: " + this.getValidValuesDescription();
            return DeserializeResult.failure(errorMessage);
         } else {
            return DeserializeResult.success(value);
         }
      } catch (NumberFormatException e) {
         String errorMessage = "Unable to parse int: '%s' with error:\n%s".formatted(string, e.getMessage());
         return DeserializeResult.failure(errorMessage);
      }
   }

   @Override
   public String getValidValuesDescription() {
      int min = this.range.min();
      int max = this.range.max();
      if (min == Integer.MIN_VALUE && max == Integer.MAX_VALUE) {
         return "Any integer";
      } else {
         return max == Integer.MAX_VALUE
            ? "Any integer greater than or equal to %s".formatted(min)
            : "An integer in the range [%s, %s] (inclusive)".formatted(min, max);
      }
   }

   public boolean isValid(@Nullable Integer value) {
      return value != null && value >= this.range.min() && value <= this.range.max();
   }

   @Override
   public Optional<List<Integer>> getAllValidValues() {
      int min = this.range.min();
      int max = this.range.max();
      int count = max - min + 1;
      if (count > 0 && count < 20) {
         List<Integer> values = IntStream.rangeClosed(min, max).boxed().toList();
         return Optional.of(values);
      } else {
         return Optional.empty();
      }
   }
}
