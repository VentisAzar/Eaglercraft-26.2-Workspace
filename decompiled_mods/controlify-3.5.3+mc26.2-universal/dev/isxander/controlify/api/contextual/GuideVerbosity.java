package dev.isxander.controlify.api.contextual;

import com.mojang.serialization.Codec;
import dev.isxander.yacl3.api.NameableEnum;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum GuideVerbosity implements NameableEnum, StringRepresentable {
   FULL(3),
   REDUCED(2),
   MINIMAL(1);

   public static final Codec<GuideVerbosity> CODEC = StringRepresentable.fromEnum(GuideVerbosity::values);
   private final int level;

   GuideVerbosity(int level) {
      this.level = level;
   }

   public int getLevel() {
      return this.level;
   }

   public Component getDisplayName() {
      return Component.translatable("controlify.guide_verbosity." + this.name().toLowerCase());
   }

   public @NonNull String getSerializedName() {
      return this.name().toLowerCase();
   }
}
