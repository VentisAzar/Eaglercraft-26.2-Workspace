package dev.imb11.sounds.config;

import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.YetAnotherConfigLib.Builder;
import dev.isxander.yacl3.api.YetAnotherConfigLib.ConfigBackedBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ModConfig extends ConfigGroup<ModConfig> implements ConfigBackedBuilder<ModConfig> {
   @SerialEntry
   public boolean hideSoundsButtonInSoundMenu = false;
   @SerialEntry
   public float globalVolume = 1.0F;

   public ModConfig() {
      super(ModConfig.class);
   }

   @Override
   public YetAnotherConfigLib getYACL() {
      return YetAnotherConfigLib.create(this.getHandler(), this);
   }

   @Override
   public Identifier getIcon() {
      return Identifier.fromNamespaceAndPath("sounds", "textures/gui/mod_options.png");
   }

   @Override
   public Component getName() {
      return Component.translatable("sounds.config.mod");
   }

   @Override
   public String getID() {
      return "mod_utils";
   }

   public Builder build(ModConfig defaults, ModConfig config, Builder builder) {
      return builder.title(this.getName())
         .category(
            ConfigCategory.createBuilder()
               .name(this.getName())
               .option(
                  SoundsConfig.HELPER
                     .get(
                        "hideSoundsButtonInSoundMenu",
                        defaults.hideSoundsButtonInSoundMenu,
                        () -> config.hideSoundsButtonInSoundMenu,
                        val -> config.hideSoundsButtonInSoundMenu = val,
                        false
                     )
               )
               .option(
                  SoundsConfig.HELPER
                     .getSlider("globalVolume", 0.0F, 1.0F, 0.1F, defaults.globalVolume, () -> config.globalVolume, val -> config.globalVolume = val, false)
               )
               .build()
         );
   }
}
