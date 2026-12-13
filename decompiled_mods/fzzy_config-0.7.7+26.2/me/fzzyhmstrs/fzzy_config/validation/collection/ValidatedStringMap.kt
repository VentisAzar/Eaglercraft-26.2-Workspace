package me.fzzyhmstrs.fzzy_config.validation.collection

import java.util.ArrayList
import java.util.Arrays
import java.util.LinkedHashMap
import java.util.Map.Entry
import java.util.function.BiFunction
import java.util.function.Function
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.markers.KMappedMarker
import kotlin.reflect.KAnnotatedElement
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.ValidatedLazyField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedMapped
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedStringMap.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedStringMap.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedStringMap\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,427:1\n129#2:428\n158#2,2:429\n160#2:432\n1#3:431\n1205#4,2:433\n1282#4,4:435\n*S KotlinDebug\n*F\n+ 1 ValidatedStringMap.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedStringMap\n*L\n215#1:428\n215#1:429,2\n215#1:432\n220#1:433,2\n220#1:435,4\n*E\n"])
public open class ValidatedStringMap<V>(defaultValue: Map<String, Any>,
      keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>,
      valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
   ) : ValidatedLazyField(defaultValue, { 
         MapsKt.emptyMap()
      }),
   java.util.Map<java.lang.String, V>,
   EntryOpener,
   KMappedMarker {
   private final val keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>
   private final val valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
   protected open val handler: BiFunction<TomlElement, String, ValidationResult<Map<String, Any>>>?

   init {
      this.keyHandler = keyHandler
      this.valueHandler = valueHandler

      for (var5 in defaultValue.entrySet()) {
         val key: java.lang.String = var5.getKey() as java.lang.String
         val value: Any = var5.getValue()
         if (this.keyHandler.validateEntry(key, EntryValidator.ValidationType.WEAK).isError()) {
            throw IllegalStateException("Default Map key [$key] not valid per keyHandler provided")
         }

         if (this.valueHandler.validateEntry((V)value, EntryValidator.ValidationType.WEAK).isError()) {
            throw IllegalStateException("Default Map value [$value] not valid per valueHandler provided")
         }
      }

      this.compositeFlags(this.keyHandler)
      this.compositeFlags(this.valueHandler)
      this.handler = if (this.valueHandler is ValidatedMapped) { te: TomlElement, fn: java.lang.String ->
         `this$0`.deserialize(te, fn)
      } else null
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Map<String, Any>> {
      var table: ValidationResult
      try {
         val var15: TomlTable = TomlElementKt.asTomlTable(toml)
         val e: java.util.Map = LinkedHashMap()
         val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Skipped keys")
         val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

         for (var8 in var15.entrySet()) {
            val keyToml: java.lang.String = var8.getKey() as java.lang.String
            val el: TomlElement = var8.getValue() as TomlElement
            val field: java.lang.String = "{$fieldName, @key: $keyToml}"
            val keyResult: ValidationResult = ValidationResult.Companion
               .attachTo(
                  this.keyHandler.deserializeEntry(TomlElementKt.TomlLiteral(keyToml) as TomlElement, "{$fieldName, @key: $keyToml}", (byte)65), keyErrors
               )
               if (keyResult.isValid()) {
               e.put(keyResult.get(), ValidationResult.Companion.attachTo(this.valueHandler.deserializeEntry(el, field, (byte)65), valueErrors).get())
            }
         }

         val var16: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Errors found deserializing string map [$fieldName]")
         var16.addError(keyErrors)
         var16.addError(valueErrors)
         table = ValidationResult.Companion.ofMutable(e, var16)
      } catch (var14: java.lang.Throwable) {
         table = ValidationResult.Companion
            .error(
               this.getDefaultValue(),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Exception during string map [$fieldName] deserialization, using default map",
               var14
            )
         }

      return table
   }

   @Internal
   public open fun serialize(input: Map<String, Any>): ValidationResult<TomlElement> {
      val table: TomlTableBuilder = TomlTableBuilder(0, 1, null)

      try {
         val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Errors found serializing string map")

         for (var5 in input.entrySet()) {
            val key: java.lang.String = var5.getKey() as java.lang.String
            val value: Any = var5.getValue()
            val var10000: java.util.List
            if (value != null) {
               var el: java.util.List
               try {
                  el = ConfigApiImpl.INSTANCE.tomlAnnotations$fzzy_config((value.getClass()::class) as KAnnotatedElement)
               } catch (var11: java.lang.Throwable) {
                  el = CollectionsKt.emptyList()
               }

               var10000 = el
            } else {
               var10000 = CollectionsKt.emptyList()
            }

            table.element(key, ValidationResult.Companion.attachTo(this.valueHandler.serializeEntry((V)value, (byte)1), errors).get(), var10000)
         }

         return ValidationResult.Companion.ofMutable(table.build(), errors)
      } catch (var12: java.lang.Throwable) {
         return ValidationResult.Companion
            .error(table.build(), ValidationResult.Errors.INSTANCE.SERIALIZATION, "Exception while serializing string map", var12)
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
            val k: java.lang.String = var5.getKey() as java.lang.String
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
            if (!checked.contains((var8.next() as Entry).getKey() as java.lang.String)) {
               return true
            }
         }

         return false
      }
   }

   @Internal
   public open fun correctEntry(input: Map<String, Any>, type: ValidationType): ValidationResult<Map<String, Any>> {
      val map: java.util.Map = LinkedHashMap()
      val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Key errors")
      val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

      for (var7 in input.entrySet()) {
         val key: java.lang.String = var7.getKey() as java.lang.String
         val value: Any = var7.getValue()
         if (!ValidationResult.Companion.attachTo(this.keyHandler.validateEntry(key, type), keyErrors).isError()) {
            map.put(key, ValidationResult.Companion.attachTo(this.valueHandler.correctEntry((V)value, type), valueErrors).get())
         }
      }

      val var11: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Map correction found errors")
      var11.addError(keyErrors)
      var11.addError(valueErrors)
      return ValidationResult.Companion.ofMutable(map, var11)
   }

   @Internal
   public open fun validateEntry(input: Map<String, Any>, type: ValidationType): ValidationResult<Map<String, Any>> {
      val keyErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Key errors")
      val valueErrors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Value errors")

      for (var6 in input.entrySet()) {
         val key: java.lang.String = var6.getKey() as java.lang.String
         val value: Any = var6.getValue()
         ValidationResult.Companion.attachTo(this.keyHandler.validateEntry(key, type), keyErrors)
         ValidationResult.Companion.attachTo(this.valueHandler.validateEntry((V)value, type), valueErrors)
      }

      val var9: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Map validation found errors")
      var9.addError(keyErrors)
      var9.addError(valueErrors)
      return ValidationResult.Companion.ofMutable(input, var9)
   }

   public open fun instanceEntry(): ValidatedStringMap<Any> {
      return ValidatedField.copyProvidersTo(this, ValidatedStringMap<>(this.getStoredValue(), this.keyHandler, this.valueHandler))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input !is java.util.Map) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = this.validateEntry(input as MutableMap<java.lang.String, V>, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: Map<String, Any>): Map<String, Any> {
      return MapsKt.toMap(input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Map<String, Any>>): AbstractWidget {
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
         FC.INSTANCE.LOGGER.error("Unexpected exception caught while opening string map popup", var20)
      }
   }

   public open val entries: Set<kotlin.collections.Map.Entry<String, Any>>
      public open get() {
         return (java.util.Set<Entry<java.lang.String, V>>)this.get().entrySet()
      }


   public open val keys: Set<String>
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

   public open operator fun get(key: String): Any? {
      return (V)this.get().get(key)
   }

   public override fun containsValue(value: Any): Boolean {
      return this.get().containsValue(value)
   }

   public open fun containsKey(key: String): Boolean {
      return this.get().containsKey(key)
   }

   open fun put(key: java.lang.String, value: V): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(key: Any): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(key: Any, value: Any): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun putAll(from: MutableMap<java.lang.String, V>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun clear() {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replaceAll(p0: BiFunction<? super java.lang.String, ? super V, ? extends V>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun putIfAbsent(p0: java.lang.String, p1: V): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun replace(p0: java.lang.String, p1: V, p2: V): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun replace(p0: java.lang.String, p1: V): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun computeIfAbsent(p0: java.lang.String, p1: Function<? super java.lang.String, ? extends V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun computeIfPresent(p0: java.lang.String, p1: BiFunction<? super java.lang.String, ? super V, ? extends V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun compute(p0: java.lang.String, p1: BiFunction<? super java.lang.String, ? super V, ? extends V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   open fun merge(p0: java.lang.String, p1: V, p2: BiFunction<in V, in V, out V>): V {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   public class Builder<V> {
      public fun keyHandler(handler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey<
            Any
         > {
         return ValidatedStringMap.Builder.BuilderWithKey<>(handler)
      }

      public class BuilderWithKey<V> internal constructor(keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>) {
         private final val keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>

         init {
            this.keyHandler = keyHandler
         }

         public fun valueHandler(handler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
               Any
            > {
            return ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<>(handler, this.keyHandler)
         }

         @SourceDebugExtension(["SMAP\nValidatedStringMap.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedStringMap.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedStringMap$Builder$BuilderWithKey$BuilderWithValue\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,427:1\n508#2:428\n454#2:429\n1266#3,4:430\n8951#4,2:434\n9652#4,4:436\n*S KotlinDebug\n*F\n+ 1 ValidatedStringMap.kt\nme/fzzyhmstrs/fzzy_config/validation/collection/ValidatedStringMap$Builder$BuilderWithKey$BuilderWithValue\n*L\n370#1:428\n370#1:429\n370#1:430,4\n382#1:434,2\n382#1:436,4\n*E\n"])
         public class BuilderWithValue<V> internal constructor(valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>,
            keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>
         ) {
            private final val valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<Any, *>
            private final val keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<String, *>
            private final var defaults: Map<String, Any>

            init {
               this.valueHandler = valueHandler
               this.keyHandler = keyHandler
               this.defaults = MapsKt.emptyMap()
            }

            public fun defaults(defaults: Map<String, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               this.defaults = defaults
               return this
            }

            public fun defaults(vararg defaults: Pair<String, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               this.defaults = MapsKt.mapOf(Arrays.copyOf(defaults, defaults.length))
               return this
            }

            public fun default(default: Pair<String, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               this.defaults = MapsKt.mapOf(var1)
               return this
            }

            public fun default(key: String, value: Any): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               this.defaults = MapsKt.mapOf(TuplesKt.to(key, value))
               return this
            }

            public fun defaultIds(defaults: Map<Identifier, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               val `destination$iv$iv`: java.util.Map = LinkedHashMap(MapsKt.mapCapacity(defaults.size()))
               val `$this$associateByTo$iv$iv$iv`: java.lang.Iterable = defaults.entrySet()
               val `destination$iv$iv$iv`: java.util.Map = `destination$iv$iv`

               for (`element$iv$iv$iv` in `$this$associateByTo$iv$iv$iv`) {
                  val var10000: java.lang.String = ((`element$iv$iv$iv` as Entry).getKey() as Identifier).toString()
                  `destination$iv$iv$iv`.put(var10000, (`element$iv$iv$iv` as Entry).getValue())
               }

               this.defaults = `destination$iv$iv$iv`
               return this
            }

            public fun defaultIds(vararg defaults: Pair<Identifier, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               val `destination$iv$iv`: java.util.Map = LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(defaults.length), 16))

               for (`element$iv$iv` in defaults) {
                  val var15: Pair = Pair((`element$iv$iv`.getFirst() as Identifier).toString(), `element$iv$iv`.getSecond())
                  `destination$iv$iv`.put(var15.getFirst(), var15.getSecond())
               }

               this.defaults = `destination$iv$iv`
               return this
            }

            public fun defaultId(default: Pair<Identifier, Any>): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               this.defaults = MapsKt.mapOf(Pair((var1.getFirst() as Identifier).toString(), var1.getSecond()))
               return this
            }

            public fun defaultId(key: Identifier, value: Any): me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap.Builder.BuilderWithKey.BuilderWithValue<
                  Any
               > {
               this.defaults = MapsKt.mapOf(TuplesKt.to(key.toString(), value))
               return this
            }

            public fun build(): ValidatedStringMap<Any> {
               return ValidatedStringMap<>(this.defaults, this.keyHandler, this.valueHandler)
            }
         }
      }
   }

   internal companion object {
      internal fun <V> tryMake(
         map: Map<String, V>,
         keyHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>,
         valueHandler: me.fzzyhmstrs.fzzy_config.entry.Entry<*, *>
      ): ValidatedStringMap<V>? {
         try {
            return ValidatedStringMap<>(map, keyHandler, valueHandler)
         } catch (var6: java.lang.Throwable) {
            return null
         }
      }
   }
}
