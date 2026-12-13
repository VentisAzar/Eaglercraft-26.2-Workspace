package me.fzzyhmstrs.fzzy_config.validation.misc

import java.lang.annotation.Annotation
import java.lang.reflect.Constructor
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedList
import java.util.Locale
import java.util.SortedSet
import java.util.Map.Entry
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.ObjectRef
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KParameter
import kotlin.reflect.jvm.ReflectJvmMapping
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.annotations.Action
import me.fzzyhmstrs.fzzy_config.annotations.IgnoreVisibility
import me.fzzyhmstrs.fzzy_config.api.ConfigApi
import me.fzzyhmstrs.fzzy_config.config.ConfigGroup
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator
import me.fzzyhmstrs.fzzy_config.entry.EntryDelegate
import me.fzzyhmstrs.fzzy_config.entry.EntryDeserializer
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag
import me.fzzyhmstrs.fzzy_config.entry.EntryKeyed
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryParent
import me.fzzyhmstrs.fzzy_config.entry.EntrySearcher
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.Creator
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImplClient
import me.fzzyhmstrs.fzzy_config.impl.config.SearchConfig
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry
import me.fzzyhmstrs.fzzy_config.screen.entry.EntryCreators
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreen
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureDeco
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.internal.NavigableTextFieldWidget
import me.fzzyhmstrs.fzzy_config.updates.BaseUpdateManager
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.Translatable.Result
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlTable
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedAny.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedAny.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedAny\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,507:1\n27#2:508\n31#2:530\n31#2:532\n31#2:533\n31#2:534\n31#2:535\n31#2:536\n31#2:537\n672#3,4:509\n1786#3,3:513\n676#3,7:516\n1807#3,3:523\n1586#3:526\n1661#3,3:527\n777#3:538\n873#3,2:539\n1#4:531\n*S KotlinDebug\n*F\n+ 1 ValidatedAny.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedAny\n*L\n90#1:508\n318#1:530\n353#1:532\n354#1:533\n360#1:534\n361#1:535\n367#1:536\n368#1:537\n137#1:509,4\n137#1:513,3\n137#1:516,7\n139#1:523,3\n308#1:526\n308#1:527,3\n239#1:538\n239#1:539,2\n*E\n"])
public open class ValidatedAny<T>(defaultValue: Any) : ValidatedField(defaultValue, null, 2), EntryParent, EntryOpener, EntrySearcher, EntryDelegate {
   private final var default: Boolean?
   private final var changed: Boolean?

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<Any> {
      return ConfigApiImpl.INSTANCE.deserializeFromToml$fzzy_config(this.copyStoredValue(), toml, "Error(s) encountered deserializing Object", (byte)33)
   }

   @Internal
   public override fun serialize(input: Any): ValidationResult<TomlElement> {
      val `$this$cast$iv`: Any = ConfigApiImpl.serializeToToml$fzzy_config$default(
         ConfigApiImpl.INSTANCE, input, "Error(s) encountered serializing Object", (byte)0, 4, null
      )
      if (`$this$cast$iv` == null) {
         throw NullPointerException("null cannot be cast to non-null type me.fzzyhmstrs.fzzy_config.util.ValidationResult<net.peanuuutz.tomlkt.TomlElement>")
      } else {
         return (ValidationResult<TomlElement>)`$this$cast$iv`
      }
   }

   @Internal
   public override fun deserializedChanged(old: Any?, new: Any?): Boolean {
      var var10000: Any = old
      if (old == null) {
         var10000 = null
      }

      if (var10000 == null) {
         return true
      } else {
         var10000 = var2
         if (var2 == null) {
            var10000 = null
         }

         return var10000 == null
            || !(
               ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(old, "", (byte)1).get()
                  == ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(var2, "", (byte)1).get()
            )
         }
   }

   public open fun instanceEntry(): ValidatedField<Any> {
      return ValidatedField.copyProvidersTo(this, ValidatedAny<>(this.copyStoredValue()))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      return input != null && input.getClass() == this.getDefaultValue().getClass()
   }

   public override fun copyValue(input: Any): Any {
      var var2: Any
      try {
         val result: ValidationResult = ConfigApiImpl.deserializeFromToml$fzzy_config$default(
            ConfigApiImpl.INSTANCE, this.createInstance(), this.serialize((T)input).get(), (java.lang.String)null, (byte)0, 12, null
         )
         var2 = if (result.isCritical()) this.getStoredValue() else result.get()
      } catch (var5: java.lang.Throwable) {
         var2 = this.getStoredValue()
      }

      return (T)var2
   }

