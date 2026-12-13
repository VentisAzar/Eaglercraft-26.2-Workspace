package me.fzzyhmstrs.fzzy_config.validation.misc

import com.mojang.serialization.DataResult
import java.util.Locale
import java.util.function.BooleanSupplier
import java.util.function.Supplier
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.RenderUtil
import me.fzzyhmstrs.fzzy_config.util.TomlOps
import me.fzzyhmstrs.fzzy_config.util.TriState
import me.fzzyhmstrs.fzzy_config.util.TriStateProvider
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.TomlLiteral.Type
import org.jetbrains.annotations.ApiStatus.Internal

public open class ValidatedTriState @JvmOverloads  public constructor(defaultValue: TriState,
      widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedTriState.WidgetType = ValidatedTriState.WidgetType.SIDE_BY_SIDE
   ) : ValidatedField(defaultValue, null, 2),
   TriStateProvider {
   private final val widgetType: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedTriState.WidgetType

   init {
      this.widgetType = widgetType
   }

   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<TriState> {
      try {
         if (toml is TomlLiteral && (toml as TomlLiteral).getType() === Type.Boolean) {
            return ValidationResult.Companion.success(TriState.Companion.of(TomlElementKt.toBoolean(toml as TomlLiteral)))
         } else {
            val result: DataResult = TriState.Companion.CODEC.parse(TomlOps.Companion.INSTANCE, toml)
            val var10000: ValidationResult.Companion = ValidationResult.Companion
            return var10000.mapDataResult(result, this.getStoredValue())
         }
      } catch (var5: java.lang.Throwable) {
         return ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing TriState [$fieldName]", var5)
         }
   }

   @Internal
   public open fun serialize(input: TriState): ValidationResult<TomlElement> {
      val result: DataResult = TriState.Companion.CODEC.encodeStart(TomlOps.Companion.INSTANCE, input)
      val var10000: ValidationResult.Companion = ValidationResult.Companion
      return var10000.mapDataResult(result, TomlElementKt.TomlLiteral(input.getSerializedName()))
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         try {
            val var10001: java.lang.String = input.toUpperCase(Locale.ROOT)
            this.setAndUpdate(TriState.valueOf(var10001))
         } catch (var3: Exception) {
         }
      }
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<TriState>): AbstractWidget {
      var var10000: AbstractWidget
      when (ValidatedTriState.WhenMappings.$EnumSwitchMapping$0[this.widgetType.ordinal()]) {
         1 -> {
            val t: ValidatedTriState.SideBySideWidget = ValidatedTriState.SideBySideWidget(
               TriState.TRUE, { c: GuiGraphicsExtractor, x: Int, y: Int, w: Int, h: Int ->
                  RenderUtil.INSTANCE.drawTex(c, TextureIds.INSTANCE.ENTRY_OK, x + w / 2 - 10, y + h / 2 - 10, 20, 20)
                  Unit.INSTANCE
               }, { c: GuiGraphicsExtractor, x: Int, y: Int, w: Int, h: Int ->
                  RenderUtil.INSTANCE.drawTex(c, TextureIds.INSTANCE.ENTRY_OK_DISABLED, x + w / 2 - 10, y + h / 2 - 10, 20, 20)
                  Unit.INSTANCE
               }
            )
            t.setWidth(37)
            val d: ValidatedTriState.SideBySideWidget = ValidatedTriState.SideBySideWidget(TriState.DEFAULT, null, null, 6, null)
            d.setWidth(36)
            val f: ValidatedTriState.SideBySideWidget = ValidatedTriState.SideBySideWidget(
               TriState.FALSE, { c: GuiGraphicsExtractor, x: Int, y: Int, w: Int, h: Int ->
                  RenderUtil.INSTANCE.drawTex(c, TextureIds.INSTANCE.ENTRY_NO, x + w / 2 - 10, y + h / 2 - 10, 20, 20)
                  Unit.INSTANCE
               }, { c: GuiGraphicsExtractor, x: Int, y: Int, w: Int, h: Int ->
                  RenderUtil.INSTANCE.drawTex(c, TextureIds.INSTANCE.ENTRY_NO_DISABLED, x + w / 2 - 10, y + h / 2 - 10, 20, 20)
                  Unit.INSTANCE
               }
            )
            f.setWidth(37)
            val layout: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).clampWidth(110).build()
            layout.add("true", t as LayoutElement, LayoutWidget.Position.Impl.ALIGN_LEFT)
            layout.add("default", d as LayoutElement, LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
            layout.add("false", f as LayoutElement, LayoutWidget.Position.Impl.RIGHT, LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE)
            var10000 = LayoutClickableWidget(0, 0, 110, 20, layout)
         }
         2 -> var10000 = ValidatedTriState.CyclingOptionsWidget()
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public open fun instanceEntry(): ValidatedTriState {
      return ValidatedField.copyProvidersTo(this as ValidatedField<TriState>, ValidatedTriState(this.getDefaultValue(), null, 2, null))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input == null) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = input.getClass() == TriState::class.java && this.validateEntry(input as TriState, EntryValidator.ValidationType.STRONG).isValid()
         } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public override fun getAsBoolean(): Boolean {
      return this.getStoredValue().getAsBoolean()
   }

   public override fun getBoxed(): Boolean? {
      return this.getStoredValue().getBoxed()
   }

   public override fun orElse(value: Boolean): Boolean {
      return this.getStoredValue().orElse(value)
   }

   public override fun orElseGet(supplier: BooleanSupplier): Boolean {
      return this.getStoredValue().orElseGet(supplier)
   }

   public override fun orElseGet(supplier: Supplier<Boolean>): Boolean {
      return this.getStoredValue().orElseGet(supplier)
   }

   public override fun validate(input: Boolean): Boolean {
      return this.getStoredValue().validate(input)
   }

   public override fun toString(): String {
      return "Validated TriState[value=${this.getStoredValue()}]"
   }

   public override fun deserializedChanged(old: Any?, new: Any?): Boolean {
      return super.deserializedChanged(old, var2)
   }

   @JvmOverloads
   open fun ValidatedTriState(defaultValue: TriState) {
      this(defaultValue, null, 2, null)
   }

   @SourceDebugExtension(["SMAP\nValidatedTriState.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedTriState.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState$CyclingOptionsWidget\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,297:1\n1#2:298\n*E\n"])
   private inner class CyclingOptionsWidget : CustomPressableWidget {
      init {
         val it: TriState = ValidatedTriState.this.get()
         super(0, 0, 110, 20, FcText.INSTANCE.transLit(it, it.getSerializedName()) as Component)
         val var11: Component = FcText.INSTANCE.descLit(ValidatedTriState.this, "")
         val itx: Component = if (!(var11.getString() == "")) var11 else null
         if (itx != null) {
            this.setTooltip(Tooltip.create(itx))
         }
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val it: TriState = ValidatedTriState.this.get()
         return FcText.INSTANCE.transLit(it, it.getSerializedName())
      }

      public override fun onPress() {
         val var3: Int = TriState.getEntries().indexOf(ValidatedTriState.this.get()) + 1
         val var10000: Int = if (var3.intValue() < TriState.getEntries().size()) var3 else null
         val newConst: TriState = TriState.getEntries().get(var10000 ?: 0) as TriState
         this.message = FcText.INSTANCE.transLit(newConst, newConst.getSerializedName()) as Component
         val var9: Component = FcText.INSTANCE.descLit(newConst, "")
         val itx: Component = if (!(var9.getString() == "")) var9 else null
         if (itx != null) {
            this.setTooltip(Tooltip.create(itx))
         }

         ValidatedTriState.this.accept(newConst)
      }
   }

   private inner class SideBySideWidget(state: TriState,
      enabledRender: (GuiGraphicsExtractor, Int, Int, Int, Int) -> Unit = ...,
      disabledRender: (GuiGraphicsExtractor, Int, Int, Int, Int) -> Unit = ...
   ) : CustomPressableWidget(0, 0, 110, 20, FcText.INSTANCE.EMPTY) {
      private final val state: TriState
      private final val enabledRender: (GuiGraphicsExtractor, Int, Int, Int, Int) -> Unit
      private final val disabledRender: (GuiGraphicsExtractor, Int, Int, Int, Int) -> Unit
      protected open val textures: TextureProvider

      public final var choiceSelected: Boolean
         internal set

      init {
         this.state = state
         this.enabledRender = enabledRender
         this.disabledRender = disabledRender
         this.setTooltip(Tooltip.create(FcText.INSTANCE.descLit(this.state, this.state.getSerializedName())))
         this.textures = TextureSet.Quad(
            CustomPressableWidget.getTex(),
            CustomPressableWidget.getDisabled(),
            CustomPressableWidget.getHighlighted(),
            Fzzy_configKt.fcId("widget/button_disabled_highlighted")
         )
         this.choiceSelected = this.state === ValidatedTriState.this.get()
      }

      public override fun renderBackground(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         this.choiceSelected = this.state === ValidatedTriState.this.get()
         RenderUtil.INSTANCE.drawNineSlice(context, this.textures.get(this.choiceSelected, this.isHoveredOrFocused()), x, y, width, height, this.alpha)
      }

      public override fun renderCustom(context: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, mouseX: Int, mouseY: Int, delta: Float) {
         if (this.choiceSelected) {
            this.enabledRender(context, x, y, width, height)
         } else {
            this.disabledRender(context, x, y, width, height)
         }
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val m: MutableComponent = FcText.INSTANCE.transLit(this.state, this.state.getSerializedName())
         return if (this.choiceSelected)
            FcText.INSTANCE.translatable("fc.validated_field.choice_set.selected", m)
            else
            FcText.INSTANCE.translatable("fc.validated_field.choice_set.deselected", m)
         }

      public override fun onPress() {
         ValidatedTriState.this.accept(this.state)
      }
   }

   public enum class WidgetType {
      SIDE_BY_SIDE,
      CYCLING;

      @JvmStatic
      fun getEntries(): EnumEntries<ValidatedTriState.WidgetType> {
         $ENTRIES
      }
   }
}
