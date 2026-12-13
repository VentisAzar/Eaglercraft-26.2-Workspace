package me.fzzyhmstrs.fzzy_config.api

import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.annotations.Action

@SourceDebugExtension(["SMAP\nSaveType.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SaveType.kt\nme/fzzyhmstrs/fzzy_config/api/SaveType\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,43:1\n13213#2,2:44\n*S KotlinDebug\n*F\n+ 1 SaveType.kt\nme/fzzyhmstrs/fzzy_config/api/SaveType\n*L\n37#1:44,2\n*E\n"])
public enum class SaveType(vararg incompatibleActions: Action) {
   OVERWRITE(),
   SEPARATE(Action.RESTART, Action.RELOG);

   private final val incompatibleActions: Array<out Action>

   init {
      this.incompatibleActions = incompatibleActions
   }

   internal fun incompatibleWith(actions: Set<Action>?): Boolean {
      val `$this$any$iv`: Array<Any> = this.incompatibleActions
      var var4: Int = 0
      val var5: Int = this.incompatibleActions.length

      var var10000: Boolean
      while (true) {
         if (var4 >= var5) {
            var10000 = false
            break
         }

         if (actions != null && actions.contains(`$this$any$iv`[var4])) {
            var10000 = true
            break
         }

         var4++
      }

      return var10000
   }

   internal fun incompatibleWith(action: Action): Boolean {
      return ArraysKt.contains(this.incompatibleActions, action)
   }

   @JvmStatic
   fun getEntries(): EnumEntries<SaveType> {
      $ENTRIES
   }
}
