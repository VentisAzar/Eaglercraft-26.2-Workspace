package net.mezzdev.config.api.value.serializer;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface IDeserializeResult<T> {
   static <T> IDeserializeResult<T> success(T result) {
      return create(Objects.requireNonNull(result, "result"), List.of());
   }

   static <T> IDeserializeResult<T> partialSuccess(T result, String diagnostic) {
      return partialSuccess(result, List.of(Objects.requireNonNull(diagnostic, "diagnostic")));
   }

   static <T> IDeserializeResult<T> partialSuccess(T result, List<String> diagnostics) {
      return create(Objects.requireNonNull(result, "result"), requireDiagnostics(diagnostics, "Partial"));
   }

   static <T> IDeserializeResult<T> failure(String diagnostic) {
      return failure(List.of(Objects.requireNonNull(diagnostic, "diagnostic")));
   }

   static <T> IDeserializeResult<T> failure(List<String> diagnostics) {
      return create(null, requireDiagnostics(diagnostics, "Failed"));
   }

   private static List<String> requireDiagnostics(List<String> diagnostics, String outcome) {
      List<String> diagnosticsCopy = List.copyOf(Objects.requireNonNull(diagnostics, "diagnostics"));
      if (diagnosticsCopy.isEmpty()) {
         throw new IllegalArgumentException(outcome + " results must have at least one diagnostic.");
      } else if (diagnosticsCopy.stream().anyMatch(String::isBlank)) {
         throw new IllegalArgumentException("Diagnostics must not be blank.");
      } else {
         return diagnosticsCopy;
      }
   }

   private static <T> IDeserializeResult<T> create(@Nullable T result, final List<String> diagnostics) {
      final Optional<T> optionalResult = Optional.ofNullable(result);
      return new IDeserializeResult<T>() {
         @Override
         public Optional<T> getResult() {
            return optionalResult;
         }

         @Override
         public @Unmodifiable List<String> getDiagnostics() {
            return diagnostics;
         }
      };
   }

   Optional<T> getResult();

   @Unmodifiable List<String> getDiagnostics();
}
