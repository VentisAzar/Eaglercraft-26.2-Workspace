package net.mezzdev.config.file;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;

public final class ConfigFileValueAdapter {
   private static final int MAX_DIAGNOSTICS = 100;
   private static final int MAX_DIAGNOSTIC_CHARACTERS = 1024;

   private ConfigFileValueAdapter() {
   }

   public static <T> String serialize(IConfigValueSerializer<T> serializer, T value) {
      try {
         return ConfigFileValueCodec.serialize(serializeUnknown(serializer, value));
      } catch (RuntimeException e) {
         throw new IllegalArgumentException(summarize("Config serializer failed to serialize a value: " + getExceptionMessage(e)), e);
      }
   }

   private static JsonElement serializeUnknown(IConfigValueSerializer<?> serializer, Object value) {
      if (!isValidUnknown(serializer, value)) {
         throw new IllegalArgumentException("Config serializer rejected a value that MezzConfig was asked to store.");
      } else if (serializer instanceof IConfigListValueSerializer<?> listSerializer && value instanceof List<?> list) {
         JsonArray array = new JsonArray(list.size());
         list.stream().map(element -> serializeUnknown(listSerializer.getElementSerializer(), element)).forEach(array::add);
         return array;
      } else {
         IConfigValueSerializer<Object> typedSerializer = (IConfigValueSerializer<Object>)serializer;
         String serialized = typedSerializer.serialize(value);
         if (serialized == null) {
            throw new IllegalArgumentException("Config serializer returned null from serialize.");
         } else {
            return new JsonPrimitive(serialized);
         }
      }
   }

   public static <T> IDeserializeResult<T> deserialize(IConfigValueSerializer<T> serializer, JsonElement value) {
      try {
         return normalizeResult(serializer, deserializeUnchecked(serializer, value));
      } catch (RuntimeException e) {
         return IDeserializeResult.failure(summarize("Config serializer failed to deserialize a value: " + getExceptionMessage(e)));
      }
   }

   public static <T> IDeserializeResult<T> deserializeScalar(IConfigValueSerializer<T> serializer, String value) {
      try {
         return normalizeResult(serializer, serializer.deserialize(value));
      } catch (RuntimeException e) {
         return IDeserializeResult.failure(summarize("Config serializer failed to deserialize a value: " + getExceptionMessage(e)));
      }
   }

   private static <T> IDeserializeResult<T> deserializeUnchecked(IConfigValueSerializer<T> serializer, JsonElement value) {
      if (serializer instanceof IConfigListValueSerializer<?> listSerializer) {
         return deserializeList(serializer, listSerializer, value);
      } else {
         return value instanceof JsonPrimitive primitive
            ? serializer.deserialize(primitive.getAsString())
            : IDeserializeResult.failure("Expected a scalar config value.");
      }
   }

   public static <T> void validateRoundTrip(IConfigValueSerializer<T> serializer, T value) {
      String firstSerialized = serializeDirect(serializer, value);
      String secondSerialized = serializeDirect(serializer, value);
      if (!firstSerialized.equals(secondSerialized)) {
         throw new IllegalArgumentException("Config serializer returned different text for the same value.");
      }

      IDeserializeResult<T> directResult = deserializeScalar(serializer, firstSerialized);
      T directValue = requireRoundTripResult(directResult);
      if (!value.equals(directValue)) {
         throw new IllegalArgumentException("Config serializer did not round-trip its value.");
      }

      String storedValue = serialize(serializer, value);
      IDeserializeResult<JsonElement> decodedValue = ConfigFileValueCodec.deserialize(storedValue);
      if (decodedValue.getDiagnostics().isEmpty() && !decodedValue.getResult().isEmpty()) {
         T storedRoundTripValue = requireRoundTripResult(deserialize(serializer, decodedValue.getResult().orElseThrow()));
         if (!value.equals(storedRoundTripValue)) {
            throw new IllegalArgumentException("Config serializer did not round-trip its stored value.");
         }
      } else {
         throw new IllegalArgumentException("Config serializer produced an invalid stored representation.");
      }
   }

   private static <T> String serializeDirect(IConfigValueSerializer<T> serializer, T value) {
      try {
         String serialized = serializer.serialize(value);
         if (serialized == null) {
            throw new IllegalArgumentException("Config serializer returned null from serialize.");
         } else {
            return serialized;
         }
      } catch (RuntimeException e) {
         throw new IllegalArgumentException(summarize("Config serializer failed to serialize a value: " + getExceptionMessage(e)), e);
      }
   }

