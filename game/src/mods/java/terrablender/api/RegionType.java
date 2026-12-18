package terrablender.api;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum RegionType implements StringRepresentable {
   OVERWORLD("overworld"),
   NETHER("nether");

   public static final Codec<RegionType> CODEC = StringRepresentable.fromEnum(RegionType::values);
   private final String name;

   RegionType(String name) {
      this.name = name;
   }

   public @NonNull String getSerializedName() {
      return this.name;
   }
}
