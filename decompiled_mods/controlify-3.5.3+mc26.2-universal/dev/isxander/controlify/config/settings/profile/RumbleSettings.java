package dev.isxander.controlify.config.settings.profile;

import dev.isxander.controlify.config.dto.profile.RumbleConfig;
import dev.isxander.controlify.rumble.RumbleSource;
import dev.isxander.controlify.rumble.RumbleState;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;

public class RumbleSettings {
   public boolean enabled;
   public Map<Identifier, Float> vibrationStrengths;

   public RumbleSettings(boolean enabled, Map<Identifier, Float> vibrationStrengths) {
      this.enabled = enabled;
      this.vibrationStrengths = new HashMap<>(vibrationStrengths);
   }

   public static RumbleSettings fromDTO(RumbleConfig dto) {
      return new RumbleSettings(dto.enabled(), dto.vibrationStrengths());
   }

   public RumbleConfig toDTO() {
      return new RumbleConfig(this.enabled, Map.copyOf(this.vibrationStrengths));
   }

   public float getStrengthForSource(Identifier sourceId) {
      return this.vibrationStrengths.getOrDefault(sourceId, 1.0F);
   }

   public RumbleState applyRumbleStrength(RumbleState baseStrength, RumbleSource source) {
      Identifier masterSourceId = RumbleSource.MASTER.id();
      float masterStrength = this.getStrengthForSource(masterSourceId);
      if (masterSourceId.equals(source.id())) {
         return baseStrength.mul(masterStrength);
      }

      float strengthMultiplier = masterStrength * this.getStrengthForSource(source.id());
      return baseStrength.mul(strengthMultiplier);
   }
}
