package me.fzzyhmstrs.fzzy_config.util.platform

import kotlin.enums.EnumEntries

public enum class Platform(forgelike: Boolean) {
   FABRIC(false),
   NEOFORGE(true),
   FORGE(true);

   private final val forgelike: Boolean

   init {
      this.forgelike = forgelike
   }

   public fun forgelike(): Boolean {
      return this.forgelike
   }

   @JvmStatic
   fun getEntries(): EnumEntries<Platform> {
      $ENTRIES
   }
}
