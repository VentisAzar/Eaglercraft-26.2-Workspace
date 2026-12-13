package ca.fxco.moreculling.api.config;

import java.util.Optional;
import java.util.function.BooleanSupplier;

public record OptionOverride(String reason, BooleanSupplier canChange, Optional<Object> newValue) {
   public OptionOverride(String reason, BooleanSupplier canChange) {
      this(reason, canChange, Optional.empty());
   }
}
