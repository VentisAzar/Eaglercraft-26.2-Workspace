package dev.isxander.zoomify.utils

import dev.isxander.yacl3.api.NameableEnum
import java.util.Locale
import kotlin.enums.EnumEntries
import kotlin.math.MathKt
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.StringRepresentable
import net.minecraft.util.StringRepresentable.EnumCodec

public enum class TransitionType(localisedName: Component) : Transition, NameableEnum, StringRepresentable {
   INSTANT,
   LINEAR,
   EASE_IN_SINE,
   EASE_OUT_SINE,
   EASE_IN_OUT_SINE,
   EASE_IN_QUAD,
   EASE_OUT_QUAD,
   EASE_IN_OUT_QUAD,
   EASE_IN_CUBIC,
   EASE_OUT_CUBIC,
   EASE_IN_OUT_CUBIC,
   EASE_IN_EXP,
   EASE_OUT_EXP,
   EASE_IN_OUT_EXP;

   public final val localisedName: Component

   init {
      this.localisedName = localisedName
   }

   private constructor(name: String)  {
      val var10003: MutableComponent = Component.translatable(name)
      this(var10003 as Component)
   }

   public open fun getSerializedName(): String {
      val var10000: java.lang.String = this.name().toLowerCase(Locale.ROOT)
      return var10000
   }

   public open fun getDisplayName(): Component {
      return this.localisedName
   }

