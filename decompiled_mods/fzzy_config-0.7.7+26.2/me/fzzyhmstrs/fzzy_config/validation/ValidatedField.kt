package me.fzzyhmstrs.fzzy_config.validation

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.Locale
import java.util.function.BiFunction
import java.util.function.BooleanSupplier
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KType
import kotlin.reflect.KTypeProjection
import kotlin.reflect.full.KClasses
import kotlin.reflect.jvm.KClassesJvm
import kotlin.reflect.jvm.KTypesJvm
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryWidget
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.Popups
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Ref
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.TranslatableEntry
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.Translatable.Provider
import me.fzzyhmstrs.fzzy_config.util.Translatable.Provider.Type
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedSet
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedMapped
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition.Condition
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlNull
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedField.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedField.kt\nme/fzzyhmstrs/fzzy_config/validation/ValidatedField\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1003:1\n1#2:1004\n31#3:1005\n777#4:1006\n873#4,2:1007\n1915#4,2:1009\n*S KotlinDebug\n*F\n+ 1 ValidatedField.kt\nme/fzzyhmstrs/fzzy_config/validation/ValidatedField\n*L\n545#1:1005\n916#1:1006\n916#1:1007,2\n916#1:1009,2\n*E\n"])
public abstract class ValidatedField<T> : Entry<T, ValidatedField<T>>, Updatable, TranslatableEntry, EntryCreator {
   protected open var storedValue: Any
      internal final set

   protected final var defaultValue: Any
      internal set

   protected final var pushedValue: Any?
      internal set

   public open var translatableEntryKey: String
      internal final set

   private final var updateManager: UpdateManager?
   private final var listener: Consumer<Entry<Any, *>>?

   protected final var flags: Byte
      internal set

   internal final var translationProvider: BiFunction<Any, String, MutableComponent?>?
   internal final var descriptionProvider: BiFunction<Any, String, MutableComponent?>?
   private final val attachments: MutableMap<Type<*>, Provider<*, *>>

   open fun ValidatedField(storedValue: T, defaultValue: T) {
      this.storedValue = (T)storedValue
      this.defaultValue = (T)defaultValue
      this.translatableEntryKey = ""
      this.attachments = HashMap<>()
   }

   @Deprecated(message = "Use listenToEntry instead")
   public open fun addListener(listener: Consumer<ValidatedField<Any>>) {
      this.listener = listener
   }

   public override fun listenToEntry(listener: Consumer<Entry<Any, *>>) {
      this.listener = listener
   }

   protected open fun <S : Any> attachProvider(type: Type<S>, provider: Provider<Any, S>) {
      this.attachments.put(type, provider)
   }

   protected fun <S : Any> provideAttachedValue(type: Type<S>, default: S): S {
      val var4: Any = this.attachments.get(type)
      return (S)(if ((var4 as? Translatable.Provider) == null) var2 else (var4 as? Translatable.Provider).provide(this.storedValue, var2))
   }

