package dev.imb11.sounds.config;

import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.sound.CustomSounds;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.YetAnotherConfigLib.Builder;
import dev.isxander.yacl3.api.YetAnotherConfigLib.ConfigBackedBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class EventSoundsConfig extends ConfigGroup<EventSoundsConfig> implements ConfigBackedBuilder<EventSoundsConfig> {
   @SerialEntry
   public boolean ignoreSilencedStatusEffects = true;
   @SerialEntry
   public ConfiguredSound positiveStatusEffectGainSoundEffect = new ConfiguredSound(
      "positiveStatusEffectGain", CustomSounds.POSITIVE_STATUS_EFFECT_GAIN, true, 2.0F, 0.1F
   );
   @SerialEntry
   public ConfiguredSound negativeStatusEffectGainSoundEffect = new ConfiguredSound(
      "negativeStatusEffectGain", CustomSounds.NEGATIVE_STATUS_EFFECT_GAIN, true, 0.3F, 0.2F
   );
   @SerialEntry
   public ConfiguredSound positiveStatusEffectLoseSoundEffect = new ConfiguredSound(
      "positiveStatusEffectLose", CustomSounds.STATUS_EFFECT_LOSE, true, 0.5F, 0.1F
   );
   @SerialEntry
   public ConfiguredSound negativeStatusEffectLoseSoundEffect = new ConfiguredSound(
      "negativeStatusEffectLose", CustomSounds.STATUS_EFFECT_LOSE, true, 0.5F, 0.1F
   );

   public EventSoundsConfig() {
      super(EventSoundsConfig.class);
   }

   @Override
   public YetAnotherConfigLib getYACL() {
      return YetAnotherConfigLib.create(this.getHandler(), this);
   }

   @Override
   public Identifier getIcon() {
      return Identifier.fromNamespaceAndPath("sounds", "textures/gui/event_sounds.png");
   }

   @Override
   public Component getName() {
      return Component.translatable("sounds.config.events");
   }

   @Override
   public String getID() {
      return "event";
   }

   public Builder build(EventSoundsConfig defaults, EventSoundsConfig config, Builder builder) {
      builder.title(Component.nullToEmpty("Event Sounds"));
      builder.category(
         ConfigCategory.createBuilder()
            .name(Component.translatable("sounds.config.events.statusEffects"))
            .option(
               SoundsConfig.HELPER
                  .get(
                     "ignoreSilencedStatusEffects",
                     config.ignoreSilencedStatusEffects,
                     () -> config.ignoreSilencedStatusEffects,
                     v -> config.ignoreSilencedStatusEffects = v
                  )
            )
            .group(config.positiveStatusEffectGainSoundEffect.getOptionGroup(defaults.positiveStatusEffectGainSoundEffect))
            .group(config.positiveStatusEffectLoseSoundEffect.getOptionGroup(defaults.positiveStatusEffectLoseSoundEffect))
            .group(config.negativeStatusEffectGainSoundEffect.getOptionGroup(defaults.negativeStatusEffectGainSoundEffect))
            .group(config.negativeStatusEffectLoseSoundEffect.getOptionGroup(defaults.negativeStatusEffectLoseSoundEffect))
            .build()
      );
      return builder;
   }
}
