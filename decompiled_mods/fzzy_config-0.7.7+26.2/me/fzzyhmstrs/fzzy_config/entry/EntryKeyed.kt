package me.fzzyhmstrs.fzzy_config.entry

import org.jetbrains.annotations.ApiStatus.Internal

@Internal
public interface EntryKeyed {
   public abstract fun getEntryKey(): String {
   }

   public abstract fun setEntryKey(key: String) {
   }
}
