package me.fzzyhmstrs.fzzy_config.validation.minecraft

import java.util.ArrayList
import java.util.function.Predicate
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.SuppliedTextWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.util.EnumTranslatable
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedSet
import me.fzzyhmstrs.fzzy_config.validation.misc.ChoiceValidator
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike
import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlArrayBuilder
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import org.jetbrains.annotations.ApiStatus.Internal

public class ValidatedIngredient private constructor(defaultValue: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider,
   itemPredicate: Predicate<Identifier>? = null,
   tagPredicate: Predicate<Identifier>? = null
) : ValidatedField(defaultValue, null, 2) {
   private final val itemPredicate: Predicate<Identifier>?
   private final val tagPredicate: Predicate<Identifier>?
   private final val tagValidator: ValidatedIdentifier
   private final val itemValidator: ValidatedIdentifier
   private final val listTagValidator: ValidatedSet<Identifier>
   private final val listItemValidator: ValidatedSet<Identifier>

   init {
      this.itemPredicate = itemPredicate
      this.tagPredicate = tagPredicate
      var var7: ValidatedIdentifier
      if (this.tagPredicate == null) {
         val var10001: ValidatedIdentifier.Companion = ValidatedIdentifier.Companion
         val var10002: ResourceKey = Registries.ITEM
         var7 = var10001.ofRegistryTags(var10002)
      } else {
         val var8: ValidatedIdentifier.Companion = ValidatedIdentifier.Companion
         val var16: ResourceKey = Registries.ITEM
         var7 = var8.ofRegistryTags(var16, this.tagPredicate)
      }

      this.tagValidator = var7
      if (this.itemPredicate == null) {
         val var9: ValidatedIdentifier.Companion = ValidatedIdentifier.Companion
         val var17: DefaultedRegistry = BuiltInRegistries.ITEM
         var7 = var9.ofRegistry(var17 as Registry)
      } else {
         val var11: ValidatedIdentifier.Companion = ValidatedIdentifier.Companion
         val var18: DefaultedRegistry = BuiltInRegistries.ITEM
         var7 = var11.ofRegistry(var18 as Registry, { id: Identifier, var2: Holder ->
            `this$0`.itemPredicate.test(id)
         })
      }

      this.itemValidator = var7
this.listTagValidator = this.tagValidator.toSet()
this.listItemValidator = this.itemValidator.toSet()
this.setFlag$fzzy_config(EntryFlag.Flag.REQUIRES_WORLD.flag)
      when (ValidatedIngredient.WhenMappings.$EnumSwitchMapping$0[this.getStoredValue().type().ordinal()]) {
         1 -> {
            val var6: ValidatedSet = this.listItemValidator
            val var15: Any = this.getStoredValue()
            var6.validateAndSet(SetsKt.setOf((var15 as ValidatedIngredient.ItemProvider).id))
            this.listTagValidator.validateAndSet(SetsKt.emptySet())
         }
         2 -> {
            var var4: ValidatedSet = this.listItemValidator
            var var13: Any = this.getStoredValue()
            var4.validateAndSet((var13 as ValidatedIngredient.ListProvider).ids)
            var4 = this.listTagValidator
            var13 = this.getStoredValue()
            var4.validateAndSet((var13 as ValidatedIngredient.ListProvider).tags)
         }
         3 -> {
            this.listItemValidator.validateAndSet(SetsKt.emptySet())
            val var10000: ValidatedSet = this.listTagValidator
            val var12: Any = this.getStoredValue()
            var10000.validateAndSet(SetsKt.setOf((var12 as ValidatedIngredient.TagProvider).tag))
         }
         else -> throw NoWhenBranchMatchedException()
      }
   }

   @JvmOverloads
   public constructor(item: Identifier, itemPredicate: Predicate<Identifier>? = null, tagPredicate: Predicate<Identifier>? = null) : this(
         ValidatedIngredient.ItemProvider(item), itemPredicate, tagPredicate
      )
   @JvmOverloads
   public constructor(set: Set<Any>, itemPredicate: Predicate<Identifier>? = null, tagPredicate: Predicate<Identifier>? = null) : this(
         ValidatedIngredient.ListProvider(set), itemPredicate, tagPredicate
      )
   @JvmOverloads
   public constructor(tag: TagKey<Item>, itemPredicate: Predicate<Identifier>? = null, tagPredicate: Predicate<Identifier>? = null)  {
      val var10003: Identifier = tag.location()
      this(ValidatedIngredient.TagProvider(var10003), itemPredicate, tagPredicate)
   }

   @Deprecated(message = "24w34a+: Ingredient creation can now throw UnsupportedOperationException, be sure to handle.")
   public fun toIngredient(): Ingredient {
      return this.getStoredValue().provide()
   }

   @Internal
   protected open fun set(input: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider) {
      when (ValidatedIngredient.WhenMappings.$EnumSwitchMapping$0[input.type().ordinal()]) {
         1 -> {
            this.listItemValidator.validateAndSet(SetsKt.setOf((input as ValidatedIngredient.ItemProvider).id))
            this.listTagValidator.validateAndSet(SetsKt.emptySet())
         }
         2 -> {
            this.listItemValidator.validateAndSet((input as ValidatedIngredient.ListProvider).ids)
            this.listTagValidator.validateAndSet((input as ValidatedIngredient.ListProvider).tags)
         }
         3 -> {
            this.listItemValidator.validateAndSet(SetsKt.emptySet())
            this.listTagValidator.validateAndSet(SetsKt.setOf((input as ValidatedIngredient.TagProvider).tag))
         }
         else -> throw NoWhenBranchMatchedException()
      }

      super.set(input)
   }

   public fun validateAndSet(identifier: Identifier): ValidatedIngredient {
      this.validateAndSet(ValidatedIngredient.ItemProvider(identifier))
      return this
   }

   public fun validateAndSet(identifiers: Set<Any>): ValidatedIngredient {
      this.validateAndSet(ValidatedIngredient.ListProvider(identifiers))
      return this
   }

   public fun validateAndSet(tag: TagKey<Item>): ValidatedIngredient {
      val var10002: Identifier = tag.location()
      this.validateAndSet(ValidatedIngredient.TagProvider(var10002))
      return this
   }

   @Deprecated(message = "Implement the override using ValidationResult.ErrorEntry.Mutable. Scheduled for removal in 0.8.0.")
   @Internal
   public override fun deserializeEntry(toml: TomlElement, errorBuilder: MutableList<String>, fieldName: String, flags: Byte): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider
      > {
      val result: ValidationResult = super.deserializeEntry(toml, errorBuilder, fieldName, flags)
      this.updateHandlers()
      return result
   }

   @Internal
   public override fun deserializeEntry(toml: TomlElement, fieldName: String, flags: Byte): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider
      > {
      val result: ValidationResult = super.deserializeEntry(toml, fieldName, flags)
      this.updateHandlers()
      return result
   }

   private fun updateHandlers() {
      when (ValidatedIngredient.WhenMappings.$EnumSwitchMapping$0[this.getStoredValue().type().ordinal()]) {
         1 -> {
            val var3: ValidatedSet = this.listItemValidator
            val var6: Any = this.getStoredValue()
            var3.validateAndSet(SetsKt.setOf((var6 as ValidatedIngredient.ItemProvider).id))
            this.listTagValidator.validateAndSet(SetsKt.emptySet())
         }
         2 -> {
            var var1: ValidatedSet = this.listItemValidator
            var var4: Any = this.getStoredValue()
            var1.validateAndSet((var4 as ValidatedIngredient.ListProvider).ids)
            var1 = this.listTagValidator
            var4 = this.getStoredValue()
            var1.validateAndSet((var4 as ValidatedIngredient.ListProvider).tags)
         }
         3 -> {
            this.listItemValidator.validateAndSet(SetsKt.emptySet())
            val var10000: ValidatedSet = this.listTagValidator
            val var10001: Any = this.getStoredValue()
            var10000.validateAndSet(SetsKt.setOf((var10001 as ValidatedIngredient.TagProvider).tag))
         }
         else -> throw NoWhenBranchMatchedException()
      }
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider
      > {
      var var3: ValidationResult
      try {
         var3 = ValidationResult.Companion
            .map(ValidatedIngredient.IngredientProvider.Companion.deserialize(toml, fieldName), { it: ValidatedIngredient.IngredientProvider ->
               var var10000: ValidatedIngredient.IngredientProvider = it
               if (it == null) {
                  var10000 = `this$0`.getStoredValue()
               }

               var10000
            })
         } catch (var5: java.lang.Throwable) {
         var3 = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing ValidatedIngredient [$fieldName]", var5)
         }

      return var3
   }

   @Internal
   public open fun serialize(input: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider): ValidationResult<TomlElement> {
      return ValidationResult.Companion.success(ValidatedIngredient.IngredientProvider.Companion.serialize(input))
   }

   public open fun instanceEntry(): ValidatedField<me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider> {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<ValidatedIngredient.IngredientProvider>, ValidatedIngredient(this.copyStoredValue(), this.itemPredicate, this.tagPredicate)
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input is ValidatedIngredient.IngredientProvider
   }

   public open fun copyValue(input: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
      return input.copy()
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider>): AbstractWidget {
      return CustomButtonWidget.Companion
         .builder({ it: CustomButtonWidget ->
            `this$0`.openIngredientPopup(it)
         })
         .size(110, 20)
         .messageSupplier(
            { 
               `this$0`.provideAttachedValue(Translatable.Provider.Companion.WIDGET_TITLE, FcText.INSTANCE.translate("fc.validated_field.ingredient.edit")) as Component
            }
         )
         .build()
      }

   @Internal
   protected override fun entryDeco(): DecoratedOffset {
      return Decorated.DecoratedOffset(TextureDeco.INSTANCE.DECO_INGREDIENT, 2, 2)
   }

   private fun openIngredientPopup(b: AbstractWidget) {
      val var10000: Font = Minecraft.getInstance().font
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               PopupWidget.Builder.addDivider$default(
                     PopupWidget.Builder.addDivider$default(
                           PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null), null, 1, null
                        )
                        .add(
                           "items_label",
                           StringWidget(110, 13, FcText.INSTANCE.translate("fc.validated_field.ingredient.items") as Component, var10000) as LayoutElement,
                           LayoutWidget.Position.Impl.BELOW,
                           LayoutWidget.Position.Impl.ALIGN_LEFT
                        )
                        .add(
                           "items",
                           this.listItemValidator.widgetAndTooltipEntry(ChoiceValidator.Companion.any()) as LayoutElement,
                           LayoutWidget.Position.Impl.BELOW,
                           LayoutWidget.Position.Impl.ALIGN_LEFT
                        )
                        .add(
                           "items_clear",
                           CustomButtonWidget.Companion
                              .builder(FcText.INSTANCE.translate("fc.validated_field.ingredient.clear") as Component, { var1: CustomButtonWidget ->
                                 `this$0`.listItemValidator.validateAndSet(SetsKt.emptySet())
                              })
                              .size(60, 20)
                              .build() as LayoutElement,
                           "items",
                           LayoutWidget.Position.Impl.RIGHT,
                           LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
                        )
                        .add("items_textbox", SuppliedTextWidget({ 
                           FcText.INSTANCE.lit(`this$0`.listItemValidator.get().toString()).withStyle(ChatFormatting.GRAY) as Component
                        }, var10000, 110, 20).supplyTooltipOnOverflow({ 
                           FcText.INSTANCE.lit(CollectionsKt.joinToString$default(`this$0`.listItemValidator.get(), "\n", null, null, 0, null, null, 62, null)) as Component
                        }) as LayoutElement, "items", LayoutWidget.Position.Impl.ALIGN_JUSTIFY, LayoutWidget.Position.Impl.BELOW),
                     null,
                     1,
                     null
                  )
                  .add(
                     "tags_label",
                     StringWidget(110, 13, FcText.INSTANCE.translate("fc.validated_field.ingredient.tags") as Component, var10000) as LayoutElement,
                     LayoutWidget.Position.Impl.BELOW,
                     LayoutWidget.Position.Impl.ALIGN_LEFT
                  )
                  .add(
                     "tags",
                     this.listTagValidator.widgetAndTooltipEntry(ChoiceValidator.Companion.any()) as LayoutElement,
                     LayoutWidget.Position.Impl.BELOW,
                     LayoutWidget.Position.Impl.ALIGN_LEFT
                  )
                  .add(
                     "tags_clear",
                     CustomButtonWidget.Companion
                        .builder(FcText.INSTANCE.translate("fc.validated_field.ingredient.clear") as Component, { var1: CustomButtonWidget ->
                           `this$0`.listTagValidator.validateAndSet(SetsKt.emptySet())
                        })
                        .size(60, 20)
                        .build() as LayoutElement,
                     "tags",
                     LayoutWidget.Position.Impl.RIGHT,
                     LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
                  )
                  .add("tags_textbox", SuppliedTextWidget({ 
                     FcText.INSTANCE.lit(`this$0`.listTagValidator.get().toString()).withStyle(ChatFormatting.GRAY) as Component
                  }, var10000, 110, 20).supplyTooltipOnOverflow({ 
                     FcText.INSTANCE.lit(CollectionsKt.joinToString$default(`this$0`.listTagValidator.get(), "\n", null, null, 0, null, null, 62, null)) as Component
                  }) as LayoutElement, "tags", LayoutWidget.Position.Impl.ALIGN_JUSTIFY, LayoutWidget.Position.Impl.BELOW),
               null,
               null,
               0,
               7,
               null
            )
            .positionX(PopupWidget.Builder.Positioners.popupContext({ w: Int ->
               `$b`.getX() + `$b`.getWidth() / 2 - w / 2
            }))
            .positionY(PopupWidget.Builder.Positioners.popupContext({ h: Int ->
               `$b`.getY() + `$b`.getHeight() / 2 - h / 2
            }))
            .onClose({ 
               `this$0`.setAndUpdate(`this$0`.fromLists())
            })
            .build(),
         null,
         null,
         6,
         null
      )
   }

   private fun fromLists(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
      if (this.listItemValidator.isEmpty() && this.listTagValidator.isEmpty()) {
         return ValidatedIngredient.ListProvider(SetsKt.emptySet(), SetsKt.emptySet())
      } else {
         return if (this.listItemValidator.size() == 1 && this.listTagValidator.isEmpty())
            ValidatedIngredient.ItemProvider(CollectionsKt.first(this.listItemValidator) as Identifier)
            else
            (
               if (this.listItemValidator.isEmpty() && this.listTagValidator.size() == 1)
                  ValidatedIngredient.TagProvider(CollectionsKt.first(this.listTagValidator) as Identifier)
                  else
                  ValidatedIngredient.ListProvider(this.listItemValidator.get(), this.listTagValidator.get())
            )
         }
   }

   public override fun toString(): String {
      return "Validated Ingredient[value=${this.getStoredValue()}, validation={${this.itemValidator}, ${this.tagValidator}, ${this.listItemValidator}, ${this.listTagValidator}}]"
   }

   @JvmOverloads
   fun ValidatedIngredient(item: Identifier, itemPredicate: Predicate<Identifier>?) {
      this(item, itemPredicate, null, 4, null)
   }

   @JvmOverloads
   fun ValidatedIngredient(item: Identifier) {
      this(item, null, null, 6, null)
   }

   @JvmOverloads
   fun ValidatedIngredient(set: MutableSet<Any>, itemPredicate: Predicate<Identifier>?) {
      this(set, itemPredicate, null, 4, null)
   }

   @JvmOverloads
   fun ValidatedIngredient(set: MutableSet<Any>) {
      this(set, null, null, 6, null)
   }

   @JvmOverloads
   fun ValidatedIngredient(tag: TagKey<Item>, itemPredicate: Predicate<Identifier>?) {
      this(tag, itemPredicate, null, 4, null)
   }

   @JvmOverloads
   fun ValidatedIngredient(tag: TagKey<Item>) {
      this(tag, null, null, 6, null)
   }

   public sealed interface IngredientProvider {
      @JvmStatic
      ValidatedIngredient.IngredientProvider.Companion Companion = ValidatedIngredient.IngredientProvider.Companion.$$INSTANCE;

      public abstract fun type(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.ProviderType {
      }

      public abstract fun provide(): Ingredient {
      }

      public abstract fun deserialize(toml: TomlElement): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
      }

      public abstract fun serialize(): TomlElement {
      }

      public abstract fun copy(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
      }

      public companion object {
         private final val STACK_INSTANCE: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.ItemProvider =
            ValidatedIngredient.ItemProvider(Fzzy_configKt.simpleId("dummy"))
            private final val STACKS_INSTANCE: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.ListProvider =
            ValidatedIngredient.ListProvider(SetsKt.emptySet())
            private final val TAG_INSTANCE: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.TagProvider =
            ValidatedIngredient.TagProvider(Fzzy_configKt.simpleId("dummy"))

         public fun serialize(provider: me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider): TomlElement {
            val toml: TomlTableBuilder = TomlTableBuilder(2)
            TomlTableBuilder.element$default(toml, "type", TomlElementKt.TomlLiteral(provider.type().type()) as TomlElement, null, 4, null)
            TomlTableBuilder.element$default(toml, "value", provider.serialize(), null, 4, null)
            return toml.build() as TomlElement
         }

         public fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<
               me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider?
            > {
            val table: TomlTable = TomlElementKt.asTomlTable(toml)
            var var10000: TomlElement = table.get("type") as TomlElement
            if (var10000 != null) {
               val var7: TomlLiteral = TomlElementKt.asTomlLiteral(var10000)
               if (var7 != null) {
                  val var8: java.lang.String = var7.toString()
                  if (var8 != null) {
                     var10000 = table.get("value") as TomlElement
                     if (var10000 == null) {
                        return ValidationResult.Companion.error$default(
                           ValidationResult.Companion,
                           null,
                           ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                           "Unknown or missing value in IngredientProvider [$fieldName]",
                           null,
                           8,
                           null
                        )
                     }

                     var var10: ValidationResult
                     when (var8.hashCode()) {
                        -892498197 -> {
                           if (!var8.equals("stacks")) {
                              return ValidationResult.Companion.error$default(
                                 ValidationResult.Companion,
                                 null,
                                 ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                                 "Unknown type in IngredientProvider [$fieldName]: [$var8]",
                                 null,
                                 8,
                                 null
                              )
                           }

                           var10 = ValidationResult.Companion.success(STACKS_INSTANCE.deserialize(var10000))
                           break
                        }
                        114586 -> {
                           if (!var8.equals("tag")) {
                              return ValidationResult.Companion.error$default(
                                 ValidationResult.Companion,
                                 null,
                                 ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                                 "Unknown type in IngredientProvider [$fieldName]: [$var8]",
                                 null,
                                 8,
                                 null
                              )
                           }

                           var10 = ValidationResult.Companion.success(TAG_INSTANCE.deserialize(var10000))
                           break
                        }
                        109757064 -> {
                           if (var8.equals("stack")) {
                              var10 = ValidationResult.Companion.success(STACK_INSTANCE.deserialize(var10000))
                              break
                           }

                           return ValidationResult.Companion.error$default(
                              ValidationResult.Companion,
                              null,
                              ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                              "Unknown type in IngredientProvider [$fieldName]: [$var8]",
                              null,
                              8,
                              null
                           )
                        }
                        else -> return ValidationResult.Companion.error$default(
                              ValidationResult.Companion,
                              null,
                              ValidationResult.Errors.INSTANCE.DESERIALIZATION,
                              "Unknown type in IngredientProvider [$fieldName]: [$var8]",
                              null,
                              8,
                              null
                           )
                     }

                     return var10
                  }
               }
            }

            return ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               null,
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Unknown or missing type in IngredientProvider [$fieldName]",
               null,
               8,
               null
            )
         }
      }
   }

   public class ItemProvider(id: Identifier) : ValidatedIngredient.IngredientProvider {
      public final val id: Identifier

      init {
         this.id = id
      }

      public override fun type(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.ProviderType {
         return ValidatedIngredient.ProviderType.STACK
      }

      public override fun provide(): Ingredient {
         val var10000: Any = BuiltInRegistries.ITEM.getValue(this.id)
         val item: Item = var10000 as Item
         val var3: Ingredient
         if (var10000 as Item == Items.AIR) {
            val var2: PortingUtils = PortingUtils.INSTANCE
            val var10001: java.lang.String = this.id.toString()
            var3 = var2.emptyIngredient(var10001)
         } else {
            var3 = PortingUtils.INSTANCE.itemIngredient(item as ItemLike)
         }

         return var3
      }

      public override fun deserialize(toml: TomlElement): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
         return ValidatedIngredient.ItemProvider(Fzzy_configKt.simpleId(TomlElementKt.asTomlLiteral(toml).toString()))
      }

      public override fun serialize(): TomlElement {
         val var10000: java.lang.String = this.id.toString()
         return TomlElementKt.TomlLiteral(var10000) as TomlElement
      }

      public override fun copy(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
         val var10002: java.lang.String = this.id.toString()
         return ValidatedIngredient.ItemProvider(Fzzy_configKt.simpleId(var10002))
      }

      public override fun toString(): String {
         return "Item Ingredient {${this.id}}"
      }

      public override operator fun equals(other: Any?): Boolean {
         return other is ValidatedIngredient.ItemProvider && this.id == (other as ValidatedIngredient.ItemProvider).id
      }

      public override fun hashCode(): Int {
         return this.id.hashCode()
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedIngredient.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedIngredient.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedIngredient$ListProvider\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,543:1\n1642#2,10:544\n1915#2:554\n1916#2:556\n1652#2:557\n1915#2,2:558\n1652#2:560\n1586#2:561\n1661#2,3:562\n777#2:565\n873#2,2:566\n1915#2,2:568\n1642#2,10:570\n1915#2:580\n1916#2:582\n1652#2:583\n1642#2,10:584\n1915#2:594\n1916#2:596\n1652#2:597\n1#3:555\n1#3:581\n1#3:595\n*S KotlinDebug\n*F\n+ 1 ValidatedIngredient.kt\nme/fzzyhmstrs/fzzy_config/validation/minecraft/ValidatedIngredient$ListProvider\n*L\n414#1:544,10\n414#1:554\n414#1:556\n414#1:557\n414#1:558,2\n414#1:560\n423#1:561\n423#1:562,3\n423#1:565\n423#1:566,2\n426#1:568,2\n434#1:570,10\n434#1:580\n434#1:582\n434#1:583\n446#1:584,10\n446#1:594\n446#1:596\n446#1:597\n414#1:555\n434#1:581\n446#1:595\n*E\n"])
   public class ListProvider(ids: Set<Identifier>, tags: Set<Identifier>) : ValidatedIngredient.IngredientProvider {
      public final val ids: Set<Identifier>
      public final val tags: Set<Identifier>

      init {
         this.ids = ids
         this.tags = tags
      }

      public constructor(input: Set<Any>)  {
         var `$this$mapNotNull$iv`: java.lang.Iterable = input
         var `destination$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv$iv` in `$this$mapNotNull$iv`) {
            val var10000: Any = `element$iv$iv$iv` as? Identifier
            if ((`element$iv$iv$iv` as? Identifier) != null) {
               `destination$iv$iv`.add(var10000)
            }
         }

         val var10001: java.util.Set = CollectionsKt.toSet(`destination$iv$iv` as java.util.List)
         `$this$mapNotNull$iv` = input
         `destination$iv$iv` = ArrayList()

         for (var31 in `$this$mapNotNull$iv`) {
            val var34: Any = var31

            var var36: Any
            try {
               var36 = if ((var34 as? TagKey) != null) (var34 as? TagKey).location() else null
            } catch (var22: java.lang.Throwable) {
               var36 = null
            }

            if (var36 != null) {
               `destination$iv$iv`.add(var36)
            }
         }

         this(var10001, CollectionsKt.toSet(`destination$iv$iv` as java.util.List))
      }

      public override fun type(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.ProviderType {
         return ValidatedIngredient.ProviderType.LIST
      }

      public override fun provide(): Ingredient {
         if (this.ids.isEmpty() && this.tags.isEmpty()) {
            throw UnsupportedOperationException("Ingredients can't be empty; no item ids nor tags provided")
         } else {
            var tag: java.lang.Iterable = this.ids
            var `$this$forEach$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.ids, 10))

            for (`element$iv` in tag) {
               `$this$forEach$iv`.add(BuiltInRegistries.ITEM.getValue(`element$iv` as Identifier) as Item)
            }

            tag = `$this$forEach$iv` as java.util.List
            `$this$forEach$iv` = ArrayList()

            for (var24 in tag) {
               if (!(var24 as Item == Items.AIR)) {
                  `$this$forEach$iv`.add(var24)
               }
            }

            val items: java.util.List = `$this$forEach$iv` as java.util.List
            val var13: java.util.List = ArrayList()

            for (var17 in this.tags) {
               val var10000: java.lang.Iterable = BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, var17))

               for (var25 in var10000) {
                  val var10001: Any = (var25 as Holder).value()
                  var13.add(var10001)
               }
            }

            return PortingUtils.INSTANCE.listIngredient(CollectionsKt.plus(items, var13))
         }
      }

      public override fun deserialize(toml: TomlElement): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
         val array: TomlArray = TomlElementKt.asTomlArray(toml)
         val `$i$f$mapNotNull`: java.lang.Iterable = array as java.lang.Iterable
         val `$this$mapNotNullTo$iv$iv`: java.util.Collection = ArrayList()

         for (`element$iv$iv$iv` in `$i$f$mapNotNull`) {
            val var15: TomlElement = `element$iv$iv$iv` as TomlElement

            var var17: Any
            try {
               var17 = TomlElementKt.asTomlLiteral(var15).toString()
               var17 = if (StringsKt.startsWith$default((java.lang.String)var17, "#", false, 2, null))
                  null
                  else
                  Fzzy_configKt.simpleId((java.lang.String)var17)
               } catch (var23: java.lang.Throwable) {
               var17 = null
            }

            if (var17 != null) {
               `$this$mapNotNullTo$iv$iv`.add(var17)
            }
         }

         val ids: java.util.Set = CollectionsKt.toSet(`$this$mapNotNullTo$iv$iv` as java.util.List)
         val `$this$forEach$iv$iv$ivx`: java.lang.Iterable = array as java.lang.Iterable
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (var33 in `$this$forEach$iv$iv$ivx`) {
            val var36: TomlElement = var33 as TomlElement

            var str: Any
            try {
               str = TomlElementKt.asTomlLiteral(var36).toString()
               val var41: Identifier
               if (StringsKt.startsWith$default((java.lang.String)str, "#", false, 2, null)) {
                  val var10000: java.lang.String = str.substring(1)
                  var41 = Fzzy_configKt.simpleId(var10000)
               } else {
                  var41 = null
               }

               str = var41
            } catch (var22: java.lang.Throwable) {
               str = null
            }

            if (str != null) {
               `destination$iv$ivx`.add(str)
            }
         }

         return ValidatedIngredient.ListProvider(ids, CollectionsKt.toSet(`destination$iv$ivx` as java.util.List))
      }

      public override fun serialize(): TomlElement {
         val toml: TomlArrayBuilder = TomlArrayBuilder(this.ids.size())

         for (tag in this.ids) {
            val var10001: java.lang.String = tag.toString()
            TomlArrayBuilder.element$default(toml, TomlElementKt.TomlLiteral(var10001) as TomlElement, null, 2, null)
         }

         for (var5 in this.tags) {
            TomlArrayBuilder.element$default(toml, TomlElementKt.TomlLiteral("#$var5") as TomlElement, null, 2, null)
         }

         return toml.build() as TomlElement
      }

      public override fun copy(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
         return ValidatedIngredient.ListProvider(CollectionsKt.toSet(this.ids), CollectionsKt.toSet(this.tags))
      }

      public override fun toString(): String {
         return "List Ingredient {Items: ${this.ids}, Tags: ${this.tags}}"
      }

      public override operator fun equals(other: Any?): Boolean {
         return other is ValidatedIngredient.ListProvider
            && this.ids == (other as ValidatedIngredient.ListProvider).ids
            && this.tags == (other as ValidatedIngredient.ListProvider).tags
         }

      public override fun hashCode(): Int {
         return this.ids.hashCode()
      }
   }

   public enum class ProviderType : EnumTranslatable {
      STACK,
      LIST,
      TAG;

      public override fun prefix(): String {
         return "fc.validated_field.ingredient"
      }

      public abstract fun create(ingredient: ValidatedIngredient): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
      }

      public abstract fun type(): String {
      }

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedIngredient.ProviderType> {
         $ENTRIES
      }

      // $VF: local visibility outside of methodSupplier
internal class LIST : ValidatedIngredient.ProviderType {
         fun LIST(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun create(ingredient: ValidatedIngredient): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
            return ValidatedIngredient.ListProvider(ingredient.listItemValidator.get(), ingredient.listTagValidator.get())
         }

         public override fun type(): String {
            return "stacks"
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class STACK : ValidatedIngredient.ProviderType {
         fun STACK(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun create(ingredient: ValidatedIngredient): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
            return ValidatedIngredient.ItemProvider(ingredient.itemValidator.get())
         }

         public override fun type(): String {
            return "stack"
         }
      }

      // $VF: local visibility outside of methodSupplier
internal class TAG : ValidatedIngredient.ProviderType {
         fun TAG(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
            super(null)
         }

         public override fun create(ingredient: ValidatedIngredient): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
            return ValidatedIngredient.TagProvider(ingredient.tagValidator.get())
         }

         public override fun type(): String {
            return "tag"
         }
      }
   }

   public class TagProvider(tag: Identifier) : ValidatedIngredient.IngredientProvider {
      public final val tag: Identifier

      init {
         this.tag = tag
      }

      public override fun type(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.ProviderType {
         return ValidatedIngredient.ProviderType.TAG
      }

      public override fun provide(): Ingredient {
         val var10000: PortingUtils = PortingUtils.INSTANCE
         val var10001: TagKey = TagKey.create(Registries.ITEM, this.tag)
         return var10000.tagIngredient(var10001)
      }

      public override fun deserialize(toml: TomlElement): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
         return ValidatedIngredient.TagProvider(
            Fzzy_configKt.simpleId(StringsKt.replace$default(TomlElementKt.asTomlLiteral(toml).toString(), "#", "", false, 4, null))
         )
      }

      public override fun serialize(): TomlElement {
         return TomlElementKt.TomlLiteral("#${this.tag}") as TomlElement
      }

      public override fun copy(): me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIngredient.IngredientProvider {
         val var10002: java.lang.String = this.tag.toString()
         return ValidatedIngredient.TagProvider(Fzzy_configKt.simpleId(var10002))
      }

      public override fun toString(): String {
         return "Tag Ingredient {${this.tag}}"
      }

      public override operator fun equals(other: Any?): Boolean {
         return other is ValidatedIngredient.TagProvider && this.tag == (other as ValidatedIngredient.TagProvider).tag
      }

      public override fun hashCode(): Int {
         return this.tag.hashCode()
      }
   }
}
