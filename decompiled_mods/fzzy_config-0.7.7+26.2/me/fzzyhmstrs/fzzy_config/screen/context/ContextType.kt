package me.fzzyhmstrs.fzzy_config.screen.context

import java.util.ArrayList
import java.util.Vector
import kotlin.jvm.internal.SourceDebugExtension

public class ContextType private constructor(id: String, relevantCheck: me.fzzyhmstrs.fzzy_config.screen.context.ContextType.Relevant) {
   private final val id: String
   private final val relevantCheck: me.fzzyhmstrs.fzzy_config.screen.context.ContextType.Relevant

   init {
      this.id = id
      this.relevantCheck = relevantCheck
   }

   public fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
      return this.relevantCheck.relevant(inputCode, ctrl, shift, alt)
   }

   public override operator fun equals(other: Any?): Boolean {
      return this === other || other is ContextType && this.id == (other as ContextType).id
   }

   public override fun hashCode(): Int {
      return this.id.hashCode()
   }

   public override fun toString(): String {
      return "ContextType(${this.id})"
   }

   @SourceDebugExtension(["SMAP\nContextType.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContextType.kt\nme/fzzyhmstrs/fzzy_config/screen/context/ContextType$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,339:1\n777#2:340\n873#2,2:341\n*S KotlinDebug\n*F\n+ 1 ContextType.kt\nme/fzzyhmstrs/fzzy_config/screen/context/ContextType$Companion\n*L\n334#1:340\n334#1:341,2\n*E\n"])
   public companion object {
      private final val ids: Vector<String>
      private final val keyboardCreated: Vector<ContextType>
      private final val mouseCreated: Vector<ContextType>

      @JvmStatic
      public final val PAGE_UP: ContextType

      @JvmStatic
      public final val PAGE_DOWN: ContextType

      @JvmStatic
      public final val HOME: ContextType

      @JvmStatic
      public final val END: ContextType

      @JvmStatic
      public final val COPY: ContextType

      @JvmStatic
      public final val PASTE: ContextType

      @JvmStatic
      public final val CUT: ContextType

      @JvmStatic
      public final val FIND: ContextType

      @JvmStatic
      public final val SAVE: ContextType

      @JvmStatic
      public final val UNDO: ContextType

      @JvmStatic
      public final val CONTEXT_KEYBOARD: ContextType

      @JvmStatic
      public final val CONTEXT_MOUSE: ContextType

      @JvmStatic
      public final val ACT: ContextType

      @JvmStatic
      public final val BACK: ContextType

      @JvmStatic
      public final val SEARCH: ContextType

      @JvmStatic
      public final val INFO: ContextType

      @JvmStatic
      public final val FULL_EXIT: ContextType

      @JvmStatic
      public final val FORWARD: ContextType

      @JvmStatic
      public final val REVERT: ContextType

      @JvmStatic
      public final val RESTORE: ContextType

      @JvmStatic
      public final val CLEAR: ContextType

      @JvmStatic
      public final val SELECT_ALL: ContextType

      public fun create(id: String, inputType: ContextInput, relevantCheck: me.fzzyhmstrs.fzzy_config.screen.context.ContextType.Relevant): ContextType {
         return this.create(id, inputType, true, relevantCheck)
      }

      public fun create(
         id: String,
         inputType: ContextInput,
         addToContextList: Boolean,
         relevantCheck: me.fzzyhmstrs.fzzy_config.screen.context.ContextType.Relevant
      ): ContextType {
         if (ContextType.ids.contains(id)) {
            throw IllegalStateException("Duplicate context types not allowed; $id already created for input $inputType")
         } else {
            val ct: ContextType = ContextType(id, relevantCheck, null)
            when (ContextType.Companion.WhenMappings.$EnumSwitchMapping$0[inputType.ordinal()]) {
               1 -> {
                  if (addToContextList) {
                     ContextType.keyboardCreated.add(ct)
                  }

                  ContextType.ids.add(id)
                  break
               }
               2 -> {
                  if (addToContextList) {
                     ContextType.mouseCreated.add(ct)
                  }

                  ContextType.ids.add(id)
                  break
               }
               else -> throw NoWhenBranchMatchedException()
            }

            return ct
         }
      }

      private fun types(inputType: ContextInput): List<ContextType> {
         var var10000: java.util.List
         when (ContextType.Companion.WhenMappings.$EnumSwitchMapping$0[inputType.ordinal()]) {
            1 -> var10000 = ContextType.keyboardCreated
            2 -> var10000 = ContextType.mouseCreated
            else -> throw NoWhenBranchMatchedException()
         }

         return var10000
      }

      public fun getRelevantContext(inputCode: Int, contextInput: ContextInput, ctrl: Boolean, shift: Boolean, alt: Boolean): List<ContextType> {
         val `$this$filterTo$iv$iv`: java.lang.Iterable = this.types(contextInput)
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
            if ((`element$iv$iv` as ContextType).relevant(inputCode, ctrl, shift, alt)) {
               `destination$iv$iv`.add(`element$iv$iv`)
            }
         }

         return `destination$iv$iv` as MutableList<ContextType>
      }

      internal fun init() {
      }
   }

   @FunctionalInterface
   public fun interface Relevant {
      public abstract fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
      }

      public open fun isPressed(): Boolean {
         return false
      }

      public open fun needsCtrl(): Boolean {
         return false
      }

      public open fun needsShift(): Boolean {
         return false
      }

      public open fun needsAlt(): Boolean {
         return false
      }

      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @Deprecated
         @JvmStatic
         fun isPressed(`$this`: ContextType.Relevant): Boolean {
            `$this`.isPressed()
         }

         @Deprecated
         @JvmStatic
         fun needsCtrl(`$this`: ContextType.Relevant): Boolean {
            `$this`.needsCtrl()
         }

         @Deprecated
         @JvmStatic
         fun needsShift(`$this`: ContextType.Relevant): Boolean {
            `$this`.needsShift()
         }

         @Deprecated
         @JvmStatic
         fun needsAlt(`$this`: ContextType.Relevant): Boolean {
            `$this`.needsAlt()
         }
      }
   }
}
