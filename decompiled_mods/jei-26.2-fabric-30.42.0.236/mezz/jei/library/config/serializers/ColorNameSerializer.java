package mezz.jei.library.config.serializers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.library.color.ColorName;
import net.mezzdev.config.api.value.color.ConfigColorFormat;
import net.mezzdev.config.api.value.color.PackedColor;
import net.mezzdev.config.api.value.serializer.IConfigKeyValueSerializer;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import net.mezzdev.config.api.value.serializer.IDeserializeResult;
import org.jspecify.annotations.Nullable;

public class ColorNameSerializer implements IConfigKeyValueSerializer<ColorName, String, PackedColor> {
   public static final ColorNameSerializer INSTANCE = new ColorNameSerializer();
   private static final PackedColor DEFAULT_NEW_COLOR = PackedColor.rgb(16777215);
   private static final IConfigValueSerializer<String> NAME_SERIALIZER = new ColorNameSerializer.NameSerializer();
   private static final IConfigValueSerializer<PackedColor> COLOR_SERIALIZER = new ColorNameSerializer.RgbColorSerializer();

   private ColorNameSerializer() {
   }

   public IConfigValueSerializer<String> getKeySerializer() {
      return NAME_SERIALIZER;
   }

   public IConfigValueSerializer<PackedColor> getValueSerializer() {
      return COLOR_SERIALIZER;
   }

   public String getKey(ColorName entry) {
      return entry.name();
   }

   public PackedColor getValue(ColorName entry) {
      return PackedColor.rgb(entry.color());
   }

   public ColorName createEntry(String key, PackedColor value) {
      if (!NAME_SERIALIZER.isValid(key)) {
         throw new IllegalArgumentException("Color name entries require a valid name.");
      } else if (!COLOR_SERIALIZER.isValid(value)) {
         throw new IllegalArgumentException("Color name entries require an RGB color.");
      } else {
         return new ColorName(key, value.packedValue());
      }
   }

   public String serialize(ColorName value) {
      return "%s:%06X".formatted(value.name(), value.color());
   }

   public IDeserializeResult<ColorName> deserialize(String string) {
      string = string.trim();
      if (string.startsWith("\"") && string.endsWith("\"")) {
         string = string.substring(1, string.length() - 1);
      }

      String[] values = string.split(":", 2);
      if (values.length == 1) {
         return NAME_SERIALIZER.deserialize(values[0])
            .getResult()
            .map(name -> IDeserializeResult.success(this.createEntry(name, DEFAULT_NEW_COLOR)))
            .orElseGet(() -> IDeserializeResult.failure("Color entry must have a valid name."));
      }

      if (values.length == 2) {
         IDeserializeResult<String> nameResult = NAME_SERIALIZER.deserialize(values[0]);
         IDeserializeResult<PackedColor> colorResult = COLOR_SERIALIZER.deserialize("0x" + values[1]);
         if (nameResult.getDiagnostics().isEmpty() && colorResult.getDiagnostics().isEmpty()) {
            Optional<String> name = nameResult.getResult();
            Optional<PackedColor> color = colorResult.getResult();
            if (name.isPresent() && color.isPresent()) {
               return IDeserializeResult.success(this.createEntry(name.get(), color.get()));
            }
         }

         List<String> diagnostics = new ArrayList<>(nameResult.getDiagnostics());
         diagnostics.addAll(colorResult.getDiagnostics());
         return IDeserializeResult.failure(diagnostics);
      } else {
         String errorMsg = "Color entry must be a name and an RGB hex color, separated by a ':'.";
         return IDeserializeResult.failure(errorMsg);
      }
   }

   public String getValidValuesDescription() {
      return NAME_SERIALIZER.getValidValuesDescription();
   }

   public boolean isValid(@Nullable ColorName value) {
      return value != null && NAME_SERIALIZER.isValid(value.name()) && (value.color() & 0xFF000000) == 0;
   }

   private static final class NameSerializer implements IConfigValueSerializer<String> {
      public String serialize(String value) {
         return value;
      }

      public IDeserializeResult<String> deserialize(String string) {
         String name = string.trim();
         return !this.isValid(name) ? IDeserializeResult.failure("Color names must not be blank or contain ':' or ','.") : IDeserializeResult.success(name);
      }

      public boolean isValid(@Nullable String value) {
         return value != null && !value.isBlank() && !value.contains(":") && !value.contains(",");
      }

      public String getValidValuesDescription() {
         return "A non-blank color name";
      }
   }

   private static final class RgbColorSerializer implements IConfigValueSerializer<PackedColor> {
      private static final String HEX_PREFIX = "0x";
      private static final int HEX_DIGITS = 6;

      public String serialize(PackedColor value) {
         return "0x%06X".formatted(value.packedValue());
      }

      public IDeserializeResult<PackedColor> deserialize(String string) {
         String value = string.trim();
         if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
         }

         if (!value.regionMatches(true, 0, "0x", 0, "0x".length())) {
            return IDeserializeResult.failure("Invalid color. Must be: " + this.getValidValuesDescription());
         }

         String hex = value.substring("0x".length());
         if (!hex.isEmpty() && hex.length() <= 6) {
            try {
               return IDeserializeResult.success(PackedColor.rgb(Integer.parseUnsignedInt(hex, 16)));
            } catch (NumberFormatException e) {
               return IDeserializeResult.failure("Unable to parse RGB color: '" + string + "'");
            }
         } else {
            return IDeserializeResult.failure("Invalid color. Must be: " + this.getValidValuesDescription());
         }
      }

      public boolean isValid(@Nullable PackedColor value) {
         return value != null && value.format() == ConfigColorFormat.RGB;
      }

      public String getValidValuesDescription() {
         return "An RGB color serialized as 0xRRGGBB";
      }
   }
}
