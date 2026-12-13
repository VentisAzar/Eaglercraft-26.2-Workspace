package net.fabricmc.fabric.api.client.datagen.v1.builder;

import com.mojang.serialization.Codec;
import java.util.Objects;
import net.fabricmc.fabric.impl.datagen.client.SoundTypeBuilderImpl;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface SoundTypeBuilder {
   static SoundTypeBuilder of(SoundEvent event) {
      Objects.requireNonNull(event, "Sound event cannot be null.");
      return of().subtitle(Util.makeDescriptionId("subtitles", event.location()));
   }

   static SoundTypeBuilder of() {
      return new SoundTypeBuilderImpl();
   }

   @Deprecated(forRemoval = true)
   default SoundTypeBuilder source(SoundSource source) {
      return this;
   }

   SoundTypeBuilder replace(boolean var1);

   SoundTypeBuilder subtitle(@Nullable String var1);

   SoundTypeBuilder sound(SoundTypeBuilder.RegistrationBuilder var1);

   SoundTypeBuilder sound(SoundTypeBuilder.RegistrationBuilder var1, int var2);

   @NonExtendable
   interface RegistrationBuilder {
      float DEFAULT_VOLUME = 1.0F;
      float DEFAULT_PITCH = 1.0F;
      int DEFAULT_WEIGHT = 1;
      int DEFAULT_ATTENUATION_DISTANCE = 16;

      static SoundTypeBuilder.RegistrationBuilder create(SoundTypeBuilder.RegistrationType type, Identifier id) {
         return SoundTypeBuilderImpl.RegistrationBuilderImpl.create(type, id);
      }

      static SoundTypeBuilder.RegistrationBuilder ofFile(Identifier soundFile) {
         return SoundTypeBuilderImpl.RegistrationBuilderImpl.ofFile(soundFile);
      }

      static SoundTypeBuilder.RegistrationBuilder ofEvent(SoundEvent event) {
         return SoundTypeBuilderImpl.RegistrationBuilderImpl.ofEvent(event);
      }

      static SoundTypeBuilder.RegistrationBuilder ofEvent(Holder<SoundEvent> event) {
         return SoundTypeBuilderImpl.RegistrationBuilderImpl.ofEvent(event);
      }

      SoundTypeBuilder.RegistrationBuilder volume(float var1);

      SoundTypeBuilder.RegistrationBuilder pitch(float var1);

      SoundTypeBuilder.RegistrationBuilder attenuationDistance(int var1);

      SoundTypeBuilder.RegistrationBuilder weight(int var1);

      SoundTypeBuilder.RegistrationBuilder stream(boolean var1);

      SoundTypeBuilder.RegistrationBuilder preload(boolean var1);
   }

   enum RegistrationType implements StringRepresentable {
      FILE("file"),
      SOUND_EVENT("event");

      public static final Codec<SoundTypeBuilder.RegistrationType> CODEC = StringRepresentable.fromEnum(SoundTypeBuilder.RegistrationType::values);
      private final String name;

      RegistrationType(String name) {
         this.name = name;
      }

      public String getSerializedName() {
         return this.name;
      }
   }
}
