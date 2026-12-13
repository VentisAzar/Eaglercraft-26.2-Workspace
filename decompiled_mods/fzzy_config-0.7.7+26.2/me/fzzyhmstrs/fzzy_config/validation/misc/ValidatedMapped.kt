package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.function.BiFunction
import java.util.function.Consumer
import java.util.function.Function
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryDelegate
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedMapped.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedMapped.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedMapped\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,277:1\n31#2:278\n*S KotlinDebug\n*F\n+ 1 ValidatedMapped.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedMapped\n*L\n149#1:278\n*E\n"])
public open class ValidatedMapped<N, T> @JvmOverloads  public constructor(delegate: ValidatedField<Any>,
      to: Function<Any, out Any>,
      from: Function<in Any, Any>,
      defaultValue: Any = to.apply(delegate.get())
   ) : ValidatedField(defaultValue, null, 2),
   EntryOpener,
   EntryDelegate {
   protected final val delegate: ValidatedField<Any>
   private final val to: Function<Any, out Any>
   private final val from: Function<in Any, Any>

   init {
      this.delegate = delegate
      this.to = to
      this.from = from
      this.setTranslationProvider$fzzy_config({ n: Any, s: java.lang.String ->
         val var10000: BiFunction = `this$0`.delegate.translationProvider
         if (var10000 != null) var10000.apply(`this$0`.from.apply((N)n), s) as MutableComponent else null
      })
      this.setDescriptionProvider$fzzy_config({ n: Any, s: java.lang.String ->
         val var10000: BiFunction = `this$0`.delegate.descriptionProvider
         if (var10000 != null) var10000.apply(`this$0`.from.apply((N)n), s) as MutableComponent else null
      })
   }

   protected open var storedValue: Any
      protected open get() {
         return (N)this.to.apply(this.delegate.get())
      }

      protected open set(value) {
         this.delegate.accept(this.from.apply((N)value))
      }


   public fun getMapper(): Function<Any, out Any> {
      return this.to
   }

   @Deprecated(message = "Use listenToEntry instead")
   public override fun addListener(listener: Consumer<ValidatedField<Any>>) {
      this.delegate.addListener({ var2: ValidatedField ->
         `$listener`.accept(`this$0`)
      })
   }

   public override fun listenToEntry(listener: Consumer<Entry<Any, *>>) {
      this.delegate.listenToEntry({ var2: Entry ->
         `$listener`.accept(`this$0`)
      })
   }

   @Deprecated(message = "Implement the override without an errorBuilder. Scheduled for removal in 0.8.0. In 0.7.0, the provided ValidationResult should encapsulate all encountered errors, and all passed errors will be incorporated into a parent result as applicable.")
   @Internal
   public override fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<Any> {
      return ValidationResult.Companion.map(this.delegate.deserializeEntry(toml, errorBuilder, fieldName, flags), this.to)
   }

   public override fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<Any> {
      return ValidationResult.Companion.map(this.delegate.deserializeEntry(toml, fieldName, flags), this.to)
   }

   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Any> {
      return ValidationResult.Companion.map(this.delegate.deserialize(toml, fieldName), this.to)
   }

   @Deprecated(message = "Implement the override using ValidationResult.ErrorEntry.Mutable. Scheduled for removal in 0.8.0.")
   @Internal
   public override fun serializeEntry(input: Any?, errorBuilder: MutableList<String>, flags: Byte): TomlElement {
      return if (input == null)
         this.delegate.serializeEntry(null, errorBuilder, flags)
         else
         this.delegate.serializeEntry(this.from.apply((N)input), errorBuilder, flags)
      }

   public override fun serializeEntry(input: Any?, flags: Byte): ValidationResult<TomlElement> {
      return if (input == null) this.delegate.serializeEntry(null, flags) else this.delegate.serializeEntry(this.from.apply((N)input), flags)
   }

   @Internal
   public override fun serialize(input: Any): ValidationResult<TomlElement> {
      return this.delegate.serialize(this.from.apply((N)input))
   }

   @Internal
   public override fun correctEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      return ValidationResult.Companion.map(this.delegate.correctEntry(this.from.apply((N)input), type), this.to)
   }

   @Internal
   public override fun validateEntry(input: Any, type: ValidationType): ValidationResult<Any> {
      return ValidationResult.Companion.map(this.delegate.validateEntry(this.from.apply((N)input), type), this.to)
   }

   @Internal
   public open fun instanceEntry(): ValidatedField<Any> {
      return ValidatedMapped<>(this.delegate.instanceEntry(), this.to, this.from, this.getDefaultValue()) as ValidatedField<N>
   }

   public override fun isValidEntry(input: Any?): Boolean {
      if (input == null) {
         return false
      } else {
         try {
            return this.delegate.isValidEntry(this.from.apply((N)input))
         } catch (var3: java.lang.Throwable) {
            return false
         }
      }
   }

   public override fun copyValue(input: Any): Any {
      return (N)this.to.apply(this.delegate.copyValue(this.from.apply((N)input)))
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      return this.delegate.widgetEntry(choicePredicate.convert(this.from, this.from))
   }

   @Internal
   public override fun open(args: List<String>) {
      var var10000: EntryOpener = this.delegate
      if (this.delegate !is EntryOpener) {
         var10000 = null
      }

      var10000 = var10000
      if (var10000 != null) {
         var10000.open(args)
      }
   }

   @Internal
   internal override fun setFlag(flag: Byte) {
      this.delegate.setFlag$fzzy_config(flag)
   }

   @Internal
   public override fun setFlag(flag: Flag) {
      this.setFlag$fzzy_config(flag.flag)
   }

   @Internal
   public override fun hasFlag(flag: Flag): Boolean {
      return this.delegate.hasFlag(flag)
   }

   public override fun get(): Any {
      return (N)this.to.apply(this.delegate.get())
   }

   public override fun accept(input: Any) {
      this.delegate.accept(this.from.apply((N)input))
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun setUpdateManager(manager: UpdateManager) {
      this.delegate.setUpdateManager(ValidatedMapped.ForwardingUpdateManager(manager))
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun getEntryKey(): String {
      return this.delegate.getEntryKey()
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun setEntryKey(key: String) {
      this.delegate.setEntryKey(key)
   }

   public override fun delegateClass(): KClass<*> {
      return (KClass<?>)(if (this.delegate is EntryDelegate) (this.delegate as EntryDelegate).delegateClass() else this.delegate.getClass()::class)
   }

   @JvmOverloads
   open fun ValidatedMapped(delegate: ValidatedField<T>, to: Function<T, out N>, from: Function<in N, T>) {
      this(delegate, to, from, null, 8, null)
   }

   private inner class ForwardingUpdateManager(forwardTo: UpdateManager) : UpdateManager {
      private final val forwardTo: UpdateManager

      init {
         this.forwardTo = forwardTo
      }

      public override fun update(updatable: Updatable, updateMessage: Component) {
         this.forwardTo.update(ValidatedMapped.this, updateMessage)
      }

      public override fun hasUpdate(scope: String): Boolean {
         return false
      }

      public override fun getUpdate(scope: String): Updatable? {
         return null
      }

      public override fun addUpdateMessage(key: Updatable, text: Component) {
         this.forwardTo.addUpdateMessage(ValidatedMapped.this, text)
      }

      public override fun hasChangeHistory(): Boolean {
         return false
      }

      public override fun changeHistory(): List<String> {
         return CollectionsKt.emptyList()
      }

      public override fun changeCount(): Int {
         return 0
      }

      public override fun restoreCount(scope: String): Int {
         return 0
      }

      public override fun restore(scope: String) {
      }

      public override fun forwardsCount(): Int {
         return 0
      }

      public override fun forwardsHandler() {
      }

      public override fun revert() {
      }

      public override fun revertLast() {
      }

      public override fun apply(final: Boolean) {
      }

      public override fun flush(): List<String> {
         return CollectionsKt.emptyList()
      }
   }
}
