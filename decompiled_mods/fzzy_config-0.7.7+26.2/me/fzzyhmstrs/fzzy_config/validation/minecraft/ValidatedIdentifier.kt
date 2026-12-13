package me.fzzyhmstrs.fzzy_config.validation.minecraft

import com.google.common.base.Suppliers
import com.mojang.brigadier.suggestion.Suggestions
import java.util.ArrayList
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicInteger
import java.util.function.BiFunction
import java.util.function.BiPredicate
import java.util.function.Consumer
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.optionals.OptionalsKt
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.networking.DynamicIdsS2CCustomPayload
import me.fzzyhmstrs.fzzy_config.screen.PopupController
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowListener
import me.fzzyhmstrs.fzzy_config.screen.SuggestionWindowProvider
import me.fzzyhmstrs.fzzy_config.screen.internal.SuggestionWindow
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.OnClickTextFieldWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.util.AllowableIdentifiers
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.HolderLookup.RegistryLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import net.minecraft.resources.Identifier
import net.minecraft.resources.RegistryDataLoader
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.RegistryDataLoader.RegistryData
import net.minecraft.tags.TagKey
import net.minecraft.util.ARGB
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import org.jetbrains.annotations.ApiStatus.Internal

public open class ValidatedIdentifier @JvmOverloads  public constructor(defaultValue: Identifier,
      allowableIds: AllowableIdentifiers,
      validator: EntryValidator<Identifier> = allowableIds as EntryValidator
   ) : ValidatedField(defaultValue, null, 2),
   Updatable,
   Translatable,
   java.lang.Comparable<Identifier>,
   EntryOpener {
   public final val allowableIds: AllowableIdentifiers
   private final val validator: EntryValidator<Identifier>

   init {
      this.allowableIds = allowableIds
      this.validator = validator
   }

   public constructor(defaultValue: Identifier) : this(defaultValue, AllowableIdentifiers.Companion.ANY, null, 4, null)
   public constructor(defaultValue: String) : this(Fzzy_configKt.simpleId(defaultValue), AllowableIdentifiers.Companion.ANY, null, 4, null)
   public constructor(defaultNamespace: String, defaultPath: String) : this(
         Fzzy_configKt.nsId(defaultNamespace, defaultPath), AllowableIdentifiers.Companion.ANY, null, 4, null
      )
   public constructor() : this(Fzzy_configKt.simpleId("c:/c"), AllowableIdentifiers.Companion.ANY, null, 4, null)
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Identifier> {
      var string: ValidationResult
      try {
         val var6: java.lang.String = toml.toString()
         val var10000: Identifier = Identifier.tryParse(var6)
         if (var10000 == null) {
            return ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               this.getStoredValue(),
               ValidationResult.Errors.INSTANCE.INVALID,
               "Unparseable identifier for [$fieldName]: $var6.",
               null,
               8,
               null
            )
         }

         string = ValidationResult.Companion.success(var10000)
      } catch (var5: java.lang.Throwable) {
         string = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing identifier [$fieldName]", var5)
         }

      return string
   }

   @Internal
   public open fun serialize(input: Identifier): ValidationResult<TomlElement> {
      val var10000: ValidationResult.Companion = ValidationResult.Companion
      val var10001: java.lang.String = input.toString()
      return var10000.success(TomlElementKt.TomlLiteral(var10001))
   }

   @Internal
   public open fun correctEntry(input: Identifier, type: ValidationType): ValidationResult<Identifier> {
      val result: ValidationResult = this.validator.validateEntry(input, type)
      return if (result.isError())
         ValidationResult.Companion.error$default(
            ValidationResult.Companion,
            this.getStoredValue(),
            ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS,
            "Invalid identifier [$input] found, using current value [${this.getStoredValue()}]",
            null,
            8,
            null
         )
         else
         result
      }

   @Internal
   public open fun validateEntry(input: Identifier, type: ValidationType): ValidationResult<Identifier> {
      return this.validator.validateEntry(input, type)
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         this.trySet(Identifier.tryParse(input))
      }
   }

   public open fun instanceEntry(): ValidatedIdentifier {
      return ValidatedField.copyProvidersTo(this as ValidatedField<Identifier>, ValidatedIdentifier(this.copyStoredValue(), this.allowableIds, this.validator))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is Identifier && this.validateEntry(input as Identifier, EntryValidator.ValidationType.STRONG).isValid()
   }

   public open fun copyValue(input: Identifier): Identifier {
      val var10000: java.lang.String = input.toString()
      return Fzzy_configKt.simpleId(var10000)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Identifier>): AbstractWidget {
      return OnClickTextFieldWidget({ 
         `this$0`.get().toString()
      }, { b: OnClickTextFieldWidget, isKb: Boolean, key: Int, code: Int, mods: Int ->
         `this$0`.openIdentifierPopup(isKb, key, code, mods, `$choicePredicate`, { var1: Int, var2: Int ->
            `$b`.getX() - 8
         }, { var1: Int, h: Int ->
            `$b`.getY() + 28 + 24 - h
         })
      }) as AbstractWidget
   }

   @Internal
   public override fun open(args: List<String>) {
      openIdentifierPopup$default(this, false, 0, 0, 0, null, null, null, 112, null)
   }

   @Internal
   private fun openIdentifierPopup(
      isKb: Boolean,
      key: Int,
      code: Int,
      mods: Int,
      choicePredicate: ChoiceValidator<Identifier> = ChoiceValidator.Companion.any(),
      xPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center(),
      yPosition: BiFunction<Int, Int, Int> = PopupWidget.Builder.Positioners.center()
   ) {
      val textField: ValidatedIdentifier.PopupIdentifierTextFieldWidget = ValidatedIdentifier.PopupIdentifierTextFieldWidget(170, 20, choicePredicate, this)
      val popup: PopupWidget = PopupWidget.Builder.addDoneWidget$default(
            PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
               .add("text_field", textField as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT, LayoutWidget.Position.Impl.BELOW),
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
      if (isKb) {
         textField.keyPressed(KeyEvent(key, code, mods))
      }
   }

   public fun getPath(): String {
      val var10000: java.lang.String = this.getStoredValue().getPath()
      return var10000
   }

   public fun getNamespace(): String {
      val var10000: java.lang.String = this.getStoredValue().getNamespace()
      return var10000
   }

   public fun withPath(path: String): Identifier {
      val var10000: Identifier = this.getStoredValue().withPath(path)
      return var10000
   }

   public fun withPath(pathFunction: UnaryOperator<String>): Identifier {
      val var10000: Identifier = this.getStoredValue().withPath(pathFunction)
      return var10000
   }

   public fun withPrefixedPath(prefix: String): Identifier {
      val var10000: Identifier = this.getStoredValue().withPrefix(prefix)
      return var10000
   }

   public fun withSuffixedPath(suffix: String): Identifier {
      val var10000: Identifier = this.getStoredValue().withSuffix(suffix)
      return var10000
   }

   public override operator fun equals(other: Any?): Boolean {
      return this.getStoredValue() == other
   }

   public override fun hashCode(): Int {
      return this.getStoredValue().hashCode()
   }

   public open operator fun compareTo(other: Identifier): Int {
      return this.getStoredValue().compareTo(other)
   }

   public fun toUnderscoreSeparatedString(): String {
      val var10000: java.lang.String = this.getStoredValue().toDebugFileName()
      return var10000
   }

   public fun toTranslationKey(): String {
      val var10000: java.lang.String = this.getStoredValue().toLanguageKey()
      return var10000
   }

   public fun toShortTranslationKey(): String {
      val var10000: java.lang.String = this.getStoredValue().toShortLanguageKey()
      return var10000
   }

   public fun toTranslationKey(prefix: String): String {
      val var10000: java.lang.String = this.getStoredValue().toLanguageKey(prefix)
      return var10000
   }

   public fun toTranslationKey(prefix: String, suffix: String): String? {
      return this.getStoredValue().toLanguageKey(prefix, suffix)
   }

   public override fun toString(): String {
      val var10000: java.lang.String = this.getStoredValue().toString()
      return var10000
   }

   @JvmOverloads
   open fun ValidatedIdentifier(defaultValue: Identifier, allowableIds: AllowableIdentifiers) {
      this(defaultValue, allowableIds, null, 4, null)
   }

   @SourceDebugExtension(["SMAP\nValidatedIdentifier.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedIdentifier.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedIdentifier$Companion\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,1263:1\n1642#2,10:1264\n1915#2:1274\n1916#2:1277\n1652#2:1278\n1642#2,10:1279\n1915#2:1289\n1916#2:1291\n1652#2:1292\n1642#2,10:1293\n1915#2:1303\n1916#2:1305\n1652#2:1306\n1642#2,10:1307\n1915#2:1317\n1916#2:1319\n1652#2:1320\n1807#2,3:1321\n1807#2,3:1324\n1807#2,3:1327\n1807#2,3:1330\n1807#2,3:1333\n1807#2,3:1336\n1807#2,3:1339\n1642#2,10:1342\n1915#2:1352\n1916#2:1354\n1652#2:1355\n1642#2,10:1356\n1915#2:1366\n1916#2:1368\n1652#2:1369\n777#2:1370\n873#2,2:1371\n777#2:1373\n873#2,2:1374\n777#2:1376\n873#2,2:1377\n777#2:1379\n873#2,2:1380\n1#3:1275\n1#3:1276\n1#3:1290\n1#3:1304\n1#3:1318\n1#3:1353\n1#3:1367\n*S KotlinDebug\n*F\n+ 1 ValidatedIdentifier.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedIdentifier$Companion\n*L\n331#1:1264,10\n331#1:1274\n331#1:1277\n331#1:1278\n335#1:1279,10\n335#1:1289\n335#1:1291\n335#1:1292\n343#1:1293,10\n343#1:1303\n343#1:1305\n343#1:1306\n348#1:1307,10\n348#1:1317\n348#1:1319\n348#1:1320\n605#1:1321,3\n640#1:1324,3\n682#1:1327,3\n743#1:1330,3\n788#1:1333,3\n832#1:1336,3\n877#1:1339,3\n416#1:1342,10\n416#1:1352\n416#1:1354\n416#1:1355\n440#1:1356,10\n440#1:1366\n440#1:1368\n440#1:1369\n479#1:1370\n479#1:1371,2\n503#1:1373\n503#1:1374,2\n548#1:1376\n548#1:1377,2\n574#1:1379\n574#1:1380,2\n331#1:1276\n335#1:1290\n343#1:1304\n348#1:1318\n416#1:1353\n440#1:1367\n*E\n"])
   public companion object {
      private final val keyFilterOffsets: MutableMap<ResourceKey<out Registry<*>>, AtomicInteger>
      private final val dynamicRegistrySyncsNeeded: MutableSet<ResourceKey<out Registry<*>>>
      private final val filteredDynamicRegistrySyncsNeeded: MutableSet<Triple<ResourceKey<out Registry<*>>, Identifier, Predicate<Holder<*>>>>
      private final val dynamicIds: MutableMap<Identifier, List<Identifier>>

      @JvmStatic
      public final val DEFAULT_WEAK: EntryValidator<Identifier>

      private fun getOffset(key: ResourceKey<out Registry<*>>): Int {
         return ValidatedIdentifier.keyFilterOffsets.computeIfAbsent(key, { p0: Any ->
            `$tmp0`(p0) as AtomicInteger
         }).getAndIncrement()
      }

      internal fun createSyncs(manager: net.minecraft.core.HolderLookup.Provider): List<DynamicIdsS2CCustomPayload> {
         val `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = ValidatedIdentifier.dynamicRegistrySyncsNeeded
         var `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
            val regKey: ResourceKey = `element$iv$iv$iv` as ResourceKey
            var var10000: RegistryLookup = OptionalsKt.getOrNull(
               PortingUtils.INSTANCE.anyOptional(manager, `element$iv$iv$iv` as ResourceKey<? extends Registry<?>>)
            ) as RegistryLookup
            if (var10000 != null) {
               val var52: Identifier = regKey.identifier()
               val filter: java.util.List = var10000.listElementIds().map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).toList()
               ValidatedIdentifier.dynamicIds.put(regKey.identifier(), filter)
               var10000 = DynamicIdsS2CCustomPayload(var52, filter)
            } else {
               var10000 = null
            }

            if (var10000 != null) {
               `destination$iv$iv`.add(var10000)
            }
         }

         var var54: Any = `destination$iv$iv` as java.util.List
         val `$this$forEach$iv$iv$ivx`: java.lang.Iterable = ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded
         `destination$iv$iv` = ArrayList()

         for (var40 in `$this$forEach$iv$iv$ivx`) {
            val var43: Triple = var40 as Triple
            val var45: ResourceKey = (var40 as Triple).component1() as ResourceKey
            val var46: Identifier = (var40 as Triple).component2() as Identifier
            val var47: Predicate = var43.component3() as Predicate
            val var55: RegistryLookup = OptionalsKt.getOrNull(PortingUtils.INSTANCE.anyOptional(manager, var45)) as RegistryLookup
            if (var55 != null) {
               val var20: java.util.List = var55.listElements().filter(var47).map({ p0: Any ->
                  `$tmp0`(p0) as ResourceKey
               }).map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).toList()
               ValidatedIdentifier.dynamicIds.put(var45.identifier(), var20)
               var54 = DynamicIdsS2CCustomPayload(var46, var20)
            } else {
               var54 = null
            }

            if (var54 != null) {
               `destination$iv$iv`.add(var54)
            }
         }

         return CollectionsKt.plus((java.util.Collection)var54, `destination$iv$iv` as java.util.List)
      }

      internal fun createSpSyncs(manager: net.minecraft.core.HolderLookup.Provider) {
         var `$this$mapNotNullTo$iv$iv`: java.lang.Iterable = ValidatedIdentifier.dynamicRegistrySyncsNeeded
         var `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv$iv` in `$this$mapNotNullTo$iv$iv`) {
            val regKey: ResourceKey = `element$iv$iv$iv` as ResourceKey
            var var10000: RegistryLookup = OptionalsKt.getOrNull(
               PortingUtils.INSTANCE.anyOptional(manager, `element$iv$iv$iv` as ResourceKey<? extends Registry<?>>)
            ) as RegistryLookup
            if (var10000 != null) {
               val filter: java.util.List = var10000.listElementIds().map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).toList()
               ValidatedIdentifier.dynamicIds.put(regKey.identifier(), filter)
               var10000 = filter
            } else {
               var10000 = null
            }

            if (var10000 != null) {
               `destination$iv$iv`.add(var10000)
            }
         }

         `$this$mapNotNullTo$iv$iv` = ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded
         `destination$iv$iv` = ArrayList()

         for (var33 in `$this$mapNotNullTo$iv$iv`) {
            val var36: Triple = var33 as Triple
            val var38: ResourceKey = (var33 as Triple).component1() as ResourceKey
            val var39: Identifier = (var33 as Triple).component2() as Identifier
            val var40: Predicate = var36.component3() as Predicate
            var var46: RegistryLookup = OptionalsKt.getOrNull(PortingUtils.INSTANCE.anyOptional(manager, var38)) as RegistryLookup
            if (var46 != null) {
               val var43: java.util.List = var46.listElements().filter(var40).map({ p0: Any ->
                  `$tmp0`(p0) as ResourceKey
               }).map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).toList()
               ValidatedIdentifier.dynamicIds.put(var39, var43)
               var46 = var43
            } else {
               var46 = null
            }

            if (var46 != null) {
               `destination$iv$iv`.add(var46)
            }
         }
      }

      internal fun receiveSync(payload: DynamicIdsS2CCustomPayload) {
         ValidatedIdentifier.dynamicIds.put(payload.key, payload.ids)
      }

      public fun default(allowableIds: AllowableIdentifiers): EntryValidator<Identifier> {
         return EntryValidator.Builder<Identifier>()
            .weak(this.DEFAULT_WEAK)
            .strong(
               { i: Identifier, var2: EntryValidator.ValidationType ->
                  ValidationResult.Companion
                     .predicated(i, `$allowableIds`.test(i), ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Identifier invalid or not allowed")
                     })
                  }
            )
            .buildValidator()
         }

      public fun strong(allowableIds: AllowableIdentifiers): EntryValidator<Identifier> {
         return EntryValidator.Builder<Identifier>()
            .weak(
               { i: Identifier, var2: EntryValidator.ValidationType ->
                  ValidationResult.Companion
                     .predicated(i, `$allowableIds`.test(i), ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Identifier invalid or not allowed")
                     })
                  }
            )
            .strong(
               { i: Identifier, var2: EntryValidator.ValidationType ->
                  ValidationResult.Companion
                     .predicated(i, `$allowableIds`.test(i), ValidationResult.Errors.INSTANCE.OUT_OF_BOUNDS, { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Identifier invalid or not allowed")
                     })
                  }
            )
            .buildValidator()
         }

      public fun <T : Any> ofTag(defaultValue: Identifier, tag: TagKey<T>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val maybeRegistry: Optional = var10000.optional(var10001, PortingUtils.INSTANCE.regRefId(tag))
         if (maybeRegistry.isEmpty()) {
            return ValidatedIdentifier(defaultValue, AllowableIdentifiers({ it: Identifier ->
               false
            }, { 
               CollectionsKt.emptyList()
            }, false, 4, null), null, 4, null)
         } else {
            val var6: Any = maybeRegistry.get()
            val var7: Registry = var6 as? Registry
            if ((var6 as? Registry) == null) {
               return ValidatedIdentifier(defaultValue, AllowableIdentifiers({ it: Identifier ->
                  false
               }, { 
                  CollectionsKt.emptyList()
               }, false, 4, null), null, 4, null)
            } else {
               val supplier: Supplier = { 
                  val var10000: java.lang.Iterable = `$registry`.getTagOrEmpty(`$tag`)
                  val `destination$iv$iv`: java.util.Collection = ArrayList()

                  for (`element$iv$iv$iv` in var10000) {
                     val var17: Any = `$registry`.getKey((`element$iv$iv$iv` as Holder).value())
                     if (var17 != null) {
                        `destination$iv$iv`.add(var17)
                     }
                  }

                  `destination$iv$iv` as java.util.List
               }
               return ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
                  (`$supplier`.get() as java.util.List).contains(id)
               }, supplier, false), null, 4, null)
            }
         }
      }

      @Deprecated(message = "Only use for validation in a list or map")
      public fun <T : Any> ofTag(tag: TagKey<T>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val maybeRegistry: Optional = var10000.optional(var10001, PortingUtils.INSTANCE.regRefId(tag))
         if (maybeRegistry.isEmpty()) {
            return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ it: Identifier ->
               false
            }, { 
               CollectionsKt.emptyList()
            }, false, 4, null), null, 4, null)
         } else {
            val var5: Any = maybeRegistry.get()
            val var6: Registry = var5 as? Registry
            if ((var5 as? Registry) == null) {
               return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ it: Identifier ->
                  false
               }, { 
                  CollectionsKt.emptyList()
               }, false, 4, null), null, 4, null)
            } else {
               val supplier: Supplier = { 
                  val var10000: java.lang.Iterable = `$registry`.getTagOrEmpty(`$tag`)
                  val `destination$iv$iv`: java.util.Collection = ArrayList()

                  for (`element$iv$iv$iv` in var10000) {
                     val var17: Any = `$registry`.getKey((`element$iv$iv$iv` as Holder).value())
                     if (var17 != null) {
                        `destination$iv$iv`.add(var17)
                     }
                  }

                  `destination$iv$iv` as java.util.List
               }
               return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ id: Identifier ->
                  (`$supplier`.get() as java.util.List).contains(id)
               }, supplier, false), null, 4, null)
            }
         }
      }

      public fun <T : Any> ofRegistry(defaultValue: Identifier, registry: Registry<T>): ValidatedIdentifier {
         return ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
            `$registry`.containsKey(id)
         }, { 
            val var10000: java.util.Set = `$registry`.keySet()
            CollectionsKt.toList(var10000)
         }, true), null, 4, null)
      }

      public fun <T : Any> ofRegistry(defaultValue: Identifier, registry: Registry<T>, predicate: Predicate<Holder<T>>): ValidatedIdentifier {
         return ValidatedIdentifier(defaultValue, AllowableIdentifiers(lambda_2@{ id: Identifier ->
            if (`$registry`.containsKey(id)) {
               val var3: Optional = `$registry`.get(id)
               val var7: Boolean = var3.isPresent()
               val var10001: Optional = if (var7) var3 else null
               if ((if (var7) var3 else null) == null) {
                  return@lambda_2 false
               }

               if (`$predicate`.test(var10001.get())) {
                  return@lambda_2 true
               }
            }

            return@lambda_2 false
         }, { 
            val var10000: java.util.Set = `$registry`.keySet()
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var10000
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
               val var11: Optional = `$registry`.get(`element$iv$iv` as Identifier)
               val var10001: Optional = if (java.lang.Boolean.valueOf(var11.isPresent())) var11 else null
               if (var10001 != null && `$predicate`.test(var10001.get())) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            `destination$iv$iv` as java.util.List
         }, true), null, 4, null)
      }

      public fun <T : Any> ofRegistry(defaultValue: Identifier, registry: Registry<T>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedIdentifier {
         return ValidatedIdentifier(defaultValue, AllowableIdentifiers(lambda_4@{ id: Identifier ->
            if (`$registry`.containsKey(id)) {
               val var3: Optional = `$registry`.get(id)
               val var8: Boolean = var3.isPresent()
               val var10002: Optional = if (var8) var3 else null
               if ((if (var8) var3 else null) == null) {
                  return@lambda_4 false
               }

               if (`$predicate`.test(id, var10002.get())) {
                  return@lambda_4 true
               }
            }

            return@lambda_4 false
         }, { 
            val var10000: java.util.Set = `$registry`.keySet()
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var10000
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
               val id: Identifier = `element$iv$iv` as Identifier
               val var11: Optional = `$registry`.get(`element$iv$iv` as Identifier)
               val var16: Boolean = var11.isPresent()
               if ((if (var16) var11 else null) != null && `$predicate`.test(id, (if (var16) var11 else null).get())) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            `destination$iv$iv` as java.util.List
         }, true), null, 4, null)
      }

      @Deprecated(message = "Only use for validation in a list or map")
      public fun <T : Any> ofRegistry(registry: Registry<T>): ValidatedIdentifier {
         return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ id: Identifier ->
            `$registry`.containsKey(id)
         }, { 
            val var10000: java.util.Set = `$registry`.keySet()
            CollectionsKt.toList(var10000)
         }, true), null, 4, null)
      }

      @Deprecated(message = "Only use for validation in a list or map")
      public fun <T : Any> ofRegistry(registry: Registry<T>, predicate: Predicate<Holder<T>>): ValidatedIdentifier {
         return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers(lambda_8@{ id: Identifier ->
            if (`$registry`.containsKey(id)) {
               val var3: Optional = `$registry`.get(id)
               val var7: Boolean = var3.isPresent()
               val var10001: Optional = if (var7) var3 else null
               if ((if (var7) var3 else null) == null) {
                  return@lambda_8 false
               }

               if (`$predicate`.test(var10001.get())) {
                  return@lambda_8 true
               }
            }

            return@lambda_8 false
         }, { 
            val var10000: java.util.Set = `$registry`.keySet()
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var10000
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
               val var11: Optional = `$registry`.get(`element$iv$iv` as Identifier)
               val var10001: Optional = if (java.lang.Boolean.valueOf(var11.isPresent())) var11 else null
               if (var10001 != null && `$predicate`.test(var10001.get())) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            `destination$iv$iv` as java.util.List
         }, true), null, 4, null)
      }

      @Deprecated(message = "Only use for validation in a list or map")
      public fun <T : Any> ofRegistry(registry: Registry<T>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedIdentifier {
         return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers(lambda_10@{ id: Identifier ->
            if (`$registry`.containsKey(id)) {
               val var3: Optional = `$registry`.get(id)
               val var8: Boolean = var3.isPresent()
               val var10002: Optional = if (var8) var3 else null
               if ((if (var8) var3 else null) == null) {
                  return@lambda_10 false
               }

               if (`$predicate`.test(id, var10002.get())) {
                  return@lambda_10 true
               }
            }

            return@lambda_10 false
         }, { 
            val var10000: java.util.Set = `$registry`.keySet()
            val `$this$filterTo$iv$iv`: java.lang.Iterable = var10000
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterTo$iv$iv`) {
               val id: Identifier = `element$iv$iv` as Identifier
               val var11: Optional = `$registry`.get(`element$iv$iv` as Identifier)
               val var16: Boolean = var11.isPresent()
               if ((if (var16) var11 else null) != null && `$predicate`.test(id, (if (var16) var11 else null).get())) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            `destination$iv$iv` as java.util.List
         }, true), null, 4, null)
      }

      @Deprecated(message = "Only use for validation in a list or map")
      public fun <T : Any> ofRegistryKey(defaultValue: Identifier, key: ResourceKey<out Registry<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var16: Any = maybeRegistry.get()
            val var22: Registry = var16 as? Registry
            if ((var16 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(defaultValue, var22)
            }
         } else {
            val var19: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val predicate3: java.lang.Iterable = var19
            var var20: Boolean
            if (var19 is java.util.Collection && (var19 as java.util.Collection).isEmpty()) {
               var20 = false
            } else {
               val predicate2: java.util.Iterator = predicate3.iterator()

               while (true) {
                  if (!predicate2.hasNext()) {
                     var20 = false
                     break
                  }

                  if ((predicate2.next() as RegistryData).key() == key) {
                     var20 = true
                     break
                  }
               }
            }

            if (var20) {
               val var10: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var10.isPresent()) {
                  val var17: Any = var10.get()
                  val var21: RegistryLookup = var17 as? RegistryLookup
                  if ((var17 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
                     `$registry2`.listElementIds().anyMatch({ p0: Any ->
                        `$tmp0`(p0)
                     })
                  }, { 
                     `$registry2`.listElementIds().map({ p0: Any ->
                        `$tmp0`(p0) as Identifier
                     }).toList()
                  }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
               }
            }

            ValidatedIdentifier.dynamicRegistrySyncsNeeded.add(key)
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$key`.identifier())
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$key`.identifier())
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      public fun <T : Any> ofRegistryKey(defaultValue: Identifier, key: ResourceKey<out Registry<T>>, predicate: Predicate<Holder<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var18: Any = maybeRegistry.get()
            val var25: Registry = var18 as? Registry
            if ((var18 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(defaultValue, var25, predicate)
            }
         } else {
            val var21: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val predicateId: java.lang.Iterable = var21
            var var22: Boolean
            if (var21 is java.util.Collection && (var21 as java.util.Collection).isEmpty()) {
               var22 = false
            } else {
               val supplier3: java.util.Iterator = predicateId.iterator()

               while (true) {
                  if (!supplier3.hasNext()) {
                     var22 = false
                     break
                  }

                  if ((supplier3.next() as RegistryData).key() == key) {
                     var22 = true
                     break
                  }
               }
            }

            if (var22) {
               val var11: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var11.isPresent()) {
                  val var19: Any = var11.get()
                  val var24: RegistryLookup = var19 as? RegistryLookup
                  if ((var19 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers(lambda_6@{ id: Identifier ->
                     if (`$registry2`.listElementIds().anyMatch({ p0: Any ->
                        `$tmp0`(p0)
                     })) {
                        val var4: Optional = `$registry2`.get(ResourceKey.create(`$key`, id))
                        val var8: Boolean = var4.isPresent()
                        val var10001: Optional = if (var8) var4 else null
                        if ((if (var8) var4 else null) == null) {
                           return@lambda_6 false
                        }

                        if (`$predicate`.test(var10001.get())) {
                           return@lambda_6 true
                        }
                     }

                     return@lambda_6 false
                  }, { 
                     `$registry2`.listElementIds().filter({ p0: Any ->
                        `$tmp0`(p0)
                     }).map({ p0: Any ->
                        `$tmp0`(p0) as Identifier
                     }).toList()
                  }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
               }
            }

            FC.INSTANCE.LOGGER.warn("Method ofRegistryKey with Predicate is deprecated for registry $key; use ofDynamicKey instead")
            val var23: Identifier = key.identifier().withSuffix(java.lang.String.valueOf(this.getOffset(key)))
            ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded.add(Triple(key, var23, predicate))
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$predicateId`)
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$predicateId`)
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      public fun <T : Any> ofRegistryKey(defaultValue: Identifier, key: ResourceKey<out Registry<T>>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var18: Any = maybeRegistry.get()
            val var26: Registry = var18 as? Registry
            if ((var18 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(defaultValue, var26, predicate)
            }
         } else {
            val var21: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val predicateId: java.lang.Iterable = var21
            var var22: Boolean
            if (var21 is java.util.Collection && (var21 as java.util.Collection).isEmpty()) {
               var22 = false
            } else {
               val supplier3: java.util.Iterator = predicateId.iterator()

               while (true) {
                  if (!supplier3.hasNext()) {
                     var22 = false
                     break
                  }

                  if ((supplier3.next() as RegistryData).key() == key) {
                     var22 = true
                     break
                  }
               }
            }

            if (var22) {
               val var11: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var11.isPresent()) {
                  val var19: Any = var11.get()
                  val var25: RegistryLookup = var19 as? RegistryLookup
                  if ((var19 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers(lambda_11@{ id: Identifier ->
                     if (`$registry2`.listElementIds().anyMatch({ p0: Any ->
                        `$tmp0`(p0)
                     })) {
                        val var4: Optional = `$registry2`.get(ResourceKey.create(`$key`, id))
                        val var9: Boolean = var4.isPresent()
                        val var10002: Optional = if (var9) var4 else null
                        if ((if (var9) var4 else null) == null) {
                           return@lambda_11 false
                        }

                        if (`$predicate`.test(id, var10002.get())) {
                           return@lambda_11 true
                        }
                     }

                     return@lambda_11 false
                  }, { 
                     `$registry2`.listElementIds().map({ p0: Any ->
                        `$tmp0`(p0) as Identifier
                     }).toList()
                  }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
               }
            }

            FC.INSTANCE.LOGGER.warn("Method ofRegistryKey with BiPredicate is deprecated for registry $key; use ofDynamicKey instead")
            val var23: Identifier = key.identifier().withSuffix(java.lang.String.valueOf(this.getOffset(key)))
            val var24: java.util.Set = ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded
            val var10005: Predicate = { re: Holder ->
               `$predicate`.test(re.unwrapKey().map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).orElse(Fzzy_configKt.simpleId("minecraft:air")), re)
            }
            var24.add(Triple(key, var23, var10005))
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$predicateId`)
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$predicateId`)
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      @Deprecated(message = "Only use for validation in a list or map")
      public fun <T : Any> ofRegistryKey(key: ResourceKey<out Registry<T>>): ValidatedIdentifier {
         return this.ofRegistryKey(Fzzy_configKt.simpleId("minecraft:air"), key)
      }

      public fun <T : Any> ofRegistryKey(key: ResourceKey<out Registry<T>>, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var17: Any = maybeRegistry.get()
            val var25: Registry = var17 as? Registry
            if ((var17 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(var25, predicate)
            }
         } else {
            val var20: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val predicateId: java.lang.Iterable = var20
            var var21: Boolean
            if (var20 is java.util.Collection && (var20 as java.util.Collection).isEmpty()) {
               var21 = false
            } else {
               val supplier3: java.util.Iterator = predicateId.iterator()

               while (true) {
                  if (!supplier3.hasNext()) {
                     var21 = false
                     break
                  }

                  if ((supplier3.next() as RegistryData).key() == key) {
                     var21 = true
                     break
                  }
               }
            }

            if (var21) {
               val var10: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var10.isPresent()) {
                  val var18: Any = var10.get()
                  val var24: RegistryLookup = var18 as? RegistryLookup
                  if ((var18 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion
                     .withFlag(ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers(lambda_17@{ id: Identifier ->
                        if (`$registry2`.listElementIds().anyMatch({ p0: Any ->
                           `$tmp0`(p0)
                        })) {
                           val var4: Optional = `$registry2`.get(ResourceKey.create(`$key`, id))
                           val var9: Boolean = var4.isPresent()
                           val var10002: Optional = if (var9) var4 else null
                           if ((if (var9) var4 else null) == null) {
                              return@lambda_17 false
                           }

                           if (`$predicate`.test(id, var10002.get())) {
                              return@lambda_17 true
                           }
                        }

                        return@lambda_17 false
                     }, { 
                        `$registry2`.listElementIds().map({ p0: Any ->
                           `$tmp0`(p0) as Identifier
                        }).toList()
                     }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
                  }
            }

            FC.INSTANCE.LOGGER.warn("Method ofRegistryKey is deprecated for registry $key; use ofDynamicKey instead")
            val var22: Identifier = key.identifier().withSuffix(java.lang.String.valueOf(this.getOffset(key)))
            val var23: java.util.Set = ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded
            val var10005: Predicate = { re: Holder ->
               `$predicate`.test(re.unwrapKey().map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).orElse(Fzzy_configKt.simpleId("minecraft:air")), re)
            }
            var23.add(Triple(key, var22, var10005))
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$predicateId`)
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$predicateId`)
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      public fun <T : Any> ofDynamicKey(defaultValue: Identifier, key: ResourceKey<out Registry<T>>, predicateId: String, predicate: Predicate<Holder<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var19: Any = maybeRegistry.get()
            val var26: Registry = var19 as? Registry
            if ((var19 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(defaultValue, var26, predicate)
            }
         } else {
            val var22: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val pId: java.lang.Iterable = var22
            var var23: Boolean
            if (var22 is java.util.Collection && (var22 as java.util.Collection).isEmpty()) {
               var23 = false
            } else {
               val supplier3: java.util.Iterator = pId.iterator()

               while (true) {
                  if (!supplier3.hasNext()) {
                     var23 = false
                     break
                  }

                  if ((supplier3.next() as RegistryData).key() == key) {
                     var23 = true
                     break
                  }
               }
            }

            if (var23) {
               val var12: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var12.isPresent()) {
                  val var20: Any = var12.get()
                  val var25: RegistryLookup = var20 as? RegistryLookup
                  if ((var20 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers(lambda_1@{ id: Identifier ->
                     if (`$registry2`.listElementIds().anyMatch({ p0: Any ->
                        `$tmp0`(p0)
                     })) {
                        val var4: Optional = `$registry2`.get(ResourceKey.create(`$key`, id))
                        val var8: Boolean = var4.isPresent()
                        val var10001: Optional = if (var8) var4 else null
                        if ((if (var8) var4 else null) == null) {
                           return@lambda_1 false
                        }

                        if (`$predicate`.test(var10001.get())) {
                           return@lambda_1 true
                        }
                     }

                     return@lambda_1 false
                  }, { 
                     `$registry2`.listElementIds().filter({ p0: Any ->
                        `$tmp0`(p0)
                     }).map({ p0: Any ->
                        `$tmp0`(p0) as Identifier
                     }).toList()
                  }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
               }
            }

            val var24: Identifier = key.identifier().withSuffix(predicateId)
            ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded.add(Triple(key, var24, predicate))
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$pId`)
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$pId`)
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      public fun <T : Any> ofDynamicKey(
         defaultValue: Identifier,
         key: ResourceKey<out Registry<T>>,
         predicateId: String,
         predicate: BiPredicate<Identifier, Holder<T>>
      ): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var19: Any = maybeRegistry.get()
            val var27: Registry = var19 as? Registry
            if ((var19 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(defaultValue, var27, predicate)
            }
         } else {
            val var22: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val pId: java.lang.Iterable = var22
            var var23: Boolean
            if (var22 is java.util.Collection && (var22 as java.util.Collection).isEmpty()) {
               var23 = false
            } else {
               val supplier3: java.util.Iterator = pId.iterator()

               while (true) {
                  if (!supplier3.hasNext()) {
                     var23 = false
                     break
                  }

                  if ((supplier3.next() as RegistryData).key() == key) {
                     var23 = true
                     break
                  }
               }
            }

            if (var23) {
               val var12: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var12.isPresent()) {
                  val var20: Any = var12.get()
                  val var26: RegistryLookup = var20 as? RegistryLookup
                  if ((var20 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers(lambda_6@{ id: Identifier ->
                     if (`$registry2`.listElementIds().anyMatch({ p0: Any ->
                        `$tmp0`(p0)
                     })) {
                        val var4: Optional = `$registry2`.get(ResourceKey.create(`$key`, id))
                        val var9: Boolean = var4.isPresent()
                        val var10002: Optional = if (var9) var4 else null
                        if ((if (var9) var4 else null) == null) {
                           return@lambda_6 false
                        }

                        if (`$predicate`.test(id, var10002.get())) {
                           return@lambda_6 true
                        }
                     }

                     return@lambda_6 false
                  }, { 
                     `$registry2`.listElementIds().map({ p0: Any ->
                        `$tmp0`(p0) as Identifier
                     }).toList()
                  }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
               }
            }

            val var24: Identifier = key.identifier().withSuffix(predicateId)
            val var25: java.util.Set = ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded
            val var10005: Predicate = { re: Holder ->
               `$predicate`.test(re.unwrapKey().map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).orElse(Fzzy_configKt.simpleId("minecraft:air")), re)
            }
            var25.add(Triple(key, var24, var10005))
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$pId`)
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$pId`)
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      public fun <T : Any> ofDynamicKey(key: ResourceKey<out Registry<T>>, predicateId: String, predicate: BiPredicate<Identifier, Holder<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var18: Any = maybeRegistry.get()
            val var26: Registry = var18 as? Registry
            if ((var18 as? Registry) == null) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               return this.ofRegistry(var26, predicate)
            }
         } else {
            val var21: java.util.List = RegistryDataLoader.SYNCHRONIZED_REGISTRIES
            val pId: java.lang.Iterable = var21
            var var22: Boolean
            if (var21 is java.util.Collection && (var21 as java.util.Collection).isEmpty()) {
               var22 = false
            } else {
               val supplier3: java.util.Iterator = pId.iterator()

               while (true) {
                  if (!supplier3.hasNext()) {
                     var22 = false
                     break
                  }

                  if ((supplier3.next() as RegistryData).key() == key) {
                     var22 = true
                     break
                  }
               }
            }

            if (var22) {
               val var11: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
               if (var11.isPresent()) {
                  val var19: Any = var11.get()
                  val var25: RegistryLookup = var19 as? RegistryLookup
                  if ((var19 as? RegistryLookup) == null) {
                     throw IllegalStateException("Couldn't find registry based on passed key")
                  }

                  return ValidatedField.Companion
                     .withFlag(ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers(lambda_12@{ id: Identifier ->
                        if (`$registry2`.listElementIds().anyMatch({ p0: Any ->
                           `$tmp0`(p0)
                        })) {
                           val var4: Optional = `$registry2`.get(ResourceKey.create(`$key`, id))
                           val var9: Boolean = var4.isPresent()
                           val var10002: Optional = if (var9) var4 else null
                           if ((if (var9) var4 else null) == null) {
                              return@lambda_12 false
                           }

                           if (`$predicate`.test(id, var10002.get())) {
                              return@lambda_12 true
                           }
                        }

                        return@lambda_12 false
                     }, { 
                        `$registry2`.listElementIds().map({ p0: Any ->
                           `$tmp0`(p0) as Identifier
                        }).toList()
                     }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
                  }
            }

            val var23: Identifier = key.identifier().withSuffix(predicateId)
            val var24: java.util.Set = ValidatedIdentifier.filteredDynamicRegistrySyncsNeeded
            val var10005: Predicate = { re: Holder ->
               `$predicate`.test(re.unwrapKey().map({ p0: Any ->
                  `$tmp0`(p0) as Identifier
               }).orElse(Fzzy_configKt.simpleId("minecraft:air")), re)
            }
            var24.add(Triple(key, var23, var10005))
            return ValidatedField.Companion.withFlag(ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ id: Identifier ->
               val var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$pId`)
               var10000 != null && var10000.contains(id)
            }, { 
               var var10000: java.util.List = ValidatedIdentifier.dynamicIds.get(`$pId`)
               if (var10000 == null) {
                  var10000 = CollectionsKt.emptyList()
               }

               var10000
            }, false), null, 4, null), EntryFlag.Flag.REQUIRES_WORLD)
         }
      }

      public fun <T : Any> ofRegistryTags(key: ResourceKey<out Registry<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var8: com.google.common.base.Supplier = Suppliers.memoize({ 
               val var10000: PortingUtils = PortingUtils.INSTANCE
               val var10001: Any = `$maybeRegistry`.get()
               var10000.tagIdList(var10001 as Registry)
            })
            return ValidatedIdentifier(Fzzy_configKt.simpleId("c:dummy"), AllowableIdentifiers({ id: Identifier ->
               (`$supplier`.get() as java.util.List).contains(id)
            }, var8 as Supplier<java.util.List<Identifier>>, false), null, 4, null)
         } else {
            val maybeRegistry2: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
            if (maybeRegistry2.isEmpty()) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               val supplier: Supplier = { 
                  val var10000: PortingUtils = PortingUtils.INSTANCE
                  val var10001: Any = `$maybeRegistry2`.get()
                  PortingUtils.tagIdList$default(var10000, var10001 as RegistryLookup, null, 1, null)
               }
               return ValidatedIdentifier(Fzzy_configKt.simpleId("c:dummy"), AllowableIdentifiers({ id: Identifier ->
                  (`$supplier`.get() as java.util.List).contains(id)
               }, supplier, false), null, 4, null)
            }
         }
      }

      public fun <T : Any> ofRegistryTags(key: ResourceKey<out Registry<T>>, predicate: Predicate<Identifier>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         val var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var9: com.google.common.base.Supplier = Suppliers.memoize({ 
               val var10000: PortingUtils = PortingUtils.INSTANCE
               val var10001: Any = `$maybeRegistry`.get()
               var10000.tagIdList(var10001 as Registry, `$predicate`)
            })
            return ValidatedIdentifier(Fzzy_configKt.simpleId("c:dummy"), AllowableIdentifiers({ id: Identifier ->
               (`$supplier`.get() as java.util.List).contains(id)
            }, var9 as Supplier<java.util.List<Identifier>>, false), null, 4, null)
         } else {
            val maybeRegistry2: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
            if (maybeRegistry2.isEmpty()) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               val supplier: Supplier = { 
                  val var10000: PortingUtils = PortingUtils.INSTANCE
                  val var10001: Any = `$maybeRegistry2`.get()
                  var10000.tagIdList(var10001 as RegistryLookup, `$predicate`)
               }
               return ValidatedIdentifier(Fzzy_configKt.simpleId("c:dummy"), AllowableIdentifiers({ id: Identifier ->
                  (`$supplier`.get() as java.util.List).contains(id)
               }, supplier, false), null, 4, null)
            }
         }
      }

      public fun <T : Any> ofRegistryTags(default: TagKey<T>, key: ResourceKey<out Registry<T>>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         var var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var9: com.google.common.base.Supplier = Suppliers.memoize({ 
               val var10000: PortingUtils = PortingUtils.INSTANCE
               val var10001: Any = `$maybeRegistry`.get()
               var10000.tagIdList(var10001 as Registry)
            })
            val var8: AllowableIdentifiers = AllowableIdentifiers({ id: Identifier ->
               (`$supplier`.get() as java.util.List).contains(id)
            }, var9 as Supplier<java.util.List<Identifier>>, false)
            var10002 = var1.location()
            return ValidatedIdentifier(var10002, var8, null, 4, null)
         } else {
            val maybeRegistry2: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
            if (maybeRegistry2.isEmpty()) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               val supplier: Supplier = { 
                  val var10000: PortingUtils = PortingUtils.INSTANCE
                  val var10001: Any = `$maybeRegistry2`.get()
                  PortingUtils.tagIdList$default(var10000, var10001 as RegistryLookup, null, 1, null)
               }
               val ids: AllowableIdentifiers = AllowableIdentifiers({ id: Identifier ->
                  (`$supplier`.get() as java.util.List).contains(id)
               }, supplier, false)
               var10002 = var1.location()
               return ValidatedIdentifier(var10002, ids, null, 4, null)
            }
         }
      }

      public fun <T : Any> ofRegistryTags(default: TagKey<T>, key: ResourceKey<out Registry<T>>, predicate: Predicate<Identifier>): ValidatedIdentifier {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: Registry = BuiltInRegistries.REGISTRY
         var var10002: Identifier = key.identifier()
         val maybeRegistry: Optional = var10000.optional(var10001, var10002)
         if (maybeRegistry.isPresent()) {
            val var10: com.google.common.base.Supplier = Suppliers.memoize({ 
               val var10000: PortingUtils = PortingUtils.INSTANCE
               val var10001: Any = `$maybeRegistry`.get()
               var10000.tagIdList(var10001 as Registry, `$predicate`)
            })
            val var9: AllowableIdentifiers = AllowableIdentifiers({ id: Identifier ->
               (`$supplier`.get() as java.util.List).contains(id)
            }, var10 as Supplier<java.util.List<Identifier>>, false)
            var10002 = var1.location()
            return ValidatedIdentifier(var10002, var9, null, 4, null)
         } else {
            val maybeRegistry2: Optional = PortingUtils.INSTANCE.optional(ConfigApiImpl.INSTANCE.getWrapperLookup$fzzy_config(), key)
            if (maybeRegistry2.isEmpty()) {
               throw IllegalStateException("Couldn't find registry based on passed key")
            } else {
               val supplier: Supplier = { 
                  val var10000: PortingUtils = PortingUtils.INSTANCE
                  val var10001: Any = `$maybeRegistry2`.get()
                  var10000.tagIdList(var10001 as RegistryLookup, `$predicate`)
               }
               val ids: AllowableIdentifiers = AllowableIdentifiers({ id: Identifier ->
                  (`$supplier`.get() as java.util.List).contains(id)
               }, supplier, false)
               var10002 = var1.location()
               return ValidatedIdentifier(var10002, ids, null, 4, null)
            }
         }
      }

      @Deprecated(message = "Make sure your list is available at Validation time! (Typically at ModInitializer call or earlier)")
      public fun ofList(defaultValue: Identifier, list: List<Identifier>): ValidatedIdentifier {
         val allowableIds: AllowableIdentifiers = AllowableIdentifiers({ id: Identifier ->
            `$list`.contains(id)
         }, this.supply(list), false, 4, null)
         return ValidatedIdentifier(defaultValue, allowableIds, this.strong(allowableIds))
      }

      @Deprecated(message = "Use only for validation of a list or map. Make sure your list is available at Validation time! (Typically at ModInitializer call or earlier)")
      public fun ofList(list: List<Identifier>): ValidatedIdentifier {
         val allowableIds: AllowableIdentifiers = AllowableIdentifiers({ id: Identifier ->
            `$list`.contains(id)
         }, this.supply(list), false, 4, null)
         return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), allowableIds, this.strong(allowableIds))
      }

      public fun ofSuppliedList(defaultValue: Identifier, listSupplier: Supplier<List<Identifier>>): ValidatedIdentifier {
         return ValidatedIdentifier(defaultValue, AllowableIdentifiers({ id: Identifier ->
            (`$listSupplier`.get() as java.util.List).contains(id)
         }, listSupplier, false, 4, null), null, 4, null)
      }

      public fun ofSuppliedList(listSupplier: Supplier<List<Identifier>>): ValidatedIdentifier {
         return ValidatedIdentifier(Fzzy_configKt.simpleId("minecraft:air"), AllowableIdentifiers({ id: Identifier ->
            (`$listSupplier`.get() as java.util.List).contains(id)
         }, listSupplier, false, 4, null), null, 4, null)
      }

      public fun <T> List<T>.supply(): Supplier<List<T>> {
         return { 
            `$this_supply`
         }
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedIdentifier.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedIdentifier.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedIdentifier$PopupIdentifierTextFieldWidget\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,1263:1\n31#2:1264\n31#2:1265\n*S KotlinDebug\n*F\n+ 1 ValidatedIdentifier.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedIdentifier$PopupIdentifierTextFieldWidget\n*L\n1205#1:1264\n1232#1:1265\n*E\n"])
   private class PopupIdentifierTextFieldWidget(width: Int, height: Int, choiceValidator: ChoiceValidator<Identifier>, validatedIdentifier: ValidatedIdentifier) : EditBox(
            Minecraft.getInstance().font, 0, 0, width, height, FcText.INSTANCE.EMPTY
         ),
      SuggestionWindowProvider {
      private final val choiceValidator: ChoiceValidator<Identifier>
      private final val validatedIdentifier: ValidatedIdentifier
      private final var cachedWrappedValue: Identifier
      private final var storedValue: Identifier
      private final var lastChangedTime: Long
      private final var isValid: Boolean
      private final var pendingSuggestions: CompletableFuture<Suggestions>?
      private final var lastSuggestionText: String
      private final var shownText: String
      private final var window: SuggestionWindow?
      private final var closeWindow: Boolean
      private final var needsUpdating: Boolean
      private final var suggestionWindowListener: SuggestionWindowListener?

      init {
         this.choiceValidator = choiceValidator
         this.validatedIdentifier = validatedIdentifier
         this.cachedWrappedValue = this.validatedIdentifier.get()
         this.storedValue = this.validatedIdentifier.get()
         this.isValid = true
         this.lastSuggestionText = ""
         this.shownText = ""
         this.setMaxLength(1000)
         this.setValue(this.validatedIdentifier.get().toString())
         this.setResponder({ s: java.lang.String ->
            `this$0`.isValid = `this$0`.isValidTest(s)
         })
      }

      public override fun addListener(listener: SuggestionWindowListener) {
         this.suggestionWindowListener = listener
      }

      private fun isValidTest(s: String): Boolean {
         if (!(s == this.lastSuggestionText)) {
            this.pendingSuggestions = this.validatedIdentifier.allowableIds.getSuggestions(s, this.getCursorPosition(), this.choiceValidator)
            this.lastSuggestionText = s
         }

         val id: Identifier = Identifier.tryParse(s)
         if (id != null && StringsKt.contains$default(s, ":", false, 2, null)) {
            val var10000: Boolean
            if (this.validatedIdentifier.validateEntry(id, EntryValidator.ValidationType.STRONG).isValid()) {
               val result: ValidationResult = this.choiceValidator.validateEntry(id, EntryValidator.ValidationType.STRONG)
               if (result.isValid()) {
                  this.storedValue = result.get() as Identifier
                  this.lastChangedTime = System.currentTimeMillis()
                  this.setTextColor(-1)
                  var10000 = true
               } else {
                  this.setTextColor(ARGB.opaque(TextColor.RED.getValue()))
                  var10000 = false
               }
            } else {
               this.setTextColor(ARGB.opaque(TextColor.RED.getValue()))
               var10000 = false
            }

            return var10000
         } else {
            val var10001: TextColor = TextColor.fromLegacyFormat(ChatFormatting.RED)
            this.setTextColor(ARGB.opaque(if (var10001 != null) var10001.getValue() else 16777215))
            return false
         }
      }

      public open fun getInnerWidth(): Int {
         return super.getInnerWidth() - 11
      }

      private fun isChanged(): Boolean {
         return !(this.storedValue == this.validatedIdentifier.get())
      }

      private fun ongoingChanges(): Boolean {
         return System.currentTimeMillis() - this.lastChangedTime <= 350L
      }

      public fun pushChanges() {
         if (this.isChanged() && !this.needsUpdating) {
            this.validatedIdentifier.accept(this.storedValue)
         }
      }

      public open fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         val testValue: Identifier = this.validatedIdentifier.get()
         if (!(this.cachedWrappedValue == testValue) || this.needsUpdating) {
            this.needsUpdating = false
            this.storedValue = testValue
            this.cachedWrappedValue = testValue
            this.setValue(this.storedValue.toString())
         }

         if (this.isChanged() && this.lastChangedTime != 0L && !this.ongoingChanges() && this.isValid) {
            this.validatedIdentifier.accept(this.storedValue)
         }

         super.extractWidgetRenderState(context, mouseX, mouseY, delta)
         if (this.isValid) {
            if (this.ongoingChanges()) {
               RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_ONGOING, this.getX() + this.width - 20, this.getY(), 20, 20)
            } else {
               RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_OK, this.getX() + this.width - 20, this.getY(), 20, 20)
            }
         } else {
            RenderUtil.INSTANCE.drawTex(context, TextureIds.INSTANCE.ENTRY_ERROR, this.getX() + this.width - 20, this.getY(), 20, 20)
         }

         if (this.pendingSuggestions != null && this.pendingSuggestions.isDone()) {
            val suggestions: Suggestions = if (this.pendingSuggestions != null) this.pendingSuggestions.get() else null
            if (suggestions != null && !suggestions.isEmpty() && !(this.shownText == this.lastSuggestionText)) {
               this.shownText = this.lastSuggestionText
               this.addSuggestionWindow(suggestions)
            }
         }

         if (this.window != null) {
            val var10000: Any = Minecraft.getInstance().gui.screen()
            if (var10000 != null) {
               var var9: PopupController = (PopupController)var10000
               if (var10000 !is PopupController) {
                  var9 = null
               }

               var9 = var9
               if (var9 != null) {
                  var9.suggestionWindow = this.window
               }
            }
         }
      }

      public open fun mouseClicked(click: MouseButtonEvent, doubled: Boolean): Boolean {
         val bl: Boolean = if (this.window != null)
            this.window.mouseClicked((int)click.x(), (int)click.y(), click.button())
            else
            super.mouseClicked(click, doubled)
            if (this.closeWindow) {
            this.pendingSuggestions = null
            this.window = null
            if (this.suggestionWindowListener != null) {
               this.suggestionWindowListener.setSuggestionWindowElement(null)
            }

            this.closeWindow = false
         }

         return bl || super.mouseClicked(click, doubled)
      }

      public open fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean {
         return if (this.window != null)
            this.window.mouseScrolled((int)mouseX, (int)mouseY, verticalAmount)
            else
            super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
         }

      public open fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
         return super.isMouseOver(mouseX, mouseY) || this.window != null && this.window.isMouseOver((int)mouseX, (int)mouseY)
      }

      public open fun keyPressed(input: KeyEvent): Boolean {
         val bl: Boolean = if (this.window != null) this.window.keyPressed(input.input(), input.scancode(), input.modifiers()) else super.keyPressed(input)
         if (this.closeWindow) {
            this.pendingSuggestions = null
            this.window = null
            val var10000: Any = Minecraft.getInstance().gui.screen()
            if (var10000 != null) {
               var var5: PopupController = (PopupController)var10000
               if (var10000 !is PopupController) {
                  var5 = null
               }

               var5 = var5
               if (var5 != null) {
                  var5.suggestionWindow = null
               }
            }

            if (this.suggestionWindowListener != null) {
               this.suggestionWindowListener.setSuggestionWindowElement(null)
            }

            this.closeWindow = false
         }

         if (input.isConfirmation()) {
            this.pushChanges()
            PopupWidget.Api.pop()
         }

         return bl || super.keyPressed(input)
      }

      private fun addSuggestionWindow(suggestions: Suggestions) {
         val applier: Consumer = { s: java.lang.String ->
            try {
               `this$0`.validatedIdentifier.accept(Fzzy_configKt.simpleId(s))
               `this$0`.needsUpdating = true
            } catch (var3: java.lang.Throwable) {
            }
         }
         val closer: Consumer = { it: SuggestionWindow ->
            `this$0`.closeWindow = true
         }
         val var10001: SuggestionWindow.Companion = SuggestionWindow.Companion
         val var10002: Int = this.getX()
         val var10003: Int = this.getY()
         val var10005: java.lang.String = this.getValue()
         this.window = var10001.createSuggestionWindow(var10002, var10003, suggestions, var10005, this.getCursorPosition(), applier, closer)
         if (this.suggestionWindowListener != null) {
            this.suggestionWindowListener.setSuggestionWindowElement(this as GuiEventListener)
         }
      }
   }
}
