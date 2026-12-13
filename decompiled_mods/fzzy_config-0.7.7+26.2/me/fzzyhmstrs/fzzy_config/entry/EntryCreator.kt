package me.fzzyhmstrs.fzzy_config.entry

import java.util.HashMap
import java.util.LinkedList
import java.util.function.BiFunction
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import org.jetbrains.annotations.ApiStatus.Experimental

@Experimental
public fun interface EntryCreator {
   public abstract fun createEntry(context: me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext): List<
         me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
      > {
   }

   public open fun prepare(scope: String, groups: LinkedList<String>, annotations: List<Annotation>, globalAnnotations: List<Annotation>) {
   }

   public class Creator(scope: String,
      texts: Result,
      entry: BiFunction<DynamicListWidget, Int, out me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry>
   ) {
      public final val scope: String
      public final val texts: Result
      public final val entry: BiFunction<DynamicListWidget, Int, out me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry>

      init {
         this.scope = scope
         this.texts = texts
         this.entry = entry
      }
   }

   public class CreatorContext(scope: String,
      groups: LinkedList<String>,
      client: Boolean,
      texts: Result,
      annotations: List<Annotation>,
      actions: Set<Action>,
      misc: me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextMisc
   ) {
      public final val scope: String
      public final val groups: LinkedList<String>
      public final val client: Boolean
      public final val texts: Result
      public final val annotations: List<Annotation>
      public final val actions: Set<Action>
      public final val misc: me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextMisc

      init {
         this.scope = scope
         this.groups = groups
         this.client = client
         this.texts = texts
         this.annotations = annotations
         this.actions = actions
         this.misc = misc
      }
   }

   public open class CreatorContextKey<T>

   public class CreatorContextMisc internal constructor() {
      private final val map: MutableMap<me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextKey<*>, Any> = HashMap() as java.util.Map

      public fun <T> get(key: me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextKey<T>): T? {
         var var10000: Any = this.map.get(key)
         if (var10000 == null) {
            var10000 = null
         }

         return (T)var10000
      }

      internal fun <T : Any> put(key: me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextKey<T>, value: T): me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContextMisc {
         this.map.put(key, value)
         return this
      }
   }
}
