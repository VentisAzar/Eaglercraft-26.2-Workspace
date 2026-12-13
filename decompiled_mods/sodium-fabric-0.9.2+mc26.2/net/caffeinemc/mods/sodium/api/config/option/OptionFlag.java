package net.caffeinemc.mods.sodium.api.config.option;

import java.util.Locale;
import net.minecraft.resources.Identifier;

public enum OptionFlag {
   REQUIRES_RENDERER_RELOAD,
   REQUIRES_RENDERER_UPDATE,
   REQUIRES_ASSET_RELOAD,
   REQUIRES_VIDEOMODE_RELOAD,
   REQUIRES_GAME_RESTART;

   private final Identifier id = Identifier.fromNamespaceAndPath("sodium", "builtin_option_flag." + this.name().toLowerCase(Locale.ROOT));

   public Identifier getId() {
      return this.id;
   }
}
