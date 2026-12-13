package dev.isxander.controlify.hid;

import com.mojang.serialization.Codec;
import dev.isxander.controlify.utils.codec.CExtraCodecs;
import java.util.HexFormat;
import org.jetbrains.annotations.NotNull;

public record HIDID(int vendorId, int productId) {
   public static final Codec<HIDID> CODEC = CExtraCodecs.arrayPair(Codec.INT, HIDID::vendorId, HIDID::productId, HIDID::new);

   @NotNull
   @Override
   public String toString() {
      HexFormat hex = HexFormat.of();
      return "HID[VID=0x" + hex.toHexDigits(this.vendorId, 4) + ", PID=0x" + hex.toHexDigits(this.productId, 4) + "]";
   }
}
