@file:SourceDebugExtension(["SMAP\nControllers.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Controllers.kt\ndev/isxander/yacl3/dsl/ControllersKt\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,120:1\n1#2:121\n*E\n"])

package dev.isxander.yacl3.dsl

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder
import dev.isxander.yacl3.api.controller.ColorControllerBuilder
import dev.isxander.yacl3.api.controller.ControllerBuilder
import dev.isxander.yacl3.api.controller.CyclingListControllerBuilder
import dev.isxander.yacl3.api.controller.DoubleFieldControllerBuilder
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.api.controller.EnumDropdownControllerBuilder
import dev.isxander.yacl3.api.controller.FloatFieldControllerBuilder
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder
import dev.isxander.yacl3.api.controller.ItemControllerBuilder
import dev.isxander.yacl3.api.controller.LongFieldControllerBuilder
import dev.isxander.yacl3.api.controller.LongSliderControllerBuilder
import dev.isxander.yacl3.api.controller.StringControllerBuilder
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import dev.isxander.yacl3.api.controller.ValueFormatter
import java.awt.Color
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.item.Item

public fun tickBox(): (Option<Boolean>) -> ControllerBuilder<Boolean> {
   return { option: Option ->
      val var10000: TickBoxControllerBuilder = TickBoxControllerBuilder.create(option)
      var10000 as ControllerBuilder
   }
}

public fun textSwitch(formatter: ValueFormatter<Boolean>? = null): (Option<Boolean>) -> ControllerBuilder<Boolean> {
   return { option: Option ->
      val var2: BooleanControllerBuilder = BooleanControllerBuilder.create(option)
      if (`$formatter` != null) {
         var2.formatValue(`$formatter`)
      }

      var2 as ControllerBuilder
   }
}

public fun slider(range: IntRange, step: Int = 1, formatter: ValueFormatter<Int>? = null): (Option<Int>) -> ControllerBuilder<Int> {
   return { option: Option ->
      val var4: IntegerSliderControllerBuilder = IntegerSliderControllerBuilder.create(option)
      var4.range(`$range`.getFirst(), `$range`.getLast())
      var4.step(`$step`)
      if (`$formatter` != null) {
         var4.formatValue(`$formatter`)
      }

      var4 as ControllerBuilder
   }
}

public fun slider(range: LongRange, step: Long = 1L, formatter: ValueFormatter<Long>? = null): (Option<Long>) -> ControllerBuilder<Long> {
   return { option: Option ->
      val var5: LongSliderControllerBuilder = LongSliderControllerBuilder.create(option)
      var5.range(`$range`.getFirst(), `$range`.getLast())
      var5.step(`$step`)
      if (`$formatter` != null) {
         var5.formatValue(`$formatter`)
      }

      var5 as ControllerBuilder
   }
}

public fun slider(range: ClosedRange<Float>, step: Float = 1.0F, formatter: ValueFormatter<Float>? = null): (Option<Float>) -> ControllerBuilder<Float> {
   return { option: Option ->
      val var4: FloatSliderControllerBuilder = FloatSliderControllerBuilder.create(option)
      var4.range(`$range`.getStart() as java.lang.Number, `$range`.getEndInclusive() as java.lang.Number)
      var4.step(`$step`)
      if (`$formatter` != null) {
         var4.formatValue(`$formatter`)
      }

      var4 as ControllerBuilder
   }
}

public fun slider(range: ClosedRange<Double>, step: Double = 1.0, formatter: ValueFormatter<Double>? = null): (Option<Double>) -> ControllerBuilder<Double> {
   return { option: Option ->
      val var5: DoubleSliderControllerBuilder = DoubleSliderControllerBuilder.create(option)
      var5.range(`$range`.getStart() as java.lang.Number, `$range`.getEndInclusive() as java.lang.Number)
      var5.step(`$step`)
      if (`$formatter` != null) {
         var5.formatValue(`$formatter`)
      }

      var5 as ControllerBuilder
   }
}

public fun stringField(): (Option<String>) -> ControllerBuilder<String> {
   return { option: Option ->
      val var10000: StringControllerBuilder = StringControllerBuilder.create(option)
      var10000 as ControllerBuilder
   }
}

