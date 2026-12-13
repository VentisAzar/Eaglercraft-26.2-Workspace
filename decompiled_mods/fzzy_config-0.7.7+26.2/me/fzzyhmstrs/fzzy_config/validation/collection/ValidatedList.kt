package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.ArrayList
import java.util.Arrays
import java.util.Comparator
import java.util.function.BiFunction
import java.util.function.Supplier
import java.util.function.UnaryOperator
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

@SourceDebugExtension(["SMAP\nValidatedList.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedList.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedList\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,558:1\n1586#2:559\n1661#2,2:560\n1663#2:563\n1#3:562\n*S KotlinDebug\n*F\n+ 1 ValidatedList.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedList\n*L\n220#1:559\n220#1:560,2\n220#1:563\n*E\n"])
public open class ValidatedList<T> @Deprecated(message = "Use ValidatedField.toList pattern instead")  public constructor(defaultValue: List<Any>,
      entryHandler: Entry<Any, *>
   ) : ValidatedLazyField(defaultValue, { 
         CollectionsKt.emptyList()
      }),
   java.util.List<T>,
   EntryOpener,
   KMappedMarker {
   private final val entryHandler: Entry<Any, *>
   protected open val handler: BiFunction<TomlElement, String, ValidationResult<List<Any>>>?

   init {
      this.entryHandler = entryHandler

      for (thing in defaultValue) {
         if (this.entryHandler.validateEntry((T)thing, EntryValidator.ValidationType.WEAK).isError()) {
            throw IllegalStateException("Default List entry [$thing] not valid per entryHandler provided")
         }
      }

      this.compositeFlags(this.entryHandler)
      this.handler = if (this.entryHandler is ValidatedMapped) { te: TomlElement, fn: java.lang.String ->
         `this$0`.deserialize(te, fn)
      } else null
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<List<Any>> {
      var array: ValidationResult
      try {
         val var12: TomlArray = TomlElementKt.asTomlArray(toml)
         val e: java.util.List = ArrayList()
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing list $fieldName")
         val var6: java.util.Iterator = var12.getContent().iterator()
         var var7: Int = 0

         while (var6.hasNext()) {
            val index: Int = var7++
            val result: ValidationResult = ValidationResult.Companion
               .attachTo(this.entryHandler.deserializeEntry(var6.next() as TomlElement, "$fieldName[$index]", (byte)65), errors)
               if (result.isValid()) {
               e.add(index, result.get())
            }
         }

         array = ValidationResult.Companion.ofMutable(e, errors)
      } catch (var11: java.lang.Throwable) {
         array = ValidationResult.Companion
            .error(
               this.getDefaultValue(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Exception while deserializing list [$fieldName], using defaults",
               var11
            )
         }

      return array
   }

   @Internal
   public open fun serialize(input: List<Any>): ValidationResult<TomlElement> {
      val toml: TomlArrayBuilder = TomlArrayBuilder(0, 1, null)

      try {
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found serializing list")

         for (entry in input) {
            val tomlEntry: ValidationResult = ValidationResult.Companion.attachTo(this.entryHandler.serializeEntry((T)entry, (byte)1), errors)
            val var10000: java.util.List
            if (entry != null) {
               var var8: java.util.List
               try {
                  var8 = ConfigApiImpl.INSTANCE.tomlAnnotations$fzzy_config((entry.getClass()::class) as KAnnotatedElement)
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
         return ValidationResult.Companion.error(toml.build(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception while serializing list", var11)
      }
   }

   @Internal
   public override fun deserializedChanged(old: Any?, new: Any?): Boolean {
      if ((old as? java.util.List) == null) {
         return true
      } else if ((var2 as? java.util.List) == null) {
         return true
      } else if ((old as java.util.List).size() != (var2 as java.util.List).size()) {
         return true
      } else {
         val var3: java.util.Iterator = (old as java.lang.Iterable).iterator()
         val var4: Int = 0

         while (var3.hasNext()) {
            if (this.entryHandler.deserializedChanged(var3.next(), (var2 as java.util.List).get(var4++))) {
               return true
            }
         }

         return false
      }
   }

   @Internal
   public open fun correctEntry(input: List<Any>, type: ValidationType): ValidationResult<List<Any>> {
      val list: java.util.List = ArrayList()
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("List correction found errors")

      for (entry in input) {
         list.add(ValidationResult.Companion.attachTo(this.entryHandler.correctEntry((T)entry, type), errors).get())
      }

      return ValidationResult.Companion.ofMutable(list, errors)
   }

   @Internal
   public open fun validateEntry(input: List<Any>, type: ValidationType): ValidationResult<List<Any>> {
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("List validation found errors")

      for (entry in input) {
         ValidationResult.Companion.attachTo(this.entryHandler.validateEntry((T)entry, type), errors)
      }

      return ValidationResult.Companion.ofMutable(input, errors)
   }

   public open fun instanceEntry(): ValidatedList<Any> {
      return ValidatedField.copyProvidersTo(this, ValidatedList<>(this.copyStoredValue(), this.entryHandler))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input !is java.util.List) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = this.validateEntry(input as MutableList<T>, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: List<Any>): List<Any> {
      return CollectionsKt.toList(input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<List<Any>>): AbstractWidget {
      return CustomButtonWidget.Companion.builder({ b: CustomButtonWidget ->
         `this$0`.openListEditPopup(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `$b`.getX() + `$b`.getWidth() / 2 - w / 2
         }), PopupWidget.Builder.Positioners.popupContext({ h: Int ->
            `$b`.getY() + `$b`.getHeight() / 2 - h / 2
         }))
      }).size(110, 20).messageSupplier({ 
         `this$0`.provideAttachedValue(Translatable.Provider.Companion.WIDGET_TITLE, TextureIds.INSTANCE.LIST_LANG) as Component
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
                  ContextType.Companion.CLEAR, ContextAction.Builder(FcText.INSTANCE.translate("fc.validated_field.list.clear") as Component, { p: Position ->
                     Popups.INSTANCE.openConfirmPopup$fzzy_config(p, FcText.INSTANCE.translate("fc.validated_field.list.clear.desc") as Component, { 
                        `this$0`.accept(CollectionsKt.emptyList())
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
         val listWidget: java.lang.Iterable = this.getStoredValue()
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(listWidget, 10))

         for (`item$iv$iv` in listWidget) {
            val var10000: Entry = this.entryHandler.instanceEntry()
            var10000.accept(`item$iv$iv`)
            `destination$iv$iv`.add(var10000)
         }

         val var18: ListListWidget = ListListWidget<>(
            `destination$iv$iv` as MutableList<Entry<T, *>>, this.entryHandler, { var0: ListListWidget, var1: ListListWidget.ListEntry ->
               ChoiceValidator.Companion.any()
            }
         )
         PopupWidget.Api.push$default(
            PopupWidget.Api,
            PopupWidget.Builder.addDoneWidget$default(
                  PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
                     .add("list", var18 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT),
                  null,
                  null,
                  0,
                  7,
                  null
               )
               .onClose({ 
                  `this$0`.setAndUpdate(`$listWidget`.getList())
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

   @JvmOverloads
   public fun toChoices(
      widgetType: WidgetType = ValidatedChoice.WidgetType.POPUP,
      translationProvider: BiFunction<Any, String, MutableComponent> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.transLit(t, java.lang.String.valueOf(t))
         },
      descriptionProvider: BiFunction<Any, String, Component> = { t: Any, var1: java.lang.String ->
            FcText.INSTANCE.descLit(t, "")
         }
   ): ValidatedChoice<Any> {
      return ValidatedChoice<>(this.getDefaultValue(), this.entryHandler as EntryHandler<T>, translationProvider, descriptionProvider, widgetType)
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
         selectedChoices, this.getDefaultValue(), this.entryHandler as EntryHandler<T>, translationProvider, descriptionProvider, widgetType
      )
   }

   public open val size: Int
      public open get() {
         return this.getStoredValue().size()
      }


   public override operator fun get(index: Int): Any {
      return (T)this.getStoredValue().get(index)
   }

   public override fun isEmpty(): Boolean {
      return this.getStoredValue().isEmpty()
   }

   public override operator fun iterator(): Iterator<Any> {
      return (java.util.Iterator<T>)this.getStoredValue().iterator()
   }

   public override fun listIterator(): ListIterator<Any> {
      return (java.util.ListIterator<T>)this.getStoredValue().listIterator()
   }

   public override fun listIterator(index: Int): ListIterator<Any> {
      return (java.util.ListIterator<T>)this.getStoredValue().listIterator(index)
   }

   public override fun subList(fromIndex: Int, toIndex: Int): List<Any> {
      return (java.util.List<T>)this.getStoredValue().subList(fromIndex, toIndex)
   }

   public override fun lastIndexOf(element: Any): Int {
      return this.getStoredValue().lastIndexOf(element)
   }

   public override fun indexOf(element: Any): Int {
      return this.getStoredValue().indexOf(element)
   }

   public override fun containsAll(elements: Collection<Any>): Boolean {
      return this.getStoredValue().containsAll(elements)
   }

   public override operator fun contains(element: Any): Boolean {
      return this.getStoredValue().contains(element)
   }

   @JvmOverloads
   fun toChoices(widgetType: ValidatedChoice.WidgetType, translationProvider: BiFunction<T, java.lang.String, MutableComponent>): ValidatedChoice<T> {
      toChoices$default(this, widgetType, translationProvider, null, 4, null)
   }

   @JvmOverloads
   fun toChoices(widgetType: ValidatedChoice.WidgetType): ValidatedChoice<T> {
      toChoices$default(this, widgetType, null, null, 6, null)
   }

   @JvmOverloads
   fun toChoices(): ValidatedChoice<T> {
      toChoices$default(this, null, null, null, 7, null)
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

   override fun add(index: Int, element: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(element: Any): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(elements: MutableCollection<T>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(index: Int, elements: MutableCollection<T>): Boolean {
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

   override fun set(index: Int, element: T): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(index: Int): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replaceAll(p0: UnaryOperator<T>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun sort(p0: Comparator<in T>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addFirst(p0: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addLast(p0: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeFirst(): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeLast(): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun <T> toArray(array: Array<T>): Array<T> {
      CollectionToArray.toArray(this, array)
   }

   override fun toArray(): Array<Any> {
      CollectionToArray.toArray(this)
   }

   public companion object {
      internal fun <T> tryMake(list: List<T>, entry: Entry<*, *>): ValidatedList<T>? {
         var var3: ValidatedList
         try {
            var3 = ValidatedList(list, entry)
         } catch (var5: java.lang.Throwable) {
            var3 = null
         }

         return var3
      }

      public fun ofInt(list: List<Int>): ValidatedList<Int> {
         return ValidatedList<>(list, ValidatedInt())
      }

      public fun ofInt(i: IntArray): ValidatedList<Int> {
         val var2: Array<Int> = ArraysKt.toTypedArray(i)
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(var2, var2.length)), ValidatedInt())
      }

      public fun ofByte(list: List<Byte>): ValidatedList<Byte> {
         return ValidatedList<>(list, ValidatedByte())
      }

      public fun ofByte(b: ByteArray): ValidatedList<Byte> {
         val var2: Array<java.lang.Byte> = ArraysKt.toTypedArray(b)
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(var2, var2.length)), ValidatedByte())
      }

      public fun ofShort(list: List<Short>): ValidatedList<Short> {
         return ValidatedList<>(list, ValidatedShort())
      }

      public fun ofShort(s: ShortArray): ValidatedList<Short> {
         val var2: Array<java.lang.Short> = ArraysKt.toTypedArray(s)
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(var2, var2.length)), ValidatedShort())
      }

      public fun ofLong(list: List<Long>): ValidatedList<Long> {
         return ValidatedList<>(list, ValidatedLong())
      }

      public fun ofLong(l: LongArray): ValidatedList<Long> {
         val var2: Array<java.lang.Long> = ArraysKt.toTypedArray(l)
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(var2, var2.length)), ValidatedLong())
      }

      public fun ofDouble(list: List<Double>): ValidatedList<Double> {
         return ValidatedList<>(list, ValidatedDouble())
      }

      public fun ofDouble(d: DoubleArray): ValidatedList<Double> {
         val var2: Array<java.lang.Double> = ArraysKt.toTypedArray(d)
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(var2, var2.length)), ValidatedDouble())
      }

      public fun ofFloat(list: List<Float>): ValidatedList<Float> {
         return ValidatedList<>(list, ValidatedFloat())
      }

      public fun ofFloat(f: FloatArray): ValidatedList<Float> {
         val var2: Array<java.lang.Float> = ArraysKt.toTypedArray(f)
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(var2, var2.length)), ValidatedFloat())
      }

      public fun ofString(list: List<String>): ValidatedList<String> {
         return ValidatedList<>(list, ValidatedString())
      }

      public fun ofString(vararg s: String): ValidatedList<String> {
         return ValidatedList<>(CollectionsKt.listOf(Arrays.copyOf(s, s.length)), ValidatedString())
      }
   }
}
