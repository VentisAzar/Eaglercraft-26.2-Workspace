package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public class ReferencePos(reference: Supplier<Int>) : Pos {
   private final val reference: Supplier<Int>

   init {
      this.reference = reference
   }

   public override fun get(): Int {
      val var10000: Any = this.reference.get()
      return var10000 as Int
   }

   public override fun set(new: Int) {
   }

   public override fun inc(amount: Int) {
   }

   public override fun dec(amount: Int) {
   }

   public override fun toString(): String {
      return "Reference[${this.reference.get()}]"
   }
}
