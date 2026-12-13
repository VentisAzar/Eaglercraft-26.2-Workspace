package me.fzzyhmstrs.fzzy_config.validation.misc

import java.util.ArrayList
import java.util.Arrays
import java.util.Vector
import java.util.Map.Entry
import java.util.function.BooleanSupplier
import java.util.function.Function
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import me.fzzyhmstrs.fzzy_config.entry.EntryDelegate
import me.fzzyhmstrs.fzzy_config.entry.EntryOpener
import me.fzzyhmstrs.fzzy_config.entry.EntryCreator.CreatorContext
import me.fzzyhmstrs.fzzy_config.entry.EntryFlag.Flag
import me.fzzyhmstrs.fzzy_config.result.ResultProvider
import me.fzzyhmstrs.fzzy_config.screen.context.ContextAction
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.SpriteDecorated
import me.fzzyhmstrs.fzzy_config.screen.decoration.Decorated.DecoratedOffset
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.TooltipChild
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.CharEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.KeyEvent
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomWidget.MouseEvent
import me.fzzyhmstrs.fzzy_config.updates.UpdateManager
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.client.gui.ComponentPath
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority
import net.minecraft.client.gui.navigation.FocusNavigationEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import org.jetbrains.annotations.ApiStatus.Internal

@SourceDebugExtension(["SMAP\nValidatedCondition.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedCondition.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedCondition\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,614:1\n31#2:615\n1#3:616\n*S KotlinDebug\n*F\n+ 1 ValidatedCondition.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedCondition\n*L\n111#1:615\n*E\n"])
public open class ValidatedCondition<T> internal constructor(delegate: ValidatedField<Any>, fallback: Supplier<Any>) : ValidatedMapped<T, T>, EntryDelegate {
   private final val fallback: Supplier<Any>
   internal final var conditions: Vector<me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition.Condition>
   private final var singleFailText: Component?
   private final var pluralFailText: Component?

   init {
      val var10002: Function = Function.identity()
      val var10003: Function = Function.identity()
      super(delegate, var10002, var10003, null, 8, null)
      this.fallback = fallback
      if (delegate === this.fallback) {
         throw IllegalStateException("Can't use the conditional delegate as it's own fallback")
      } else {
         this.conditions = Vector<>(2)
      }
   }

   public override fun instanceEntry(): ValidatedField<Any> {
      val condition: ValidatedCondition = ValidatedCondition<>(this.getDelegate().instanceEntry(), this.fallback)
      condition.conditions = this.conditions
      condition.singleFailText = (if (this.singleFailText != null) this.singleFailText.copy() else null) as Component
      condition.pluralFailText = (if (this.pluralFailText != null) this.pluralFailText.copy() else null) as Component
      return condition
   }

   public override fun copyValue(input: Any): Any {
      return this.getDelegate().copyValue((T)input)
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<Any>): AbstractWidget {
      return ValidatedCondition.ConditionalActiveButtonWidget(110, 20, { 
         `this$0`.checkConditions()
      }, { 
         `this$0`.conditionFailMessages()
      }, this.getDelegate().widgetEntry(choicePredicate))
   }

   @Internal
   public override fun open(args: List<String>) {
      val `$this$nullCast$iv`: Any = this.getDelegate()
      var var10000: EntryOpener = (EntryOpener)`$this$nullCast$iv`
      if (`$this$nullCast$iv` !is EntryOpener) {
         var10000 = null
      }

      var10000 = var10000
      if (var10000 != null) {
         if (this.checkConditions()) {
            var10000.open(args)
         }
      }
   }

   @Internal
   public override fun setFlag(flag: Flag) {
      this.setFlag$fzzy_config(flag.flag)
   }

   @Internal
   internal override fun setFlag(flag: Byte) {
      this.getDelegate().setFlag$fzzy_config(flag)
   }

   @Internal
   public override fun hasFlag(flag: Flag): Boolean {
      return this.getDelegate().hasFlag(flag)
   }

