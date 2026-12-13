package me.fzzyhmstrs.fzzy_config.entry

@FunctionalInterface
public fun interface EntryOpener {
   public abstract fun open(args: List<String>) {
   }
}