public fun numberField(min: Int? = null, max: Int? = null, formatter: ValueFormatter<Int>? = null): (Option<Int>) -> ControllerBuilder<Int> {
   return { option: Option ->
      val var4: IntegerFieldControllerBuilder = IntegerFieldControllerBuilder.create(option)
      if (`$min` != null) {
         val var10000: IntegerFieldControllerBuilder = var4.min(`$min`.intValue())
      }

      if (`$max` != null) {
         val var13: IntegerFieldControllerBuilder = var4.max(`$max`.intValue())
      }

      if (`$formatter` != null) {
         var4.formatValue(`$formatter`)
      }

      var4 as ControllerBuilder
   }
}

public fun numberField(min: Long? = null, max: Long? = null, formatter: ValueFormatter<Long>? = null): (Option<Long>) -> ControllerBuilder<Long> {
   return { option: Option ->
      val var4: LongFieldControllerBuilder = LongFieldControllerBuilder.create(option)
      if (`$min` != null) {
         val var10000: LongFieldControllerBuilder = var4.min(`$min`.longValue())
      }

      if (`$max` != null) {
         val var14: LongFieldControllerBuilder = var4.max(`$max`.longValue())
      }

      if (`$formatter` != null) {
         var4.formatValue(`$formatter`)
      }

      var4 as ControllerBuilder
   }
}

public fun numberField(min: Float? = null, max: Float? = null, formatter: ValueFormatter<Float>? = null): (Option<Float>) -> ControllerBuilder<Float> {
   return { option: Option ->
      val var4: FloatFieldControllerBuilder = FloatFieldControllerBuilder.create(option)
      if (`$min` != null) {
         val var10000: FloatFieldControllerBuilder = var4.min(`$min`.floatValue())
      }

      if (`$max` != null) {
         val var13: FloatFieldControllerBuilder = var4.max(`$max`.floatValue())
      }

      if (`$formatter` != null) {
         var4.formatValue(`$formatter`)
      }

      var4 as ControllerBuilder
   }
}

public fun numberField(min: Double? = null, max: Double? = null, formatter: ValueFormatter<Double>? = null): (Option<Double>) -> ControllerBuilder<Double> {
   return { option: Option ->
      val var4: DoubleFieldControllerBuilder = DoubleFieldControllerBuilder.create(option)
      if (`$min` != null) {
         val var10000: DoubleFieldControllerBuilder = var4.min(`$min`.doubleValue())
      }

      if (`$max` != null) {
         val var14: DoubleFieldControllerBuilder = var4.max(`$max`.doubleValue())
      }

      if (`$formatter` != null) {
         var4.formatValue(`$formatter`)
      }

      var4 as ControllerBuilder
   }
}

public fun colorPicker(allowAlpha: Boolean = false): (Option<Color>) -> ControllerBuilder<Color> {
   return { option: Option ->
      val var2: ColorControllerBuilder = ColorControllerBuilder.create(option)
      var2.allowAlpha(`$allowAlpha`)
      var2 as ControllerBuilder
   }
}

public fun <T> cyclingList(values: Iterable<T>, formatter: ValueFormatter<T>? = null): (Option<T>) -> ControllerBuilder<T> {
   return { option: Option ->
      val var3: CyclingListControllerBuilder = CyclingListControllerBuilder.create(option)
      var3.values(`$values`)
      if (`$formatter` != null) {
         var3.formatValue(`$formatter`)
      }

      var3 as ControllerBuilder
   }
}

public fun <T : Enum<T>> enumSwitch(enumClass: Class<T>, formatter: ValueFormatter<T>? = null): (Option<T>) -> ControllerBuilder<T> {
   return { option: Option ->
      val var3: EnumControllerBuilder = EnumControllerBuilder.create(option)
      var3.enumClass(`$enumClass`)
      if (`$formatter` != null) {
         var3.formatValue(`$formatter`)
      }

      var3 as ControllerBuilder
   }
}

public fun <T : Enum<T>> enumDropdown(formatter: ValueFormatter<T>? = null): (Option<T>) -> ControllerBuilder<T> {
   return { option: Option ->
      val var2: EnumDropdownControllerBuilder = EnumDropdownControllerBuilder.create(option)
      if (`$formatter` != null) {
         var2.formatValue(`$formatter`)
      }

      var2 as ControllerBuilder
   }
}

public fun minecraftItem(): (Option<Item>) -> ControllerBuilder<Item> {
   return { option: Option ->
      val var10000: ItemControllerBuilder = ItemControllerBuilder.create(option)
      var10000 as ControllerBuilder
   }
}
