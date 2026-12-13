package me.fzzyhmstrs.fzzy_config.validation.misc

import java.awt.Color
import java.util.ArrayList
import java.util.Arrays
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryHandler
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.ValidationBackedNumberFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.VerticalSliderWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.Shorthand
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.SoundManager
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.TextColor
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.level.material.MapColor.Brightness
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementBuildersKt
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedColor.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedColor.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1196:1\n1586#2:1197\n1661#2,3:1198\n1068#2:1201\n1586#2:1202\n1661#2,3:1203\n1068#2:1206\n1586#2:1207\n1661#2,3:1208\n1068#2:1211\n1586#2:1212\n1661#2,3:1213\n1068#2:1216\n1586#2:1217\n1661#2,3:1218\n1068#2:1221\n1586#2:1222\n1661#2,3:1223\n1068#2:1226\n1586#2:1227\n1661#2,3:1228\n1586#2:1231\n1661#2,3:1232\n777#2:1235\n873#2,2:1236\n1068#2:1238\n1586#2:1239\n1661#2,3:1240\n1642#2,10:1243\n1915#2:1253\n1916#2:1256\n1652#2:1257\n1586#2:1258\n1661#2,3:1259\n1586#2:1262\n1661#2,3:1263\n1#3:1254\n1#3:1255\n*S KotlinDebug\n*F\n+ 1 ValidatedColor.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor\n*L\n135#1:1197\n135#1:1198,3\n157#1:1201\n159#1:1202\n159#1:1203,3\n161#1:1206\n163#1:1207\n163#1:1208,3\n175#1:1211\n177#1:1212\n177#1:1213,3\n179#1:1216\n181#1:1217\n181#1:1218,3\n193#1:1221\n195#1:1222\n195#1:1223,3\n197#1:1226\n199#1:1227\n199#1:1228,3\n211#1:1231\n211#1:1232,3\n213#1:1235\n213#1:1236,2\n215#1:1238\n217#1:1239\n217#1:1240,3\n229#1:1243,10\n229#1:1253\n229#1:1256\n229#1:1257\n230#1:1258\n230#1:1259,3\n232#1:1262\n232#1:1263,3\n229#1:1255\n*E\n"])
public open class ValidatedColor : ValidatedField<ValidatedColor.ColorHolder>, EntryOpener {
   private final var presets: List<me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorPreset> = CollectionsKt.emptyList()

