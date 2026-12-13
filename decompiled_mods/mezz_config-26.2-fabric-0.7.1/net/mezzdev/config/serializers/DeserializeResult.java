package net.mezzdev.config.serializers;

import java.util.List;
import java.util.Optional;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public final class DeserializeResult<T> implements IDeserializeResult<T> {
   @Nullable
   private final T result;
   private final List<String> diagnostics;

   private DeserializeResult(IDeserializeResult<T> result) {
      this.result = result.getResult().orElse(null);
      this.diagnostics = result.getDiagnostics();
   }

   public static <T> DeserializeResult<T> success(T result) {
      return new DeserializeResult<>(IDeserializeResult.success(result));
   }

   public static <T> DeserializeResult<T> partialSuccess(T result, List<String> diagnostics) {
      return new DeserializeResult<>(IDeserializeResult.partialSuccess(result, diagnostics));
   }

   public static <T> DeserializeResult<T> failure(String diagnostic) {
      return new DeserializeResult<>(IDeserializeResult.failure(diagnostic));
   }

   public static <T> DeserializeResult<T> failure(List<String> diagnostics) {
      return new DeserializeResult<>(IDeserializeResult.failure(diagnostics));
   }

   @Override
   public Optional<T> getResult() {
      return Optional.ofNullable(this.result);
   }

   @Override
   public @Unmodifiable List<String> getDiagnostics() {
      return this.diagnostics;
   }
}