   public fun opposite(): TransitionType {
      var var10000: TransitionType
      when (TransitionType.WhenMappings.$EnumSwitchMapping$0[this.ordinal()]) {
         1 -> var10000 = INSTANT
         2 -> var10000 = LINEAR
         3 -> var10000 = EASE_OUT_SINE
         4 -> var10000 = EASE_IN_SINE
         5 -> var10000 = EASE_IN_OUT_SINE
         6 -> var10000 = EASE_OUT_QUAD
         7 -> var10000 = EASE_IN_QUAD
         8 -> var10000 = EASE_IN_OUT_QUAD
         9 -> var10000 = EASE_OUT_CUBIC
         10 -> var10000 = EASE_IN_CUBIC
         11 -> var10000 = EASE_IN_OUT_CUBIC
         12 -> var10000 = EASE_OUT_EXP
         13 -> var10000 = EASE_IN_EXP
         14 -> var10000 = EASE_IN_OUT_EXP
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   @JvmStatic
   fun getEntries(): EnumEntries<TransitionType> {
      $ENTRIES
   }

   @JvmStatic
   fun `CODEC$values`(): Array<TransitionType> {
      values()
   }

   @JvmStatic
   fun {
      val var10000: EnumCodec = StringRepresentable.fromEnum(dev/isxander/zoomify/utils/TransitionType##Lambda_0_269())
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: EnumCodec<TransitionType>
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_CUBIC : TransitionType {
      fun EASE_IN_CUBIC(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_cubic", null)
      }

      public override fun apply(t: Double): Double {
         return Math.pow(t, (double)3)
      }

      public override fun inverse(x: Double): Double {
         return Math.pow(x, 0.3333333333333333)
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_EXP : TransitionType {
      private final val c_log2_1023: Double = MathKt.log(1023.0, 2.0)

      fun EASE_IN_EXP(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_exp", null)
      }

      public override fun apply(t: Double): Double {
         return if (t == 0.0) 0.0 else (if (t == 1.0) 1.0 else Math.pow(2.0, 10.0 * t - this.c_log2_1023) - 0)
      }

      public override fun inverse(x: Double): Double {
         return if (x == 0.0) 0.0 else (if (x == 1.0) 1.0 else Math.log((double)1023 * x + (double)1) / (10 * Math.log(2.0)))
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_OUT_CUBIC : TransitionType {
      fun EASE_IN_OUT_CUBIC(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_out_cubic", null)
      }

      public override fun apply(t: Double): Double {
         return if (t < 0.5) 4 * t * t * t else 1 - Math.pow((double)-2 * t + (double)2, (double)3) / 2
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_OUT_EXP : TransitionType {
      private final val c_log2_1023: Double = MathKt.log(1023.0, 2.0)

      fun EASE_IN_OUT_EXP(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_out_exp", null)
      }

      public override fun apply(t: Double): Double {
         return if (t == 0.0)
            0.0
            else
            (
               if (t == 1.0)
                  1.0
                  else
                  (if (t < 0.5) Math.pow(2.0, 20.0 * t - this.c_log2_1023) - 0 else 1.0 - Math.pow(2.0, 10.0 - this.c_log2_1023 - 10.0 * t) + 0)
            )
         }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_OUT_QUAD : TransitionType {
      fun EASE_IN_OUT_QUAD(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_out_quad", null)
      }

      public override fun apply(t: Double): Double {
         return if (t < 0.5) 2 * t * t else 1 - Math.pow((double)-2 * t + (double)2, (double)2) / 2
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_OUT_SINE : TransitionType {
      fun EASE_IN_OUT_SINE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_out_sine", null)
      }

      public override fun apply(t: Double): Double {
         return -(Math.cos(Math.PI * t) - 1) / 2
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_QUAD : TransitionType {
      fun EASE_IN_QUAD(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_quad", null)
      }

      public override fun apply(t: Double): Double {
         return t * t
      }

      public override fun inverse(x: Double): Double {
         return Math.sqrt(x)
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_IN_SINE : TransitionType {
      fun EASE_IN_SINE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_in_sine", null)
      }

      public override fun apply(t: Double): Double {
         return 1 - Math.cos(t * Math.PI / (double)2)
      }

      public override fun inverse(x: Double): Double {
         return Math.acos(-(x - (double)1)) * 2 / Math.PI
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_OUT_CUBIC : TransitionType {
      fun EASE_OUT_CUBIC(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_out_cubic", null)
      }

      public override fun apply(t: Double): Double {
         return 1 - Math.pow((double)1 - t, (double)3)
      }

      public override fun inverse(x: Double): Double {
         return -Math.pow(-x + (double)1, 0.3333333333333333) + 1
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_OUT_EXP : TransitionType {
      private final val c_log2_1023: Double = MathKt.log(1023.0, 2.0)
      private final val c_10_ln2: Double = 10.0 * Math.log(2.0)
      private final val c_ln_1203: Double = Math.log(1023.0)

      fun EASE_OUT_EXP(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_out_exp", null)
      }

      public override fun apply(t: Double): Double {
         return if (t == 0.0) 0.0 else (if (t == 1.0) 1.0 else 1.0 - Math.pow(2.0, 10.0 - this.c_log2_1023 - 10.0 * t) + 0)
      }

      public override fun inverse(x: Double): Double {
         return if (x == 0.0)
            0.0
            else
            (if (x == 1.0) 1.0 else -((Math.log(-(((double)1023 * x - (double)1024) / (double)1023)) - this.c_10_ln2 + this.c_ln_1203) / this.c_10_ln2))
         }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_OUT_QUAD : TransitionType {
      fun EASE_OUT_QUAD(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_out_quad", null)
      }

      public override fun apply(t: Double): Double {
         return 1 - (1 - t) * (1 - t)
      }

      public override fun inverse(x: Double): Double {
         return -(Math.sqrt(-(x - (double)1)) - 1)
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class EASE_OUT_SINE : TransitionType {
      fun EASE_OUT_SINE(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.ease_out_sine", null)
      }

      public override fun apply(t: Double): Double {
         return Math.sin(t * Math.PI / (double)2)
      }

      public override fun inverse(x: Double): Double {
         return Math.asin(x) * 2 / Math.PI
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class INSTANT : TransitionType {
      fun INSTANT(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.instant", null)
      }

      public override fun apply(t: Double): Double {
         return t
      }
   }

   // $VF: local visibility outside of methodSupplier
internal class LINEAR : TransitionType {
      fun LINEAR(`$enum$name`: java.lang.String, `$enum$ordinal`: Int) {
         super("zoomify.transition.linear", null)
      }

      public override fun apply(t: Double): Double {
         return t
      }
   }
}
