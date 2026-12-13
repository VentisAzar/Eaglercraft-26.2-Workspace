package net.mezzdev.config.api.value.color;

import java.util.Objects;

public record PackedColor(int packedValue, ConfigColorFormat format) {
   public PackedColor {
      Objects.requireNonNull(format);
      if (format == ConfigColorFormat.RGB && (packedValue & 0xFF000000) != 0) {
         throw new IllegalArgumentException("RGB colors must be packed as 0xRRGGBB");
      }
   }

   public static PackedColor rgb(int packedValue) {
      return new PackedColor(packedValue, ConfigColorFormat.RGB);
   }

   public static PackedColor argb(int packedValue) {
      return new PackedColor(packedValue, ConfigColorFormat.ARGB);
   }
}
