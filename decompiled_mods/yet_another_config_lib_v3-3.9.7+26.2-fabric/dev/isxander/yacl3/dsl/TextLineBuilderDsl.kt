package dev.isxander.yacl3.dsl

import kotlin.jvm.internal.Ref.BooleanRef
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

public interface TextLineBuilderDsl {
   @JvmStatic
   TextLineBuilderDsl.Companion Companion = TextLineBuilderDsl.Companion.$$INSTANCE;

   public abstract fun text(component: Component) {
   }

   public abstract fun text(block: () -> Component) {
   }

   public abstract operator fun Component.unaryPlus() {
   }

   public companion object {
      public fun createText(block: (TextLineBuilderDsl) -> Unit): Component {
         val var10000: MutableComponent = Component.empty()
         val first: BooleanRef = BooleanRef()
         first.element = true
         block(TextLineBuilderDsl.Delegate({ it: Component ->
            if (!`$first`.element) {
               `$text`.append(CommonComponents.NEW_LINE)
            }

            `$text`.append(it)
            `$first`.element = false
            Unit.INSTANCE
         }))
         return var10000 as Component
      }
   }

   public class Delegate(tooltipFunction: (Component) -> Unit) : TextLineBuilderDsl {
      private final val tooltipFunction: (Component) -> Unit

      init {
         this.tooltipFunction = tooltipFunction
      }

      public override fun text(component: Component) {
         this.tooltipFunction(component)
      }

      public override fun text(block: () -> Component) {
         this.text(block() as Component)
      }

      public override operator fun Component.unaryPlus() {
         this.text(`$this$unaryPlus`)
      }
   }
}