   private static <T> T requireRoundTripResult(IDeserializeResult<T> result) {
      if (result.getDiagnostics().isEmpty() && !result.getResult().isEmpty()) {
         return result.getResult().orElseThrow();
      }

      String diagnostics = String.join("; ", result.getDiagnostics());
      throw new IllegalArgumentException(summarize("Config serializer could not deserialize its own value: " + diagnostics));
   }

   private static <T> IDeserializeResult<T> normalizeResult(IConfigValueSerializer<T> serializer, IDeserializeResult<T> result) {
      result = Objects.requireNonNull(result, "Config serializer returned null from deserialize.");
      Optional<T> optionalResult = Objects.requireNonNull(result.getResult(), "Deserialization result returned null result state.");
      List<String> rawDiagnostics = Objects.requireNonNull(result.getDiagnostics(), "Deserialization result returned null diagnostics.");
      List<String> diagnostics = new ArrayList<>();

      for (String diagnostic : rawDiagnostics) {
         if (diagnostic != null && !diagnostic.isBlank()) {
            addDiagnostic(diagnostics, diagnostic);
         } else {
            addDiagnostic(diagnostics, "Config serializer returned a null or blank diagnostic.");
         }
      }

      if (optionalResult.isEmpty()) {
         if (diagnostics.isEmpty()) {
            addDiagnostic(diagnostics, "Config serializer returned no value or diagnostic.");
         }

         return IDeserializeResult.failure(diagnostics);
      } else {
         T deserializedValue = optionalResult.orElseThrow();
         if (!serializer.isValid(deserializedValue)) {
            addDiagnostic(diagnostics, "Config serializer returned a value that it reports as invalid.");
            return IDeserializeResult.failure(diagnostics);
         } else {
            return diagnostics.isEmpty() ? IDeserializeResult.success(deserializedValue) : IDeserializeResult.partialSuccess(deserializedValue, diagnostics);
         }
      }
   }

   private static <T> IDeserializeResult<T> deserializeList(
      IConfigValueSerializer<T> serializer, IConfigListValueSerializer<?> listSerializer, JsonElement value
   ) {
      if (value instanceof JsonPrimitive primitive) {
         return serializer.deserialize(primitive.getAsString());
      } else if (!(value instanceof JsonArray array)) {
         return IDeserializeResult.failure("Expected a config value array.");
      } else {
         ArrayList diagnostics = new ArrayList();
         ArrayList results = new ArrayList();

         for (int immutableResults = 0; immutableResults < array.size(); immutableResults++) {
            IDeserializeResult<?> result = deserializeUnknown(listSerializer.getElementSerializer(), array.get(immutableResults));
            result.getResult().ifPresent(results::add);

            for (String diagnostic : result.getDiagnostics()) {
               addDiagnostic(diagnostics, "Array element %s: %s".formatted(immutableResults, diagnostic));
            }
         }

         List<Object> immutableResults = List.copyOf(results);
         T typedResults = (T)immutableResults;
         if (!serializer.isValid(typedResults)) {
            addDiagnostic(diagnostics, "Invalid list value: " + serializer.getValidValuesDescription());
            return IDeserializeResult.failure(diagnostics);
         }

         IDeserializeResult<List<Object>> listResult;
         if (diagnostics.isEmpty()) {
            listResult = IDeserializeResult.success(immutableResults);
         } else if (results.isEmpty() && !array.isEmpty()) {
            listResult = IDeserializeResult.failure(diagnostics);
         } else {
            listResult = IDeserializeResult.partialSuccess(immutableResults, diagnostics);
         }

         return listResult;
      }
   }

   private static void addDiagnostic(List<String> diagnostics, String diagnostic) {
      if (diagnostics.size() < 100) {
         diagnostics.add(summarize(diagnostic));
      } else if (diagnostics.size() == 100) {
         diagnostics.add("Further array element diagnostics were suppressed.");
      }
   }

   private static String getExceptionMessage(RuntimeException exception) {
      String message = exception.getMessage();
      if (message == null || message.isBlank()) {
         message = exception.getClass().getSimpleName();
      }

      return summarize(message);
   }

   private static String summarize(String diagnostic) {
      return diagnostic.length() <= 1024 ? diagnostic : diagnostic.substring(0, 1023) + "…";
   }

   private static IDeserializeResult<?> deserializeUnknown(IConfigValueSerializer<?> serializer, JsonElement value) {
      IConfigValueSerializer<Object> typedSerializer = (IConfigValueSerializer<Object>)serializer;
      return deserialize(typedSerializer, value);
   }

   private static boolean isValidUnknown(IConfigValueSerializer<?> serializer, Object value) {
      IConfigValueSerializer<Object> typedSerializer = (IConfigValueSerializer<Object>)serializer;
      return typedSerializer.isValid(value);
   }
}
