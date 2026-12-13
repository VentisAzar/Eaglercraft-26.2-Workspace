package net.mezzdev.config.serializers;

import java.util.Optional;
import net.mezzdev.config.api.value.serializer.ConfigValueRange;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public final class DoubleSerializer implements IConfigValueSerializer<Double> {
   private final ConfigValueRange<Double> range;

   public DoubleSerializer(double min, double max) {
      if (!Double.isFinite(min) || !Double.isFinite(max)) {
         throw new IllegalArgumentException("min and max must be finite.");
      }

      if (min > max) {
         throw new IllegalArgumentException("min must be less than or equal to max.");
      }

      this.range = new ConfigValueRange<>(min, max);
   }

   @Override
   public Class<Double> getValueClass() {
      return Double.class;
   }

   @Override
   public Optional<ConfigValueRange<Double>> getRange() {
      return Optional.of(this.range);
   }

   public String serialize(Double value) {
      return value.toString();
   }

   public DeserializeResult<Double> deserialize(String string) {
      string = string.trim();

      try {
         double value = Double.parseDouble(string);
         if (!this.isValid(value)) {
            String errorMessage = "Invalid double. Must be: " + this.getValidValuesDescription();
            return DeserializeResult.failure(errorMessage);
         } else {
            return DeserializeResult.success(value);
         }
      } catch (NumberFormatException e) {
         String errorMessage = "Unable to parse double: '%s' with error:\n%s".formatted(string, e.getMessage());
         return DeserializeResult.failure(errorMessage);
      }
   }

   @Override
   public String getValidValuesDescription() {
      double min = this.range.min();
      double max = this.range.max();
      if (min == -Double.MAX_VALUE && max == Double.MAX_VALUE) {
         return "Any finite double";
      } else {
         return max == Double.MAX_VALUE
            ? "Any finite double greater than or equal to %s".formatted(min)
            : "A finite double in the range [%s, %s] (inclusive)".formatted(min, max);
      }
   }

   public boolean isValid(@Nullable Double value) {
      return value != null && Double.isFinite(value) && value >= this.range.min() && value <= this.range.max();
   }
}
