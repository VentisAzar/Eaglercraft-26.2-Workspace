package net.mezzdev.config.serializers;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public class EnumSerializer<T extends Enum<T>> implements IConfigValueSerializer<T> {
   private final Class<T> enumClass;
   private final List<T> validValues;

   public EnumSerializer(Class<T> enumClass) {
      this.enumClass = Objects.requireNonNull(enumClass, "enumClass");
      this.validValues = List.of(this.enumClass.getEnumConstants());
   }

   public EnumSerializer(Class<T> enumClass, Collection<T> validValues) {
      this.enumClass = Objects.requireNonNull(enumClass, "enumClass");
      Objects.requireNonNull(validValues, "validValues");
      if (validValues.isEmpty()) {
         throw new IllegalArgumentException("validValues must not be empty.");
      }

      Set<T> checkedValidValues = new LinkedHashSet<>();

      for (T validValue : validValues) {
         Objects.requireNonNull(validValue, "validValue");
         if (validValue.getDeclaringClass() != this.enumClass) {
            throw new IllegalArgumentException("Valid enum value does not belong to %s: %s".formatted(this.enumClass.getCanonicalName(), validValue));
         }

         if (!checkedValidValues.add(validValue)) {
            throw new IllegalArgumentException("Duplicate valid enum value: " + validValue);
         }
      }

      this.validValues = List.copyOf(checkedValidValues);
   }

   @Override
   public Class<T> getValueClass() {
      return this.enumClass;
   }

   public String serialize(T value) {
      return value.name();
   }

   public DeserializeResult<T> deserialize(String string) {
      String enumName = string.trim();
      T enumValue = getEnumValue(this.enumClass, enumName);
      return enumValue != null && this.isValid(enumValue)
         ? DeserializeResult.success(enumValue)
         : DeserializeResult.failure("Invalid enum name. Must be: " + this.getValidValuesDescription());
   }

   @Override
   public String getValidValuesDescription() {
      String names = this.validValues.stream().map(Enum::name).collect(Collectors.joining(", "));
      return "[%s]".formatted(names);
   }

   public boolean isValid(T value) {
      return this.validValues.contains(value);
   }

   @Override
   public Optional<List<T>> getAllValidValues() {
      return Optional.of(this.validValues);
   }

   @Nullable
   private static <T extends Enum<T>> T getEnumValue(Class<T> enumClass, String enumName) {
      try {
         return Enum.valueOf(enumClass, enumName);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }
}