   private fun createInstance(): Any {
      val `$i$f$any`: java.lang.Iterable = (this.getStoredValue().getClass()::class).getConstructors()
      var `element$iv`: Any = null
      var it: Boolean = false
      val var7: java.util.Iterator = `$i$f$any`.iterator()

      var var22: KFunction
      while (true) {
         if (!var7.hasNext()) {
            var22 = (KFunction)(if (!it) null else `element$iv`)
            break
         }

         val `element$ivx`: Any = var7.next()
         val `$this$all$iv`: java.lang.Iterable = (`element$ivx` as KFunction).getParameters()
         var var10000: Boolean
         if (`$this$all$iv` is java.util.Collection && (`$this$all$iv` as java.util.Collection).isEmpty()) {
            var10000 = true
         } else {
            val var13: java.util.Iterator = `$this$all$iv`.iterator()

            while (true) {
               if (!var13.hasNext()) {
                  var10000 = true
                  break
               }

               if (!(var13.next() as KParameter).isOptional()) {
                  var10000 = false
                  break
               }
            }
         }

         if (var10000) {
            if (it) {
               var22 = null
               break
            }

            `element$iv` = `element$ivx`
            it = true
         }
      }

      var22 = var22
      if (var22 == null) {
         throw IllegalArgumentException("Class should have a single no-arg constructor: $this")
      } else {
         val `$this$any$iv`: java.lang.Iterable = (this.getStoredValue().getClass()::class).getAnnotations()
         var var24: Boolean
         if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
            var24 = false
         } else {
            val var18: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var18.hasNext()) {
                  var24 = false
                  break
               }

               if (var18.next() as Annotation is IgnoreVisibility) {
                  var24 = true
                  break
               }
            }
         }

         if (var24) {
            val var25: Constructor = ReflectJvmMapping.getJavaConstructor(var22)
            if (var25 != null) {
               var25.trySetAccessible()
            }
         }

         return (T)var22.callBy(MapsKt.emptyMap())
      }
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      return CustomButtonWidget.Companion.builder({ it: CustomButtonWidget ->
         `this$0`.openObjectPopup()
      }).size(this.provideAttachedValue(Translatable.Provider.Companion.WIDGET_WIDTH, 110).intValue(), 20).messageSupplier({ 
         `this$0`.provideAttachedValue(Translatable.Provider.Companion.WIDGET_TITLE, `$defaultTitle`) as Component
      }).build()
   }

   @Internal
   public override fun open(args: List<String>) {
      this.openObjectPopup()
   }

   @Internal
   protected override fun set(input: Any) {
      this.changed = null
      this.default = null
      super.set((T)input)
   }

   @Internal
   public override fun setAndUpdate(input: Any) {
      if (!(input == this.get())) {
         val oldVersion: TomlTable = ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(this.get(), "", (byte)1).get()
         val tVal1: ValidationResult = this.correctEntry((T)input, EntryValidator.ValidationType.STRONG)
         val newVersion: TomlTable = ConfigApiImpl.INSTANCE.serializeToToml$fzzy_config(tVal1.get(), "", (byte)1).get()
         var oldStr: java.lang.String = ""
         var newStr: java.lang.String = ""

         for (var9 in (oldVersion as java.util.Map).entrySet()) {
            val key: java.lang.String = var9.getKey() as java.lang.String
            val oldEl: TomlElement = var9.getValue() as TomlElement
            val newEl: TomlElement = newVersion.get(key) as TomlElement
            if (!(newEl == oldEl)) {
               newStr = "$newStr$key=$newEl "
               oldStr = "$oldStr$key=$oldEl "
            }
         }

         oldStr = StringsKt.trim(oldStr).toString()
         newStr = StringsKt.trim(newStr).toString()
         this.set(tVal1.get())
         this.update(
            (
               if (tVal1.isError())
                  FcText.INSTANCE
                     .translatable("fc.validated_field.update.error", Translatable.translation$default(this, null, 1, null), oldStr, newStr, tVal1.getError())
                  else
                  FcText.INSTANCE.translatable("fc.validated_field.update", Translatable.translation$default(this, null, 1, null), oldStr, newStr)
            ) as Component
         )
      }
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun peekState(): Boolean {
      val c: Boolean = if (this.changed != null) this.changed else this.deserializedChanged(this.getPushedValue(), this.get())
      this.changed = c
      return c
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun isDefault(): Boolean {
      val e: Boolean = if (this.default != null) this.default else !this.deserializedChanged(this.getDefaultValue(), this.get())
      this.default = e
      return e
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun restore() {
      this.reset()
      val var10000: UpdateManager = this.getUpdateManager()
      if (var10000 != null) {
         var10000.addUpdateMessage(
            this,
            FcText.INSTANCE
               .translatable(
                  "fc.validated_field.default",
                  Translatable.translation$default(this, null, 1, null),
                  CollectionsKt.joinToString$default(
                     StringsKt.lines(ConfigApi.serializeConfig(this.getDefaultValue(), ArrayList<>(), (byte)1)),
                     " ",
                     null,
                     null,
                     0,
                     null,
                     { s: java.lang.String ->
                        StringsKt.trim(s).toString() as java.lang.CharSequence
                     },
                     30,
                     null
                  )
               ) as Component
         )
      }
   }

   private fun openObjectPopup() {
      val newThing: Any = this.copyStoredValue()

      var prefix: Any
      try {
         prefix = this.createInstance()
      } catch (var28: java.lang.Throwable) {
         prefix = this.getDefaultValue()
      }

      val var29: java.lang.String = this.getEntryKey()
      val manager: ValidatedAny.ValidatedObjectUpdateManager = ValidatedAny.ValidatedObjectUpdateManager<>(newThing, var29)
      val entries: java.util.List = ArrayList()
      ConfigApiImpl.INSTANCE
         .walk$fzzy_config(
            newThing,
            var29,
            (byte)1,
            { var8: Any, var9: java.lang.String, var10: java.lang.String, thing: Any, var12: KMutableProperty, annotations: java.util.List, globalAnnotations: java.util.List, callback: ConfigApiImpl.WalkCallback ->
               var var10000: java.util.List
               if (thing is EntryFlag) {
                  val context: java.lang.Iterable = EntryFlag.Flag.getEntries() as java.lang.Iterable
                  val target: java.util.Collection = ArrayList()

                  for (`element$iv$iv` in context) {
                     if ((thing as EntryFlag).hasFlag(`element$iv$iv` as EntryFlag.Flag)) {
                        target.add(`element$iv$iv`)
                     }
                  }

                  var10000 = target as java.util.List
               } else {
                  var10000 = EntryFlag.Flag.Companion.NONE
               }

               val flags: java.util.List = CollectionsKt.toMutableList(var10000)
               if (`this$0`.hasFlag(EntryFlag.Flag.SEPARATE)) {
                  flags.add(EntryFlag.Flag.SEPARATE)
               }

               val var27: EntryCreator
               val var33: ConfigApiImplClient.PrepareResult
               if (thing is EntryCreator) {
                  var27 = thing as EntryCreator
                  if (thing is EntryKeyed) {
                     (thing as EntryKeyed).setEntryKey(var10)
                  }

                  (thing as EntryCreator).prepare(var10, `$groups`, annotations, globalAnnotations)
                  var33 = ConfigApiImplClient.INSTANCE
                     .prepare$fzzy_config(
                        thing,
                        ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config(),
                        `$newThing`,
                        `$prefix`,
                        var10,
                        annotations,
                        globalAnnotations,
                        false,
                        flags
                     )
                  } else if (thing != null) {
                  val var29: ObjectRef = ObjectRef()
                  ConfigApiImpl.INSTANCE
                     .drill$fzzy_config(
                        `$newNewThing`,
                        StringsKt.removePrefix(var10, "$`$prefix`."),
                        '.',
                        (byte)1,
                        { var3: Any, var4: java.lang.String, var5: java.lang.String, thing2: Any, drillProp: KMutableProperty, drillAnnotations: java.util.List, var9: java.util.List, var10: ConfigApiImpl.WalkCallback ->
                           val var10001: ValidatedField = `$manager`.basicValidationStrategy(thing2, drillProp.getReturnType(), `$new`, drillAnnotations)
                           `$basicValidation`.element = if (var10001 != null) var10001.instanceEntry() else null
                        }
                     )
                     val var32: ValidatedField = var29.element as ValidatedField
                  if (var29.element as ValidatedField != null) {
                     var32.trySet(thing)
                     var32.setEntryKey(var10)
                     var27 = var32
                     var32.prepare(var10, `$groups`, annotations, globalAnnotations)
                     var33 = ConfigApiImplClient.INSTANCE
                        .prepare$fzzy_config(
                           var32,
                           ConfigApiImplClient.INSTANCE.getPlayerPermissionLevel$fzzy_config(),
                           `$newThing`,
                           `$prefix`,
                           var10,
                           annotations,
                           globalAnnotations,
                           false,
                           flags
                        )
                     } else {
                     var27 = null
                     var33 = ConfigApiImplClient.PrepareResult.Companion.FAIL
                  }
               } else {
                  var27 = null
                  var33 = ConfigApiImplClient.PrepareResult.Companion.FAIL
               }

               if (!var33.fail) {
                  if (var33.cont) {
                     callback.cont()
                  }

                  if (var27 is Updatable) {
                     (var27 as Updatable).setUpdateManager(`$manager`)
                     `$manager`.setUpdatableEntry(var27 as Updatable)
                  }

                  val var30: EntryCreator.CreatorContext = EntryCreator.CreatorContext(
         var10,
         if (`$groups`.isEmpty()) ConfigGroup.Companion.emptyGroups else LinkedList<>(`$groups`),
         false,
         var33.texts,
         annotations,
         var33.actions,
         `$misc`
      )
                  when (ValidatedAny.WhenMappings.$EnumSwitchMapping$0[var33.perms.ordinal()]) {
                     1 -> openObjectPopup$applyToList(EntryCreators.INSTANCE.createNoPermsEntry$fzzy_config(var30, "noPerms"), `$entries`)
                     2 -> openObjectPopup$applyToList(EntryCreators.INSTANCE.createNoPermsEntry$fzzy_config(var30, "outOfGame"), `$entries`)
                     else -> {
                        if (var27 != null) {
                           var10000 = var27.createEntry(var30)
                           if (var10000 != null) {
                              openObjectPopup$applyToList(var10000, `$entries`)
                           }
                        }
                     }
                  }

                  ConfigGroup.Companion.pop$fzzy_config(annotations, `$groups`)
               }
            }
         )
         manager.pushUpdatableStates()
      val spec: DynamicListWidget.ListSpec = DynamicListWidget.ListSpec(21, 15, 0, 2, 0, false, null, 116, null)
      var var10000: java.lang.String = Minecraft.getInstance()
      val searchField: java.lang.Iterable = entries
      val `$this$nullCast$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10))

      for (`item$iv$iv` in searchField) {
         `$this$nullCast$iv`.add((`item$iv$iv` as EntryCreator.Creator).entry)
      }

      var entryList: DynamicListWidget
      entryList = DynamicListWidget(
         var10000, `$this$nullCast$iv` as MutableList<BiFunction<DynamicListWidget, Integer, ? extends DynamicListWidget.Entry>>, 0, 0, 288, 160, spec
      )
      val var10002: Font = Minecraft.getInstance().font
      var30 = NavigableTextFieldWidget(var10002, 94, 20, FcText.INSTANCE.EMPTY)
      var30.setMaxLength(100)
      label46@
      if (SearchConfig.Companion.INSTANCE.willPassSearch()) {
         val var33: Any = Minecraft.getInstance().gui.screen()
         var10000 = (java.lang.String)var33
         if (var33 !is ConfigScreen) {
            var10000 = null
         }

         var10000 = var10000 as ConfigScreen
         if (var10000 as ConfigScreen != null) {
            var10000 = var10000.getCurrentSearch()
            if (var10000 != null) {
               break@label46
            }
         }

         var10000 = ""
      } else {
         var10000 = ""
      }

      var30.setResponder({ s: java.lang.String ->
         openObjectPopup$setColor(`$searchField`, `$entryList`.search(s))
      })
      var30.setValue(var10000)
      var30.setTooltip(Tooltip.create(FcText.INSTANCE.translate("fc.config.search.desc") as Component))
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               PopupWidget.Builder(Translatable.translation$default(this, null, 1, null) as Component, 0, 0, 6, null)
                  .add("list", entryList as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
                  .add("search", var30 as LayoutElement, LayoutWidget.Position.Impl.BELOW, LayoutWidget.Position.Impl.ALIGN_LEFT)
                  .add("revert", CustomButtonWidget.Companion.builder(FcText.INSTANCE.translate("fc.button.revert") as Component, { it: CustomButtonWidget ->
                     `$manager`.revert()
                  }).size(93, 20).activeSupplier({ 
                     `$manager`.hasChanges()
                  }).build() as LayoutElement, LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
                  .add("restore", CustomButtonWidget.Companion.builder(FcText.INSTANCE.translate("fc.button.restore") as Component, { it: CustomButtonWidget ->
                     `$manager`.restore("")
                  }).size(93, 20).activeSupplier({ 
                     `$manager`.hasRestores("")
                  }).build() as LayoutElement, LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE),
               null,
               null,
               0,
               7,
               null
            )
            .onClose({ 
               `$manager`.apply(true)
               if (`$manager`.hasChanges()) {
                  `this$0`.setAndUpdate(`$newThing`)
               }
            })
            .build(),
         null,
         null,
         6,
         null
      )
   }

   @Internal
   public override fun translationKey(): String {
      val var1: Any = this.getStoredValue()
      val var10000: Translatable = var1 as? Translatable
      if ((var1 as? Translatable) != null) {
         val var6: java.lang.String = var10000.translationKey()
         if (var6 != null) {
            val var5: Any = this.getStoredValue()
            val var7: java.lang.String = if ((var5 as? Translatable) != null && (var5 as? Translatable).hasTranslation()) var6 else null
            if (var7 != null) {
               return var7
            }
         }
      }

      return super.translationKey()
   }

   @Internal
   public override fun descriptionKey(): String {
      val var1: Any = this.getStoredValue()
      val var10000: Translatable = var1 as? Translatable
      if ((var1 as? Translatable) != null) {
         val var6: java.lang.String = var10000.descriptionKey()
         if (var6 != null) {
            val var5: Any = this.getStoredValue()
            val var7: java.lang.String = if ((var5 as? Translatable) != null && (var5 as? Translatable).hasDescription()) var6 else null
            if (var7 != null) {
               return var7
            }
         }
      }

      return super.descriptionKey()
   }

   @Internal
   public override fun prefixKey(): String {
      val var1: Any = this.getStoredValue()
      val var10000: Translatable = var1 as? Translatable
      if ((var1 as? Translatable) != null) {
         val var6: java.lang.String = var10000.prefixKey()
         if (var6 != null) {
            val var5: Any = this.getStoredValue()
            val var7: java.lang.String = if ((var5 as? Translatable) != null && (var5 as? Translatable).hasPrefix()) var6 else null
            if (var7 != null) {
               return var7
            }
         }
      }

      return super.prefixKey()
   }

   @Internal
   public override fun provideTranslation(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var9: Any = var10000.name
         if (var9 != null) {
            var var10: MutableComponent = (MutableComponent)var9
            if (var9 !is MutableComponent) {
               var10 = null
            }

            var10 = var10
            if (var10 != null) {
               return var10
            }
         }
      }

      val `$this$nullCast$iv`: Any = this.getStoredValue()
      var var12: Any = `$this$nullCast$iv`
      if (`$this$nullCast$iv` !is Translatable) {
         var12 = null
      }

      var var14: MutableComponent = if (var12 as Translatable != null) (var12 as Translatable).translationOrNull(fallback) else null
      if (var14 == null) {
         val var13: FcText = FcText.INSTANCE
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

         var14 = var13.translatableWithFallback(var10001, var10002)
      }

      return var14
   }

   @Internal
   public override fun provideDescription(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var6: Any = var10000.desc
         if (var6 != null) {
            var var7: MutableComponent = (MutableComponent)var6
            if (var6 !is MutableComponent) {
               var7 = null
            }

            var7 = var7
            if (var7 != null) {
               return var7
            }
         }
      }

      val `$this$nullCast$iv`: Any = this.getStoredValue()
      var var9: Any = `$this$nullCast$iv`
      if (`$this$nullCast$iv` !is Translatable) {
         var9 = null
      }

      var var11: MutableComponent = if (var9 as Translatable != null) (var9 as Translatable).descriptionOrNull(fallback) else null
      if (var11 == null) {
         val var10: FcText = FcText.INSTANCE
         val var10001: java.lang.String = this.descriptionKey()
         var var10002: java.lang.String = fallback
         if (fallback == null) {
            var10002 = ""
         }

         var11 = var10.translatableWithFallback(var10001, var10002)
      }

      return var11
   }

   @Internal
   public override fun providePrefix(fallback: String?): MutableComponent {
      val var10000: Translatable.Result = Translatable.Utils.getScopedResult(this.getEntryKey())
      if (var10000 != null) {
         val var6: Any = var10000.prefix
         if (var6 != null) {
            var var7: MutableComponent = (MutableComponent)var6
            if (var6 !is MutableComponent) {
               var7 = null
            }

            var7 = var7
            if (var7 != null) {
               return var7
            }
         }
      }

      val `$this$nullCast$iv`: Any = this.getStoredValue()
      var var9: Any = `$this$nullCast$iv`
      if (`$this$nullCast$iv` !is Translatable) {
         var9 = null
      }

      var var11: MutableComponent = if (var9 as Translatable != null) (var9 as Translatable).prefixOrNull(fallback) else null
      if (var11 == null) {
         val var10: FcText = FcText.INSTANCE
         val var10001: java.lang.String = this.prefixKey()
         var var10002: java.lang.String = fallback
         if (fallback == null) {
            var10002 = ""
         }

         var11 = var10.translatableWithFallback(var10001, var10002)
      }

      return var11
   }

   @Internal
   public override fun hasTranslation(): Boolean {
      val var1: Any = this.getStoredValue()
      val var10000: Translatable = var1 as? Translatable
      val var4: Boolean
      if ((var1 as? Translatable) != null) {
         val it: Boolean = var10000.hasTranslation()
         var4 = !it && super.hasTranslation() || it
      } else {
         var4 = super.hasTranslation()
      }

      return var4
   }

   @Internal
   public override fun hasDescription(): Boolean {
      val var1: Any = this.getStoredValue()
      val var10000: Translatable = var1 as? Translatable
      val var4: Boolean
      if ((var1 as? Translatable) != null) {
         val it: Boolean = var10000.hasDescription()
         var4 = !it && super.hasDescription() || it
      } else {
         var4 = super.hasDescription()
      }

      return var4
   }

   @Internal
   public override fun hasPrefix(): Boolean {
      val var1: Any = this.getStoredValue()
      val var10000: Translatable = var1 as? Translatable
      val var4: Boolean
      if ((var1 as? Translatable) != null) {
         val it: Boolean = var10000.hasPrefix()
         var4 = !it && super.hasPrefix() || it
      } else {
         var4 = super.hasPrefix()
      }

      return var4
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset {
      return Decorated.DecoratedOffset(TextureDeco.INSTANCE.DECO_OBJECT, 2, 2)
   }

   @Internal
   public override fun createEntry(context: CreatorContext): List<Creator> {
      val var10000: EntrySearcher.SearchProvider = EntrySearcher.SearchProvider
      var var10002: Any = context.misc.get(EntryCreators.INSTANCE.CONFIG)
      if (var10002 == null) {
         var10002 = ""
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var10002, this.get(), context.scope, context.client)
      return CollectionsKt.listOf(EntryCreator.Creator(context.scope, context.texts, { listWidget: DynamicListWidget, var4: Int ->
         val contentBuilder: ConfigEntry.ContentBuilder = ConfigEntry.ContentBuilder(`$context`)
         contentBuilder.contextActions(`this$0`.contextActionBuilder(`$context`))
         `this$0`.contentBuilder(`$context`).apply(contentBuilder)
         contentBuilder.searchResults(`$searchProvider`)
         ConfigEntry(listWidget, contentBuilder.build(), `$context`.texts)
      }))
   }

   @Internal
   public override fun searchEntry(config: Any, scope: String, client: Boolean): Function<String, List<Result>> {
      return EntrySearcher.SearchProvider(config, this.get(), scope, client)
   }

   @Internal
   public override fun actions(): Set<Action> {
      return ConfigApiImpl.INSTANCE.getActions$fzzy_config(this.getStoredValue(), (byte)1)
   }

   @Internal
   public override fun changeActions(): Set<Action> {
      val var10000: Any = this.getPushedValue()
      if (var10000 == null) {
         return SetsKt.emptySet()
      } else {
         val classAction: Action = ConfigApiImpl.INSTANCE.getAction$fzzy_config((this.getStoredValue().getClass()::class).getAnnotations())
         val propActions: SortedSet = SetsKt.sortedSetOf(arrayOfNulls(0))
         ConfigApiImpl.INSTANCE
            .biWalk$fzzy_config(
               this.getStoredValue(),
               (T)var10000,
               "",
               (byte)1,
               { stored: Any, pushed: Any, var4: java.lang.String, var5: java.lang.String, var6: Any, var7: Any, var8: KMutableProperty, var9: KMutableProperty, annotations: java.util.List, var11: java.util.List ->
                  if (stored is EntryDeserializer && stored is Supplier) {
                     if ((stored as EntryDeserializer).deserializedChanged((stored as Supplier).get(), (pushed as Supplier).get())) {
                        val var13: Action = ConfigApiImpl.INSTANCE.requiredAction$fzzy_config(annotations, `$classAction`)
                        if (var13 != null) {
                           `$propActions`.add(var13)
                        }
                     }
                  } else if (!(stored == pushed)) {
                     val action: Action = ConfigApiImpl.INSTANCE.requiredAction$fzzy_config(annotations, `$classAction`)
                     if (action != null) {
                        `$propActions`.add(action)
                     }
                  }
               }
            )
            return propActions
      }
   }

   @Internal
   public override fun continueWalk(): Boolean {
      return true
   }

   public override fun delegateClass(): KClass<*> {
      return this.getStoredValue().getClass()::class
   }

   public override fun toString(): String {
      return "Validated Any[value=${CollectionsKt.joinToString$default(
         StringsKt.lines(
            ConfigApiImpl.serializeConfig$fzzy_config$default(ConfigApiImpl.INSTANCE, this.get(), "", (byte)1, null, 8, null).get() as java.lang.CharSequence
         ),
         " ",
         null,
         null,
         0,
         null,
         { s: java.lang.String ->
            StringsKt.trim(s).toString() as java.lang.CharSequence
         },
         30,
         null
      )}, validation=per contained member validation]"
   }

   @JvmStatic
   fun MutableList<EntryCreator.Creator>.`openObjectPopup$applyToList`(functionList: MutableList<EntryCreator.Creator>) {
      functionList.addAll(`$this$openObjectPopup_u24applyToList`)
   }

   @JvmStatic
   fun `openObjectPopup$setColor`(searchField: NavigableTextFieldWidget, entries: Int) {
      if (entries > 0) {
         searchField.setTextColor(-1)
      } else {
         searchField.setTextColor(-43691)
      }
   }

   private class ValidatedObjectUpdateManager<T>(thing: Any, key: String) : BaseUpdateManager {
      private final val thing: Any
      private final val key: String
      private final val updatableEntries: MutableMap<String, Updatable>

      init {
         this.thing = (T)thing
         this.key = key
         this.updatableEntries = HashMap<>()
      }

      public fun setUpdatableEntry(entry: Updatable) {
         this.updatableEntries.put(entry.getEntryKey(), entry)
      }

      public fun pushUpdatableStates() {
         for (updatable in this.updatableEntries.values()) {
            updatable.pushState()
         }
      }

      public override fun restoreCount(scope: String): Int {
         var count: Int = 0
         val var3: java.util.Iterator = this.updatableEntries.entrySet().iterator()

         while (var3.hasNext()) {
            if (!((var3.next() as Entry).getValue() as Updatable).isDefault()) {
               count++
            }
         }

         return count
      }

      public override fun restore(scope: String) {
         val var2: java.util.Iterator = this.updatableEntries.entrySet().iterator()

         while (var2.hasNext()) {
            ((var2.next() as Entry).getValue() as Updatable).restore()
         }
      }

      public override fun apply(final: Boolean) {
         if (!this.getUpdateMap().isEmpty()) {
            ConfigApiImpl.INSTANCE
               .walk$fzzy_config(
                  this.thing,
                  this.key,
                  (byte)1,
                  { walkable: Any, var2: java.lang.String, var3: java.lang.String, thing: Any, prop: KMutableProperty, var6: java.util.List, var7: java.util.List, var8: ConfigApiImpl.WalkCallback ->
                     if (thing !is Updatable || thing !is me.fzzyhmstrs.fzzy_config.entry.Entry) {
                        val update: Updatable = `this$0`.getUpdate(var3)
                        if (update != null && update is Supplier) {
                           try {
                              prop.getSetter().call(arrayOf(walkable, (update as Supplier).get()))
                           } catch (var11: java.lang.Throwable) {
                              FC.INSTANCE.LOGGER.error("Error pushing update to simple property [$var3]", var11)
                           }
                        }
                     }
                  }
               )
            }
      }
   }
}