   @Deprecated(message = "Implement the override without an errorBuilder. Scheduled for removal in 0.8.0. In 0.7.0, the provided ValidationResult should encapsulate all encountered errors, and all passed errors will be incorporated into a parent result as applicable.")
   @Internal
   public override fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<Any> {
      val tVal: ValidationResult = this.deserialize(toml, fieldName)
      if (tVal.isCritical()) {
         return ValidationResult.Companion
            .report(ValidationResult.Companion.error(this.get(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, { b: ValidationResult.ErrorEntry.Builder ->
               b.content("Exception deserializing entry [$`$fieldName`], using default value [${`this$0`.get()}]").addError(`$tVal`)
            }), errorBuilder)
         } else {
         val tVal2: ValidationResult = ValidationResult.Companion.outmap(tVal, { it: Any ->
            `this$0`.correctEntry(it, EntryValidator.ValidationType.WEAK)
         })
         val changed: Boolean = this.deserializedChanged(this.getUnconditional(), tVal2.get())
         this.set((T)tVal2.get())
         return ValidationResult.Companion
            .report(
               ValidationResult.Companion
                  .also(
                     ValidationResult.Companion
                        .also(
                           ValidationResult.Companion
                              .predicated(this.get(), !changed, ValidationResult.Errors.INSTANCE.CHANGED, { b: ValidationResult.ErrorEntry.Builder ->
                                 b
                              }),
                           !tVal2.isCritical(),
                           ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                           { b: ValidationResult.ErrorEntry.Builder ->
                              b.content("Exception correcting deserialized entry [$`$fieldName`], using value [${`this$0`.get()}]").addError(`$tVal2`)
                           }
                        ),
                     !tVal2.isError(),
                     ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                     { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Encountered non-critical errors while deserializing entry $`$fieldName`").addError(`$tVal2`)
                     }
                  ),
               errorBuilder
            )
         }
   }

   @Internal
   public override fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<Any> {
      val tVal: ValidationResult = this.deserialize(toml, fieldName)
      if (tVal.isCritical()) {
         return ValidationResult.Companion.error(this.get(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, { b: ValidationResult.ErrorEntry.Builder ->
            b.content("Exception deserializing entry [$`$fieldName`], using default value [${`this$0`.get()}]").addError(`$tVal`)
         })
      } else {
         val tVal2: ValidationResult = ValidationResult.Companion.outmap(tVal, { it: Any ->
            `this$0`.correctEntry(it, EntryValidator.ValidationType.WEAK)
         })
         val changed: Boolean = (byte)(flags and 64) != 64 && this.deserializedChanged(this.getUnconditional(), tVal2.get())
         this.set((T)tVal2.get())
         return ValidationResult.Companion
            .also(
               ValidationResult.Companion
                  .also(
                     ValidationResult.Companion
                        .predicated(this.get(), !changed, ValidationResult.Errors.INSTANCE.CHANGED, { b: ValidationResult.ErrorEntry.Builder ->
                           b.content(Unit.INSTANCE)
                        }),
                     !tVal2.isCritical(),
                     ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                     { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Exception correcting deserialized entry [$`$fieldName`], using value [${`this$0`.get()}]").addError(`$tVal2`)
                     }
                  ),
               !tVal2.isError(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               { b: ValidationResult.ErrorEntry.Builder ->
                  b.content("Encountered non-critical errors while deserializing entry $`$fieldName`").addError(`$tVal2`)
               }
            )
         }
   }

   public abstract fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Any> {
   }

   @Deprecated(message = "Implement the override returning a ValidationResult. Scheduled for removal in 0.8.0.")
   @Internal
   public override fun serializeEntry(input: Any?, errorBuilder: MutableList<String>, flags: Byte): TomlElement {
      return ValidationResult.Companion.report(if (input != null) this.serialize((T)input) else this.serialize(this.get()), errorBuilder).get()
   }

   @Internal
   public override fun serializeEntry(input: Any?, flags: Byte): ValidationResult<TomlElement> {
      return if (input != null) this.serialize((T)input) else this.serialize(this.get())
   }

   public abstract fun serialize(input: Any): ValidationResult<TomlElement> {
   }

   @Deprecated(message = "Scheduled for removal 0.8.0")
   @Internal
   public fun trySerialize(input: Any?, errorBuilder: MutableList<String>, flags: Byte): TomlElement? {
      var var4: TomlElement
      try {
         var4 = this.serializeEntry((T)input, errorBuilder, flags)
      } catch (var11: java.lang.Throwable) {
         var var10000: java.util.List = errorBuilder
         val var10001: java.lang.String = KClassesJvm.getJvmName(this.getClass()::class)
         val var10002: java.lang.String
         if (input != null) {
            val var10: java.lang.String = KClassesJvm.getJvmName(input.getClass()::class)
            var10000 = errorBuilder
            var10002 = var10
         } else {
            var10002 = null
         }

         var10000.add("Incompatible input type. Field of type $var10001 can't accept input of type $var10002")
         var4 = null
      }

      return var4
   }

   @Internal
   public fun trySerialize(input: Any?, flags: Byte): ValidationResult<TomlElement> {
      var var3: ValidationResult
      try {
         var3 = this.serializeEntry((T)input, flags)
      } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion.error(TomlNull.INSTANCE, ValidationResult.Errors.INSTANCE.SERIALIZATION, { b: ValidationResult.ErrorEntry.Builder ->
            var var10000: ValidationResult.ErrorEntry.Builder = b
            val var10001: java.lang.String = KClassesJvm.getJvmName(`this$0`.getClass()::class)
            val var10002: java.lang.String
            if (`$input` != null) {
               val var8: java.lang.String = KClassesJvm.getJvmName(`$input`.getClass()::class)
               var10000 = b
               var10002 = var8
            } else {
               var10002 = null
            }

            var10000.content("Incompatible input type. Field of type $var10001 can't accept input of type $var10002").exception(`$e`)
         })
      }

      return var3
   }

   public override fun correctEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      return this.validateEntry((T)input, type)
   }

   public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      return ValidationResult.Companion.success((T)input)
   }

