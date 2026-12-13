package me.fzzyhmstrs.fzzy_config.validation.minecraft

import com.google.gson.JsonElement
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.JsonOps
import java.util.function.BiFunction
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.OnClickTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.SuggestionBackedTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.TomlOps
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.input.KeyEvent
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlNull
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedTagKey.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedTagKey.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedTagKey\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,155:1\n1#2:156\n*E\n"])
public open class ValidatedTagKey<T> @JvmOverloads  public constructor(defaultValue: TagKey<Any>, predicate: Predicate<Identifier>? = null) : ValidatedField(
         defaultValue, null, 2
      ),
   EntryOpener {
   private final val predicate: Predicate<Identifier>?
   private final val validator: ValidatedIdentifier
   private final val codec: Codec<TagKey<Any>>

   init {
      this.predicate = predicate
      this.validator = if (this.predicate == null)
         ValidatedIdentifier.Companion.ofRegistryTags(PortingUtils.INSTANCE.regRef(defaultValue))
         else
         ValidatedIdentifier.Companion.ofRegistryTags(PortingUtils.INSTANCE.regRef(defaultValue), this.predicate)
         val var10001: Codec = TagKey.hashedCodec(PortingUtils.INSTANCE.regRef(defaultValue))
      this.codec = var10001
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<TagKey<Any>> {
      var mutable: ValidationResult
      try {
         val var7: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error deserializing tag [$fieldName]")
         val var10000: TomlOps = TomlOps.Companion.INSTANCE
         val var10001: JsonOps = JsonOps.INSTANCE
         val e: JsonElement = var10000.convertTo(var10001 as DynamicOps<JsonElement>, toml)
         val var8: ValidationResult.Companion = ValidationResult.Companion
         val var9: ValidationResult.Companion = ValidationResult.Companion
         val var10002: DataResult = this.codec.parse(JsonOps.INSTANCE as DynamicOps, e)
         mutable = ValidationResult.Companion.ofMutable(var8.attachTo(var9.mapDataResult(var10002, this.getStoredValue()), var7).get(), var7)
      } catch (var6: java.lang.Throwable) {
         mutable = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing tag [$fieldName]", var6)
         }

      return mutable
   }

   @Internal
   public open fun serialize(input: TagKey<Any>): ValidationResult<TomlElement> {
      var var2: ValidationResult
      try {
         val var10000: ValidationResult.Companion = ValidationResult.Companion
         val var10001: DataResult = this.codec.encodeStart(JsonOps.INSTANCE as DynamicOps, input).map({ p0: Any ->
            `$tmp0`(p0) as TomlElement
         })
         var2 = var10000.mapDataResult(var10001, TomlNull.INSTANCE)
      } catch (var4: java.lang.Throwable) {
         var2 = ValidationResult.Companion
            .error(TomlNull.INSTANCE, ValidationResult.Errors.INSTANCE.SERIALIZATION, "Critical Error while serializing TagKey", var4)
         }

      return var2
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         this.trySet(Identifier.tryParse(StringsKt.trimStart(input, charArrayOf('#'))))
      }
   }

   public open fun instanceEntry(): ValidatedField<TagKey<Any>> {
      return ValidatedField.copyProvidersTo(this, ValidatedTagKey<>(this.copyStoredValue(), this.predicate))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is TagKey && PortingUtils.INSTANCE.regRef(input as TagKey<T>) == PortingUtils.INSTANCE.regRef(this.getStoredValue())
   }

   public open fun copyValue(input: TagKey<Any>): TagKey<Any> {
      val var10000: TagKey = TagKey.create(PortingUtils.INSTANCE.regRef(input), input.location())
      return var10000
   }

   protected open fun set(input: TagKey<Any>) {
      val var10000: ValidatedIdentifier = this.validator
      val var10001: Identifier = input.location()
      var10000.validateAndSet(var10001)
      super.set((T)input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<TagKey<Any>>): AbstractWidget {
      return OnClickTextFieldWidget({ 
         `this$0`.validator.get().toString()
      }, { b: OnClickTextFieldWidget, isKb: Boolean, key: Int, code: Int, mods: Int ->
         `this$0`.openTagPopup(isKb, key, code, mods, `$choicePredicate`, { var1: Int, var2: Int ->
            `$b`.getX() - 8
         }, { var1: Int, h: Int ->
            `$b`.getY() + 28 + 24 - h
         })
      }) as AbstractWidget
   }

   @Internal
   public override fun open(args: List<String>) {
      openTagPopup$default(this, false, 0, 0, 0, null, null, null, 112, null)
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset {
      return Decorated.DecoratedOffset(TextureDeco.INSTANCE.DECO_TAG, 2, 2)
   }

   public override fun toString(): String {
      return "Validated TagKey[value=${this.getStoredValue()}, validation=${if (this.predicate == null)
         "any tag in ${PortingUtils.INSTANCE.regRef(this.getStoredValue())}"
         else
         "tags from ${PortingUtils.INSTANCE.regRef(this.getStoredValue())} restricted with a predicate"}]"
   }

   @Internal
   private fun openTagPopup(
      isKeyboard: Boolean,
      keyCode: Int,
      scanCode: Int,
      modifiers: Int,
      choicePredicate: ChoiceValidator<TagKey<Any>> = ChoiceValidator.Companion.any(),
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      val textField: SuggestionBackedTextFieldWidget = SuggestionBackedTextFieldWidget(
         170,
         20,
         { 
            `this$0`.validator.get().toString()
         },
         choicePredicate.convert({ p0: Any ->
            `$tmp0`(p0) as java.lang.String
         }, { p0: Any ->
            `$tmp0`(p0) as java.lang.String
         }),
         lambda_0@{ s: java.lang.String, var2: EntryValidator.ValidationType ->
            val var10000: Identifier = Identifier.tryParse(s)
            if (var10000 != null) {
               val var5: ValidationResult = `this$0`.validator.validateEntry(var10000, EntryValidator.ValidationType.STRONG)
               if (var5 != null) {
                  val var6: ValidationResult = ValidationResult.Companion.wrap(var5, s)
                  if (var6 != null) {
                     return@lambda_0 var6
                  }
               }
            }

            return@lambda_0 ValidationResult.Companion.error$default(
               ValidationResult.Companion, s, ValidationResult.Errors.INSTANCE.INVALID, "invalid id", null, 8, null
            )
         },
         { e: java.lang.String ->
            val var10001: ResourceKey = PortingUtils.INSTANCE.regRef(`this$0`.getDefaultValue() as TagKey<T>)
            val var2: TagKey = TagKey.create(var10001, Fzzy_configKt.simpleId(e))
            `this$0`.setAndUpdate(var2)
         },
         { s: java.lang.String, c: Int, cv: ChoiceValidator ->
            `this$0`.validator.allowableIds.getSuggestions(s, c, cv.convert({ p0: Any ->
               `$tmp0`(p0) as Identifier
            }, { p0: Any ->
               `$tmp0`(p0) as Identifier
            }))
         }
      )
      val popup: PopupWidget = PopupWidget.Builder.addDoneWidget$default(
            PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
               .add("text_field", textField as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT),
            { it: CustomButtonWidget ->
               `$textField`.pushChanges()
               PopupWidget.Api.pop()
            },
            null,
            0,
            6,
            null
         )
         .positionX(xPosition)
         .positionY(yPosition)
         .build()
         PopupWidget.Api.push$default(PopupWidget.Api, popup, null, null, 6, null)
      PopupWidget.Api.focusElement(popup, textField as GuiEventListener)
      if (isKeyboard) {
         textField.keyPressed(KeyEvent(keyCode, scanCode, modifiers))
      }
   }

   @JvmOverloads
   open fun ValidatedTagKey(defaultValue: TagKey<T>) {
      this(defaultValue, null, 2, null)
   }
}
