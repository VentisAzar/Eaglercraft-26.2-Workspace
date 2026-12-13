package dev.isxander.controlify.config.dto.profile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.resources.Identifier;

public record RumbleConfig(boolean enabled, Map<Identifier, Float> vibrationStrengths) {
   public static final Codec<RumbleConfig> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.BOOL.fieldOf("enabled").forGetter(RumbleConfig::enabled),
            Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).optionalFieldOf("strengths", Map.of()).forGetter(RumbleConfig::vibrationStrengths)
         )
         .apply(instance, RumbleConfig::new)
   );
}