   internal open fun setFlag(flag: Byte) {
      if (!this.hasFlag(flag)) {
         this.flags += flag
      }
   }

   private fun hasFlag(flag: Byte): Boolean {
      return (byte)(this.flags and flag) == flag
   }

   protected fun compositeFlags(other: EntryFlag) {
      this.flags = (byte)(this.flags or other.flags())
   }

   public override fun setFlag(flag: Flag) {
      this.setFlag$fzzy_config(flag.flag)
   }

   public override fun hasFlag(flag: Flag): Boolean {
      return this.hasFlag(flag.flag)
   }

   public override fun flags(): Byte {
      return this.flags
   }

   public override fun get(): Any {
      return this.storedValue
   }

   protected open fun getUnconditional(): Any {
      return this.get()
   }

   public fun getDefault(): Any {
      return this.defaultValue
   }

   @Internal
   protected open fun set(input: Any) {
      this.storedValue = input
      if (this.listener != null) {
         this.listener.accept(this)
      }
   }

   public override fun accept(input: Any) {
      this.setAndUpdate((T)input)
   }

   public override fun trySet(input: Any?) {
      try {
         this.setAndUpdate((T)input)
      } catch (var3: java.lang.Throwable) {
      }
   }

   protected open fun trySetFromString(input: String?) {
      this.trySet(input)
   }

   public override fun trySetQuiet(input: Any?) {
      try {
         this.storedValue = input
      } catch (var3: java.lang.Throwable) {
      }
   }

   public open fun validateAndSet(input: Any): ValidationResult<Any> {
      if (input == this.get()) {
         return ValidationResult.Companion.success(this.get())
      } else {
         val tVal1: ValidationResult = this.correctEntry((T)input, EntryValidator.ValidationType.WEAK)
         this.set((T)tVal1.get())
         return if (tVal1.isCritical())
            ValidationResult.Companion.error(this.get(), ValidationResult.Errors.INSTANCE.BASIC, { b: ValidationResult.ErrorEntry.Builder ->
               b.content("Exception validating and setting input [$`$input`]. Setting to [${`this$0`.get()}]").addError(`$tVal1`)
            })
            else
            ValidationResult.Companion
               .predicated(this.get(), tVal1.isValid(), ValidationResult.Errors.INSTANCE.BASIC, { b: ValidationResult.ErrorEntry.Builder ->
                  b.content("Encountered non-critical errors validating and setting input [$`$input`]").addError(`$tVal1`)
               })
            }
   }

   public open fun validateAndSetFlagged(input: Any, vararg flag: Flag): ValidationResult<Any> {
      if (input == this.get()) {
         return ValidationResult.Companion.success(this.get())
      } else {
         val tVal1: ValidationResult = if (!this.hasFlag(EntryFlag.Flag.STRONG) && !ArraysKt.contains(flag, EntryFlag.Flag.STRONG))
            this.correctEntry((T)input, EntryValidator.ValidationType.WEAK)
            else
            this.correctEntry((T)input, EntryValidator.ValidationType.STRONG)
            if (this.hasFlag(EntryFlag.Flag.UPDATE) || ArraysKt.contains(flag, EntryFlag.Flag.UPDATE)) {
            this.update(
               if (!tVal1.isError() && !tVal1.isCritical())
                  this.updateMessage(this.get(), tVal1.get())
                  else
                  FcText.INSTANCE
                     .translatable(
                        "fc.validated_field.update.error",
                        Translatable.translation$default(this, null, 1, null),
                        java.lang.String.valueOf(this.get()),
                        java.lang.String.valueOf(tVal1.get()),
                        tVal1.getError()
                     ) as Component
            )
         }

         if (ArraysKt.contains(flag, EntryFlag.Flag.QUIET)) {
            this.storedValue = tVal1.get()
         } else {
            this.set((T)tVal1.get())
         }

         return if (tVal1.isCritical())
            ValidationResult.Companion.error(this.get(), ValidationResult.Errors.INSTANCE.BASIC, { b: ValidationResult.ErrorEntry.Builder ->
               b.content("Exception validating and setting input [$`$input`] with flags ${`this$0`.flags}. Setting to [${`this$0`.get()}]").addError(`$tVal1`)
            })
            else
            ValidationResult.Companion
               .predicated(this.get(), tVal1.isValid(), ValidationResult.Errors.INSTANCE.BASIC, { b: ValidationResult.ErrorEntry.Builder ->
                  b.content("Encountered non-critical errors validating and setting input [$`$input`] with flags ${`this$0`.flags}").addError(`$tVal1`)
               })
            }
   }

