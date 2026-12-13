package mezz.jei.common.config.legacy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.mezzdev.config.api.value.serializer.IConfigListValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import org.jspecify.annotations.Nullable;

public final class LegacyEnumSerializers {
   private LegacyEnumSerializers() {
   }

   public static <T extends Enum<T>> IConfigListValueSerializer<T> list(Class<T> enumClass) {
      return new LegacyEnumSerializers.EnumListSerializer<>(enumClass);
   }

   public static <T extends Enum<T>> IConfigValueSerializer<T> enumOrBoolean(Class<T> enumClass, Function<Boolean, T> legacyBooleanMigration) {
      return new LegacyEnumSerializers.EnumWithLegacyValueSerializer<>(enumClass, value -> legacyBooleanMigration.apply(parseBoolean(value)));
   }

   public static <T extends Enum<T>> IConfigValueSerializer<T> enumWithLegacyName(Class<T> enumClass, String legacyName, T migratedValue) {
      return new LegacyEnumSerializers.EnumWithLegacyValueSerializer<>(enumClass, value -> {
         if (value.equals(legacyName)) {
            return migratedValue;
         } else {
            throw new IllegalArgumentException("Invalid enum name: " + value);
         }
      });
   }

   private static boolean parseBoolean(String string) {
      String value = normalizeSerializedValue(string);
      if ("true".equalsIgnoreCase(value)) {
         return true;
      } else if ("false".equalsIgnoreCase(value)) {
         return false;
      } else {
         throw new IllegalArgumentException("Invalid boolean value. Must be true or false.");
      }
   }

   private static String normalizeSerializedValue(String string) {
      String value = string.trim();
      if (value.startsWith("\"") && value.endsWith("\"")) {
         value = value.substring(1, value.length() - 1);
      }

      return value;
   }

   private static <T extends Enum<T>> String getEnumNames(Class<T> enumClass) {
      return Arrays.<Enum>stream(enumClass.getEnumConstants()).map(Enum::name).collect(Collectors.joining(", "));
   }

   private record EnumListSerializer<T extends Enum<T>>(Class<T> enumClass) implements IConfigListValueSerializer<T> {
      public String serialize(List<T> values) {
         return values.stream().map(Enum::name).collect(Collectors.joining(", "));
      }

      public IDeserializeResult<List<T>> deserialize(String string) {
         try {
            boolean enabled = LegacyEnumSerializers.parseBoolean(string);
            return enabled ? IDeserializeResult.success(List.of(this.enumClass.getEnumConstants())) : IDeserializeResult.success(List.of());
         } catch (IllegalArgumentException var6) {
            String checkedString = string.trim();
            if (checkedString.startsWith("[")) {
               if (!checkedString.endsWith("]")) {
                  String errorMessage = "No closing brace found.\nList must have no braces, or be wrapped in [ and ].";
                  return IDeserializeResult.failure(errorMessage);
               }

               checkedString = checkedString.substring(1, checkedString.length() - 1);
            }

            if (checkedString.isBlank()) {
               return IDeserializeResult.success(List.of());
            } else {
               String[] split = checkedString.split(",");
               List<String> diagnostics = new ArrayList<>();
               List<T> results = Arrays.stream(split)
                  .map(String::trim)
                  .filter(s -> !s.isEmpty())
                  .map(this::deserializeEnum)
                  .<T>mapMulti((result, consumer) -> {
                     result.getResult().ifPresent((Consumer<? super T>)consumer);
                     diagnostics.addAll(result.getDiagnostics());
                  })
                  .toList();
               if (diagnostics.isEmpty()) {
                  return IDeserializeResult.success(results);
               } else {
                  return results.isEmpty() ? IDeserializeResult.failure(diagnostics) : IDeserializeResult.partialSuccess(results, diagnostics);
               }
            }
         }
      }

      public IConfigValueSerializer<T> getElementSerializer() {
         return new LegacyEnumSerializers.EnumSerializer<>(this.enumClass);
      }

      private IDeserializeResult<T> deserializeEnum(String string) {
         return this.getElementSerializer().deserialize(string);
      }

      public boolean isValid(List<T> values) {
         return values.stream().allMatch(value -> value != null && value.getDeclaringClass() == this.enumClass);
      }

      public Optional<List<List<T>>> getAllValidValues() {
         return Optional.empty();
      }

      public String getValidValuesDescription() {
         return "A comma-separated list containing values of:\n[%s]".formatted(LegacyEnumSerializers.getEnumNames(this.enumClass));
      }
   }

   private record EnumSerializer<T extends Enum<T>>(Class<T> enumClass) implements IConfigValueSerializer<T> {
      public String serialize(T value) {
         return value.name();
      }

      public IDeserializeResult<T> deserialize(String string) {
         String enumName = LegacyEnumSerializers.normalizeSerializedValue(string);

         try {
            return IDeserializeResult.success(Enum.valueOf(this.enumClass, enumName));
         } catch (IllegalArgumentException ignored) {
            return IDeserializeResult.failure("Invalid enum name: No enum constant %s.%s".formatted(this.enumClass.getCanonicalName(), enumName));
         }
      }

      public boolean isValid(@Nullable T value) {
         return value != null && value.getDeclaringClass() == this.enumClass;
      }

      public Optional<List<T>> getAllValidValues() {
         return Optional.of(List.of(this.enumClass.getEnumConstants()));
      }

      public String getValidValuesDescription() {
         return LegacyEnumSerializers.getEnumNames(this.enumClass);
      }
   }

   private record EnumWithLegacyValueSerializer<T extends Enum<T>>(Class<T> enumClass, Function<String, T> legacyValueMigration)
      implements IConfigValueSerializer<T> {
      public String serialize(T value) {
         return value.name();
      }

      public IDeserializeResult<T> deserialize(String string) {
         String value = LegacyEnumSerializers.normalizeSerializedValue(string);

         try {
            return IDeserializeResult.success(Enum.valueOf(this.enumClass, value));
         } catch (IllegalArgumentException ignored) {
            try {
               return IDeserializeResult.success(this.legacyValueMigration.apply(value));
            } catch (IllegalArgumentException e) {
               return IDeserializeResult.failure(e.getMessage());
            }
         }
      }

      public boolean isValid(@Nullable T value) {
         return value != null && value.getDeclaringClass() == this.enumClass;
      }

      public Optional<List<T>> getAllValidValues() {
         return Optional.of(List.of(this.enumClass.getEnumConstants()));
      }

      public String getValidValuesDescription() {
         return LegacyEnumSerializers.getEnumNames(this.enumClass);
      }
   }
}
