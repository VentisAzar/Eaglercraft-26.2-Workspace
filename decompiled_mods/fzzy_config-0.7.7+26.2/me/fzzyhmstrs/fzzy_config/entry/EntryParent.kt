package me.fzzyhmstrs.fzzy_config.entry

import me.fzzyhmstrs.fzzy_config.annotations.Action

public fun interface EntryParent {
   public abstract fun actions(): Set<Action> {
   }

   public open fun changeActions(): Set<Action> {
      return this.actions()
   }

   public open fun continueWalk(): Boolean {
      return false
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun changeActions(`$this`: EntryParent): MutableSet<Action> {
         `$this`.changeActions()
      }

      @Deprecated
      @JvmStatic
      fun continueWalk(`$this`: EntryParent): Boolean {
         `$this`.continueWalk()
      }
   }
}
