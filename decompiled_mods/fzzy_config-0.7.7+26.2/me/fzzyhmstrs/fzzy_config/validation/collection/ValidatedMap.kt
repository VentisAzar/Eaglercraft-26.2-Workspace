package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.ArrayList
import java.util.Arrays
import java.util.LinkedHashMap
import java.util.Map.Entry
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.markers.KMappedMarker
import kotlin.reflect.KAnnotatedElement
import me.fzzyhmstrs.fzzy_config.FC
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
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedMapped
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlArrayBuilder
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedMap.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedMap.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedMap\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,427:1\n129#2:428\n158#2,2:429\n160#2:432\n1#3:431\n1205#4,2:433\n1282#4,4:435\n*S KotlinDebug\n*F\n+ 1 ValidatedMap.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedMap\n*L\n263#1:428\n263#1:429,2\n263#1:432\n268#1:433,2\n268#1:435,4\n*E\n"])
public open class ValidatedMap<K, V>(defaultValue: Map<Any, Any>,
      keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>,
      valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
   ) : ValidatedLazyField(defaultValue, { 
         MapsKt.emptyMap()
      }),
   java.util.Map<K, V>,
   EntryOpener,
   KMappedMarker {
   private final val keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
   private final val valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
   protected open val handler: BiFunction<TomlElement, String, ValidationResult<Map<Any, Any>>>?

   init {
      this.keyHandler = keyHandler
      this.valueHandler = valueHandler

      for (var5 in defaultValue.entrySet()) {
         val key: Any = var5.getKey()
         val value: Any = var5.getValue()
         if (this.keyHandler.validateEntry((K)key, EntryValidator.ValidationType.WEAK).isError()) {
            throw IllegalStateException("Default Map key [$key] not valid per keyHandler provided")
         }

         if (this.valueHandler.validateEntry((V)value, EntryValidator.ValidationType.WEAK).isError()) {
            throw IllegalStateException("Default Map value [$value] not valid per valueHandler provided")
         }
      }

      this.compositeFlags(this.keyHandler)
      this.compositeFlags(this.valueHandler)
      this.handler = if (this.keyHandler !is ValidatedMapped && this.valueHandler !is ValidatedMapped) null else { te: TomlElement, fn: java.lang.String ->
         `this$0`.deserialize(te, fn)
      }
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Map<Any, Any>> {
      var table: ValidationResult
      try {
         val var16: TomlArray = TomlElementKt.asTomlArray(toml)
         val e: java.util.Map = LinkedHashMap()
         val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Skipped keys")
         val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

         for (el in var16.getContent()) {
            val pairEl: TomlArray = TomlElementKt.asTomlArray(el)
            val keyToml: TomlElement = pairEl.get(0)
            val valueToml: TomlElement = pairEl.get(1)
            val field: java.lang.String = "{$fieldName, @key: $keyToml}"
            val keyResult: ValidationResult = ValidationResult.Companion
               .attachTo(this.keyHandler.deserializeEntry(keyToml, "{$fieldName, @key: $keyToml}", (byte)65), keyErrors)
               if (keyResult.isValid()) {
               e.put(keyResult.get(), ValidationResult.Companion.attachTo(this.valueHandler.deserializeEntry(valueToml, field, (byte)65), valueErrors).get())
            }
         }

         val var17: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Errors found deserializing map [$fieldName]")
         var17.addError(keyErrors)
         var17.addError(valueErrors)
         table = ValidationResult.Companion.ofMutable(e, var17)
      } catch (var15: java.lang.Throwable) {
         table = ValidationResult.Companion
            .error(
               this.getDefaultValue(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Exception during map [$fieldName] deserialization, using default map",
               var15
            )
         }

      return table
   }

   @Internal
   public open fun serialize(input: Map<Any, Any>): ValidationResult<TomlElement> {
      val mapArray: TomlArrayBuilder = TomlArrayBuilder(input.size())
      val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Skipped keys")
      val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

      try {
         for (e in input.entrySet()) {
            val key: Any = e.getKey()
            val value: Any = e.getValue()
            val keyEl: ValidationResult = ValidationResult.Companion.attachTo(this.keyHandler.serializeEntry((K)key, (byte)1), keyErrors)
            if (keyEl.isValid()) {
               val valueEl: ValidationResult = ValidationResult.Companion.attachTo(this.valueHandler.serializeEntry((V)value, (byte)1), valueErrors)
               var var10000: java.util.List
               if (key != null) {
                  var valueAnnotations: java.util.List
                  try {
                     valueAnnotations = ConfigApiImpl.INSTANCE.tomlAnnotations$fzzy_config((key.getClass()::class) as KAnnotatedElement)
                  } catch (var15: java.lang.Throwable) {
                     valueAnnotations = CollectionsKt.emptyList()
                  }

                  var10000 = valueAnnotations
               } else {
                  var10000 = CollectionsKt.emptyList()
               }

               if (value != null) {
                  var pairArray: java.util.List
                  try {
                     pairArray = ConfigApiImpl.INSTANCE.tomlAnnotations$fzzy_config((value.getClass()::class) as KAnnotatedElement)
                  } catch (var16: java.lang.Throwable) {
                     pairArray = CollectionsKt.emptyList()
                  }

                  var10000 = pairArray
               } else {
                  var10000 = CollectionsKt.emptyList()
               }

               val var20: TomlArrayBuilder = TomlArrayBuilder(2)
               var20.element(keyEl.get() as TomlElement, var10000)
               var20.element(valueEl.get() as TomlElement, var10000)
               TomlArrayBuilder.element$default(mapArray, var20.build() as TomlElement, null, 2, null)
            }
         }

         val var18: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Errors found serializing map")
         var18.addError(keyErrors)
         var18.addError(valueErrors)
         return ValidationResult.Companion.ofMutable(mapArray.build(), var18)
      } catch (var17: java.lang.Throwable) {
         return ValidationResult.Companion
            .error(mapArray.build(), ValidationResult.Errors.INSTANCE.SERIALIZATION, "Exception encountered serializing map", var17)
         }
   }

   @Internal
   public override fun deserializedChanged(old: Any?, new: Any?): Boolean {
      if ((old as? java.util.Map) == null) {
         return true
      } else if ((var2 as? java.util.Map) == null) {
         return true
      } else {
         val checked: java.util.List = ArrayList()

         for (var5 in (old as java.util.Map).entrySet()) {
            val k: Any = var5.getKey()
            val v: Any = var5.getValue()
            if (!(var2 as java.util.Map).containsKey(k)) {
               return true
            }

            if (this.valueHandler.deserializedChanged(v, (var2 as java.util.Map).get(k))) {
               return true
            }

            checked.add(k)
         }

         val var8: java.util.Iterator = (var2 as java.util.Map).entrySet().iterator()

         while (var8.hasNext()) {
            if (!checked.contains((var8.next() as Entry).getKey())) {
               return true
            }
         }

         return false
      }
   }

   @Internal
   public open fun correctEntry(input: Map<Any, Any>, type: ValidationType): ValidationResult<Map<Any, Any>> {
      val map: java.util.Map = LinkedHashMap()
      val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Key errors")
      val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

      for (var7 in input.entrySet()) {
         val key: Any = var7.getKey()
         val value: Any = var7.getValue()
         if (!ValidationResult.Companion.attachTo(this.keyHandler.validateEntry((K)key, type), keyErrors).isError()) {
            map.put(key, ValidationResult.Companion.attachTo(this.valueHandler.correctEntry((V)value, type), valueErrors).get())
         }
      }

      val var11: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Map correction found errors")
      var11.addError(keyErrors)
      var11.addError(valueErrors)
      return ValidationResult.Companion.ofMutable(map, var11)
   }

   @Internal
   public open fun validateEntry(input: Map<Any, Any>, type: ValidationType): ValidationResult<Map<Any, Any>> {
      val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Key errors")
      val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

      for (var6 in input.entrySet()) {
         val value: Any = var6.getValue()
         ValidationResult.Companion.attachTo(this.keyHandler.validateEntry((K)var6.getKey(), type), keyErrors)
         ValidationResult.Companion.attachTo(this.valueHandler.validateEntry((V)value, type), valueErrors)
      }

      val var9: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Map validation found errors")
      var9.addError(keyErrors)
      var9.addError(valueErrors)
      return ValidationResult.Companion.ofMutable(input, var9)
   }

   public open fun instanceEntry(): ValidatedMap<Any, Any> {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<java.util.Map<K, out V>>, ValidatedMap<>(this.copyStoredValue(), this.keyHandler, this.valueHandler)
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input !is java.util.Map) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = this.validateEntry(input as MutableMap<K, V>, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: Map<Any, Any>): Map<Any, Any> {
      return MapsKt.toMap(input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Map<Any, Any>>): AbstractWidget {
      return CustomButtonWidget.Companion.builder({ b: CustomButtonWidget ->
         `this$0`.openMapEditPopup(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
            `$b`.getX() + `$b`.getWidth() / 2 - w / 2
         }), PopupWidget.Builder.Positioners.popupContext({ h: Int ->
            `$b`.getY() + `$b`.getHeight() / 2 - h / 2
         }))
      }).size(110, 20).messageSupplier({ 
         `this$0`.provideAttachedValue(Translatable.Provider.Companion.WIDGET_TITLE, TextureIds.INSTANCE.MAP_LANG) as Component
      }).build()
   }

   @Internal
   public override fun open(args: List<String>) {
      openMapEditPopup$default(this, null, null, 3, null)
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset? {
      return Decorated.DecoratedOffset(TextureDeco.INSTANCE.DECO_MAP, 2, 2)
   }

   @Internal
   protected override fun contextActionBuilder(context: CreatorContext): MutableMap<String, MutableMap<ContextType, ContextAction.Builder>> {
      val map: java.util.Map = super.contextActionBuilder(context)
      map.put(
         "collection",
         MapsKt.mutableMapOf(
            arrayOf(
               TuplesKt.to(
                  ContextType.Companion.CLEAR, ContextAction.Builder(FcText.INSTANCE.translate("fc.validated_field.map.clear") as Component, { p: Position ->
                     Popups.INSTANCE.openConfirmPopup$fzzy_config(p, FcText.INSTANCE.translate("fc.validated_field.map.clear.desc") as Component, { 
                        `this$0`.accept(MapsKt.emptyMap())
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

   private fun openMapEditPopup(
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      try {
         val choiceValidator: java.util.Map = this.getStoredValue()
         val `$this$associateTo$iv$iv`: java.util.Collection = ArrayList(choiceValidator.size())

         for (`item$iv$iv` in choiceValidator.entrySet()) {
            val var10000: me.fzzyhmstrs.fzzy_config.entry.Entry = this.keyHandler.instanceEntry()
            var10000.accept(`item$iv$iv`.getKey())
            val var10001: me.fzzyhmstrs.fzzy_config.entry.Entry = this.valueHandler.instanceEntry()
            var10001.accept(`item$iv$iv`.getValue())
            `$this$associateTo$iv$iv`.add(Pair(var10000, var10001))
         }

         val var21: java.lang.Iterable = `$this$associateTo$iv$iv` as java.util.List
         val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
            RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`$this$associateTo$iv$iv` as java.util.List, 10)), 16)
         )

         for (var32 in var21) {
            `destination$iv$ivx`.put((var32 as Pair).getFirst(), (var32 as Pair).getSecond())
         }

         val var24: MapListWidget = MapListWidget<>(
            `destination$iv$ivx`, this.keyHandler, this.valueHandler, { ll: MapListWidget, le: MapListWidget.MapEntry ->
               MapListWidget.ExcludeSelfChoiceValidator(le, { self: MapListWidget.MapEntry ->
                  `$ll`.getRawMap(self)
               }) as ChoiceValidator
            }
         )
         PopupWidget.Api.push$default(
            PopupWidget.Api,
            PopupWidget.Builder.addDoneWidget$default(
                  PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
                     .add("map", var24 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT),
                  null,
                  null,
                  0,
                  7,
                  null
               )
               .onClose({ 
                  `this$0`.setAndUpdate(`$mapWidget`.getMap())
               })
               .positionX(xPosition)
               .positionY(yPosition)
               .build(),
            null,
            null,
            6,
            null
         )
      } catch (var20: java.lang.Throwable) {
         FC.INSTANCE.LOGGER.error("Unexpected exception caught while opening map popup", var20)
      }
   }

   public open val entries: Set<kotlin.collections.Map.Entry<Any, Any>>
      public open get() {
         return (java.util.Set<Entry<K, V>>)this.get().entrySet()
      }


   public open val keys: Set<Any>
      public open get() {
         return this.get().keySet()
      }


   public open val size: Int
      public open get() {
         return this.get().size()
      }


   public open val values: Collection<Any>
      public open get() {
         return (java.util.Collection<V>)this.get().values()
      }


   public override fun isEmpty(): Boolean {
      return this.get().isEmpty()
   }

   public override operator fun get(key: Any): Any? {
      return (V)this.get().get(key)
   }

   public override fun containsValue(value: Any): Boolean {
      return this.get().containsValue(value)
   }

   public override fun containsKey(key: Any): Boolean {
      return this.get().containsKey(key)
   }

   public override fun toString(): String {
      return "Validated Map[value=${this.getStoredValue()}, keyHandler=${this.keyHandler}, valueHandler=${this.valueHandler}]"
   }

   override fun put(key: K, value: V): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(key: Any): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(key: Any, value: Any): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun putAll(from: MutableMap<K, V>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun clear() {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replaceAll(p0: BiFunction<in K, in V, out V>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun putIfAbsent(p0: K, p1: V): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replace(p0: K, p1: V, p2: V): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replace(p0: K, p1: V): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun computeIfAbsent(p0: K, p1: Function<in K, out V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun computeIfPresent(p0: K, p1: BiFunction<in K, in V, out V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun compute(p0: K, p1: BiFunction<in K, in V, out V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun merge(p0: K, p1: V, p2: BiFunction<in V, in V, out V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   public class Builder<K, V> {
      public fun keyHandler(handler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap.Builder.BuilderWithKey<
            Any,
            Any
         > {
         return ValidatedMap.Builder.BuilderWithKey<>(handler)
      }

      public class BuilderWithKey<K, V> internal constructor(keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>) {
         private final val keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>

         init {
            this.keyHandler = keyHandler
         }

         public fun valueHandler(handler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap.Builder.BuilderWithKey.BuilderWithValue<
               Any,
               Any
            > {
            return ValidatedMap.Builder.BuilderWithKey.BuilderWithValue<>(handler, this.keyHandler)
         }

         public class BuilderWithValue<K, V> internal constructor(valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>,
            keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
         ) {
            private final val valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
            private final val keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
            private final var defaults: Map<Any, Any>

            init {
               this.valueHandler = valueHandler
               this.keyHandler = keyHandler
               this.defaults = MapsKt.emptyMap()
            }

            public fun defaults(defaults: Map<Any, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any,
                  Any
               > {
               this.defaults = defaults
               return this
            }

            public fun defaults(vararg defaults: Pair<Any, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any,
                  Any
               > {
               this.defaults = MapsKt.mapOf(Arrays.copyOf(defaults, defaults.length))
               return this
            }

            public fun default(default: Pair<Any, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any,
                  Any
               > {
               this.defaults = MapsKt.mapOf(var1)
               return this
            }

            public fun default(key: Any, value: Any): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any,
                  Any
               > {
               this.defaults = MapsKt.mapOf(TuplesKt.to(key, value))
               return this
            }

            public fun build(): ValidatedMap<Any, Any> {
               return ValidatedMap<>(this.defaults, this.keyHandler, this.valueHandler)
            }
         }
      }
   }

   internal companion object {
      internal fun <K, V> tryMake(
         map: Map<K, V>,
         keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>,
         valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>
      ): ValidatedMap<K, V>? {
         try {
            return ValidatedMap<>(map, keyHandler, valueHandler)
         } catch (var6: java.lang.Throwable) {
            return null
         }
      }
   }
}
