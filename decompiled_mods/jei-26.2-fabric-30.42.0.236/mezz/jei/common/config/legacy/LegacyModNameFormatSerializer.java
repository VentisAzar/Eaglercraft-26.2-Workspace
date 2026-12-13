package mezz.jei.common.config.legacy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import net.minecraft.ChatFormatting;
import org.jspecify.annotations.Nullable;

public final class LegacyModNameFormatSerializer implements IConfigListValueSerializer<ChatFormatting> {
   private final List<ChatFormatting> validValues;
   private final IConfigValueSerializer<ChatFormatting> elementSerializer;

   public LegacyModNameFormatSerializer(List<ChatFormatting> validValues) {
      this.validValues = List.copyOf(Objects.requireNonNull(validValues));
      this.elementSerializer = new LegacyModNameFormatSerializer.ChatFormattingSerializer();
   }

   public IConfigValueSerializer<ChatFormatting> getElementSerializer() {
      return this.elementSerializer;
   }

   public String serialize(List<ChatFormatting> values) {
      return values.stream().<CharSequence>map(this.elementSerializer::serialize).collect(Collectors.joining(", "));
   }

   public IDeserializeResult<List<ChatFormatting>> deserialize(String string) {
      String value = normalizeSerializedValue(string);
      if (value.isEmpty()) {
         return IDeserializeResult.success(List.of());
      } else {
         String separator = getListSeparator(value);
         List<String> diagnostics = new ArrayList<>();
         List<ChatFormatting> results = Arrays.stream(value.split(separator))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .<IDeserializeResult>map(this.elementSerializer::deserialize)
            .<ChatFormatting>mapMulti((result, consumer) -> {
               result.getResult().ifPresent((Consumer<? super ChatFormatting>)consumer);
               diagnostics.addAll(result.getDiagnostics());
            })
            .toList();
         if (diagnostics.isEmpty()) {
            return (R)IDeserializeResult.success(results);
         } else {
            return (R)(results.isEmpty() ? IDeserializeResult.failure(diagnostics) : IDeserializeResult.partialSuccess(results, diagnostics));
         }
      }
   }

   public boolean isValid(List<ChatFormatting> values) {
      return values.stream().allMatch(this.elementSerializer::isValid);
   }

   public String getValidValuesDescription() {
      return "A comma-separated list containing values of:\n%s".formatted(this.elementSerializer.getValidValuesDescription());
   }

   private static String getListSeparator(String value) {
      return value.contains(",") ? "," : "\\s+";
   }

   private static String normalizeSerializedValue(String value) {
      value = value.trim();
      if (value.startsWith("[") && value.endsWith("]")) {
         value = value.substring(1, value.length() - 1).trim();
      }

      if (value.startsWith("\"") && value.endsWith("\"")) {
         value = value.substring(1, value.length() - 1).trim();
      }

      return value;
   }

   private final class ChatFormattingSerializer implements IConfigValueSerializer<ChatFormatting> {
      public String serialize(ChatFormatting value) {
         return value.name();
      }

      public IDeserializeResult<ChatFormatting> deserialize(String string) {
         String value = LegacyModNameFormatSerializer.normalizeSerializedValue(string);
         ChatFormatting chatFormatting = Arrays.stream(ChatFormatting.values())
            .filter(formatting -> formatting.name().equalsIgnoreCase(value))
            .findFirst()
            .orElse(null);
         if (chatFormatting == null) {
            return IDeserializeResult.failure("No Chat Formatting found for name: '%s'".formatted(value));
         } else {
            return !this.isValid(chatFormatting)
               ? IDeserializeResult.failure("Chat Formatting '%s' is not valid".formatted(value))
               : IDeserializeResult.success(chatFormatting);
         }
      }

      public boolean isValid(@Nullable ChatFormatting value) {
         return LegacyModNameFormatSerializer.this.validValues.contains(value);
      }

      public Optional<List<ChatFormatting>> getAllValidValues() {
         return Optional.of(LegacyModNameFormatSerializer.this.validValues);
      }

      public String getValidValuesDescription() {
         return LegacyModNameFormatSerializer.this.validValues.stream().map(Enum::name).collect(Collectors.joining(", "));
      }
   }
}
