package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.Locale
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.network.chat.Component
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

public open class ValidatedBoolean(defaultValue: Boolean) : ValidatedField(defaultValue, null, 2) {
   public constructor() : this(true)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Boolean> {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion.success(TomlElementKt.toBoolean(TomlElementKt.asTomlLiteral(toml)))
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing boolean [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: Boolean): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(TomlElementKt.TomlLiteral(input))
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      var var2: java.lang.Boolean
      run label16@{
         if (input != null) {
            val var10001: java.lang.String = input.toLowerCase(Locale.ROOT)
            if (var10001 != null) {
               var2 = StringsKt.toBooleanStrictOrNull(var10001)
               return@label16
            }
         }

         var2 = null
      }

      this.trySet(var2)
   }

   public open fun instanceEntry(): ValidatedBoolean {
      return ValidatedField.copyProvidersTo(this as ValidatedField<java.lang.Boolean>, ValidatedBoolean(this.copyStoredValue()))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is java.lang.Boolean
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Boolean>): AbstractWidget {
      return CustomButtonWidget.Companion
         .builder({ it: CustomButtonWidget ->
            `this$0`.setAndUpdate(!`this$0`.get())
         })
         .size(110, 20)
         .messageSupplier(
            { 
               if (`this$0`.get())
                  FcText.INSTANCE.translate("fc.validated_field.boolean.true") as Component
                  else
                  FcText.INSTANCE.translate("fc.validated_field.boolean.false") as Component
               }
         )
         .build()
      }

   public override fun toString(): String {
      return "Validated Boolean[value=${this.getStoredValue()}, validation=true or false]"
   }
}
