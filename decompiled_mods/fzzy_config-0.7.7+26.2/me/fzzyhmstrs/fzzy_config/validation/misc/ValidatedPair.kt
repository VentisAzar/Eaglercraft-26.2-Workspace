package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.UnaryOperator
import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.entry.Entry
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.entry.EntryWidget
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator.ValidationType
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry
import me.fzzyhmstrs.fzzy_config.screen.entry.ConfigEntry.ContentBuilder
import me.fzzyhmstrs.fzzy_config.screen.widget.LabelWrappedWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlNull
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import org.jetbrains.annotations.ApiStatus.Internal

public open class ValidatedPair<A, B> @JvmOverloads  public constructor(defaultValue: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>,
   leftHandler: Entry<Any, *>,
   rightHandler: Entry<Any, *>,
   layoutStyle: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.LayoutStyle = ValidatedPair.LayoutStyle.SIDE_BY_SIDE
) : ValidatedField(defaultValue, null, 2) {
   private final val leftHandler: Entry<Any, *>
   private final val rightHandler: Entry<Any, *>
   private final val layoutStyle: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.LayoutStyle
   private final val lock: AtomicBoolean
   private final var leftLabel: Component?
   private final var rightLabel: Component?

   init {
      this.leftHandler = leftHandler
      this.rightHandler = rightHandler
      this.layoutStyle = layoutStyle
      this.lock = AtomicBoolean(false)
      this.leftHandler.listenToEntry({ e: Entry ->
         if (!`this$0`.lock.get()) {
            `this$0`.onLeftChanged(e)
            `this$0`.accept(`this$0`.getStoredValue().withLeft((A)e.get()))
         }
      })
      this.rightHandler.listenToEntry({ e: Entry ->
         if (!`this$0`.lock.get()) {
            `this$0`.onRightChanged(e)
            `this$0`.accept(`this$0`.getStoredValue().withRight((B)e.get()))
         }
      })
   }

   public open fun onLeftChanged(left: Entry<Any, *>) {
   }

   public open fun onRightChanged(right: Entry<Any, *>) {
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>
      > {
      var table: ValidationResult
      try {
         val var10: TomlTable = TomlElementKt.asTomlTable(toml)
         val e: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing pair $fieldName")
         var var10000: TomlElement = var10.get("left") as TomlElement
         if (var10000 == null) {
            var10000 = TomlNull.INSTANCE as TomlElement
         }

         var10000 = var10.get("right") as TomlElement
         if (var10000 == null) {
            var10000 = TomlNull.INSTANCE as TomlElement
         }

         table = ValidationResult.Companion
            .ofMutable(
               ValidatedPair.Tuple<>(
                  ValidationResult.Companion.attachTo(this.leftHandler.deserializeEntry(var10000, "$fieldName.left", (byte)65), e).get(),
                  ValidationResult.Companion.attachTo(this.rightHandler.deserializeEntry(var10000, "$fieldName.right", (byte)65), e).get()
               ),
               e
            )
         } catch (var9: java.lang.Throwable) {
         table = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing pair [$fieldName]", var9)
         }

      return table
   }

   @Internal
   public open fun serialize(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>): ValidationResult<TomlElement> {
      val builder: TomlTableBuilder = TomlTableBuilder(0, 1, null)
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing pair")
      val aElement: ValidationResult = ValidationResult.Companion.attachTo(this.leftHandler.serializeEntry((A)input.left, (byte)1), errors)
      val bElement: ValidationResult = ValidationResult.Companion.attachTo(this.rightHandler.serializeEntry((B)input.right, (byte)1), errors)
      TomlTableBuilder.element$default(builder, "left", aElement.get() as TomlElement, null, 4, null)
      TomlTableBuilder.element$default(builder, "right", bElement.get() as TomlElement, null, 4, null)
      return ValidationResult.Companion.ofMutable(builder.build(), errors)
   }

   @Internal
   public open fun correctEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>, type: ValidationType): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>
      > {
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Pair correction found errors")
      return ValidationResult.Companion
         .ofMutable(
            ValidatedPair.Tuple<>(
               ValidationResult.Companion.attachTo(this.leftHandler.correctEntry((A)input.left, type), errors).get(),
               ValidationResult.Companion.attachTo(this.rightHandler.correctEntry((B)input.right, type), errors).get()
            ),
            errors
         )
      }

   @Internal
   public open fun validateEntry(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>, type: ValidationType): ValidationResult<
         me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>
      > {
      val errors: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Pair validation found errors")
      ValidationResult.Companion.attachTo(this.leftHandler.validateEntry((A)input.left, type), errors)
      ValidationResult.Companion.attachTo(this.rightHandler.validateEntry((B)input.right, type), errors)
      return ValidationResult.Companion.ofMutable(input, errors)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>>): AbstractWidget {
      val left: AbstractWidget = this.wrap(EntryWidget.widgetEntry$default(this.leftHandler, null, 1, null), this.leftLabel, "left")
      val right: AbstractWidget = this.wrap(EntryWidget.widgetEntry$default(this.rightHandler, null, 1, null), this.rightLabel, "right")
      if (this.layoutStyle === ValidatedPair.LayoutStyle.SIDE_BY_SIDE) {
         left.setWidth(53)
         right.setWidth(53)
      }

      val layout: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).build()
      layout.add("left", left as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT)
      if (this.layoutStyle === ValidatedPair.LayoutStyle.SIDE_BY_SIDE) {
         layout.add(
            "right",
            right as LayoutElement,
            LayoutWidget.Position.Impl.RIGHT,
            LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY,
            LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
         )
      } else {
         layout.add("right", right as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT, LayoutWidget.Position.Impl.BELOW)
      }

      return LayoutClickableWidget(0, 0, 110, 40, layout)
   }

   public open fun instanceEntry(): ValidatedPair<Any, Any> {
      return ValidatedField.copyProvidersTo(
         this as ValidatedField<ValidatedPair.Tuple<A, B>>,
         ValidatedPair<>(
            ValidatedPair.Tuple<>(
               this.leftHandler.copyValue((this.getStoredValue() as ValidatedPair.Tuple).left),
               this.rightHandler.copyValue((this.getStoredValue() as ValidatedPair.Tuple).right)
            ),
            this.leftHandler,
            this.rightHandler,
            this.layoutStyle
         )
      )
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input !is ValidatedPair.Tuple) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = this.validateEntry(input as ValidatedPair.Tuple<A, B>, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<
         Any,
         Any
      > {
      return ValidatedPair.Tuple<>(this.leftHandler.copyValue((A)input.left), this.rightHandler.copyValue((B)input.right))
   }

   @Internal
   protected open fun set(input: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any>) {
      super.set(input)
      this.lock.set(true)
      this.leftHandler.accept((A)input.left)
      this.rightHandler.accept((B)input.right)
      this.lock.set(false)
   }

   @Internal
   protected override fun contentBuilder(context: CreatorContext): UnaryOperator<ContentBuilder> {
      return { contentBuilder: ConfigEntry.ContentBuilder ->
         contentBuilder.layoutContent(
            { contentLayout: LayoutWidget ->
               val w: Int = if (`this$0`.layoutStyle === ValidatedPair.LayoutStyle.SIDE_BY_SIDE)
                  (contentLayout.getWidth() - contentLayout.getGeneralHorizontalSpacing()) / 2
                  else
                  contentLayout.getWidth()
                  val left: AbstractWidget = `this$0`.wrap(EntryWidget.widgetEntry$default(`this$0`.leftHandler, null, 1, null), `this$0`.leftLabel, "left")
               val right: AbstractWidget = `this$0`.wrap(EntryWidget.widgetEntry$default(`this$0`.rightHandler, null, 1, null), `this$0`.rightLabel, "right")
               left.setWidth(w)
               right.setWidth(w)
               contentLayout.add("left", left as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT)
               if (`this$0`.layoutStyle === ValidatedPair.LayoutStyle.SIDE_BY_SIDE)
                  contentLayout.add(
                     "right",
                     right as LayoutElement,
                     LayoutWidget.Position.Impl.RIGHT,
                     LayoutWidget.Position.Impl.POSITION_RIGHT_OF_AND_JUSTIFY,
                     LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
                  )
                  else
                  contentLayout.add("right", right as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT, LayoutWidget.Position.Impl.BELOW)
               }
         )
         val deco: Decorated.DecoratedOffset = `this$0`.entryDeco()
         if (deco != null) {
            contentBuilder.decoration(deco.decorated, deco.offsetX, deco.offsetY)
         }

         contentBuilder
      }
   }

   private fun AbstractWidget.wrap(label: Component?, side: String): AbstractWidget {
      return if (label == null)
         LabelWrappedWidget(`$this$wrap`, FcText.INSTANCE.translate("fc.validated_field.pair.$side") as Component, false)
         else
         LabelWrappedWidget(`$this$wrap`, label, false, 4, null)
      }

   public override fun toString(): String {
      return "Validated Pair[value=${this.getStoredValue()}, leftHandler=${this.leftHandler}, rightHandler=${this.rightHandler}]"
   }

   @JvmOverloads
   open fun ValidatedPair(defaultValue: ValidatedPair.Tuple<A, B>, leftHandler: Entry<A, *>, rightHandler: Entry<B, *>) {
      this(defaultValue, leftHandler, rightHandler, null, 8, null)
   }

   @Internal
   public companion object {
      @JvmOverloads
      public fun <A, E : Entry<A, E>> of(
         handler: Entry<A, E>,
         defaultValue: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<A, A> = ValidatedPair.Tuple(
               handler.copyValue(handler.get()), handler.copyValue(handler.get())
            ),
         layoutStyle: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.LayoutStyle = ValidatedPair.LayoutStyle.SIDE_BY_SIDE
      ): ValidatedPair<A, A> {
         return ValidatedPair<>(defaultValue, handler.instanceEntry(), handler.instanceEntry(), layoutStyle)
      }

      public fun <F : ValidatedPair<*, *>> F.withLabels(leftLabel: Component, rightLabel: Component): F {
         `$this$withLabels`.leftLabel = leftLabel
         `$this$withLabels`.rightLabel = rightLabel
         return (F)`$this$withLabels`
      }

      @JvmOverloads
      fun <A, E extends Entry<A, E>> of(handler: Entry<A, E>, defaultValue: ValidatedPair.Tuple<A, A>): ValidatedPair<A, A> {
         of$default(this, handler, defaultValue, null, 4, null)
      }

      @JvmOverloads
      fun <A, E extends Entry<A, E>> of(handler: Entry<A, E>): ValidatedPair<A, A> {
         of$default(this, handler, null, null, 6, null)
      }
   }

   public enum class LayoutStyle {
      SIDE_BY_SIDE,
      STACKED;

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedPair.LayoutStyle> {
         $ENTRIES
      }
   }

   public data class Tuple<X, Y>(left: Any, right: Any) {
      public final val left: Any
      public final val right: Any
      private final var side: Boolean?

      init {
         this.left = (X)left
         this.right = (Y)right
      }

      private constructor(left: Any, right: Any, side: Boolean) : this((X)left, (Y)right) {
         this.side = side
      }

      public fun withLeft(newLeft: Any): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any> {
         return ValidatedPair.Tuple<>((X)newLeft, this.right, false)
      }

      public fun withRight(newRight: Any): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any> {
         return ValidatedPair.Tuple<>(this.left, (Y)newRight, true)
      }

      public fun lastSide(): Boolean? {
         return this.side
      }

      public operator fun component1(): Any {
         return this.left
      }

      public operator fun component2(): Any {
         return this.right
      }

      public fun copy(left: Any = this.left, right: Any = this.right): me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedPair.Tuple<Any, Any> {
         return ValidatedPair.Tuple<>((X)left, (Y)right)
      }

      public override fun toString(): String {
         return "Tuple(left=${this.left}, right=${this.right})"
      }

      public override fun hashCode(): Int {
         return (if (this.left == null) 0 else this.left.hashCode()) * 31 + (if (this.right == null) 0 else this.right.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         label28@
         if (this === other) {
            return true
         } else {
            return other is ValidatedPair.Tuple && this.left == (other as ValidatedPair.Tuple).left && this.right == (other as ValidatedPair.Tuple).right
         }
      }
   }
}