   @Internal
   public open fun setAndUpdate(input: Any) {
      if (!(input == this.get())) {
         val oldVal: Any = this.get()
         val tVal1: ValidationResult = this.correctEntry(input, EntryValidator.ValidationType.STRONG)
         this.set(tVal1.get())
         this.update(
            if (!tVal1.isError() && !tVal1.isCritical())
               this.updateMessage(oldVal, this.get())
               else
               FcText.INSTANCE
                  .translatable(
                     "fc.validated_field.update.error",
                     Translatable.translation$default(this, null, 1, null),
                     java.lang.String.valueOf(oldVal),
                     java.lang.String.valueOf(this.get()),
                     tVal1.getError()
                  ) as Component
         )
      }
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun getUpdateManager(): UpdateManager? {
      return this.updateManager
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun setUpdateManager(manager: UpdateManager) {
      this.updateManager = manager
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun isDefault(): Boolean {
      return !this.deserializedChanged(this.defaultValue, this.get())
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun restore() {
      this.reset()
      if (this.updateManager != null) {
         this.updateManager
            .addUpdateMessage(
               this,
               FcText.INSTANCE
                  .translatable(
                     "fc.validated_field.default", Translatable.translation$default(this, null, 1, null), java.lang.String.valueOf(this.defaultValue)
                  ) as Component
            )
         }
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun revert() {
      if (this.pushedValue != null) {
         try {
            if (this.pushedValue != null) {
               if (this.updateManager != null) {
                  this.updateManager
                     .addUpdateMessage(
                        this,
                        FcText.INSTANCE
                           .translatable(
                              "fc.validated_field.revert",
                              Translatable.translation$default(this, null, 1, null),
                              java.lang.String.valueOf(this.get()),
                              java.lang.String.valueOf(this.pushedValue)
                           ) as Component
                     )
                  }

               this.set(this.pushedValue)
            }
         } catch (var6: java.lang.Throwable) {
            val var10000: UpdateManager = this.updateManager
            if (this.updateManager != null) {
               val var10001: Updatable = this
               val var10002: FcText = FcText.INSTANCE
               val var4: Array<Any> = arrayOf(Translatable.translation$default(this, null, 1, null), null)
               val var10006: java.lang.String = var6.getLocalizedMessage()
               var4[1] = var10006
               var10000.addUpdateMessage(var10001, var10002.translatable("fc.validated_field.revert.error", var4) as Component)
            }
         }
      } else if (this.updateManager != null) {
         this.updateManager
            .addUpdateMessage(
               this,
               FcText.INSTANCE
                  .translatable("fc.validated_field.revert.error", Translatable.translation$default(this, null, 1, null), "Unexpected null PushedState.") as Component
            )
         }
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun pushState() {
      this.pushedValue = this.copyStoredValue()
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun peekState(): Boolean {
      return this.deserializedChanged(this.pushedValue, this.get())
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun popState(): Boolean {
      if (this.pushedValue == null) {
         return false
      } else {
         val updated: Boolean = this.deserializedChanged(this.pushedValue, this.get())
         this.pushedValue = null
         return updated
      }
   }

   public open fun copyStoredValue(): Any {
      return this.copyValue(this.get())
   }

   private fun updateDefault(newDefault: Any) {
      this.defaultValue = (T)newDefault
   }

   protected open fun reset() {
      this.setAndUpdate(this.defaultValue)
   }

   protected open fun updateMessage(old: Any, new: Any): Component {
      return FcText.INSTANCE
         .translatable(
            "fc.validated_field.update", Translatable.translation$default(this, null, 1, null), java.lang.String.valueOf(old), java.lang.String.valueOf(var2)
         ) as Component
   }

   @Deprecated(message = "Will be marked final in 0.8.0. override provideTranslation instead")
   @Internal
   public override fun translation(fallback: String?): MutableComponent {
      if (this.translationProvider != null) {
         val var10000: MutableComponent = this.translationProvider.apply(this.storedValue, this.translationKey())
         if (var10000 != null) {
            return var10000
         }
      }

      return this.provideTranslation(fallback)
   }

   public open fun provideTranslation(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var7: Any = var10000.name
         if (var7 != null) {
            var var8: MutableComponent = (MutableComponent)var7
            if (var7 !is MutableComponent) {
               var8 = null
            }

            var8 = var8
            if (var8 != null) {
               return var8
            }
         }
      }

      val var10: FcText = FcText.INSTANCE
      val var10001: java.lang.String = this.translationKey()
      var var10002: java.lang.String = fallback
      if (fallback == null) {
         var10002 = CollectionsKt.joinToString$default(
            FcText.INSTANCE.regex.split(StringsKt.substringAfterLast$default(this.translationKey(), '.', null, 2, null), 0),
            " ",
            null,
            null,
            0,
            null,
            { it: java.lang.String ->
               var var10: java.lang.String
               if (it.length() > 0) {
                  val var10000: StringBuilder = StringBuilder()
                  var10 = java.lang.String.valueOf(it.charAt(0))
                  var10 = var10.toUpperCase(Locale.ROOT)
                  val var9: StringBuilder = var10000.append((Object)var10)
                  val var10001: java.lang.String = it.substring(1)
                  var10 = var9.append(var10001).toString()
               } else {
                  var10 = it
               }

               var10 as java.lang.CharSequence
            },
            30,
            null
         )
      }

      return var10.translatableWithFallback(var10001, var10002)
   }

   @Deprecated(message = "Will be marked final in 0.8.0. override provideDescription instead")
   @Internal
   public override fun description(fallback: String?): MutableComponent {
      if (this.descriptionProvider != null) {
         val var10000: MutableComponent = this.descriptionProvider.apply(this.storedValue, this.descriptionKey())
         if (var10000 != null) {
            return var10000
         }
      }

      return this.provideDescription(fallback)
   }

   public open fun provideDescription(fallback: String?): MutableComponent {
      return TranslatableEntry.super.description(fallback)
   }

   @Deprecated(message = "Will be marked final in 0.8.0. override providePrefix instead")
   @Internal
   public override fun prefix(fallback: String?): MutableComponent {
      return this.providePrefix(fallback)
   }

   public open fun providePrefix(fallback: String?): MutableComponent {
      return TranslatableEntry.super.prefix(fallback)
   }

   protected open fun entryDeco(): DecoratedOffset? {
      return null
   }

   protected open fun contentBuilder(context: CreatorContext): UnaryOperator<ContentBuilder> {
      return { builder: ConfigEntry.ContentBuilder ->
         builder.layoutContent(
            { contentLayout: LayoutWidget ->
               contentLayout.add(
                  "widget",
                  EntryWidget.widgetEntry$default(`this$0`, null, 1, null) as LayoutElement,
                  LayoutWidget.Position.Impl.ALIGN_JUSTIFY,
                  LayoutWidget.Position.Impl.BELOW
               )
            }
         )
         if (`$deco` != null) {
            builder.decoration(`$deco`.decorated, `$deco`.offsetX, `$deco`.offsetY)
         }

         builder
      }
   }

   protected open fun contextActionBuilder(context: CreatorContext): MutableMap<String, MutableMap<ContextType, ContextAction.Builder>> {
      val map: java.util.Map = LinkedHashMap()
      val copy: ContextAction.Builder = ContextAction.Builder(FcText.INSTANCE.translate("fc.button.copy") as Component, { it: Position ->
         ConfigApiImpl.INSTANCE.setClipboard$fzzy_config(`this$0`.get())
         val var10000: Ref = `$context`.misc.get(EntryCreators.INSTANCE.COPY_BUFFER)
         if (var10000 != null) {
            var10000.set(`this$0`.get())
         }

         true
      }).icon(TextureDeco.INSTANCE.CONTEXT_COPY)
      val paste: ContextAction.Builder = ContextAction.Builder(FcText.INSTANCE.translate("fc.button.paste") as Component, { it: Position ->
         val var10000: Ref = `$context`.misc.get(EntryCreators.INSTANCE.COPY_BUFFER)
         val p1: Any = if (var10000 != null) var10000.get() else null
         if (`this$0`.isValidEntry(p1)) {
            `this$0`.trySet(p1)
         } else {
            `this$0`.trySetFromString(ConfigApiImpl.INSTANCE.getClipboard$fzzy_config())
         }

         true
      }).active({ 
         val var10001: Ref = `$context`.misc.get(EntryCreators.INSTANCE.COPY_BUFFER)
         `this$0`.isValidEntry(if (var10001 != null) var10001.get() else null)
      }).icon(TextureDeco.INSTANCE.CONTEXT_PASTE)
      val revert: ContextAction.Builder = ContextAction.Builder(FcText.INSTANCE.translate("fc.button.revert") as Component, { it: Position ->
         `this$0`.revert()
         true
      }).active({ 
         `this$0`.peekState()
      }).icon(TextureDeco.INSTANCE.CONTEXT_REVERT)
      val restore: ContextAction.Builder = ContextAction.Builder(FcText.INSTANCE.translate("fc.button.restore") as Component, { b: Position ->
         Popups.INSTANCE.openConfirmPopup$fzzy_config(b, FcText.INSTANCE.translate("fc.config.restore.confirm.desc") as Component, { 
            `this$0`.restore()
         })
         true
      }).active({ 
         !`this$0`.isDefault()
      }).icon(TextureDeco.INSTANCE.CONTEXT_RESTORE)
      map.put(ContextType.Companion.COPY, copy)
      map.put(ContextType.Companion.PASTE, paste)
      map.put(ContextType.Companion.REVERT, revert)
      map.put(ContextType.Companion.RESTORE, restore)
      if (context.client) {
         map.put(ContextType.Companion.FORWARD, ContextAction.Builder(FcText.INSTANCE.translate("fc.button.forward") as Component, { it: Position ->
            Popups.INSTANCE.openEntryForwardingPopup$fzzy_config(`this$0`)
            true
         }).icon(TextureDeco.INSTANCE.CONTEXT_FORWARD))
      }

      val var8: java.util.Map = LinkedHashMap()
      var8.put("entry", map)
      return var8
   }

   @Internal
   public override fun createEntry(context: CreatorContext): List<Creator> {
      return CollectionsKt.listOf(EntryCreator.Creator(context.scope, context.texts, { listWidget: DynamicListWidget, var3: Int ->
         val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`)
         contentBuilder.contextActions(`this$0`.contextActionBuilder(`$context`))
         `this$0`.contentBuilder(`$context`).apply(contentBuilder)
         ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
      }))
   }

   public fun toList(vararg elements: Any): ValidatedList<Any> {
      return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(elements, elements.length)), this as Entry<T, *>)
   }

   public fun toList(collection: Collection<Any>): ValidatedList<Any> {
      return ValidatedList<>(CollectionsKt.toList(collection), this as Entry<T, *>)
   }

   public fun toSet(vararg elements: Any): ValidatedSet<Any> {
      return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(elements, elements.length)), this as Entry<T, *>)
   }

   public fun toSet(collection: Collection<Any>): ValidatedSet<Any> {
      return ValidatedSet<>(CollectionsKt.toSet(collection), this as Entry<T, *>)
   }

   public fun <B> pairWith(other: Entry<B, *>): ValidatedPair<Any, B> {
      return ValidatedPair<>(ValidatedPair.Tuple<>(this.storedValue, other.get()), this, other, null, 8, null)
   }

   public fun <N> map(to: Function<Any, out N>, from: Function<in N, Any>): ValidatedField<N> {
      return ValidatedMapped(this, to, from, null, 8, null)
   }

   public fun <N> map(defaultValue: N, to: Function<Any, out N>, from: Function<in N, Any>): ValidatedField<N> {
      this.updateDefault((T)from.apply(defaultValue))
      this.set((T)from.apply(defaultValue))
      return ValidatedMapped<>(this, to, from, defaultValue) as ValidatedField<N>
   }

   public fun <N> map(to: Function<Any, out N>, from: Function<in N, Any>, defaultValue: Any): ValidatedField<N> {
      this.updateDefault((T)defaultValue)
      this.set((T)defaultValue)
      return ValidatedMapped<>(this, to, from, to.apply(defaultValue)) as ValidatedField<N>
   }

   public fun codec(): Codec<Any> {
      val var1: Codec = Codec.STRING.flatXmap({ p0: Any ->
         `$tmp0`(p0) as DataResult
      }, { p0: Any ->
         `$tmp0`(p0) as DataResult
      })
      return var1
   }

   public open fun toCondition(condition: Condition, fallback: Supplier<Any>): ValidatedCondition<Any> {
      return ValidatedCondition<>(this, fallback).withCondition(condition)
   }

   public open fun toCondition(condition: Supplier<Boolean>, failMessage: Component, fallback: Supplier<Any>): ValidatedCondition<Any> {
      val newField: ValidatedCondition = ValidatedCondition<>(this, fallback)
      newField.withCondition(ValidatedCondition.ConditionSupplierImpl(condition, failMessage))
      return newField
   }

   public open fun toCondition(condition: BooleanSupplier, fallback: Supplier<Any>, failMessage: Component): ValidatedCondition<Any> {
      val newField: ValidatedCondition = ValidatedCondition<>(this, fallback)
      newField.withCondition(ValidatedCondition.ConditionBooleanSupplierImpl(condition, failMessage))
      return newField
   }

   public open fun toCondition(condition: ValidatedField<Boolean>, fallback: Supplier<Any>): ValidatedCondition<Any> {
      return ValidatedCondition<>(this, fallback).withCondition(condition, Translatable.translation$default(condition, null, 1, null) as Component)
   }

   public open fun toCondition(scope: String, failMessage: Component, fallback: Supplier<Any>): ValidatedCondition<Any> {
      return ValidatedCondition<>(this, fallback).withCondition(scope, failMessage)
   }

   internal fun argumentType(): KType? {
      var superType: Any = null
      val `$this$filterTo$iv$iv`: java.lang.Iterable = KClasses.getAllSupertypes(this.getClass()::class)
      val `element$iv`: java.util.Collection = ArrayList()

      for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
         if (KTypesJvm.getJvmErasure(`element$iv$iv` as KType) == ValidatedField::class) {
            `element$iv`.add(`element$iv$iv`)
         }
      }

      for (var14 in `element$iv` as java.util.List) {
         superType = var14 as KType
      }

      if (superType != null) {
         val var10000: java.util.List = superType.getArguments()
         if (var10000 != null) {
            val var17: KTypeProjection = var10000.get(0) as KTypeProjection
            if (var17 != null) {
               return var17.getType()
            }
         }
      }

      return null
   }

   public companion object {
      public fun <T, F : ValidatedField<T>> F.withListener(listener: Consumer<F>): F {
         `$this$withListener`.listenToEntry(listener)
         return (F)`$this$withListener`
      }

      public fun <T, F : ValidatedField<T>> F.withFlag(flag: Flag): F {
         `$this$withFlag`.setFlag$fzzy_config(flag.flag)
         return (F)`$this$withFlag`
      }

      public fun <T, F : ValidatedField<T>> F.translationProvider(provider: BiFunction<T, String, MutableComponent?>): F {
         `$this$translationProvider`.translationProvider = provider
         return (F)`$this$translationProvider`
      }

      public fun <T, F : ValidatedField<T>> F.descriptionProvider(provider: BiFunction<T, String, MutableComponent?>): F {
         `$this$descriptionProvider`.descriptionProvider = provider
         return (F)`$this$descriptionProvider`
      }

      public fun <T, S : Any, F : ValidatedField<T>> F.attachProvider(type: Type<S>, provider: Provider<T, S>): F {
         `$this$attachProvider`.attachProvider(type, provider)
         return (F)`$this$attachProvider`
      }

      protected fun <T, F : ValidatedField<T>> ValidatedField<T>.copyProvidersTo(other: F): F {
         other.translationProvider = `$this$copyProvidersTo`.translationProvider
         other.descriptionProvider = `$this$copyProvidersTo`.descriptionProvider
         other.attachments.putAll(`$this$copyProvidersTo`.attachments)
         return (F)other
      }
   }
}
