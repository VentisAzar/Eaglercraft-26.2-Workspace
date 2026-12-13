package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.ArrayList
import java.util.Arrays
import java.util.LinkedHashSet
import java.util.function.BiFunction
import java.util.function.Supplier
import kotlin.jvm.internal.CollectionToArray
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.markers.KMappedMarker
import kotlin.reflect.KAnnotatedElement
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryHandler
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.Position
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.Popups
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.ValidatedLazyField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedMapped
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedChoice.WidgetType
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedByte
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedLong
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedShort
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlArrayBuilder
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedSet.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedSet.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedSet\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,533:1\n1586#2:534\n1661#2,2:535\n1663#2:538\n1#3:537\n*S KotlinDebug\n*F\n+ 1 ValidatedSet.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedSet\n*L\n219#1:534\n219#1:535,2\n219#1:538\n*E\n"])
public open class ValidatedSet<T>(defaultValue: Set<Any>, entryHandler: Entry<Any, *>) : ValidatedLazyField(defaultValue, { 
      SetsKt.emptySet()
   }), java.util.Set<T>, EntryOpener, KMappedMarker {
   private final val entryHandler: Entry<Any, *>
   protected open val handler: BiFunction<TomlElement, String, ValidationResult<Set<Any>>>?

   init {
      this.entryHandler = entryHandler

      for (thing in defaultValue) {
         if (this.entryHandler.validateEntry((T)thing, EntryValidator.ValidationType.WEAK).isError()) {
            throw IllegalStateException("Default Set entry [$thing] not valid per entryHandler provided")
         }
      }

      this.compositeFlags(this.entryHandler)
      this.handler = if (this.entryHandler is ValidatedMapped) { te: TomlElement, fn: java.lang.String ->
         `this$0`.deserialize(te, fn)
      } else null
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Set<Any>> {
      var array: ValidationResult
      try {
         val var12: TomlArray = TomlElementKt.asTomlArray(toml)
         val e: java.util.Set = LinkedHashSet()
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing set $fieldName")
         val var6: java.util.Iterator = var12.getContent().iterator()
         var var7: Int = 0

         while (var6.hasNext()) {
            val result: ValidationResult = ValidationResult.Companion
               .attachTo(this.entryHandler.deserializeEntry(var6.next() as TomlElement, "$fieldName[${var7++}]", (byte)65), errors)
               if (!result.isError()) {
               e.add(result.get())
            }
         }

         array = ValidationResult.Companion.ofMutable(e, errors)
      } catch (var11: java.lang.Throwable) {
         array = ValidationResult.Companion
            .error(
               this.getDefaultValue(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Exception while deserializing set [$fieldName], using defaults",
               var11
            )
         }

      return array
   }

   @Internal
   public open fun serialize(input: Set<Any>): ValidationResult<TomlElement> {
      val toml: TomlArrayBuilder = TomlArrayBuilder(0, 1, null)
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found serializing set")

      try {
         for (e in input) {
            val tomlEntry: ValidationResult = ValidationResult.Companion.attachTo(this.entryHandler.serializeEntry((T)e, (byte)1), errors)
            val var10000: java.util.List
            if (e != null) {
               var var8: java.util.List
               try {
                  var8 = ConfigApiImpl.INSTANCE.tomlAnnotations$fzzy_config((e.getClass()::class) as KAnnotatedElement)
               } catch (var10: java.lang.Throwable) {
                  var8 = CollectionsKt.emptyList()
               }

               var10000 = var8
            } else {
               var10000 = CollectionsKt.emptyList()
            }

            toml.element(tomlEntry.get() as TomlElement, var10000)
         }

         return ValidationResult.Companion.ofMutable(toml.build(), errors)
      } catch (var11: java.lang.Throwable) {
         return ValidationResult.Companion.error(toml.build(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception while serializing set", var11)
      }
   }

   @Internal
   public override fun deserializedChanged(old: Any?, new: Any?): Boolean {
      if ((old as? java.util.Set) == null) {
         return true
      } else if ((var2 as? java.util.Set) == null) {
         return true
      } else if ((old as java.util.Set).size() != (var2 as java.util.Set).size()) {
         return true
      } else {
         val o: java.util.List = CollectionsKt.toList(old as java.lang.Iterable)
         val n: java.util.List = CollectionsKt.toList(var2 as java.lang.Iterable)
         val var5: java.util.Iterator = o.iterator()
         val var6: Int = 0

         while (var5.hasNext()) {
            if (this.entryHandler.deserializedChanged(var5.next(), n.get(var6++))) {
               return true
            }
         }

         return false
      }
   }

   @Internal
   public open fun correctEntry(input: Set<Any>, type: ValidationType): ValidationResult<Set<Any>> {
      val set: java.util.Set = LinkedHashSet()
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Set correction found errors")

      for (entry in input) {
         set.add(ValidationResult.Companion.attachTo(this.entryHandler.correctEntry((T)entry, type), errors).get())
      }

      return ValidationResult.Companion.ofMutable(set, errors)
   }

   @Internal
   public open fun validateEntry(input: Set<Any>, type: ValidationType): ValidationResult<Set<Any>> {
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Set validation found errors")

      for (entry in input) {
         ValidationResult.Companion.attachTo(this.entryHandler.validateEntry((T)entry, type), errors)
      }

      return ValidationResult.Companion.ofMutable(input, errors)
   }

   public open fun instanceEntry(): ValidatedSet<Any> {
      return ValidatedField.copyProvidersTo(this, ValidatedSet<>(this.copyStoredValue(), this.entryHandler))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input !is java.util.Set) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = this.validateEntry(input as MutableSet<T>, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: Set<Any>): Set<Any> {
      return CollectionsKt.toSet(input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Set<Any>>): AbstractWidget {
      return CustomButtonWidget.Companion.builder({ b: CustomButtonWidget ->
         `this$0`.openListEditPopup(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `$b`.getX() + `$b`.getWidth() / 2 - w / 2
         }), PopupWidget.Builder.Positioners.popupContext({ h: Int ->
            `$b`.getY() + `$b`.getHeight() / 2 - h / 2
         }))
      }).size(110, 20).messageSupplier({ 
         `this$0`.provideAttachedValue(Translatable.Provider.Companion.WIDGET_TITLE, TextureIds.INSTANCE.SET_LANG) as Component
      }).build()
   }

   @Internal
   public override fun open(args: List<String>) {
      openListEditPopup$default(this, null, null, 3, null)
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset? {
      return Decorated.DecoratedOffset(TextureDeco.INSTANCE.DECO_LIST, 2, 2)
   }

   @Internal
   protected override fun contextActionBuilder(context: CreatorContext): MutableMap<String, MutableMap<ContextType, ContextAction.Builder>> {
      val map: java.util.Map = super.contextActionBuilder(context)
      map.put(
         "collection",
         MapsKt.mutableMapOf(
            arrayOf(
               TuplesKt.to(
                  ContextType.Companion.CLEAR, ContextAction.Builder(FcText.INSTANCE.translate("fc.validated_field.set.clear") as Component, { p: Position ->
                     Popups.INSTANCE.openConfirmPopup$fzzy_config(p, FcText.INSTANCE.translate("fc.validated_field.set.clear.desc") as Component, { 
                        `this$0`.accept(SetsKt.emptySet())
                     })
                     true
                  }).withActive({ s: Supplier ->
                     { 
                        `$s`.get() as java.lang.Boolean && !`this$0`.isEmpty()
                     }
                  })
               )
            )
         )
      )
      return map
   }

   private fun openListEditPopup(
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      try {
         val choiceValidator: java.lang.Iterable = this.getStoredValue()
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(choiceValidator, 10))

         for (`item$iv$iv` in choiceValidator) {
            val var10000: Entry = this.entryHandler.instanceEntry()
            var10000.accept(`item$iv$iv`)
            `destination$iv$iv`.add(var10000)
         }

         val var19: ListListWidget = ListListWidget<>(
            `destination$iv$iv` as MutableList<Entry<T, *>>, this.entryHandler, { ll: ListListWidget, le: ListListWidget.ListEntry ->
               ListListWidget.ExcludeSelfChoiceValidator(le, { self: ListListWidget.ListEntry ->
                  `$ll`.getRawList(self)
               }) as ChoiceValidator
            }
         )
         PopupWidget.Api.push$default(
            PopupWidget.Api,
            PopupWidget.Builder.addDoneWidget$default(
                  PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
                     .add("list", var19 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT),
                  null,
                  null,
                  0,
                  7,
                  null
               )
               .onClose({ 
                  `this$0`.setAndUpdate(CollectionsKt.toSet(`$listWidget`.getList()))
               })
               .positionX(xPosition)
               .positionY(yPosition)
               .build(),
            null,
            null,
            6,
            null
         )
      } catch (var17: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Unexpected exception caught while opening list popup")
      }
   }

   public fun toChoices(
      widgetType: WidgetType = ValidatedChoice.WidgetType.POPUP,
      translationProvider: BiFunction<Any, String, MutableComponent> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
         },
      descriptionProvider: BiFunction<Any, String, Component> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.descLit(t, "")
         }
   ): ValidatedChoice<Any> {
      return ValidatedChoice<>(
         CollectionsKt.toList(this.getDefaultValue()), this.entryHandler as EntryHandler<T>, translationProvider, descriptionProvider, widgetType
      )
   }

   @JvmOverloads
   public fun toChoiceList(
      selectedChoices: List<Any> = CollectionsKt.emptyList(),
      widgetType: me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedChoiceList.WidgetType = ValidatedChoiceList.WidgetType.POPUP,
      translationProvider: BiFunction<Any, String, MutableComponent> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
         },
      descriptionProvider: BiFunction<Any, String, Component> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.descLit(t, "")
         }
   ): ValidatedChoiceList<Any> {
      return ValidatedChoiceList<>(
         selectedChoices,
         CollectionsKt.toList(this.getDefaultValue()),
         this.entryHandler as EntryHandler<T>,
         translationProvider,
         descriptionProvider,
         widgetType
      )
   }

   public open val size: Int
      public open get() {
         return this.getStoredValue().size()
      }


   public override fun isEmpty(): Boolean {
      return this.getStoredValue().isEmpty()
   }

   public override operator fun iterator(): Iterator<Any> {
      return (java.util.Iterator<T>)this.getStoredValue().iterator()
   }

   public override fun containsAll(elements: Collection<Any>): Boolean {
      return this.getStoredValue().containsAll(elements)
   }

   public override operator fun contains(element: Any): Boolean {
      return this.getStoredValue().contains(element)
   }

   @JvmOverloads
   fun toChoiceList(
      selectedChoices: MutableList<T>, widgetType: ValidatedChoiceList.WidgetType, translationProvider: BiFunction<T, java.lang.String, MutableComponent>
   ): ValidatedChoiceList<T> {
      toChoiceList$default(this, selectedChoices, widgetType, translationProvider, null, 8, null)
   }

   @JvmOverloads
   fun toChoiceList(selectedChoices: MutableList<T>, widgetType: ValidatedChoiceList.WidgetType): ValidatedChoiceList<T> {
      toChoiceList$default(this, selectedChoices, widgetType, null, null, 12, null)
   }

   @JvmOverloads
   fun toChoiceList(selectedChoices: MutableList<T>): ValidatedChoiceList<T> {
      toChoiceList$default(this, selectedChoices, null, null, null, 14, null)
   }

   @JvmOverloads
   fun toChoiceList(): ValidatedChoiceList<T> {
      toChoiceList$default(this, null, null, null, null, 15, null)
   }

   override fun add(element: T): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(element: Any): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(elements: MutableCollection<T>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeAll(elements: MutableCollection<*>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun retainAll(elements: MutableCollection<*>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun clear() {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun <T> toArray(array: Array<T>): Array<T> {
      CollectionToArray.toArray(this, array)
   }

   override fun toArray(): Array<Any> {
      CollectionToArray.toArray(this)
   }

   public companion object {
      internal fun <T> tryMake(set: Set<T>, entry: Entry<*, *>): ValidatedSet<T>? {
         var var3: ValidatedSet
         try {
            var3 = ValidatedSet(set, entry)
         } catch (var5: java.lang.Throwable) {
            var3 = null
         }

         return var3
      }

      public fun ofInt(set: Set<Int>): ValidatedSet<Int> {
         return ValidatedSet<>(set, ValidatedInt())
      }

      public fun ofInt(i: IntArray): ValidatedSet<Int> {
         val var2: Array<Int> = ArraysKt.toTypedArray(i)
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(var2, var2.length)), ValidatedInt())
      }

      public fun ofByte(set: Set<Byte>): ValidatedSet<Byte> {
         return ValidatedSet<>(set, ValidatedByte())
      }

      public fun ofByte(b: ByteArray): ValidatedSet<Byte> {
         val var2: Array<java.lang.Byte> = ArraysKt.toTypedArray(b)
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(var2, var2.length)), ValidatedByte())
      }

      public fun ofShort(set: Set<Short>): ValidatedSet<Short> {
         return ValidatedSet<>(set, ValidatedShort())
      }

      public fun ofShort(s: ShortArray): ValidatedSet<Short> {
         val var2: Array<java.lang.Short> = ArraysKt.toTypedArray(s)
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(var2, var2.length)), ValidatedShort())
      }

      public fun ofLong(set: Set<Long>): ValidatedSet<Long> {
         return ValidatedSet<>(set, ValidatedLong())
      }

      public fun ofLong(l: LongArray): ValidatedSet<Long> {
         val var2: Array<java.lang.Long> = ArraysKt.toTypedArray(l)
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(var2, var2.length)), ValidatedLong())
      }

      public fun ofDouble(set: Set<Double>): ValidatedSet<Double> {
         return ValidatedSet<>(set, ValidatedDouble())
      }

      public fun ofDouble(d: DoubleArray): ValidatedSet<Double> {
         val var2: Array<java.lang.Double> = ArraysKt.toTypedArray(d)
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(var2, var2.length)), ValidatedDouble())
      }

      public fun ofFloat(set: Set<Float>): ValidatedSet<Float> {
         return ValidatedSet<>(set, ValidatedFloat())
      }

      public fun ofFloat(f: FloatArray): ValidatedSet<Float> {
         val var2: Array<java.lang.Float> = ArraysKt.toTypedArray(f)
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(var2, var2.length)), ValidatedFloat())
      }

      public fun ofString(set: Set<String>): ValidatedSet<String> {
         return ValidatedSet<>(set, ValidatedString())
      }

      public fun ofString(vararg s: String): ValidatedSet<String> {
         return ValidatedSet<>(SetsKt.setOf(Arrays.copyOf(s, s.length)), ValidatedString())
      }
   }
}
