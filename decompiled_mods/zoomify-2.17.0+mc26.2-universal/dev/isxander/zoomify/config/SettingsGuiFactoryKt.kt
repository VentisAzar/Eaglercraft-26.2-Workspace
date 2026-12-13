package dev.isxander.zoomify.config

import dev.isxander.yacl3.api.Option.Builder
import dev.isxander.yacl3.api.controller.ValueFormatter
import dev.isxander.yacl3.dsl.ButtonOptionDsl
import dev.isxander.yacl3.dsl.ExtensionsKt
import dev.isxander.yacl3.dsl.OptionDsl
import java.util.Arrays
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

public fun createSettingsGui(parent: Screen?): Screen {
   return SettingsGuiFactory().createSettingsGui(parent)
}

private fun <T : Number> formatSeconds(): ValueFormatter<T> {
   return { it: java.lang.Number ->
      val var1: Array<Any> = arrayOfNulls(1)
      val var4: Array<Any> = arrayOf(it)
      val var10003: java.lang.String = java.lang.String.format("%.1f", Arrays.copyOf(var4, var4.length))
      var1[0] = var10003
      Component.translatable("zoomify.gui.formatter.seconds", var1) as Component
   }
}

private fun <T : Number> formatPercent(): ValueFormatter<T> {
   return { it: java.lang.Number ->
      val var3: Array<Any> = arrayOf(it)
      val var10000: java.lang.String = java.lang.String.format("%dx", Arrays.copyOf(var3, var3.length))
      Component.literal(var10000) as Component
   }
}

private fun OptionDsl<*>.defaultDescription() {
   ExtensionsKt.descriptionBuilder(`$this$defaultDescription` as Builder, { $this$descriptionBuilder: dev.isxander.yacl3.api.OptionDescription.Builder ->
      OptionDsl.addDefaultText$default(`$this_defaultDescription`, `$this$descriptionBuilder`, null, 1, null)
      Unit.INSTANCE
   })
}

private fun ButtonOptionDsl.defaultDescription() {
   ExtensionsKt.descriptionBuilder(
      `$this$defaultDescription` as dev.isxander.yacl3.api.ButtonOption.Builder,
      { $this$descriptionBuilder: dev.isxander.yacl3.api.OptionDescription.Builder ->
         ButtonOptionDsl.addDefaultText$default(`$this_defaultDescription`, `$this$descriptionBuilder`, null, 1, null)
         Unit.INSTANCE
      }
   )
}
