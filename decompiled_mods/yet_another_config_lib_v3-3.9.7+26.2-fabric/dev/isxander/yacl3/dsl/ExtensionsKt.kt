@file:SourceDebugExtension(["SMAP\nExtensions.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Extensions.kt\ndev/isxander/yacl3/dsl/ExtensionsKt\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,84:1\n1#2:85\n*E\n"])

package dev.isxander.yacl3.dsl

import dev.isxander.yacl3.api.Binding
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.Option.Builder
import dev.isxander.yacl3.api.controller.ControllerBuilder
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KMutableProperty0
import net.minecraft.locale.Language
import net.minecraft.network.chat.Component

public fun <T : Any> Builder<T>.binding(property: KMutableProperty0<T>, default: T) {
   `$this$binding`.binding(var2, { 
      `$property`.get()
   }, { it: Any ->
      `$property`.set(it)
   })
}

public final var controller: (Option<T>) -> ControllerBuilder<T>
   public final get() {
      throw UnsupportedOperationException()
   }

   public final set(value) {
      `$this$controller`.controller({ p0: Option ->
         `$tmp0`(p0) as ControllerBuilder
      })
   }


public final var binding: Binding<T>
   public final get() {
      throw UnsupportedOperationException()
   }

   public final set(value) {
      `$this$binding`.binding(value)
   }


public final var available: Boolean
   public final get() {
      throw UnsupportedOperationException()
   }

   public final set(value) {
      `$this$available`.available(value)
   }


public fun <T> Builder<T>.descriptionBuilderDyn(block: (dev.isxander.yacl3.api.OptionDescription.Builder, T) -> Unit) {
   `$this$descriptionBuilderDyn`.description({ it: Any ->
      val var2: OptionDescription.Builder = OptionDescription.createBuilder()
      `$block`(var2, it)
      var2.build()
   })
}

public fun Builder<*>.descriptionBuilder(block: (dev.isxander.yacl3.api.OptionDescription.Builder) -> Unit) {
   val var2: OptionDescription.Builder = OptionDescription.createBuilder()
   block(var2)
   `$this$descriptionBuilder`.description(var2.build())
}

public fun dev.isxander.yacl3.api.ButtonOption.Builder.descriptionBuilder(block: (dev.isxander.yacl3.api.OptionDescription.Builder) -> Unit) {
   val var2: OptionDescription.Builder = OptionDescription.createBuilder()
   block(var2)
   `$this$descriptionBuilder`.description(var2.build())
}

public fun dev.isxander.yacl3.api.OptionGroup.Builder.descriptionBuilder(block: (dev.isxander.yacl3.api.OptionDescription.Builder) -> Unit) {
   val var2: OptionDescription.Builder = OptionDescription.createBuilder()
   block(var2)
   `$this$descriptionBuilder`.description(var2.build())
}

public fun dev.isxander.yacl3.api.OptionDescription.Builder.addDefaultText(prefix: String, lines: Int? = null) {
   if (lines != null) {
      if (lines == 1) {
         `$this$addDefaultText`.text(Component.translatable(prefix))
      } else {
         var var7: Int = 1
         val key: Int = lines
         if (1 <= key) {
            while (true) {
               `$this$addDefaultText`.text(Component.translatable("$prefix.$var7"))
               if (var7 == key) {
                  break
               }

               var7++
            }
         }
      }
   } else {
      for (var8 in 1..99) {
         val var9: java.lang.String = "$prefix.$var8"
         if (!Language.getInstance().has("$prefix.$var8")) {
            break
         }

         `$this$addDefaultText`.text(Component.translatable(var9))
      }
   }
}

public fun Builder<*>.available(block: () -> Boolean) {
   `$this$available`.available(block() as java.lang.Boolean)
}

public fun dev.isxander.yacl3.api.OptionDescription.Builder.text(block: () -> Component) {
   `$this$text`.text(block())
}

public fun <T, B : ControllerBuilder<T>> Builder<T>.controller(builder: (Option<T>) -> B, block: (B) -> Unit = { var0: ControllerBuilder ->
      Unit.INSTANCE
   }) {
   `$this$controller`.controller({ it: Option ->
      val var3: Any = `$builder`(it)
      `$block`(var3)
      var3 as ControllerBuilder
   })
}