   public override fun get(): Any {
      val var10000: java.util.Iterator = this.conditions.iterator()
      val var1: java.util.Iterator = var10000

      while (var1.hasNext()) {
         if (!(var1.next() as ValidatedCondition.Condition).get() as java.lang.Boolean) {
            return this.fallback.get()
         }
      }

      return (T)super.get()
   }

   public override fun getUnconditional(): Any {
      return (T)super.get()
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun isDefault(): Boolean {
      val var10000: java.util.Iterator = this.conditions.iterator()
      val var1: java.util.Iterator = var10000

      while (var1.hasNext()) {
         if (!(var1.next() as ValidatedCondition.Condition).get() as java.lang.Boolean) {
            return true
         }
      }

      return this.getDelegate().isDefault()
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun restore() {
      val var10000: java.util.Iterator = this.conditions.iterator()
      val var1: java.util.Iterator = var10000

      while (var1.hasNext()) {
         if (!(var1.next() as ValidatedCondition.Condition).get() as java.lang.Boolean) {
            return
         }
      }

      this.reset()
      val var4: UpdateManager = this.getUpdateManager()
      if (var4 != null) {
         var4.addUpdateMessage(
            this,
            FcText.INSTANCE
               .translatable(
                  "fc.validated_field.default", Translatable.translation$default(this, null, 1, null), java.lang.String.valueOf(this.getDefaultValue())
               ) as Component
         )
      }
   }

   @Internal
   protected override fun entryDeco(): DecoratedOffset? {
      return Decorated.DecoratedOffset(ValidatedCondition.ConditionDecoration({ 
         `this$0`.checkConditions()
      }), 2, 2)
   }

   @Internal
   protected override fun contextActionBuilder(context: CreatorContext): MutableMap<String, MutableMap<ContextType, ContextAction.Builder>> {
      val map: java.util.Map = super.contextActionBuilder(context)
      val var10000: java.util.Map = map.get("entry") as java.util.Map
      if (var10000 == null) {
         return map
      } else {
         val var4: java.util.Iterator = var10000.entrySet().iterator()

         while (var4.hasNext()) {
            ((var4.next() as Entry).getValue() as ContextAction.Builder).withActive({ supplier: Supplier ->
               { 
                  `$supplier`.get() as java.lang.Boolean && `this$0`.checkConditions()
               }
            })
         }

         return map
      }
   }

   @JvmOverloads
   public fun withFailTitle(singleFailText: Component, pluralFailText: Component? = null): ValidatedCondition<Any> {
      this.singleFailText = singleFailText
      this.pluralFailText = pluralFailText
      return this
   }

   public open fun withCondition(condition: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition.Condition): ValidatedCondition<Any> {
      this.conditions.add(condition)
      return this
   }

   public open fun withCondition(condition: Supplier<Boolean>, failMessage: Component): ValidatedCondition<Any> {
      this.conditions.add(ValidatedCondition.ConditionSupplierImpl(condition, failMessage))
      return this
   }

   public open fun withCondition(failMessage: Component, condition: BooleanSupplier): ValidatedCondition<Any> {
      this.conditions.add(ValidatedCondition.ConditionBooleanSupplierImpl(condition, failMessage))
      return this
   }

   public open fun withCondition(condition: ValidatedField<Boolean>): ValidatedCondition<Any> {
      if (condition === this) {
         throw IllegalStateException("Illegal looping condition")
      } else {
         return this.withCondition(condition, Translatable.translation$default(condition, null, 1, null) as Component)
      }
   }

   public open fun withCondition(scope: String, failMessage: Component): ValidatedCondition<Any> {
      return this.withCondition(failMessage, { 
         booleanProvider.getResult(`$scope`)
      })
   }

   @Deprecated(message = "Will throw an error, this is already a condition")
   public override fun toCondition(condition: me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedCondition.Condition, fallback: Supplier<Any>): ValidatedCondition<
         Any
      > {
      throw UnsupportedOperationException("Already a ValidatedCondition!")
   }

   @Deprecated(message = "Will throw an error, this is already a condition")
   public override fun toCondition(condition: ValidatedField<Boolean>, fallback: Supplier<Any>): ValidatedCondition<Any> {
      throw UnsupportedOperationException("Already a ValidatedCondition!")
   }

   @Deprecated(message = "Will throw an error, this is already a condition")
   public override fun toCondition(condition: Supplier<Boolean>, failMessage: Component, fallback: Supplier<Any>): ValidatedCondition<Any> {
      throw UnsupportedOperationException("Already a ValidatedCondition!")
   }

   @Deprecated(message = "Will throw an error, this is already a condition")
   public override fun toCondition(scope: String, failMessage: Component, fallback: Supplier<Any>): ValidatedCondition<Any> {
      throw UnsupportedOperationException("Already a ValidatedCondition!")
   }

   private fun checkConditions(): Boolean {
      val var10000: java.util.Iterator = this.conditions.iterator()
      val var1: java.util.Iterator = var10000

      while (var1.hasNext()) {
         if (!(var1.next() as ValidatedCondition.Condition).get() as java.lang.Boolean) {
            return false
         }
      }

      return true
   }

   private fun conditionFailMessages(): List<Component> {
      val list: java.util.List = ArrayList()
      val var10000: java.util.Iterator = this.conditions.iterator()
      val var2: java.util.Iterator = var10000

      while (var2.hasNext()) {
         val condition: ValidatedCondition.Condition = var2.next() as ValidatedCondition.Condition
         if (!condition.get() as java.lang.Boolean) {
            list.add(condition.failMessage())
         }
      }

      return list
   }

   public override fun delegateClass(): KClass<*> {
      return (KClass<?>)(if (this.getDelegate() is EntryDelegate)
         (this.getDelegate() as EntryDelegate).delegateClass()
         else
         this.getDelegate().getClass()::class)
   }

   @Deprecated(message = "Internal Method, don't Override unless you know what you are doing!")
   @Internal
   public override fun peekState(): Boolean {
      return this.deserializedChanged(this.getPushedValue(), this.getUnconditional())
   }

   public override fun toString(): String {
      return "Validated Condition[delegate=${this.getDelegate()}, conditions=${this.conditions}]"
   }

   @JvmOverloads
   fun withFailTitle(singleFailText: Component): ValidatedCondition<T> {
      withFailTitle$default(this, singleFailText, null, 2, null)
   }

   public companion object {
      private final val booleanProvider: ResultProvider<Boolean>
   }

   @FunctionalInterface
   public fun interface Condition : Supplier<java.lang.Boolean> {
      public open fun failMessage(): Component {
         return FcText.INSTANCE.literal("Condition failed") as Component
      }
   }

   internal class ConditionBooleanSupplierImpl(condition: BooleanSupplier, failMessage: Component) : ValidatedCondition.Condition {
      private final val condition: BooleanSupplier
      private final val failMessage: Component

      init {
         this.condition = condition
         this.failMessage = failMessage
      }

      public open fun get(): Boolean {
         return this.condition.getAsBoolean()
      }

      public override fun failMessage(): Component {
         return this.failMessage
      }
   }

   private class ConditionDecoration(activeSupplier: Supplier<Boolean>) : SpriteDecorated {
      private final val activeSupplier: Supplier<Boolean>

      init {
         this.activeSupplier = activeSupplier
      }

      public override fun textures(): TextureProvider {
         return TextureSet.Single(TextureIds.INSTANCE.ENTRY_ERROR)
      }

      public override fun renderDecoration(context: GuiGraphicsExtractor, x: Int, y: Int, delta: Float, enabled: Boolean, selected: Boolean) {
         if (!this.activeSupplier.get()) {
            SpriteDecorated.super.renderDecoration(context, x, y, delta, enabled, selected)
         }
      }
   }

   internal class ConditionSupplierImpl(condition: Supplier<Boolean>, failMessage: Component) : ValidatedCondition.Condition {
      private final val condition: Supplier<Boolean>
      private final val failMessage: Component

      init {
         this.condition = condition
         this.failMessage = failMessage
      }

      public open fun get(): Boolean {
         val var10000: Any = this.condition.get()
         return var10000 as java.lang.Boolean
      }

      public override fun failMessage(): Component {
         return this.failMessage
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedCondition.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedCondition.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedCondition$ConditionalActiveButtonWidget\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n+ 3 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,614:1\n37#2,2:615\n31#3:617\n*S KotlinDebug\n*F\n+ 1 ValidatedCondition.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedCondition$ConditionalActiveButtonWidget\n*L\n528#1:615,2\n559#1:617\n*E\n"])
   private inner class ConditionalActiveButtonWidget(width: Int,
      height: Int,
      activeSupplier: Supplier<Boolean>,
      conditionMessages: Supplier<List<Component>>,
      delegateWidget: AbstractWidget
   ) : CustomButtonWidget(0, 0, width, height, FcText.INSTANCE.EMPTY, { var0: CustomButtonWidget ->
      }, CustomButtonWidget.Companion.DEFAULT_ACTIVE_NARRATION_SUPPLIER, { var0: NarrationElementOutput ->
      }, null, null, false, 1536) {
      private final val conditionMessages: Supplier<List<Component>>
      private final val delegateWidget: AbstractWidget

      init {
         this.conditionMessages = conditionMessages
         this.delegateWidget = delegateWidget
         this.setMessageSupplier({ 
            var var10000: Component
            if (`this$0`.conditionMessages.get().size() == 1) {
               var10000 = `this$1`.singleFailText
               if (var10000 == null) {
                  var10000 = FcText.INSTANCE.translate("fc.validated_field.condition") as Component
               }
            } else {
               var10000 = `this$1`.pluralFailText
               if (var10000 == null) {
                  var10000 = `this$1`.singleFailText
                  if (var10000 == null) {
                     var10000 = FcText.INSTANCE.translate("fc.validated_field.conditions") as Component
                  }
               }
            }

            var10000
         })
         this.setActiveSupplier(activeSupplier)
      }

      protected override fun extractWidgetRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
         val var10001: Any = this.getActiveSupplier().get()
         this.active = var10001 as java.lang.Boolean
         if (this.active) {
            this.delegateWidget.extractRenderState(context, mouseX, mouseY, delta)
         } else {
            super.setTooltip(this.makeTooltip())
            super.extractWidgetRenderState(context, mouseX, mouseY, delta)
         }
      }

      public override fun onMouse(event: MouseEvent): Boolean {
         return if (this.active) event.clickWidget(this.delegateWidget as GuiEventListener) else super.onMouse(event)
      }

      public override fun onMouseDrag(event: MouseEvent): Boolean {
         return if (this.active) event.dragWidget(this.delegateWidget as GuiEventListener) else super.onMouseDrag(event)
      }

      public override fun onMouseRelease(event: MouseEvent): Boolean {
         return if (this.active) event.releaseWidget(this.delegateWidget as GuiEventListener) else super.onMouseRelease(event)
      }

      public override fun onMouseScroll(event: MouseEvent): Boolean {
         return if (this.active) event.scrollWidget(this.delegateWidget as GuiEventListener) else super.onMouseScroll(event)
      }

      public override fun onKey(event: KeyEvent): Boolean {
         return if (this.active) event.keyWidget(this.delegateWidget as GuiEventListener) else super.onKey(event)
      }

      public override fun onKeyRelease(event: KeyEvent): Boolean {
         return if (this.active) event.releaseWidget(this.delegateWidget as GuiEventListener) else super.onKeyRelease(event)
      }

      public override fun onChar(event: CharEvent): Boolean {
         return if (this.active) event.charWidget(this.delegateWidget as GuiEventListener) else super.onChar(event)
      }

      public open fun setFocused(focused: Boolean) {
         super.setFocused(focused)
         this.delegateWidget.setFocused(focused)
      }

      public open fun isFocused(): Boolean {
         return if (this.active) this.delegateWidget.isFocused() else super.isFocused()
      }

      public open fun isHovered(): Boolean {
         return if (this.active) this.delegateWidget.isHovered() else super.isHovered()
      }

      public open fun isHoveredOrFocused(): Boolean {
         return if (this.active) this.delegateWidget.isHoveredOrFocused() else super.isHoveredOrFocused()
      }

      public open fun narrationPriority(): NarrationPriority {
         val var10000: NarrationPriority
         if (this.active) {
            var10000 = this.delegateWidget.narrationPriority()
         } else {
            var10000 = super.narrationPriority()
         }

         return var10000
      }

      public open fun setTooltip(tooltip: Tooltip?) {
         if (this.active) {
            this.delegateWidget.setTooltip(tooltip)
         } else {
            super.setTooltip(tooltip)
         }
      }

      public open fun setX(x: Int) {
         super.setX(x)
         this.delegateWidget.setX(x)
      }

      public open fun setY(y: Int) {
         super.setY(y)
         this.delegateWidget.setY(y)
      }

      public open fun getWidth(): Int {
         return this.delegateWidget.getWidth()
      }

      public open fun getHeight(): Int {
         return this.delegateWidget.getHeight()
      }

      public open fun setWidth(width: Int) {
         this.delegateWidget.setWidth(width)
      }

      public open fun setHeight(height: Int) {
         this.delegateWidget.setHeight(height)
      }

      protected override fun updateWidgetNarration(builder: NarrationElementOutput) {
         if (this.active) {
            this.delegateWidget.updateNarration(builder)
         } else {
            builder.add(NarratedElementType.TITLE, this.createNarrationMessage() as Component)
            val var10000: Any = this.conditionMessages.get()
            val messages: java.util.List = var10000 as java.util.List
            val var10001: NarratedElementType = NarratedElementType.HINT
            val var3: Array<Component> = messages.toArray(arrayOfNulls(0))
            builder.add(var10001, Arrays.copyOf(var3, var3.length))
         }
      }

      private fun makeTooltip(): Tooltip? {
         if (this.active) {
            return null
         } else {
            val var10000: Any = this.conditionMessages.get()
            val messages: java.util.List = var10000 as java.util.List
            if ((var10000 as java.util.List).isEmpty()) {
               return null
            } else {
               val text: MutableComponent = FcText.INSTANCE.toLinebreakText(messages)
               return if (FcText.INSTANCE.isEmpty(text as Component)) null else Tooltip.create(text as Component)
            }
         }
      }

      public open fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
         return this.visible && mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height
      }

      public open fun nextFocusPath(navigation: FocusNavigationEvent): ComponentPath? {
         return if ((this.active || !ValidatedCondition.this.conditions.isEmpty()) && this.visible)
            (if (!this.isFocused()) ComponentPath.leaf(this as GuiEventListener) else null)
            else
            null
         }

      public override fun provideTooltipLines(mouseX: Int, mouseY: Int, parentSelected: Boolean, keyboardFocused: Boolean): List<Component> {
         var var11: java.util.List
         if (this.active) {
            var var10000: TooltipChild = this.delegateWidget
            if (this.delegateWidget !is TooltipChild) {
               var10000 = null
            }

            var10000 = var10000
            if (var10000 != null) {
               val var9: java.util.List = var10000.provideTooltipLines(mouseX, mouseY, parentSelected, keyboardFocused)
               if (var9 != null) {
                  return var9
               }
            }

            var11 = TooltipChild.Companion.EMPTY
         } else {
            if (parentSelected) {
               var11 = this.conditionMessages.get()
               val messages: java.util.List = var11
               if (var11.isEmpty()) {
                  return TooltipChild.Companion.EMPTY
               }

               return messages
            }

            var11 = TooltipChild.Companion.EMPTY
         }

         return var11
      }
   }
}
