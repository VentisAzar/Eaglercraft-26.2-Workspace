package me.fzzyhmstrs.fzzy_config.entry

import kotlin.enums.EnumEntries

public interface EntryFlag {
   public open fun setFlag(flag: me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag) {
   }

   public open fun hasFlag(flag: me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag): Boolean {
      return false
   }

   public open fun flags(): Byte {
      return 0
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun setFlag(`$this`: EntryFlag, flag: EntryFlag.Flag) {
         `$this`.setFlag(flag)
      }

      @Deprecated
      @JvmStatic
      fun hasFlag(`$this`: EntryFlag, flag: EntryFlag.Flag): Boolean {
         `$this`.hasFlag(flag)
      }

      @Deprecated
      @JvmStatic
      fun flags(`$this`: EntryFlag): Byte {
         `$this`.flags()
      }
   }

   public enum class Flag(flag: Byte) {
      REQUIRES_WORLD((byte)1),
      QUIET((byte)2),
      STRONG((byte)4),
      UPDATE((byte)8),
      SEPARATE((byte)16);

      internal final val flag: Byte

      init {
         this.flag = flag
      }

      @JvmStatic
      fun getEntries(): EnumEntries<EntryFlag.Flag> {
         $ENTRIES
      }

      public companion object {
         public final val NONE: List<me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag>
      }
   }
}