   @JvmOverloads
   public constructor(r: Int, g: Int, b: Int, a: Int = Integer.MIN_VALUE) : super(
         ValidatedColor.ColorHolder(r, g, b, if (a > Integer.MIN_VALUE) a else 255, a > Integer.MIN_VALUE), null, 2, null
      )
   @JvmOverloads
   public constructor(transparent: Boolean = true) : super(ValidatedColor.ColorHolder(255, 255, 255, 255, transparent), null, 2, null)
   @JvmOverloads
   public constructor(color: Color, transparent: Boolean = true) : this(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), transparent)
   private constructor(r: Int, g: Int, b: Int, a: Int, alphaMode: Boolean) : super(ValidatedColor.ColorHolder(r, g, b, a, alphaMode), null, 2, null)
   public fun withColorPresets(presets: Collection<Int>): ValidatedColor {
      val `$this$map$iv`: java.lang.Iterable = presets
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(presets, 10))

      for (`item$iv$iv` in `$this$map$iv`) {
         val it: Int = (`item$iv$iv` as java.lang.Number).intValue()
         `destination$iv$iv`.add(
            ValidatedColor.ColorPreset(
               if ((this.get() as ValidatedColor.ColorHolder).alphaMode) it else PortingUtils.INSTANCE.fullAlpha(it),
               (this.get() as ValidatedColor.ColorHolder).alphaMode,
               null,
               4,
               null
            )
         )
      }

      return this.withColorPresets(`destination$iv$iv` as MutableList<ValidatedColor.ColorPreset>)
   }

   public fun withColorPresets(presets: List<me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorPreset>): ValidatedColor {
      this.presets = presets
      return this
   }

   public fun withDyeColorPresets(): ValidatedColor {
      val var10000: ValidatedColor
      val var10001: java.util.List
      if (this.get().opaque()) {
         val var12: java.lang.Iterable = CollectionsKt.sortedWith(
            ValidatedColor.EntriesMappings.entries$0 as java.lang.Iterable, ValidatedColor$withDyeColorPresets$$inlined$sortedBy$1()
         )
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var12, 10))

         for (`item$iv$iv` in var12) {
            `destination$iv$iv`.add(
               ValidatedColor.ColorPreset(
                  (`item$iv$iv` as DyeColor).getTextureDiffuseColor(),
                  (this.get() as ValidatedColor.ColorHolder).alphaMode,
                  FcText.INSTANCE.capital((`item$iv$iv` as DyeColor).name())
               )
            )
         }

         var10001 = `destination$iv$iv` as java.util.List
         var10000 = this
      } else {
         val var14: java.lang.Iterable = CollectionsKt.sortedWith(
            ValidatedColor.EntriesMappings.entries$0 as java.lang.Iterable, ValidatedColor$withDyeColorPresets$$inlined$sortedBy$2()
         )
         val var19: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var14, 10))

         for (var22 in var14) {
            var19.add(
               ValidatedColor.ColorPreset(
                  PortingUtils.INSTANCE.fullAlpha((var22 as DyeColor).getTextureDiffuseColor()),
                  (this.get() as ValidatedColor.ColorHolder).alphaMode,
                  FcText.INSTANCE.capital((var22 as DyeColor).name())
               )
            )
         }

         var10001 = var19 as java.util.List
         var10000 = this
      }

      return var10000.withColorPresets(var10001)
   }

   public fun withSignColorPresets(): ValidatedColor {
      val var10000: ValidatedColor
      val var10001: java.util.List
      if (this.get().opaque()) {
         val var12: java.lang.Iterable = CollectionsKt.sortedWith(
            ValidatedColor.EntriesMappings.entries$0 as java.lang.Iterable, ValidatedColor$withSignColorPresets$$inlined$sortedBy$1()
         )
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var12, 10))

         for (`item$iv$iv` in var12) {
            `destination$iv$iv`.add(
               ValidatedColor.ColorPreset(
                  (`item$iv$iv` as DyeColor).getTextColor(),
                  (this.get() as ValidatedColor.ColorHolder).alphaMode,
                  FcText.INSTANCE.capital((`item$iv$iv` as DyeColor).name())
               )
            )
         }

         var10001 = `destination$iv$iv` as java.util.List
         var10000 = this
      } else {
         val var14: java.lang.Iterable = CollectionsKt.sortedWith(
            ValidatedColor.EntriesMappings.entries$0 as java.lang.Iterable, ValidatedColor$withSignColorPresets$$inlined$sortedBy$2()
         )
         val var19: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var14, 10))

         for (var22 in var14) {
            var19.add(
               ValidatedColor.ColorPreset(
                  PortingUtils.INSTANCE.fullAlpha((var22 as DyeColor).getTextColor()),
                  (this.get() as ValidatedColor.ColorHolder).alphaMode,
                  FcText.INSTANCE.capital((var22 as DyeColor).name())
               )
            )
         }

         var10001 = var19 as java.util.List
         var10000 = this
      }

      return var10000.withColorPresets(var10001)
   }

   public fun withFireworkColorPresets(): ValidatedColor {
      val var10000: ValidatedColor
      val var10001: java.util.List
      if (this.get().opaque()) {
         val var12: java.lang.Iterable = CollectionsKt.sortedWith(
            ValidatedColor.EntriesMappings.entries$0 as java.lang.Iterable, ValidatedColor$withFireworkColorPresets$$inlined$sortedBy$1()
         )
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var12, 10))

         for (`item$iv$iv` in var12) {
            `destination$iv$iv`.add(
               ValidatedColor.ColorPreset(
                  (`item$iv$iv` as DyeColor).getFireworkColor(),
                  (this.get() as ValidatedColor.ColorHolder).alphaMode,
                  FcText.INSTANCE.capital((`item$iv$iv` as DyeColor).name())
               )
            )
         }

         var10001 = `destination$iv$iv` as java.util.List
         var10000 = this
      } else {
         val var14: java.lang.Iterable = CollectionsKt.sortedWith(
            ValidatedColor.EntriesMappings.entries$0 as java.lang.Iterable, ValidatedColor$withFireworkColorPresets$$inlined$sortedBy$2()
         )
         val var19: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var14, 10))

         for (var22 in var14) {
            var19.add(
               ValidatedColor.ColorPreset(
                  PortingUtils.INSTANCE.fullAlpha((var22 as DyeColor).getFireworkColor()),
                  (this.get() as ValidatedColor.ColorHolder).alphaMode,
                  FcText.INSTANCE.capital((var22 as DyeColor).name())
               )
            )
         }

         var10001 = var19 as java.util.List
         var10000 = this
      }

      return var10000.withColorPresets(var10001)
   }

   public fun withMapColorPresets(): ValidatedColor {
      var `$this$map$iv`: java.lang.Iterable = IntRange(0, 63) as java.lang.Iterable
      var `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
      val var6: java.util.Iterator = `$this$map$iv`.iterator()

      while (var6.hasNext()) {
         `destination$iv$iv`.add(MapColor.byId((var6 as IntIterator).nextInt()))
      }

      `$this$map$iv` = `destination$iv$iv` as java.util.List
      `destination$iv$iv` = ArrayList()

      for (var26 in `$this$map$iv`) {
         if (!(var26 as MapColor == MapColor.NONE)) {
            `destination$iv$iv`.add(var26)
         }
      }

      `$this$map$iv` = CollectionsKt.sortedWith(`destination$iv$iv` as java.util.List, ValidatedColor$withMapColorPresets$$inlined$sortedBy$1())
      `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (var27 in `$this$map$iv`) {
         `destination$iv$iv`.add(
            ValidatedColor.ColorPreset(
               (var27 as MapColor).calculateARGBColor(Brightness.HIGH), (this.get() as ValidatedColor.ColorHolder).alphaMode, null, 4, null
            )
         )
      }

      return this.withColorPresets(`destination$iv$iv` as MutableList<ValidatedColor.ColorPreset>)
   }

   public fun withFormattingColorPresets(): ValidatedColor {
      val `$this$mapTo$iv$iv`: java.lang.Iterable = ValidatedColor.EntriesMappings.entries$1 as java.lang.Iterable
      var `destination$iv$iv`: java.util.Collection = ArrayList()

      for (var10 in `$this$mapTo$iv$iv`) {
         val var10000: TextColor = TextColor.fromLegacyFormat(var10 as ChatFormatting)
         val var42: Any = if ((if (var10000 != null) var10000.getValue() else null) != null) var10 as ChatFormatting else null
         if (var42 != null) {
            `destination$iv$iv`.add(var42)
         }
      }

      val colors: java.util.List = `destination$iv$iv` as java.util.List
      val var43: ValidatedColor
      val var10001: java.util.List
      if (this.get().opaque()) {
         val var22: java.lang.Iterable = colors
         `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(colors, 10))

         for (var34 in var22) {
            val var36: ChatFormatting = var34 as ChatFormatting
            val var10002: TextColor = TextColor.fromLegacyFormat(var34 as ChatFormatting)
            val var44: Int = if (var10002 != null) var10002.getValue() else null
            `destination$iv$iv`.add(
               ValidatedColor.ColorPreset(var44, (this.get() as ValidatedColor.ColorHolder).alphaMode, FcText.INSTANCE.capital(var36.name()))
            )
         }

         var10001 = `destination$iv$iv` as java.util.List
         var43 = this
      } else {
         val var23: java.lang.Iterable = colors
         `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(colors, 10))

         for (var35 in var23) {
            val var37: ChatFormatting = var35 as ChatFormatting
            val var45: PortingUtils = PortingUtils.INSTANCE
            val var10003: TextColor = TextColor.fromLegacyFormat(var37)
            val var46: Int = if (var10003 != null) var10003.getValue() else null
            `destination$iv$iv`.add(
               ValidatedColor.ColorPreset(var45.fullAlpha(var46), (this.get() as ValidatedColor.ColorHolder).alphaMode, FcText.INSTANCE.capital(var37.name()))
            )
         }

         var10001 = `destination$iv$iv` as java.util.List
         var43 = this
      }

      return var43.withColorPresets(var10001)
   }

   public fun toHexString(): String {
      return this.get().toHexString()
   }

   public fun setFromHexString(s: String) {
      var var3: Int
      try {
         var3 = Integer.parseUnsignedInt(s, 16)
      } catch (var5: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.warn("Validated Color can't accept input [$s], maintaining current color [${this.toHexString()}]")
         var3 = this.get().toInt()
      }

      this.validateAndSet(this.get().fromInt(var3))
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         try {
            this.setAndUpdate(this.get().fromInt(Integer.parseUnsignedInt(input, 16)))
         } catch (var3: Exception) {
         }
      }
   }

   public fun toInt(): Int {
      return this.get().argb()
   }

   public fun fromInt(i: Int) {
      this.validateAndSet(this.get().fromInt(i))
   }

   public fun r(): Int {
      return (this.get() as ValidatedColor.ColorHolder).r
   }

   public fun g(): Int {
      return (this.get() as ValidatedColor.ColorHolder).g
   }

   public fun b(): Int {
      return (this.get() as ValidatedColor.ColorHolder).b
   }

   public fun a(): Int {
      return (this.get() as ValidatedColor.ColorHolder).a
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
      > {
      return this.getStoredValue().deserializeEntry(toml, fieldName, (byte)1)
   }

   @Internal
   public open fun serialize(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder): ValidationResult<TomlElement> {
      return this.getStoredValue().serializeEntry(input, (byte)1)
   }

   @Internal
   public open fun correctEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder, type: ValidationType): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
      > {
      return this.getStoredValue().correctEntry(input, type)
   }

   @Internal
   public open fun validateEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder, type: ValidationType): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
      > {
      return this.getStoredValue().validateEntry(input, type)
   }

   public open fun instanceEntry(): ValidatedColor {
      return ValidatedField.copyProvidersTo(this as ValidatedField<ValidatedColor.ColorHolder>, this.getStoredValue().instance())
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is ValidatedColor.ColorHolder && this.validateEntry(input as ValidatedColor.ColorHolder, EntryValidator.ValidationType.STRONG).isValid()
   }

   public open fun copyValue(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder {
      return ValidatedColor.ColorHolder.copy$default(input, 0, 0, 0, 0, false, 31, null)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder>): AbstractWidget {
      return CustomButtonWidget.Companion.builder({ it: CustomButtonWidget ->
         `this$0`.openColorEditPopup()
      }).size(110, 20).messageSupplier({ 
         FcText.INSTANCE.lit(`this$0`.toHexString()) as Component
      }).build()
   }

   @Internal
   public override fun open(args: List<String>) {
      this.openColorEditPopup()
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset? {
      return Decorated.DecoratedOffset(ValidatedColor.ColorDecoration({ 
         `this$0`.get().argb()
      }), 2, 2)
   }

   public override fun toString(): String {
      return "ValidatedColor[value=${this.toHexString()}, validation=${if (this.get().opaque()) "RGB 0..255, no Transparency" else "RGBA 0.255"}]"
   }

   private fun openColorEditPopup() {
      val var10000: Font = Minecraft.getInstance().font
      val mutableColor: ValidatedColor.MutableColor = this.get().mutable(Companion.validatedString(this.toHexString(), this.get().opaque()))
      val popup: PopupWidget.Builder = PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
         .add(
            "r_name",
            StringWidget(12, 20, FcText.INSTANCE.translate("fc.validated_field.color.r") as Component, var10000) as LayoutElement,
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "g_name",
            StringWidget(12, 20, FcText.INSTANCE.translate("fc.validated_field.color.g") as Component, var10000) as LayoutElement,
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         .add(
            "b_name",
            StringWidget(12, 20, FcText.INSTANCE.translate("fc.validated_field.color.b") as Component, var10000) as LayoutElement,
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         if ((this.getStoredValue() as ValidatedColor.ColorHolder).alphaMode) {
         popup.add(
            "a_name",
            StringWidget(12, 20, FcText.INSTANCE.translate("fc.validated_field.color.a") as Component, var10000) as LayoutElement,
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
      }

      popup.add("r_box", ValidationBackedNumberFieldWidget(45, 20, { 
            `$mutableColor`.r
         }, ChoiceValidator.Companion.any(), { d: java.lang.Double ->
            `$mutableColor`.validate((int)d.doubleValue())
         }, { r: Int ->
            `$mutableColor`.updateRGB(r, `$mutableColor`.g, `$mutableColor`.b)
         }, false, 0.0, 192, null) as LayoutElement, "r_name", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
         .add("g_box", ValidationBackedNumberFieldWidget(45, 20, { 
            `$mutableColor`.g
         }, ChoiceValidator.Companion.any(), { d: java.lang.Double ->
            `$mutableColor`.validate((int)d.doubleValue())
         }, { g: Int ->
            `$mutableColor`.updateRGB(`$mutableColor`.r, g, `$mutableColor`.b)
         }, false, 0.0, 192, null) as LayoutElement, "g_name", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
         .add("b_box", ValidationBackedNumberFieldWidget(45, 20, { 
            `$mutableColor`.b
         }, ChoiceValidator.Companion.any(), { d: java.lang.Double ->
            `$mutableColor`.validate((int)d.doubleValue())
         }, { b: Int ->
            `$mutableColor`.updateRGB(`$mutableColor`.r, `$mutableColor`.g, b)
         }, false, 0.0, 192, null) as LayoutElement, "b_name", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
         if ((this.getStoredValue() as ValidatedColor.ColorHolder).alphaMode) {
         var var47: PopupWidget.Builder = popup
         var var10001: java.lang.String = "a_box"
         val var57: EditBox
         if (this.get().transparent()) {
            var57 = ValidationBackedNumberFieldWidget(45, 20, { 
               `$mutableColor`.a
            }, ChoiceValidator.Companion.any(), { d: java.lang.Double ->
               `$mutableColor`.validate((int)d.doubleValue())
            }, { a: Int ->
               `$mutableColor`.updateA(a)
            }, false, 0.0, 192, null)
         } else {
            val var23: EditBox = EditBox(var10000, 45, 20, FcText.INSTANCE.lit("255") as Component)
            var23.setEditable(false)
            var47 = popup
            var10001 = "a_box"
            var57 = var23
         }

         var47.add(var10001, var57 as LayoutElement, "a_name", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
      }

      popup.add(
            "hl_map",
            ValidatedColor.HLMapWidget(mutableColor) as LayoutElement,
            "r_box",
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
         .add("s_slider", VerticalSliderWidget({ 
            (double)`$mutableColor`.s
         }, 0, 0, 20, 68, FcText.INSTANCE.EMPTY, { d: java.lang.Double ->
            `$mutableColor`.updateHSL(`$mutableColor`.h, (float)d.doubleValue(), `$mutableColor`.l)
         }) as LayoutElement, "hl_map", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
         if ((this.getStoredValue() as ValidatedColor.ColorHolder).alphaMode) {
         val var27: ValidatedColor.ClickToSubmitTextFieldWidget = ValidatedColor.ClickToSubmitTextFieldWidget(64, 20, mutableColor.hex, null, 8, null)
         val var30: CustomButtonWidget = CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               `$hexBox`.submit()
               `$mutableColor`.updateFromHex()
            })
            .activeSupplier({ 
               `$hexBox`.isSubmittable()
            })
            .textures(
               Fzzy_configKt.fcId("widget/action/accept"),
               Fzzy_configKt.fcId("widget/action/accept_inactive"),
               Fzzy_configKt.fcId("widget/action/accept_highlighted")
            )
            .tooltip(FcText.INSTANCE.translate("fc.button.accept") as Component)
            .narrationSupplier({ var0: Boolean, var1: Supplier ->
               FcText.INSTANCE.translate("fc.button.accept")
            })
            .size(20, 20)
            .build()
            var27.submitButton = var30 as AbstractWidget
         popup.add("hex_box", var27 as LayoutElement, "hl_map", LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.VERTICAL_TO_LEFT_EDGE)
         val var49: UnaryOperator = { var0: Int ->
            0
         }
         val var62: UnaryOperator = UnaryOperator.identity()
         popup.pushSpacing(var49, var62)
         popup.add("hex_box_submit", var30 as LayoutElement, "hex_box", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
         popup.popSpacing()
      } else {
         val var28: ValidatedColor.ClickToSubmitTextFieldWidget = ValidatedColor.ClickToSubmitTextFieldWidget(129, 20, mutableColor.hex, null, 8, null)
         val var31: CustomButtonWidget = CustomButtonWidget.Companion
            .builder({ it: CustomButtonWidget ->
               `$hexBox`.submit()
               `$mutableColor`.updateFromHex()
            })
            .activeSupplier({ 
               `$hexBox`.isSubmittable()
            })
            .textures(
               Fzzy_configKt.fcId("widget/action/accept"),
               Fzzy_configKt.fcId("widget/action/accept_inactive"),
               Fzzy_configKt.fcId("widget/action/accept_highlighted")
            )
            .tooltip(FcText.INSTANCE.translate("fc.button.accept") as Component)
            .narrationSupplier({ var0: Boolean, var1: Supplier ->
               FcText.INSTANCE.translate("fc.button.accept")
            })
            .size(20, 20)
            .build()
            var28.submitButton = var31 as AbstractWidget
         popup.add("hex_box", var28 as LayoutElement, "b_name", LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.VERTICAL_TO_LEFT_EDGE)
         val var50: UnaryOperator = { var0: Int ->
            0
         }
         val var65: UnaryOperator = UnaryOperator.identity()
         popup.pushSpacing(var50, var65)
         popup.add("hex_box_submit", var31 as LayoutElement, "hex_box", LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
         popup.popSpacing()
      }

      PopupWidget.Builder.addDoneWidget$default(popup, { it: CustomButtonWidget ->
         `this$0`.setAndUpdate(`$mutableColor`.createHolder())
         PopupWidget.Api.pop()
      }, null, 0, 6, null).onClose({ 
         `this$0`.setAndUpdate(`$mutableColor`.createHolder())
      }).noCloseOnClick()
      if (!this.presets.isEmpty()) {
         popup.pushChildLayout(PopupWidget.ChildPosition.RIGHT, { b: LayoutWidget.Builder ->
            b.spacingH(5).paddingH(7)
         })
         val var29: Array<LayoutWidget.Position> = arrayOf(
            LayoutWidget.Position.Impl.BELOW,
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.ALIGN_LEFT
         )
         val var33: Array<LayoutWidget.Position> = arrayOf(LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.VERTICAL_TO_LEFT_EDGE)
         val var39: Array<LayoutWidget.Position> = arrayOf(LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE, LayoutWidget.Position.Impl.RIGHT)
         val var40: java.util.Iterator = this.presets.iterator()
         var var8: Int = 0

         while (var40.hasNext()) {
            val index: Int = var8++
            val color: ValidatedColor.ColorPreset = var40.next() as ValidatedColor.ColorPreset
            val name: java.lang.String = "preset$index"
            val button: ValidatedColor.PresetWidget = ValidatedColor.PresetWidget(color, { 
               `$mutableColor`.updateARGB(`$color`.color)
            })
            if (index == 0) {
               popup.add(name, button as LayoutElement, Arrays.copyOf(var29, var29.length))
            } else if (index % 8 == 0) {
               popup.add(name, button as LayoutElement, "preset${index - 8}", Arrays.copyOf(var39, var39.length))
            } else {
               popup.add(name, button as LayoutElement, "preset${index - 1}", Arrays.copyOf(var33, var33.length))
            }
         }

         popup.popChildLayout()
      }

      PopupWidget.Api.push$default(PopupWidget.Api, popup.build(), null, null, 6, null)
   }

   @JvmOverloads
   open fun ValidatedColor(r: Int, g: Int, b: Int) {
      this(r, g, b, 0, 8, null)
   }

   @JvmOverloads
   open fun ValidatedColor() {
      this(false, 1, null)
   }

   @JvmOverloads
   open fun ValidatedColor(color: Color) {
      this(color, false, 2, null)
   }

   private class ClickToSubmitTextFieldWidget(width: Int, height: Int, input: Entry<String, *>, submitButton: AbstractWidget? = null) : EditBox(
            Minecraft.getInstance().font, 0, 0, width, height, FcText.INSTANCE.EMPTY
         ),
      Consumer<GuiEventListener> {
      private final val input: Entry<String, *>

      public final var submitButton: AbstractWidget?
         internal set

      private final var cachedValue: String
      private final var storedValue: String
      private final var isValid: Boolean
      private final var dirty: Boolean

      init {
         this.input = input
         this.submitButton = submitButton
         var var10001: Any = this.input.get()
         this.cachedValue = var10001 as java.lang.String
         var10001 = this.input.get()
         this.storedValue = var10001 as java.lang.String
         this.isValid = true
         this.input.listenToEntry({ e: Entry ->
            var var10001: java.lang.String = (java.lang.String)e.get()
            `this$0`.cachedValue = var10001
            if (!`this$0`.dirty) {
               var10001 = e.get()
               `this$0`.storedValue = var10001 as java.lang.String
               `this$0`.setValue(e.get() as java.lang.String)
               var10001 = `this$0`.getValue()
               `this$0`.isValidTest(var10001)
            }
         })
         this.setMaxLength(8)
         this.setValue(this.input.get())
         this.setResponder({ s: java.lang.String ->
            `this$0`.isValid = `this$0`.isValidTest(s)
         })
      }

      public fun isSubmittable(): Boolean {
         return this.isValid && !(this.cachedValue == this.storedValue)
      }

      public fun submit() {
         if (this.isSubmittable()) {
            this.dirty = false
            this.input.accept(this.storedValue)
         }
      }

      public fun isValidTest(s: String): Boolean {
         val result: ValidationResult = this.input.validateEntry(s, EntryValidator.ValidationType.STRONG)
         val var10000: Boolean
         if (result.isError()) {
            this.setTooltip(Tooltip.create(FcText.INSTANCE.lit(result.getError()) as Component))
            this.setTextColor(-43691)
            var10000 = false
         } else {
            this.setTooltip(null)
            this.storedValue = result.get() as java.lang.String
            this.setTextColor(-1)
            var10000 = true
         }

         return var10000
      }

      public open fun charTyped(input: CharacterEvent): Boolean {
         this.dirty = true
         return super.charTyped(input)
      }

      protected open fun createNarrationMessage(): MutableComponent {
         return FcText.INSTANCE.translate("gui.narrate.editBox", "", "")
      }

      public open fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, this.createNarrationMessage() as Component)
         builder.nest().add(NarratedElementType.TITLE, "${this.getValue()}. ")
      }

      public open fun accept(t: GuiEventListener?) {
         if (!(t == this) && !(t == this.submitButton) && this.isSubmittable()) {
            var var10001: java.lang.String = this.input.get()
            this.storedValue = var10001
            var10001 = this.input.get()
            this.cachedValue = var10001 as java.lang.String
            this.setValue(this.input.get())
            var10001 = this.getValue()
            this.isValidTest(var10001)
            this.dirty = false
         }
      }
   }

   private class ColorDecoration(colorSupplier: Supplier<Int>) : Decorated {
      private final val colorSupplier: Supplier<Int>

      init {
         this.colorSupplier = colorSupplier
      }

      public override fun renderDecoration(context: GuiGraphicsExtractor, x: Int, y: Int, delta: Float, enabled: Boolean, selected: Boolean) {
         TextureDeco.INSTANCE.DECO_FRAME.renderDecoration(context, x, y, delta, enabled, selected)
         val var10001: Int = x + 2
         val var10002: Int = y + 2
         val var10003: Int = x + 14
         val var10004: Int = y + 14
         val var10005: Any = this.colorSupplier.get()
         context.fill(var10001, var10002, var10003, var10004, (var10005 as java.lang.Number).intValue())
      }
   }

   public data class ColorHolder(r: Int, g: Int, b: Int, a: Int, alphaMode: Boolean) : EntryHandler<ValidatedColor.ColorHolder> {
      public final val r: Int
      public final val g: Int
      public final val b: Int
      public final val a: Int
      public final val alphaMode: Boolean
      private final val validator: Predicate<Int>

      init {
         this.r = r
         this.g = g
         this.b = b
         this.a = a
         this.alphaMode = alphaMode
         this.validator = { i: Int ->
            val var1: Int = i
            0 <= var1 && var1 < 256
         }
      }

      public fun transparent(): Boolean {
         return this.alphaMode
      }

      public fun opaque(): Boolean {
         return !this.alphaMode
      }

      public fun toHexString(): String {
         val var10000: java.lang.String
         if (this.opaque()) {
            val var4: Array<Any> = arrayOf(this.toInt() and 16777215)
            var10000 = java.lang.String.format("%06X", Arrays.copyOf(var4, var4.length))
         } else {
            val var6: Array<Any> = arrayOf(this.toInt())
            var10000 = java.lang.String.format("%08X", Arrays.copyOf(var6, var6.length))
         }

         return var10000
      }

      public fun argb(): Int {
         return (this.a and 255) shl 24 or (this.r and 255) shl 16 or (this.g and 255) shl 8 or (this.b and 255) shl 0
      }

      public fun toInt(): Int {
         return this.argb()
      }

      public fun fromInt(i: Int): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder {
         val components: Color = Color(i, this.alphaMode)
         return copy$default(this, components.getRed(), components.getGreen(), components.getGreen(), components.getAlpha(), false, 16, null)
      }

      @JvmOverloads
      public fun mutable(hex: ValidatedString = ValidatedColor.Companion.validatedString(this.toHexString(), this.opaque())): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.MutableColor {
         val mutable: ValidatedColor.MutableColor = ValidatedColor.MutableColor(hex, this.alphaMode)
         mutable.updateRGB(this.r, this.g, this.b)
         mutable.updateA(this.a)
         return mutable
      }

      public fun instance(): ValidatedColor {
         return ValidatedColor(this.r, this.g, this.b, this.a, this.alphaMode, null)
      }

      @Deprecated(message = "Implement the override using ValidationResult.ErrorEntry.Mutable. Scheduled for removal in 0.8.0.")
      @Internal
      public open fun serializeEntry(
         input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder?,
         errorBuilder: MutableList<String>,
         flags: Byte
      ): TomlElement {
         return ValidationResult.Companion.report(this.serializeEntry(input, flags), errorBuilder).get()
      }

      @Internal
      public open fun serializeEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder?, flags: Byte): ValidationResult<TomlElement> {
         // $VF: Couldn't be decompiled
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
         //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
         //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
         //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
         //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:288)
         //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
         //
         // Bytecode:
         // 000: new net/peanuuutz/tomlkt/TomlTableBuilder
         // 003: dup
         // 004: bipush 0
         // 005: bipush 1
         // 006: aconst_null
         // 007: invokespecial net/peanuuutz/tomlkt/TomlTableBuilder.<init> (IILkotlin/jvm/internal/DefaultConstructorMarker;)V
         // 00a: astore 3
         // 00b: nop
         // 00c: aload 1
         // 00d: ifnonnull 0ae
         // 010: aload 3
         // 011: ldc "r"
         // 013: aload 0
         // 014: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.r I
         // 017: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 01a: checkcast net/peanuuutz/tomlkt/TomlElement
         // 01d: bipush 1
         // 01e: anewarray 233
         // 021: astore 4
         // 023: aload 4
         // 025: bipush 0
         // 026: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 029: dup
         // 02a: ldc "Red component, 0 to 255"
         // 02c: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 02f: aastore
         // 030: aload 4
         // 032: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 035: aload 3
         // 036: ldc "g"
         // 038: aload 0
         // 039: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.g I
         // 03c: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 03f: checkcast net/peanuuutz/tomlkt/TomlElement
         // 042: bipush 1
         // 043: anewarray 233
         // 046: astore 4
         // 048: aload 4
         // 04a: bipush 0
         // 04b: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 04e: dup
         // 04f: ldc "Green component, 0 to 255"
         // 051: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 054: aastore
         // 055: aload 4
         // 057: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 05a: aload 3
         // 05b: ldc "b"
         // 05d: aload 0
         // 05e: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.b I
         // 061: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 064: checkcast net/peanuuutz/tomlkt/TomlElement
         // 067: bipush 1
         // 068: anewarray 233
         // 06b: astore 4
         // 06d: aload 4
         // 06f: bipush 0
         // 070: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 073: dup
         // 074: ldc "Blue component, 0 to 255"
         // 076: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 079: aastore
         // 07a: aload 4
         // 07c: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 07f: aload 0
         // 080: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.alphaMode Z
         // 083: ifeq 149
         // 086: aload 3
         // 087: ldc "a"
         // 089: aload 0
         // 08a: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.a I
         // 08d: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 090: checkcast net/peanuuutz/tomlkt/TomlElement
         // 093: bipush 1
         // 094: anewarray 233
         // 097: astore 4
         // 099: aload 4
         // 09b: bipush 0
         // 09c: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 09f: dup
         // 0a0: ldc "Alpha component, 0 to 255"
         // 0a2: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 0a5: aastore
         // 0a6: aload 4
         // 0a8: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 0ab: goto 149
         // 0ae: aload 3
         // 0af: ldc "r"
         // 0b1: aload 1
         // 0b2: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.r I
         // 0b5: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 0b8: checkcast net/peanuuutz/tomlkt/TomlElement
         // 0bb: bipush 1
         // 0bc: anewarray 233
         // 0bf: astore 4
         // 0c1: aload 4
         // 0c3: bipush 0
         // 0c4: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 0c7: dup
         // 0c8: ldc "Red component, 0 to 255"
         // 0ca: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 0cd: aastore
         // 0ce: aload 4
         // 0d0: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 0d3: aload 3
         // 0d4: ldc "g"
         // 0d6: aload 1
         // 0d7: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.g I
         // 0da: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 0dd: checkcast net/peanuuutz/tomlkt/TomlElement
         // 0e0: bipush 1
         // 0e1: anewarray 233
         // 0e4: astore 4
         // 0e6: aload 4
         // 0e8: bipush 0
         // 0e9: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 0ec: dup
         // 0ed: ldc "Green component, 0 to 255"
         // 0ef: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 0f2: aastore
         // 0f3: aload 4
         // 0f5: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 0f8: aload 3
         // 0f9: ldc "b"
         // 0fb: aload 1
         // 0fc: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.b I
         // 0ff: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 102: checkcast net/peanuuutz/tomlkt/TomlElement
         // 105: bipush 1
         // 106: anewarray 233
         // 109: astore 4
         // 10b: aload 4
         // 10d: bipush 0
         // 10e: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 111: dup
         // 112: ldc "Blue component, 0 to 255"
         // 114: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 117: aastore
         // 118: aload 4
         // 11a: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 11d: aload 1
         // 11e: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.alphaMode Z
         // 121: ifeq 149
         // 124: aload 3
         // 125: ldc "a"
         // 127: aload 1
         // 128: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder.a I
         // 12b: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (I)Lnet/peanuuutz/tomlkt/TomlLiteral;
         // 12e: checkcast net/peanuuutz/tomlkt/TomlElement
         // 131: bipush 1
         // 132: anewarray 233
         // 135: astore 4
         // 137: aload 4
         // 139: bipush 0
         // 13a: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
         // 13d: dup
         // 13e: ldc "Alpha component, 0 to 255"
         // 140: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$ColorHolder$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
         // 143: aastore
         // 144: aload 4
         // 146: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
         // 149: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
         // 14c: aload 3
         // 14d: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.build ()Lnet/peanuuutz/tomlkt/TomlTable;
         // 150: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.success (Ljava/lang/Object;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
         // 153: astore 4
         // 155: goto 171
         // 158: astore 5
         // 15a: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
         // 15d: aload 3
         // 15e: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.build ()Lnet/peanuuutz/tomlkt/TomlTable;
         // 161: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.INSTANCE Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors;
         // 164: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Errors.getSERIALIZATION ()Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;
         // 167: ldc_w "Exception serializing color"
         // 16a: aload 5
         // 16c: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.error (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Type;Ljava/lang/String;Ljava/lang/Throwable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
         // 16f: astore 4
         // 171: aload 4
         // 173: areturn
      }

      @Deprecated(message = "Implement the override without an errorBuilder. Scheduled for removal in 0.8.0. In 0.7.0, the provided ValidationResult should encapsulate all encountered errors, and all passed errors will be incorporated into a parent result as applicable.")
      @Internal
      public override fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<
            me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
         > {
         return ValidationResult.Companion.report(this.deserializeEntry(toml, fieldName, flags), errorBuilder)
      }

      @Internal
      public override fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<
            me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
         > {
         var errors: ValidationResult
         try {
            var e: TomlTable
            var var13: Int
            run label61@{
               var11 = ValidationResult.Companion.createMutable("Error(s) deserializing color [$fieldName]")
               e = TomlElementKt.asTomlTable(toml)
               val var10000: TomlElement = e.get("r") as TomlElement
               if (var10000 != null) {
                  val var12: TomlLiteral = TomlElementKt.asTomlLiteral(var10000)
                  if (var12 != null) {
                     var13 = TomlElementKt.toInt(var12)
                     return@label61
                  }
               }

               var13 = (ValidationResult.ErrorEntry.Mutable.report$default(
                     var11, this.r, ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Error with 'r' component, using previous value.", null, 8, null
                  ) as java.lang.Number)
                  .intValue()
               }

            run label64@{
               val var14: TomlElement = e.get("g") as TomlElement
               if (var14 != null) {
                  val var15: TomlLiteral = TomlElementKt.asTomlLiteral(var14)
                  if (var15 != null) {
                     var13 = TomlElementKt.toInt(var15)
                     return@label64
                  }
               }

               var13 = (ValidationResult.ErrorEntry.Mutable.report$default(
                     var11, this.g, ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Error with 'g' component, using previous value.", null, 8, null
                  ) as java.lang.Number)
                  .intValue()
               }

            run label67@{
               val var17: TomlElement = e.get("b") as TomlElement
               if (var17 != null) {
                  val var18: TomlLiteral = TomlElementKt.asTomlLiteral(var17)
                  if (var18 != null) {
                     var13 = TomlElementKt.toInt(var18)
                     return@label67
                  }
               }

               var13 = (ValidationResult.ErrorEntry.Mutable.report$default(
                     var11, this.b, ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Error with 'b' component, using previous value.", null, 8, null
                  ) as java.lang.Number)
                  .intValue()
               }

            if (!this.alphaMode) {
               var13 = 255
            } else {
               run label70@{
                  val var20: TomlElement = e.get("a") as TomlElement
                  if (var20 != null) {
                     val var21: TomlLiteral = TomlElementKt.asTomlLiteral(var20)
                     if (var21 != null) {
                        var13 = TomlElementKt.toInt(var21)
                        return@label70
                     }
                  }

                  var13 = 255
               }
            }

            errors = ValidationResult.Companion.ofMutable(ValidatedColor.ColorHolder(var13, var13, var13, var13, this.alphaMode), var11)
         } catch (var10: java.lang.Throwable) {
            errors = ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               this,
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Exception deserializing color [$fieldName], using previous value.",
               null,
               8,
               null
            )
         }

         return errors
      }

      @Internal
      public open fun validateEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder, type: ValidationType): ValidationResult<
            me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
         > {
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable$default(ValidationResult.Companion, null, 1, null)
         if (!this.validator.test(input.r)) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errors, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "Red component ${input.r} outside 0-255", null, 4, null
            )
         }

         if (!this.validator.test(input.g)) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errors, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "Green component ${input.g} outside 0-255", null, 4, null
            )
         }

         if (!this.validator.test(input.b)) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errors, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "Blue component ${input.b} outside 0-255", null, 4, null
            )
         }

         if (input.alphaMode) {
            if (!this.validator.test(input.a)) {
               ValidationResult.ErrorEntry.Mutable.addError$default(
                  errors, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "Alpha component ${input.a} outside 0-255", null, 4, null
               )
            }
         } else if (input.a != 255) {
            ValidationResult.ErrorEntry.Mutable.addError$default(
               errors, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "Non-transparent color can't have alpha value other than 255", null, 4, null
            )
         }

         return ValidationResult.Companion.ofMutable(input, errors)
      }

      @Internal
      public open fun correctEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder, type: ValidationType): ValidationResult<
            me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder
         > {
         return ValidationResult.Companion
            .bimap(
               this.validateEntry(input, type),
               { v: ValidationResult ->
                  if (v.isError())
                     ValidationResult.Companion
                        .error(
                           ValidatedColor.ColorHolder(
                              Mth.clamp((v.get() as ValidatedColor.ColorHolder).r, 0, 255),
                              Mth.clamp((v.get() as ValidatedColor.ColorHolder).g, 0, 255),
                              Mth.clamp((v.get() as ValidatedColor.ColorHolder).b, 0, 255),
                              if ((v.get() as ValidatedColor.ColorHolder).alphaMode) Mth.clamp(`$input`.a, 0, 255) else 255,
                              (v.get() as ValidatedColor.ColorHolder).alphaMode
                           ),
                           v.getErrorEntry()
                        )
                     else
                     v
                  }
            )
         }

      public override fun toString(): String {
         return "[r=${this.r}, g=${this.g}, b=${this.b}, a=${this.a}]"
      }

      public operator fun component1(): Int {
         return this.r
      }

      public operator fun component2(): Int {
         return this.g
      }

      public operator fun component3(): Int {
         return this.b
      }

      public operator fun component4(): Int {
         return this.a
      }

      public operator fun component5(): Boolean {
         return this.alphaMode
      }

      public fun copy(r: Int = this.r, g: Int = this.g, b: Int = this.b, a: Int = this.a, alphaMode: Boolean = this.alphaMode): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder {
         return ValidatedColor.ColorHolder(r, g, b, a, alphaMode)
      }

      public override fun hashCode(): Int {
         return (((Integer.hashCode(this.r) * 31 + Integer.hashCode(this.g)) * 31 + Integer.hashCode(this.b)) * 31 + Integer.hashCode(this.a)) * 31
            + java.lang.Boolean.hashCode(this.alphaMode)
         }

      public override operator fun equals(other: Any?): Boolean {
         label46@
         if (this === other) {
            return true
         } else {
            return other is ValidatedColor.ColorHolder
               && this.r == (other as ValidatedColor.ColorHolder).r
               && this.g == (other as ValidatedColor.ColorHolder).g
               && this.b == (other as ValidatedColor.ColorHolder).b
               && this.a == (other as ValidatedColor.ColorHolder).a
               && this.alphaMode == (other as ValidatedColor.ColorHolder).alphaMode
            }
      }

      @JvmOverloads
      fun mutable(): ValidatedColor.MutableColor {
         mutable$default(this, null, 1, null)
      }
   }

   public class ColorPreset(color: Int,
      alphaMode: Boolean,
      tooltip: Component = FcText.INSTANCE.lit(ValidatedColor.Companion.toHexString(color, alphaMode)) as Component
   ) {
      public final val color: Int
      public final val tooltip: Component

      init {
         this.color = color
         this.tooltip = tooltip
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedColor.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedColor.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedColor$Companion\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1196:1\n1#2:1197\n*E\n"])
   public companion object {
      public fun String.validatedColor(transparent: Boolean = true): ValidatedColor {
         val str: java.lang.String = StringsKt.replace$default(
            StringsKt.replace$default(`$this$validatedColor`, "#", "", false, 4, null), "0x", "", false, 4, null
         )
         val result: ValidationResult = this.validatedString(str, !transparent).validateEntry(str, EntryValidator.ValidationType.WEAK)
         if (result.isError()) {
            result.log(ValidationResult.ErrorEntry.Companion.ENTRY_ERROR_LOGGER)
            throw IllegalStateException("Invalid color string")
         } else {
            var var7: Int
            try {
               var7 = Integer.parseUnsignedInt(str, 16)
            } catch (var9: java.lang.Throwable) {
               throw IllegalStateException("Error parsing shorthand color [$`$this$validatedColor`]")
            }

            return Shorthand.validated(Color(var7, transparent), transparent)
         }
      }

      private fun validatedString(str: String, opaque: Boolean): ValidatedString {
         return ValidatedString.Builder(str)
            .both(
               { s: java.lang.String, var1: EntryValidator.ValidationType ->
                  val var10000: ValidationResult
                  if (s.length() > 8) {
                     var10000 = ValidationResult.Companion.error$default(
                        ValidationResult.Companion, s, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "String too long for a color Integer", null, 8, null
                     )
                  } else {
                     var var2: ValidationResult
                     try {
                        Integer.parseUnsignedInt(s, 16)
                        var2 = ValidationResult.Companion.success(s)
                     } catch (var4: java.lang.Throwable) {
                        var2 = ValidationResult.Companion.error(s, ValidationResult.Errors.INSTANCE.INVALID, "String not parsable as color Integer", var4)
                     }

                     var10000 = var2
                  }

                  var10000
               }
            )
            .withCorrector()
            .both(
               { s: java.lang.String, var2: EntryValidator.ValidationType ->
                  if (StringsKt.contains$default(s, '#', false, 2, null)) {
                     ValidationResult.Companion.error$default(
                        ValidationResult.Companion,
                        StringsKt.replace$default(s, "#", "", false, 4, null),
                        ValidationResult.Errors.INSTANCE.INVALID,
                        "'#' prefixes not allowed",
                        null,
                        8,
                        null
                     )
                  } else if (StringsKt.contains$default(s, "0x", false, 2, null)) {
                     ValidationResult.Companion.error$default(
                        ValidationResult.Companion,
                        StringsKt.replace$default(s, "0x", "", false, 4, null),
                        ValidationResult.Errors.INSTANCE.INVALID,
                        "'0x' prefixes not allowed",
                        null,
                        8,
                        null
                     )
                  } else if (s.length() > 8) {
                     val var10000: ValidationResult.Companion = ValidationResult.Companion
                     val var10001: java.lang.String = s.substring(0, 8)
                     ValidationResult.Companion.error$default(
                        var10000, var10001, ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, "Too long. 8 characters maximum", null, 8, null
                     )
                  } else if (s.length() == 7 && validatedString$isNotF(s.charAt(0)) && `$opaque`) {
                     ValidationResult.Companion.error$default(
                        ValidationResult.Companion,
                        StringsKt.replaceRange(s, 0, 1, if (Character.isLowerCase(s.charAt(0))) "f" else "F").toString(),
                        ValidationResult.Errors.INSTANCE.INVALID,
                        "Opaque colors only.",
                        null,
                        8,
                        null
                     )
                  } else if (s.length() > 6 && `$opaque`) {
                     val var9: ValidationResult.Companion = ValidationResult.Companion
                     val var11: java.lang.String = s.substring(0, 6)
                     ValidationResult.Companion.error$default(var9, var11, ValidationResult.Errors.INSTANCE.INVALID, "Opaque colors only.", null, 8, null)
                  } else {
                     val it: java.lang.String = validatedString$transform(s)
                     ValidationResult.Companion.predicated(it, it == s, ValidationResult.Errors.INSTANCE.INVALID, { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Invalid characters found in color string")
                     })
                  }

                  ValidationResult.Companion.success(s)
               }
            )
            .build()
         }

      public fun hue(rgb: Int, grays: IntArray): Int {
         val r: Int = rgb shr 16 and 255
         val g: Int = rgb shr 8 and 255
         return if ((r != (rgb shr 8 and 255) || (rgb shr 8 and 255) != (rgb and 255)) && !ArraysKt.contains(grays, rgb))
            (int)(Color.RGBtoHSB(r, rgb shr 8 and 255, rgb and 255, null)[0] * 360.0F)
            else
            r - 256
         }

      public fun toHexString(color: Int, alphaMode: Boolean): String {
         val var10000: java.lang.String
         if (!alphaMode) {
            val var6: Array<Any> = arrayOf(color and 16777215)
            var10000 = java.lang.String.format("%06X", Arrays.copyOf(var6, var6.length))
         } else {
            val var8: Array<Any> = arrayOf(color)
            var10000 = java.lang.String.format("%08X", Arrays.copyOf(var8, var8.length))
         }

         return var10000
      }

      @JvmStatic
      fun `validatedString$isNotF`(chr: Char): Boolean {
         chr != 'f' && chr != 'F'
      }

      @JvmStatic
      fun `validatedString$toHexChar`(chr: Char): Char {
         if (Character.digit(chr, 16) == -1) '0' else chr
      }

      @JvmStatic
      fun `validatedString$transform`(s: java.lang.String): java.lang.String {
         var ss: java.lang.String = ""
         var var2: Int = 0

         for (var3 in s.length()..var2) {
            ss = "$ss${validatedString$toHexChar(s.charAt(var2))}"
         }

         ss
      }
   }

   private class HLMapWidget(mutableColor: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.MutableColor) : CustomPressableWidget(
         0, 0, 60, 68, FcText.INSTANCE.translate("fc.validated_field.color.hl") as Component
      ) {
      private final val mutableColor: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.MutableColor
      private final var mouseHasBeenClicked: Boolean

      init {
         this.mutableColor = mutableColor
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var10000: MutableComponent = this.message.copy()
         return var10000
      }

      protected override fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         RenderUtil.INSTANCE
            .drawTex(context, if (this.isHoveredOrFocused()) BORDER_HIGHLIGHTED else BORDER, this.getX(), this.getY(), this.getWidth(), this.getHeight())
            if (this.mutableColor.s == 1.0F) {
            RenderUtil.INSTANCE.drawTex(context, CENTER, this.getX() + 4, this.getY() + 4, 52, 60, (float)this.mutableColor.a / 255.0F)
         } else {
            RenderUtil.INSTANCE.drawTex(context, CENTER_DESAT, this.getX() + 4, this.getY() + 4, 52, 60, (float)this.mutableColor.a / 255.0F)
            RenderUtil.INSTANCE
               .drawTex(context, CENTER, this.getX() + 4, this.getY() + 4, 52, 60, (float)this.mutableColor.a / 255.0F * (this.mutableColor.s / 1.0F))
            }

         RenderUtil.INSTANCE
            .drawTex(
               context,
               CROSSHAIR,
               this.getX() + 4 + (int)Mth.clampedMap(this.mutableColor.l, 0.0F, 1.0F, 0.0F, 52.0F) - 2,
               this.getY() + 4 + (int)Mth.clampedMap(this.mutableColor.h, 0.0F, 1.0F, 0.0F, 60.0F) - 2,
               5,
               5
            )
         }

      public override fun onMouse(event: MouseEvent): Boolean {
         this.mouseHasBeenClicked = true
         this.updateHL(event.x(), event.y())
         return true
      }

      public override fun onMouseDrag(event: MouseEvent): Boolean {
         this.updateHL(event.x(), event.y())
         return true
      }

      public override fun onMouseRelease(event: MouseEvent): Boolean {
         if (this.mouseHasBeenClicked) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK as Holder, 1.0F) as SoundInstance)
         }

         return true
      }

      private fun updateHL(mouseX: Double, mouseY: Double) {
         this.mutableColor
            .updateHSL(
               (float)Mth.clamp((mouseY - (double)(this.getY() + 4)) / 60.0, 0.0, 1.0),
               this.mutableColor.s,
               (float)Mth.clamp((mouseX - (double)(this.getX() + 4)) / 52.0, 0.0, 1.0)
            )
         }

      public override fun onKey(event: KeyEvent): Boolean {
         var var10000: Boolean
         when (event.key()) {
            262 -> {
               this.incrementL(0.01923077F)
               var10000 = true
            }
            263 -> {
               this.incrementL(-0.01923077F)
               var10000 = true
            }
            264 -> {
               this.incrementH(0.016666668F)
               var10000 = true
            }
            265 -> {
               this.incrementH(-0.016666668F)
               var10000 = true
            }
            else -> var10000 = super.onKey(event)
         }

         return var10000
      }

      private fun incrementH(amount: Float) {
         this.mutableColor.updateHSL(Mth.clamp(this.mutableColor.h + amount, 0.0F, 1.0F), this.mutableColor.s, this.mutableColor.l)
      }

      private fun incrementL(amount: Float) {
         this.mutableColor.updateHSL(this.mutableColor.h, this.mutableColor.s, Mth.clamp(this.mutableColor.l + amount, 0.0F, 1.0F))
      }

      public open fun playDownSound(soundManager: SoundManager) {
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         builder.add(NarratedElementType.TITLE, this.createNarrationMessage() as Component)
         if (this.active) {
            if (this.isFocused()) {
               builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translate("fc.validated_field.color.hl.usage.keyboard") as Component)
            } else {
               builder.add(NarratedElementType.USAGE, FcText.INSTANCE.translate("fc.validated_field.color.hl.usage.mouse") as Component)
            }
         }
      }

      public companion object {
         private final val BORDER: Identifier
         private final val BORDER_HIGHLIGHTED: Identifier
         private final val CENTER: Identifier
         private final val CENTER_DESAT: Identifier
         private final val CROSSHAIR: Identifier
         private const val HORIZONTAL_INC: Float = 0.01923077F
         private const val VERTICAL_INC: Float = 0.016666668F
      }
   }

   public class MutableColor internal constructor(hex: ValidatedString, alphaMode: Boolean) {
      public final val hex: ValidatedString
      private final val alphaMode: Boolean

      public final var r: Int
         internal set

      public final var g: Int
         internal set

      public final var b: Int
         internal set

      public final var a: Int
         internal set

      public final var h: Float
         internal set

      public final var s: Float
         internal set

      public final var l: Float
         internal set

      private final val validator: Predicate<Int>

      init {
         this.hex = hex
         this.alphaMode = alphaMode
         this.validator = { i: Int ->
            val var1: Int = i
            0 <= var1 && var1 < 256
         }
      }

      public fun argb(): Int {
         return (this.a and 255) shl 24 or (this.r and 255) shl 16 or (this.g and 255) shl 8 or (this.b and 255) shl 0
      }

      @JvmOverloads
      public fun hexString(prefix: String = ""): String {
         return "$prefix${this.hex.get()}"
      }

      public fun updateHSL(h: Float, s: Float, l: Float) {
         this.h = h
         this.s = s
         this.l = l
         val rgb: Int = Color.HSBtoRGB(h, s, l)
         val rr: Int = rgb shr 16 and 255
         val gg: Int = rgb shr 8 and 255
         val bb: Int = rgb and 255
         this.r = rr
         this.g = gg
         this.b = bb
         val var10000: ValidatedString = this.hex
         val var10001: java.lang.String
         if (this.alphaMode) {
            val var11: Array<Any> = arrayOf(this.argb())
            var10001 = java.lang.String.format("%08X", Arrays.copyOf(var11, var11.length))
         } else {
            val var13: Array<Any> = arrayOf(this.argb() and 16777215)
            var10001 = java.lang.String.format("%06X", Arrays.copyOf(var13, var13.length))
         }

         var10000.validateAndSet(var10001)
      }

      public fun updateARGB(argb: Int) {
         this.a = if (!this.alphaMode) 255 else argb shr 24 and 255
         this.r = argb shr 16 and 255
         this.g = argb shr 8 and 255
         this.b = argb and 255
         val hsl: FloatArray = Color.RGBtoHSB(this.r, this.g, this.b, null)
         this.h = hsl[0]
         this.s = hsl[1]
         this.l = hsl[2]
         val var10000: ValidatedString = this.hex
         val var10001: java.lang.String
         if (this.alphaMode) {
            val var6: Array<Any> = arrayOf(this.argb())
            var10001 = java.lang.String.format("%08X", Arrays.copyOf(var6, var6.length))
         } else {
            val var8: Array<Any> = arrayOf(this.argb() and 16777215)
            var10001 = java.lang.String.format("%06X", Arrays.copyOf(var8, var8.length))
         }

         var10000.validateAndSet(var10001)
      }

      public fun updateRGB(r: Int, g: Int, b: Int) {
         this.r = r
         this.g = g
         this.b = b
         val hsl: FloatArray = Color.RGBtoHSB(r, g, b, null)
         this.h = hsl[0]
         this.s = hsl[1]
         this.l = hsl[2]
         val var10000: ValidatedString = this.hex
         val var10001: java.lang.String
         if (this.alphaMode) {
            val var8: Array<Any> = arrayOf(this.argb())
            var10001 = java.lang.String.format("%08X", Arrays.copyOf(var8, var8.length))
         } else {
            val var10: Array<Any> = arrayOf(this.argb() and 16777215)
            var10001 = java.lang.String.format("%06X", Arrays.copyOf(var10, var10.length))
         }

         var10000.validateAndSet(var10001)
      }

      public fun updateA(a: Int) {
         this.a = if (this.alphaMode) a else 255
         val var10000: ValidatedString = this.hex
         val var10001: java.lang.String
         if (this.alphaMode) {
            val var5: Array<Any> = arrayOf(this.argb())
            var10001 = java.lang.String.format("%08X", Arrays.copyOf(var5, var5.length))
         } else {
            val var7: Array<Any> = arrayOf(this.argb() and 16777215)
            var10001 = java.lang.String.format("%06X", Arrays.copyOf(var7, var7.length))
         }

         var10000.validateAndSet(var10001)
      }

      public fun updateHex(new: String) {
         this.hex.validateAndSet(var1)

         var aa: Int
         try {
            aa = Integer.parseUnsignedInt(this.hex.get(), 16)
            aa = if (!this.alphaMode) (this.a and 255) shl 24 or aa else aa
         } catch (var8: java.lang.Throwable) {
            aa = this.argb()
         }

         val var10: Int = aa shr 24 and 255
         val rr: Int = aa shr 16 and 255
         val gg: Int = aa shr 8 and 255
         val bb: Int = aa and 255
         this.updateA(var10)
         this.r = rr
         this.g = gg
         this.b = bb
         val hsl: FloatArray = Color.RGBtoHSB(this.r, this.g, this.b, null)
         this.h = hsl[0]
         this.s = hsl[1]
         this.l = hsl[2]
      }

      public fun updateFromHex() {
         var aa: Int
         try {
            aa = Integer.parseUnsignedInt(this.hex.get(), 16)
            aa = if (!this.alphaMode) (this.a and 255) shl 24 or aa else aa
         } catch (var7: java.lang.Throwable) {
            aa = this.argb()
         }

         val var9: Int = aa shr 24 and 255
         val rr: Int = aa shr 16 and 255
         val gg: Int = aa shr 8 and 255
         val bb: Int = aa and 255
         this.a = var9
         this.r = rr
         this.g = gg
         this.b = bb
         val hsl: FloatArray = Color.RGBtoHSB(this.r, this.g, this.b, null)
         this.h = hsl[0]
         this.s = hsl[1]
         this.l = hsl[2]
      }

      @Internal
      public fun validate(input: Int): ValidationResult<Int> {
         return ValidationResult.Companion
            .predicated(input, this.validator.test(input), ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, { b: ValidationResult.ErrorEntry.Builder ->
               b.content("Not in valid range [0-255]")
            })
         }

      public fun createHolder(): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorHolder {
         return ValidatedColor.ColorHolder(this.r, this.g, this.b, this.a, this.alphaMode)
      }

      @JvmOverloads
      fun hexString(): java.lang.String {
         hexString$default(this, null, 1, null)
      }
   }

   private class PresetWidget(preset: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorPreset, onPress: Runnable) : CustomPressableWidget(
         0, 0, 12, 12, FcText.INSTANCE.EMPTY
      ) {
      private final val preset: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor.ColorPreset
      private final val onPress: Runnable
      protected open val textures: TextureProvider

      init {
         this.preset = preset
         this.onPress = onPress
         this.setTooltip(Tooltip.create(this.preset.tooltip))
         this.textures = TextureSet.Dual(Fzzy_configKt.fcId("widget/preset_frame"), Fzzy_configKt.fcId("widget/preset_frame_hovered"))
      }

      public override fun onPress() {
         this.onPress.run()
      }

      public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
      }

      public override fun renderBackground(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         context.fill(x + 1, y + 1, x + 11, y + 11, this.preset.color)
         RenderUtil.INSTANCE.drawTex(context, this.textures.get(true, this.isHoveredOrFocused()), x, y, 16, 16, this.alpha)
      }
   }
}
