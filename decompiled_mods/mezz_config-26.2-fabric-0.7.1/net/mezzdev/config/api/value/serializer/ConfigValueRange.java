package net.mezzdev.config.api.value.serializer;

import java.util.Objects;

public record ConfigValueRange<T>(T min, T max) {
   public ConfigValueRange {
      Objects.requireNonNull(min, "min");
      Objects.requireNonNull(max, "max");
   }
}
