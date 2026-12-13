package dev.isxander.controlify.api.contextual;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum GuideLocation implements StringRepresentable {
   LEFT("left"),
   RIGHT("right");

   private final String serialName;
   public static final Codec<GuideLocation> CODEC = StringRepresentable.fromEnum(GuideLocation::values);

   GuideLocation(String serialName) {
      this.serialName = serialName;
   }

   @NotNull
   public String getSerializedName() {
      return this.serialName;
   }
}
