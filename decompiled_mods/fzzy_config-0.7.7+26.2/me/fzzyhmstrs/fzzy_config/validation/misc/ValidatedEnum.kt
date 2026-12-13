package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Locale
import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Predicate
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.screen.entry.WidgetEntry
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedEnum.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,375:1\n12021#2,10:376\n14048#2:386\n14049#2:388\n12031#2:389\n12021#2,10:393\n14048#2:403\n14049#2:405\n12031#2:406\n12021#2,10:411\n14048#2:421\n14049#2:423\n12031#2:424\n11693#2:429\n12040#2,3:430\n9086#2,2:433\n9347#2,4:435\n9086#2,2:439\n9347#2,4:441\n1#3:387\n1#3:404\n1#3:410\n1#3:422\n1#3:428\n777#4:390\n873#4,2:391\n777#4:407\n873#4,2:408\n777#4:425\n873#4,2:426\n*S KotlinDebug\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum\n*L\n128#1:376,10\n128#1:386\n128#1:388\n128#1:389\n220#1:393,10\n220#1:403\n220#1:405\n220#1:406\n243#1:411,10\n243#1:421\n243#1:423\n243#1:424\n83#1:429\n83#1:430,3\n89#1:433,2\n89#1:435,4\n91#1:439,2\n91#1:441,4\n128#1:387\n220#1:404\n243#1:422\n131#1:390\n131#1:391,2\n223#1:407\n223#1:408,2\n246#1:425\n246#1:426,2\n*E\n"])
public open class ValidatedEnum<T extends java.lang.Enum<?>> @JvmOverloads  public constructor(defaultValue: Any,
      widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum.WidgetType = ...
   ) : ValidatedField(defaultValue, null, 2),
   EntryOpener {
   private final val widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum.WidgetType

   private final val validCaseInsensitiveLookup: Boolean
      private final get() {
         return this.validCaseInsensitiveLookup$delegate.getValue() as java.lang.Boolean
      }


   private final val valuesMap: Map<String, Any>
      private final get() {
         return this.valuesMap$delegate.getValue() as MutableMap<java.lang.String, T>
      }


   init {
      this.widgetType = widgetType
      this.validCaseInsensitiveLookup$delegate = LazyKt.lazy({ 
         val var10000: Class = `$defaultValue`.getDeclaringClass()
         val it: Array<java.lang.Enum> = var10000.getEnumConstants() as Array<java.lang.Enum>
         val `destination$iv$iv`: java.util.Collection = ArrayList(it.length)

         for (`item$iv$iv` in it) {
            val var14: java.lang.String = `item$iv$iv`.name().toUpperCase(Locale.ROOT)
            `destination$iv$iv`.add(var14)
         }

         CollectionsKt.toSet(`destination$iv$iv` as java.util.List).size() == it.length
      })
      this.valuesMap$delegate = LazyKt.lazy({ 
         val var28: java.util.Map
         if (`this$0`.validCaseInsensitiveLookup) {
            val var10000: Class = `$defaultValue`.getDeclaringClass()
            val var26: Array<Any> = var10000.getEnumConstants()
            val `destination$iv$iv`: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(var26.length), 16))

            for (`element$iv$iv` in var26) {
               val it: java.lang.Enum = `element$iv$iv` as java.lang.Enum
               val var27: java.lang.String = it.name().toUpperCase(Locale.ROOT)
               `destination$iv$iv`.put(var27, `element$iv$iv`)
            }

            var28 = `destination$iv$iv`
         } else {
            val var29: Class = `$defaultValue`.getDeclaringClass()
            val var30: Array<Any> = var29.getEnumConstants()
            val var18: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(var30.length), 16))

            for (var22 in var30) {
               val var23: java.lang.Enum = var22 as java.lang.Enum
               var18.put(var23.name(), var22)
            }

            var28 = var18
         }

         var28
      })
   }

   public constructor(clazz: Class<Any>)  {
      val var10001: java.lang.Enum = (clazz.getEnumConstants() as Array<java.lang.Enum>)[0]
      this(var10001, null, 2, null)
   }

   public constructor(clazz: Class<Any>, widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum.WidgetType)  {
      val var10001: java.lang.Enum = (clazz.getEnumConstants() as Array<java.lang.Enum>)[0]
      this((T)var10001, widgetType)
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Any> {
      var string: ValidationResult
      try {
         val var10000: java.lang.String
         if (this.validCaseInsensitiveLookup) {
            var10000 = toml.toString().toUpperCase(Locale.ROOT)
         } else {
            var10000 = toml.toString()
         }

         val var7: java.lang.Enum = this.valuesMap.get(var10000)
         if (var7 == null) {
            return ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               this.getStoredValue(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Invalid enum for [$fieldName]. Possible values are: [${this.valuesMap.keySet()}]",
               null,
               8,
               null
            )
         }

         string = ValidationResult.Companion.success(var7)
      } catch (var5: java.lang.Throwable) {
         string = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing enum [$fieldName]", var5)
         }

      return string
   }

   @Internal
   public open fun serialize(input: Any): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input.name()))
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         this.trySet(this.valuesMap.get(input))
      }
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      var var10000: AbstractWidget
      when (ValidatedEnum.WhenMappings.$EnumSwitchMapping$0[this.widgetType.ordinal()]) {
         1 -> var10000 = ValidatedEnum.EnumPopupButtonWidget(Translatable.translation$default(this, null, 1, null) as Component, choicePredicate)
         2 -> var10000 = ValidatedEnum.CyclingOptionsWidget<>(choicePredicate, this as Entry<T, *>)
         3 -> {
            val layout: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).clampWidth(110).build()
            val var35: Class = this.get().getDeclaringClass()
            val var36: Array<Any> = var35.getEnumConstants()
            var var7: java.util.Collection = ArrayList()

            for (`element$iv$iv$iv` in var36) {
               val it: java.lang.Enum = `element$iv$iv$iv` as java.lang.Enum
               var var37: Any = `element$iv$iv$iv` as java.lang.Enum
               if (it == null) {
                  var37 = null
               }

               if (var37 != null) {
                  var7.add(var37)
               }
            }

            val var24: java.lang.Iterable = var7 as java.util.List
            var7 = ArrayList()

            for (var32 in var24) {
               if (choicePredicate.validateEntry(var32 as java.lang.Enum, EntryValidator.ValidationType.STRONG).isValid()) {
                  var7.add(var32)
               }
            }

            val constants: java.util.List = var7 as java.util.List
            val var21: java.util.Iterator = (var7 as java.util.List).iterator()
            var var23: Int = 0

            while (var21.hasNext()) {
               layout.add("choice${var23++}", ValidatedEnum.EnumOptionWidget((T)var21.next(), 110, { c: java.lang.Enum ->
                  !(c == `this$0`.get())
               }, { it: java.lang.Enum ->
                  `this$0`.accept((T)it)
                  PopupWidget.Api.pop()
               }) as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
            }

            var10000 = LayoutClickableWidget(0, 0, 110, 20 * constants.size(), layout)
               .withNarrationAppender(
                  { builder: NarrationElementOutput ->
                     builder.add(
                        NarratedElementType.TITLE,
                        FcText.INSTANCE
                           .translate("fc.validated_field.current", FcText.INSTANCE.transLit(`this$0`.get(), (`this$0`.get() as java.lang.Enum).name()))
                           .append(". ") as Component
                     )
                  }
               )
               break
         }
         4 -> var10000 = ValidatedEnum.EnumScrollablePopupButtonWidget(Translatable.translation$default(this, null, 1, null) as Component, choicePredicate)
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public open fun instanceEntry(): ValidatedEnum<Any> {
      return ValidatedField.copyProvidersTo(this, ValidatedEnum<>(this.getDefaultValue(), this.widgetType))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input == null) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = input.getClass() == this.getDefaultValue().getClass() && this.validateEntry((T)input, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   @Internal
   public override fun provideDescription(fallback: String?): MutableComponent {
      val var10000: FcText = FcText.INSTANCE
      val var10001: java.lang.String = this.descriptionKey()
      val var2: Array<Any> = arrayOfNulls(1)
      var var10004: java.lang.String = fallback
      if (fallback == null) {
         var10004 = this.valuesMap.keySet().toString()
      }

      var2[0] = var10004
      return var10000.translatable(var10001, var2)
   }

   @Internal
   public override fun open(args: List<String>) {
      openPopup$default(this, Translatable.translation$default(this, null, 1, null) as Component, null, null, null, null, 30, null)
   }

   public override fun toString(): String {
      return "Validated Enum[value=${this.getStoredValue()}, validation=${this.valuesMap}]"
   }

   private fun openEnumPopup(
      name: Component,
      choicePredicate: ChoiceValidator<Any> = ChoiceValidator.Companion.any(),
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      val builder: PopupWidget.Builder = PopupWidget.Builder(name, 0, 0, 2, null)
      val var10000: Font = Minecraft.getInstance().font
      val textRenderer: Font = var10000
      var buttonWidth: Int = 86
      val var47: Class = this.get().getDeclaringClass()
      val var48: Array<Any> = var47.getEnumConstants()
      var button: java.util.Collection = ArrayList()

      for (`element$iv$iv$iv` in var48) {
         val it: java.lang.Enum = `element$iv$iv$iv` as java.lang.Enum
         var var49: Any = `element$iv$iv$iv` as java.lang.Enum
         if (it == null) {
            var49 = null
         }

         if (var49 != null) {
            button.add(var49)
         }
      }

      val var34: java.lang.Iterable = button as java.util.List
      button = ArrayList()

      for (var44 in var34) {
         if (choicePredicate.validateEntry(var44 as java.lang.Enum, EntryValidator.ValidationType.STRONG).isValid()) {
            button.add(var44)
         }
      }

      for (var31 in button as java.util.List) {
         buttonWidth = Math.max(buttonWidth, textRenderer.width(FcText.INSTANCE.transLit(var31, var31.name()) as FormattedText))
      }

      buttonWidth = Math.max(150, buttonWidth + 4)
      var var29: java.lang.String = "title"

      for (var36 in button as java.util.List) {
         builder.add(var36.name(), ValidatedEnum.EnumOptionWidget((T)var36, buttonWidth, { c: java.lang.Enum ->
            !(c == `this$0`.get())
         }, { it: java.lang.Enum ->
            `this$0`.accept((T)it)
            PopupWidget.Api.pop()
         }) as LayoutElement, var29, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_CENTER)
         var29 = var36.name()
      }

      builder.positionX(xPosition)
      builder.positionY(yPosition)
      builder.additionalNarration(FcText.INSTANCE.translate("fc.validated_field.current", FcText.INSTANCE.transLit(this.get(), this.get().name())) as Component)
      PopupWidget.Api.push$default(PopupWidget.Api, builder.build(), null, null, 6, null)
   }

   private fun openPopup(
      name: Component,
      choicePredicate: ChoiceValidator<Any> = ChoiceValidator.Companion.any(),
      choiceOptionRunnable: Runnable = { 
         },
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      val var10000: Font = Minecraft.getInstance().font
      val textRenderer: Font = var10000
      var buttonWidth: Int = 86
      val var60: Class = this.get().getDeclaringClass()
      val var61: Array<Any> = var60.getEnumConstants()
      var entryList: java.util.Collection = ArrayList()

      for (it in var61) {
         val itx: java.lang.Enum = it as java.lang.Enum
         var var62: Any = it as java.lang.Enum
         if (itx == null) {
            var62 = null
         }

         if (var62 != null) {
            entryList.add(var62)
         }
      }

      val var34: java.lang.Iterable = entryList as java.util.List
      entryList = ArrayList()

      for (var51 in var34) {
         if (choicePredicate.validateEntry(var51 as java.lang.Enum, EntryValidator.ValidationType.STRONG).isValid()) {
            entryList.add(var51)
         }
      }

      for (var31 in entryList as java.util.List) {
         buttonWidth = Math.max(buttonWidth, textRenderer.width(FcText.INSTANCE.transLit(var31, var31.name()) as FormattedText))
      }

      buttonWidth = Math.max(150, buttonWidth + 4)
      val var29: java.util.List = ArrayList()
      if ((entryList as java.util.List).size() <= 6) {
         buttonWidth += 10
      }

      val var32: java.util.Iterator = (entryList as java.util.List).iterator()
      var var36: Int = 0

      while (var32.hasNext()) {
         val var40: Int = var36++
         val var44: java.lang.Enum = var32.next() as java.lang.Enum
         val var47: ValidatedEnum.EnumOptionWidget = ValidatedEnum.EnumOptionWidget((T)var44, buttonWidth, { c: java.lang.Enum ->
            !(c == `this$0`.get())
         }, { it: java.lang.Enum ->
            `this$0`.accept((T)it)
            PopupWidget.Api.pop()
         })
         val var52: MutableComponent = FcText.INSTANCE.transLit(var44, var44.name())
         val var57: Component = FcText.INSTANCE.descLit(var44, "")
         var29.add(
            { list: DynamicListWidget, var5: Int ->
               WidgetEntry(
                  list,
                  "enum$`$index`",
                  Translatable.Utils.createResult$default(Translatable.Utils, `$n` as Component, `$desc`, null, 4, null),
                  20,
                  (T)(`$button` as NarratableEntry)
               )
            }
         )
      }

      var var33: Int = buttonWidth
      val var63: DynamicListWidget.ListSpec
      if (var29.size() > 6) {
         var33 += 10
         var63 = DynamicListWidget.ListSpec(0, 4, 0, 0, 0, false, "fc.narrator.position.entry", 56, null)
      } else {
         var63 = DynamicListWidget.ListSpec(0, -6, 0, 0, 0, false, "fc.narrator.position.entry", 56, null)
      }

      val var10002: Minecraft = Minecraft.getInstance()
      val var41: DynamicListWidget = DynamicListWidget(var10002, var29, 0, 0, var33, 120, var63)
      val var45: PopupWidget.Builder = PopupWidget.Builder(name, 0, 0, 6, null)
      var45.add("enum_list", var41 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
      if (var29.size() > 6) {
         val var65: Font = Minecraft.getInstance().font
         val var49: NavigableTextFieldWidget = NavigableTextFieldWidget(var65, var33, 20, FcText.INSTANCE.EMPTY)
         var49.setMaxLength(100)
         var49.setValue("")
         var49.setResponder({ s: java.lang.String ->
            openPopup$setColor(`$searchField`, `$entryList`.search(s))
         })
         var49.setTooltip(Tooltip.create(FcText.INSTANCE.translate("fc.config.search.desc") as Component))
         var45.add("choice_search", var49 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_JUSTIFY_WEAK)
      }

      var45.positionX(xPosition)
      var45.positionY(yPosition)
      var45.additionalNarration(FcText.INSTANCE.translate("fc.validated_field.current", FcText.INSTANCE.transLit(this.get(), this.get().name())) as Component)
      PopupWidget.Api.push$default(PopupWidget.Api, var45.build(), null, null, 6, null)
   }

   @JvmOverloads
   open fun ValidatedEnum(defaultValue: T) {
      this(defaultValue, null, 2, null)
   }

   @JvmStatic
   fun `openPopup$setColor`(searchField: NavigableTextFieldWidget, entries: Int) {
      if (entries > 0) {
         searchField.setTextColor(-1)
      } else {
         searchField.setTextColor(-43691)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedEnum.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum$CyclingOptionsWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,375:1\n1#2:376\n1#2:388\n12021#3,10:377\n14048#3:387\n14049#3:389\n12031#3:390\n777#4:391\n873#4,2:392\n*S KotlinDebug\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum$CyclingOptionsWidget\n*L\n353#1:388\n353#1:377,10\n353#1:387\n353#1:389\n353#1:390\n353#1:391\n353#1:392,2\n*E\n"])
   private class CyclingOptionsWidget<T extends java.lang.Enum<?>>(choicePredicate: ChoiceValidator<Any>, entry: Entry<Any, *>) : CustomPressableWidget {
      private final val entry: Entry<Any, *>
      private final val constants: List<Any>

      init {
         val `$i$f$filter`: java.lang.Enum = entry.get() as java.lang.Enum
         super(0, 0, 110, 20, FcText.INSTANCE.transLit(`$i$f$filter`, `$i$f$filter`.name()) as Component)
         this.entry = entry
         val var10001: Any = this.entry.get()
         val var44: Class = (var10001 as java.lang.Enum).getDeclaringClass()
         val var45: Array<Any> = var44.getEnumConstants()
         var var6: java.util.Collection = ArrayList()

         for (`element$iv$iv$iv` in var45) {
            val it: java.lang.Enum = `element$iv$iv$iv` as java.lang.Enum
            var var10000: Any = `element$iv$iv$iv` as java.lang.Enum
            if (it == null) {
               var10000 = null
            }

            if (var10000 != null) {
               var6.add(var10000)
            }
         }

         val var25: java.lang.Iterable = var6 as java.util.List
         var6 = ArrayList()

         for (var38 in var25) {
            if (choicePredicate.validateEntry(var38 as java.lang.Enum, EntryValidator.ValidationType.STRONG).isValid()) {
               var6.add(var38)
            }
         }

         this.constants = var6 as MutableList<T>
         val var28: Component = FcText.INSTANCE.descLit(this.entry, "")
         val itx: Component = if (!(var28.getString() == "")) var28 else null
         if (itx != null) {
            this.setTooltip(Tooltip.create(itx))
         }
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val it: java.lang.Enum = this.entry.get()
         return FcText.INSTANCE.transLit(it, it.name())
      }

      public override fun onPress() {
         val var3: Int = this.constants.indexOf(this.entry.get()) + 1
         val var10000: Int = if (var3.intValue() < this.constants.size()) var3 else null
         val newConst: java.lang.Enum = this.constants.get(var10000 ?: 0)
         this.message = FcText.INSTANCE.transLit(newConst, newConst.name()) as Component
         val var9: Component = FcText.INSTANCE.descLit(newConst, "")
         val itx: Component = if (!(var9.getString() == "")) var9 else null
         if (itx != null) {
            this.setTooltip(Tooltip.create(itx))
         }

         this.entry.accept((T)newConst)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedEnum.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum$EnumOptionWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,375:1\n1#2:376\n*E\n"])
   private class EnumOptionWidget<T extends java.lang.Enum<?>>(thisVal: Any, width: Int, activePredicate: Predicate<Any>, valueApplier: Consumer<Any>) : CustomPressableWidget(
         0, 0, width, 20, FcText.INSTANCE.transLit(thisVal, thisVal.name()) as Component
      ) {
      private final val thisVal: Any
      private final val activePredicate: Predicate<Any>
      private final val valueApplier: Consumer<Any>

      init {
         this.thisVal = (T)thisVal
         this.activePredicate = activePredicate
         this.valueApplier = valueApplier
         val var5: Component = FcText.INSTANCE.descLit(this.thisVal, "")
         val itx: Component = if (!(var5.getString() == "")) var5 else null
         if (itx != null) {
            this.setTooltip(Tooltip.create(itx))
         }
      }

      public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         this.active = this.activePredicate.test(this.thisVal)
         super.renderCustom(context, x, y, width, height, mouseX, mouseY, delta)
      }

      protected open fun createNarrationMessage(): MutableComponent {
         return FcText.INSTANCE.transLit(this.thisVal, this.thisVal.name())
      }

      public override fun onPress() {
         this.valueApplier.accept(this.thisVal)
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedEnum.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum$EnumPopupButtonWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,375:1\n1#2:376\n*E\n"])
   private inner class EnumPopupButtonWidget(name: Component, choicePredicate: ChoiceValidator<Any>) : CustomPressableWidget(
         0, 0, 110, 20, FcText.INSTANCE.EMPTY
      ) {
      private final val name: Component
      private final val choicePredicate: ChoiceValidator<Any>

      init {
         this.name = name
         this.choicePredicate = choicePredicate
      }

      public open fun getMessage(): Component {
         val it: java.lang.Enum = ValidatedEnum.this.get()
         return FcText.INSTANCE.transLit(it, it.name()) as Component
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, this.getMessage())
      }

      public override fun onPress() {
         ValidatedEnum.this.openEnumPopup(this.name, this.choicePredicate, PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `this$0`.getX() + `this$0`.width / 2 - w / 2
         }), PopupWidget.Builder.Positioners.popupContext({ it: Int ->
            `this$0`.getY() - 20
         }))
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedEnum.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedEnum.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedEnum$EnumScrollablePopupButtonWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,375:1\n1#2:376\n*E\n"])
   private inner class EnumScrollablePopupButtonWidget(name: Component, choicePredicate: ChoiceValidator<Any>) : CustomPressableWidget(
         0, 0, 110, 20, FcText.INSTANCE.EMPTY
      ) {
      private final val name: Component
      private final val choicePredicate: ChoiceValidator<Any>

      init {
         this.name = name
         this.choicePredicate = choicePredicate
      }

      public open fun getMessage(): Component {
         val it: java.lang.Enum = ValidatedEnum.this.get()
         return FcText.INSTANCE.transLit(it, it.name()) as Component
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, this.getMessage())
      }

      public override fun onPress() {
         ValidatedEnum.this.openPopup(this.name, this.choicePredicate, { 
         }, PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `this$0`.getX() + `this$0`.width / 2 - w / 2
         }), PopupWidget.Builder.Positioners.popupContext({ it: Int ->
            `this$0`.getY() - 20
         }))
      }
   }

   public enum class WidgetType {
      POPUP,
      CYCLING,
      INLINE,
      SCROLLABLE;

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedEnum.WidgetType> {
         $ENTRIES
      }
   }
}
