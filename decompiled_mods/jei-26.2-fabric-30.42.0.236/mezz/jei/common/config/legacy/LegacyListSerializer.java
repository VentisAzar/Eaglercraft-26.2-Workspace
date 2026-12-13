package mezz.jei.common.config.legacy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.mezzdev.config.api.value.serializer.ConfigListOrdering;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;

public final class LegacyListSerializer<T> implements IConfigListValueSerializer<T> {
   private final IConfigValueSerializer<T> elementSerializer;
   private final ConfigListOrdering ordering;

   public LegacyListSerializer(IConfigValueSerializer<T> elementSerializer, ConfigListOrdering ordering) {
      this.elementSerializer = Objects.requireNonNull(elementSerializer);
      this.ordering = Objects.requireNonNull(ordering);
   }

   public String serialize(List<T> values) {
      return values.stream().<CharSequence>map(this.elementSerializer::serialize).collect(Collectors.joining(", "));
   }

   public IDeserializeResult<List<T>> deserialize(String string) {
      string = string.trim();
      if (string.startsWith("[")) {
         if (!string.endsWith("]")) {
            return IDeserializeResult.failure("Legacy lists must have no brackets, or be wrapped in [ and ].");
         }

         string = string.substring(1, string.length() - 1);
      }

      List<String> diagnostics = new ArrayList<>();
      List<T> results = Arrays.stream(string.split(","))
         .map(String::trim)
         .filter(value -> !value.isEmpty())
         .<IDeserializeResult>map(this.elementSerializer::deserialize)
         .<T>mapMulti((result, consumer) -> {
            result.getResult().ifPresent((Consumer<? super T>)consumer);
            diagnostics.addAll(result.getDiagnostics());
         })
         .toList();
      if (diagnostics.isEmpty()) {
         return (R)IDeserializeResult.success(results);
      } else {
         return (R)(results.isEmpty() ? IDeserializeResult.failure(diagnostics) : IDeserializeResult.partialSuccess(results, diagnostics));
      }
   }

   public boolean isValid(List<T> values) {
      return values != null && values.stream().allMatch(this.elementSerializer::isValid);
   }

   public String getValidValuesDescription() {
      return "A list containing values of:\n%s".formatted(this.elementSerializer.getValidValuesDescription());
   }

   public ConfigListOrdering getOrdering() {
      return this.ordering;
   }

   public IConfigValueSerializer<T> getElementSerializer() {
      return this.elementSerializer;
   }
}
