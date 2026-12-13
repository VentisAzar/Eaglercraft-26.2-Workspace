package me.fzzyhmstrs.fzzy_config.impl

import kotlin.enums.EnumEntries

public enum class PermResult(success: Boolean, message: String) {
   SUCCESS(true, ""),
   OUT_OF_GAME(false, "Out of game"),
   FAILURE(false, "Insufficient permissions");

   public final val success: Boolean
   public final val message: String

   init {
      this.success = success
      this.message = message
   }

   @JvmStatic
   fun getEntries(): EnumEntries<PermResult> {
      $ENTRIES
   }
}
