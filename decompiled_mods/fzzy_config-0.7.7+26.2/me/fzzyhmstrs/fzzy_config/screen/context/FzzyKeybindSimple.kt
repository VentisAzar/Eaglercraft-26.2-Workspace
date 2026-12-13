package me.fzzyhmstrs.fzzy_config.screen.context

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Type
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.TriState
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

public data class FzzyKeybindSimple(inputCode: Int, type: ContextInput, ctrl: TriState, shift: TriState, alt: TriState) : FzzyKeybind {
   public final val inputCode: Int
   public final val type: ContextInput
   public final val ctrl: TriState
   public final val shift: TriState
   public final val alt: TriState

   init {
      this.inputCode = inputCode
      this.type = type
      this.ctrl = ctrl
      this.shift = shift
      this.alt = alt
   }

   public constructor(inputCode: Int, type: ContextInput, ctrl: Boolean, shift: Boolean, alt: Boolean) : this(
         inputCode, type, TriState.Companion.of(ctrl), TriState.Companion.of(shift), TriState.Companion.of(alt)
      )
   public override fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
      return this.inputCode == inputCode && this.ctrl.validate(ctrl) && this.shift.validate(shift) && this.alt.validate(alt)
   }

   public override fun isPressed(): Boolean {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), this.inputCode)
         && this.ctrl.validate(PortingUtils.INSTANCE.isControlDown())
         && this.shift.validate(PortingUtils.INSTANCE.isShiftDown())
         && this.alt.validate(PortingUtils.INSTANCE.isAltDown())
      }

   public override fun needsCtrl(): Boolean {
      return this.ctrl.getAsBoolean()
   }

   public override fun needsShift(): Boolean {
      return this.shift.getAsBoolean()
   }

   public override fun needsAlt(): Boolean {
      return this.alt.getAsBoolean()
   }

   public override fun keybind(): MutableComponent {
      val var10000: Component
      if (this.type === ContextInput.KEYBOARD) {
         var10000 = Type.KEYSYM.getOrCreate(this.inputCode).getDisplayName()
      } else {
         var10000 = Type.MOUSE.getOrCreate(this.inputCode).getDisplayName()
      }

      val c: Boolean = this.ctrl === TriState.TRUE
      val s: Boolean = this.shift === TriState.TRUE
      val a: Boolean = this.alt === TriState.TRUE
      val var14: MutableComponent
      if (c) {
         var14 = if (s)
            (if (a) FcText.INSTANCE.translatable("fc.keybind.ctrl.shift.alt", var10000) else FcText.INSTANCE.translatable("fc.keybind.ctrl.shift", var10000))
            else
            (if (a) FcText.INSTANCE.translatable("fc.keybind.ctrl.alt", var10000) else FcText.INSTANCE.translatable("fc.keybind.ctrl", var10000))
         } else if (s) {
         var14 = if (a) FcText.INSTANCE.translatable("fc.keybind.shift.alt", var10000) else FcText.INSTANCE.translatable("fc.keybind.shift", var10000)
      } else if (a) {
         var14 = FcText.INSTANCE.translatable("fc.keybind.alt", var10000)
      } else {
         val var12: MutableComponent = var10000.copy()
         var14 = var12
      }

      return var14
   }

   public override fun clone(): FzzyKeybind {
      return copy$default(this, 0, null, null, null, null, 31, null)
   }

   public operator fun component1(): Int {
      return this.inputCode
   }

   public operator fun component2(): ContextInput {
      return this.type
   }

   public operator fun component3(): TriState {
      return this.ctrl
   }

   public operator fun component4(): TriState {
      return this.shift
   }

   public operator fun component5(): TriState {
      return this.alt
   }

   public fun copy(
      inputCode: Int = this.inputCode,
      type: ContextInput = this.type,
      ctrl: TriState = this.ctrl,
      shift: TriState = this.shift,
      alt: TriState = this.alt
   ): FzzyKeybindSimple {
      return FzzyKeybindSimple(inputCode, type, ctrl, shift, alt)
   }

   public override fun toString(): String {
      return "FzzyKeybindSimple(inputCode=${this.inputCode}, type=${this.type}, ctrl=${this.ctrl}, shift=${this.shift}, alt=${this.alt})"
   }

   public override fun hashCode(): Int {
      return (((Integer.hashCode(this.inputCode) * 31 + this.type.hashCode()) * 31 + this.ctrl.hashCode()) * 31 + this.shift.hashCode()) * 31
         + this.alt.hashCode()
      }

   public override operator fun equals(other: Any?): Boolean {
      label46@
      if (this === other) {
         return true
      } else {
         return other is FzzyKeybindSimple
            && this.inputCode == (other as FzzyKeybindSimple).inputCode
            && this.type === (other as FzzyKeybindSimple).type
            && this.ctrl === (other as FzzyKeybindSimple).ctrl
            && this.shift === (other as FzzyKeybindSimple).shift
            && this.alt === (other as FzzyKeybindSimple).alt
         }
   }
}
