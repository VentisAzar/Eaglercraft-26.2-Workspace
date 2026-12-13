package net.mezzdev.config.file;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import org.jetbrains.annotations.Nullable;

public final class ConfigFileValueCodec {
   private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
   private static final Pattern SAFE_UNQUOTED_VALUE = Pattern.compile("[A-Za-z0-9_.:+/\\-]+");
   private static final int MAX_ARRAY_NESTING = 32;
   private static final int MAX_VALUES = 100000;

   private ConfigFileValueCodec() {
   }

   public static String serialize(JsonElement value) {
      if (value instanceof JsonPrimitive primitive) {
         return serializeScalar(primitive.getAsString());
      } else if (value instanceof JsonArray array) {
         checkValidArray(array);
         return GSON.toJson(array);
      } else {
         throw new IllegalArgumentException("Config file values must be JSON primitives or arrays.");
      }
   }

   public static String serializeScalar(String value) {
      checkValidUnicode(value);
      return SAFE_UNQUOTED_VALUE.matcher(value).matches() ? value : GSON.toJson(value);
   }

   private static void checkValidArray(JsonArray array) {
      for (JsonElement element : array) {
         if (element instanceof JsonPrimitive primitive) {
            checkValidUnicode(primitive.getAsString());
         } else {
            if (!(element instanceof JsonArray nestedArray)) {
               throw new IllegalArgumentException("Config file arrays may only contain JSON primitives or arrays.");
            }

            checkValidArray(nestedArray);
         }
      }
   }

   public static IDeserializeResult<JsonElement> deserialize(String input) {
      String stripped = input.strip();
      if (stripped.isEmpty()) {
         return IDeserializeResult.failure("Empty values must be written as a JSON string.");
      } else {
         char first = stripped.charAt(0);
         if (first == '"' || first == '[') {
            ConfigFileValueCodec.JsonValueReader reader = new ConfigFileValueCodec.JsonValueReader(stripped);
            return reader.deserialize();
         } else if (!isValidUnicode(stripped)) {
            return IDeserializeResult.failure("Unquoted values must contain valid Unicode without unpaired UTF-16 surrogates.");
         } else {
            return stripped.chars().anyMatch(ConfigFileValueCodec::isForbiddenControl)
               ? IDeserializeResult.failure("Unquoted values may not contain control characters.")
               : IDeserializeResult.success(new JsonPrimitive(stripped));
         }
      }
   }

   public static IDeserializeResult<String> deserializeScalar(String input) {
      IDeserializeResult<JsonElement> result = deserialize(input);
      JsonElement value = result.getResult().orElse(null);
      if (value == null) {
         return IDeserializeResult.failure(result.getDiagnostics());
      } else {
         return value instanceof JsonPrimitive primitive
            ? IDeserializeResult.success(primitive.getAsString())
            : IDeserializeResult.failure("Expected a scalar value, not an array.");
      }
   }

   private static void checkValidUnicode(String value) {
      if (!StandardCharsets.UTF_8.newEncoder().canEncode(value)) {
         throw new IllegalArgumentException("Config file values must contain valid Unicode without unpaired UTF-16 surrogates.");
      }
   }

   private static boolean isValidUnicode(String value) {
      return StandardCharsets.UTF_8.newEncoder().canEncode(value);
   }

   private static boolean isForbiddenControl(int character) {
      return character < 32 && character != 9 || character == 127;
   }

   private static final class JsonValueReader {
      private final JsonReader reader;
      private int valueCount;
      @Nullable
      private String diagnostic;

      private JsonValueReader(String input) {
         this.reader = new JsonReader(new StringReader(input));
         this.reader.setLenient(false);
      }

      private IDeserializeResult<JsonElement> deserialize() {
         try {
            JsonElement value = this.deserializeValue(0);
            if (value == null) {
               return IDeserializeResult.failure(this.getDiagnostic());
            } else {
               return this.reader.peek() != JsonToken.END_DOCUMENT
                  ? IDeserializeResult.failure("Unexpected text after the JSON value at " + this.reader.getPath() + ".")
                  : IDeserializeResult.success(value);
            }
         } catch (IOException | IllegalStateException e) {
            return IDeserializeResult.failure("Invalid JSON value: " + e.getMessage());
         }
      }

      @Nullable
      private JsonElement deserializeValue(int nesting) throws IOException {
         this.valueCount++;
         if (this.valueCount > 100000) {
            this.fail("Value exceeds the maximum supported element count of 100000.");
            return null;
         }

         return (JsonElement)(switch (this.reader.peek()) {
            case STRING -> this.deserializeString();
            case BOOLEAN -> new JsonPrimitive(Boolean.toString(this.reader.nextBoolean()));
            case NUMBER -> new JsonPrimitive(this.reader.nextString());
            case BEGIN_ARRAY -> this.deserializeArray(nesting);
            default -> {
               this.fail("Expected a JSON string, boolean, number, or array at " + this.reader.getPath() + ".");
               yield null;
            }
         });
      }

      @Nullable
      private JsonElement deserializeString() throws IOException {
         String path = this.reader.getPath();
         String value = this.reader.nextString();
         if (!ConfigFileValueCodec.isValidUnicode(value)) {
            this.fail("JSON strings must contain valid Unicode without unpaired UTF-16 surrogates at " + path + ".");
            return null;
         } else {
            return new JsonPrimitive(value);
         }
      }

      @Nullable
      private JsonElement deserializeArray(int nesting) throws IOException {
         if (nesting >= 32) {
            this.fail("Arrays may not be nested more than %s levels at %s.".formatted(32, this.reader.getPath()));
            return null;
         }

         this.reader.beginArray();
         JsonArray values = new JsonArray();

         while (this.reader.hasNext()) {
            JsonElement value = this.deserializeValue(nesting + 1);
            if (value == null) {
               return null;
            }

            values.add(value);
         }

         this.reader.endArray();
         return values;
      }

      private void fail(String diagnostic) {
         if (this.diagnostic == null) {
            this.diagnostic = diagnostic;
         }
      }

      private String getDiagnostic() {
         return this.diagnostic == null ? "Unable to deserialize JSON value." : this.diagnostic;
      }
   }
}
