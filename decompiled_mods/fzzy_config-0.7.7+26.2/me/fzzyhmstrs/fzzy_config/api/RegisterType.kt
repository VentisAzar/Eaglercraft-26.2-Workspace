package me.fzzyhmstrs.fzzy_config.api

import kotlin.enums.EnumEntries

public enum class RegisterType {
   BOTH,
   SERVER,
   CLIENT;

   @JvmStatic
   fun getEntries(): EnumEntries<RegisterType> {
      $ENTRIES
   }
}
