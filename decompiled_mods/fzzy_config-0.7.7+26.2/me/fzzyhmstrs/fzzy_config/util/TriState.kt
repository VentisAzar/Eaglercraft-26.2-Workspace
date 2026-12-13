package me.fzzyhmstrs.fzzy_config.util

import com.mojang.serialization.Codec
import java.util.function.BooleanSupplier
import java.util.function.Supplier
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.util.StringRepresentable
import net.minecraft.util.StringRepresentable.EnumCodec

@SourceDebugExtension(["SMAP\nTriState.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TriState.kt\nme/fzzyhmstrs/fzzy_config/util/TriState\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,166:1\n37#2,2:167\n*S KotlinDebug\n*F\n+ 1 TriState.kt\nme/fzzyhmstrs/fzzy_config/util/TriState\n*L\n139#1:167,2\n*E\n"])
public enum class TriState(state: String) : TriStateProvider, EnumTranslatable, StringRepresentable {
   DEFAULT("default"),
   TRUE("true"),
   FALSE("false");

   private final val state: String

   init {
      this.state = state
   }

   public override fun getAsBoolean(): Boolean {
      return this === TRUE
   }

   public override fun getBoxed(): Boolean? {
      return if (this === DEFAULT) null else this.getAsBoolean()
   }

   public override fun orElse(value: Boolean): Boolean {
      return if (this === DEFAULT) value else this.getAsBoolean()
   }

   public override fun orElseGet(supplier: BooleanSupplier): Boolean {
      return if (this === DEFAULT) supplier.getAsBoolean() else this.getAsBoolean()
   }

   public override fun orElseGet(supplier: Supplier<Boolean>): Boolean {
      val var2: Boolean
      if (this === DEFAULT) {
         val var10000: Any = supplier.get()
         var2 = var10000 as java.lang.Boolean
      } else {
         var2 = this.getAsBoolean()
      }

      return var2
   }

   public override fun validate(input: Boolean): Boolean {
      var var10000: Boolean
      when (TriState.WhenMappings.$EnumSwitchMapping$0[this.ordinal()]) {
         1 -> var10000 = true
         2 -> var10000 = input
         3 -> var10000 = !input
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public override fun prefix(): String {
      return "fc.tristate"
   }

   public override fun translationKey(): String {
      return "${this.prefix()}.${this.state}"
   }

   public override fun descriptionKey(): String {
      return "${this.prefix()}.${this.state}.desc"
   }

   public override fun prefixKey(): String {
      return ""
   }

   public override fun hasPrefix(): Boolean {
      return false
   }

   public open fun getSerializedName(): String {
      return this.state
   }

   @JvmStatic
   fun getEntries(): EnumEntries<TriState> {
      $ENTRIES
   }

   @JvmStatic
   fun {
      val var10000: EnumCodec = StringRepresentable.fromEnum({ 
         (getEntries() as java.util.Collection).toArray(arrayOfNulls(0)) as Array<TriState>
      })
      CODEC = var10000 as Codec<TriState>
   }

   public companion object {
      public final val CODEC: Codec<TriState>

      public fun of(bl: Boolean): TriState {
         return if (bl) TriState.TRUE else TriState.FALSE
      }

      public fun of(bl: Boolean?): TriState {
         return if (bl == null) TriState.DEFAULT else this.of(bl.booleanValue())
      }
   }
}
