package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public interface Pos : Supplier<Integer> {
   @JvmStatic
   Pos.Companion Companion = Pos.Companion.$$INSTANCE;

   public abstract fun get(): Int {
   }

   public abstract fun set(new: Int) {
   }

   public abstract fun inc(amount: Int) {
   }

   public abstract fun dec(amount: Int) {
   }

   public open operator fun plus(other: Pos): Int {
      return this.get() + other.get()
   }

   public open operator fun minus(other: Pos): Int {
      return this.get() - other.get()
   }

   public open operator fun times(other: Pos): Int {
      return this.get() * other.get()
   }

   public open operator fun div(other: Pos): Int {
      return this.get() / other.get()
   }

   public open operator fun rem(other: Pos): Int {
      return this.get() % other.get()
   }

   public companion object {
      public final val ZERO: ImmutablePos = ImmutablePos(0)
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun plus(`$this`: Pos, other: Pos): Int {
         `$this`.plus(other)
      }

      @Deprecated
      @JvmStatic
      fun minus(`$this`: Pos, other: Pos): Int {
         `$this`.minus(other)
      }

      @Deprecated
      @JvmStatic
      fun times(`$this`: Pos, other: Pos): Int {
         `$this`.times(other)
      }

      @Deprecated
      @JvmStatic
      fun div(`$this`: Pos, other: Pos): Int {
         `$this`.div(other)
      }

      @Deprecated
      @JvmStatic
      fun rem(`$this`: Pos, other: Pos): Int {
         `$this`.rem(other)
      }
   }

   public interface ParentPos : Pos {
      public abstract fun parent(): Pos {
      }

      public abstract fun offset(): Int {
      }

      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @Deprecated
         @JvmStatic
         fun plus(`$this`: Pos.ParentPos, other: Pos): Int {
            `$this`.plus(other)
         }

         @Deprecated
         @JvmStatic
         fun minus(`$this`: Pos.ParentPos, other: Pos): Int {
            `$this`.minus(other)
         }

         @Deprecated
         @JvmStatic
         fun times(`$this`: Pos.ParentPos, other: Pos): Int {
            `$this`.times(other)
         }

         @Deprecated
         @JvmStatic
         fun div(`$this`: Pos.ParentPos, other: Pos): Int {
            `$this`.div(other)
         }

         @Deprecated
         @JvmStatic
         fun rem(`$this`: Pos.ParentPos, other: Pos): Int {
            `$this`.rem(other)
         }
      }
   }

   public interface RootPos : Pos {
      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @Deprecated
         @JvmStatic
         fun plus(`$this`: Pos.RootPos, other: Pos): Int {
            `$this`.plus(other)
         }

         @Deprecated
         @JvmStatic
         fun minus(`$this`: Pos.RootPos, other: Pos): Int {
            `$this`.minus(other)
         }

         @Deprecated
         @JvmStatic
         fun times(`$this`: Pos.RootPos, other: Pos): Int {
            `$this`.times(other)
         }

         @Deprecated
         @JvmStatic
         fun div(`$this`: Pos.RootPos, other: Pos): Int {
            `$this`.div(other)
         }

         @Deprecated
         @JvmStatic
         fun rem(`$this`: Pos.RootPos, other: Pos): Int {
            `$this`.rem(other)
         }
      }
   }

   public interface SuppliedPos : Pos.ParentPos {
      public abstract fun supplier(): Supplier<Int> {
      }

      // $VF: Class flags could not be determined
      internal class DefaultImpls {
         @Deprecated
         @JvmStatic
         fun plus(`$this`: Pos.SuppliedPos, other: Pos): Int {
            `$this`.plus(other)
         }

         @Deprecated
         @JvmStatic
         fun minus(`$this`: Pos.SuppliedPos, other: Pos): Int {
            `$this`.minus(other)
         }

         @Deprecated
         @JvmStatic
         fun times(`$this`: Pos.SuppliedPos, other: Pos): Int {
            `$this`.times(other)
         }

         @Deprecated
         @JvmStatic
         fun div(`$this`: Pos.SuppliedPos, other: Pos): Int {
            `$this`.div(other)
         }

         @Deprecated
         @JvmStatic
         fun rem(`$this`: Pos.SuppliedPos, other: Pos): Int {
            `$this`.rem(other)
         }
      }
   }
}
