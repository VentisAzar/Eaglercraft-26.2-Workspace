package me.fzzyhmstrs.fzzy_config.screen.context

import java.util.function.Function
import java.util.function.Supplier
import java.util.function.UnaryOperator
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import me.fzzyhmstrs.fzzy_config.util.function.ConstSupplier
import net.minecraft.network.chat.Component

public class ContextAction private constructor(texts: Result, active: Supplier<Boolean>, forMenu: Boolean, icon: Decorated?, action: Function<Position, Boolean>) {
   public final val texts: Result
   public final val active: Supplier<Boolean>
   public final val forMenu: Boolean
   public final val icon: Decorated?
   public final val action: Function<Position, Boolean>

   init {
      this.texts = texts
      this.active = active
      this.forMenu = forMenu
      this.icon = icon
      this.action = action
   }

   public class Builder(name: Component, action: Function<Position, Boolean>) {
      private final val name: Component
      private final val action: Function<Position, Boolean>
      private final var narration: Component?
      private final var active: Supplier<Boolean>
      private final var icon: Decorated?
      private final var forMenu: Boolean

      init {
         this.name = name
         this.action = action
         this.active = ConstSupplier<>(true)
         this.forMenu = true
      }

      public fun isForMenu(): Boolean {
         return this.forMenu
      }

      public fun narration(narration: Component): me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder {
         this.narration = narration
         return this
      }

      public fun active(active: Supplier<Boolean>): me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder {
         this.active = active
         return this
      }

      public fun withActive(operator: UnaryOperator<Supplier<Boolean>>): me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder {
         val var10001: Any = operator.apply(this.active)
         this.active = var10001 as Supplier<java.lang.Boolean>
         return this
      }

      public fun icon(icon: Decorated): me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder {
         this.icon = icon
         return this
      }

      public fun notForMenu(): me.fzzyhmstrs.fzzy_config.screen.context.ContextAction.Builder {
         this.forMenu = false
         return this
      }

      public fun build(): ContextAction {
         return ContextAction(
            Translatable.Utils.createResult$default(Translatable.Utils, this.name, this.narration, null, 4, null),
            this.active,
            this.forMenu,
            this.icon,
            this.action,
            null
         )
      }
   }
}
