package me.fzzyhmstrs.fzzy_config.entry

import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.network.chat.Component

public interface EntryWidget<T> {
   public abstract fun widgetEntry(choicePredicate: ChoiceValidator<Any> = ChoiceValidator.Companion.any()): AbstractWidget {
   }

   public open fun widgetAndTooltipEntry(choicePredicate: ChoiceValidator<Any> = ChoiceValidator.Companion.any()): AbstractWidget {
      val widget: AbstractWidget = this.widgetEntry(choicePredicate)
      if (this is Translatable && (this as Translatable).hasDescription()) {
         widget.setTooltip(Tooltip.create((this as Translatable).description("") as Component))
      }

      return widget
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun <T> widgetAndTooltipEntry(`$this`: EntryWidget<T>, choicePredicate: ChoiceValidator<T>): AbstractWidget {
         `$this`.widgetAndTooltipEntry(choicePredicate)
      }
   }
}
