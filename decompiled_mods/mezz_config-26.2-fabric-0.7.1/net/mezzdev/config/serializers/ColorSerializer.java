package net.mezzdev.config.serializers;

import net.mezzdev.config.api.value.color.ConfigColorFormat;
import net.mezzdev.config.api.value.color.PackedColor;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.Nullable;

public final class ColorSerializer implements IConfigValueSerializer<PackedColor> {
   public static final ColorSerializer INSTANCE = new ColorSerializer();
   private static final String PREFIX = "0x";
   private static final int RGB_HEX_DIGITS = 6;
   private static final int ARGB_HEX_DIGITS = 8;

   private ColorSerializer() {
   }

   @Override
   public Class<PackedColor> getValueClass() {
      return PackedColor.class;
   }

   public String serialize(PackedColor value) {
      return switch (value.format()) {
         case RGB -> "0x%06X".formatted(value.packedValue());
         case ARGB -> "0x%08X".formatted(value.packedValue());
      };
   }

   public DeserializeResult<PackedColor> deserialize(String string) {
      string = string.trim();
      if (!string.regionMatches(true, 0, "0x", 0, "0x".length())) {
         return DeserializeResult.failure("Invalid color. Must be: " + this.getValidValuesDescription());
      }

      String hex = string.substring("0x".length());

      ConfigColorFormat format = switch (hex.length()) {
         case 6 -> ConfigColorFormat.RGB;
         case 8 -> ConfigColorFormat.ARGB;
         default -> null;
      };
      if (format == null) {
         return DeserializeResult.failure("Invalid color. Must be: " + this.getValidValuesDescription());
      }

      try {
         long unsignedValue = Long.parseUnsignedLong(hex, 16);
         return DeserializeResult.success(new PackedColor((int)unsignedValue, format));
      } catch (NumberFormatException e) {
         String errorMessage = "Unable to parse color: '%s' with error:\n%s".formatted(string, e.getMessage());
         return DeserializeResult.failure(errorMessage);
      }
   }

   public boolean isValid(@Nullable PackedColor value) {
      return value != null;
   }

   @Override
   public String getValidValuesDescription() {
      return "An RGB or ARGB color serialized as 0xRRGGBB or 0xAARRGGBB";
   }
}
