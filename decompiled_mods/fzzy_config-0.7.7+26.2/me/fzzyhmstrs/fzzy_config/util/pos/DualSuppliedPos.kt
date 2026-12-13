package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public open class DualSuppliedPos(parent: Supplier<Int>, offset: Supplier<Int>) : Pos {
   protected final val parent: Supplier<Int>
   protected final val offset: Supplier<Int>

   init {
      this.parent = parent
      this.offset = offset
   }

   public override fun get(): Int {
      val var10000: Int = this.parent.get().intValue()
      val var10001: Any = this.offset.get()
      return var10000 + (var10001 as java.lang.Number).intValue()
   }

   public override fun set(new: Int) {
   }

   public override fun inc(amount: Int) {
   }

   public override fun dec(amount: Int) {
   }

   public override fun toString(): String {
      return "DualSupplied(${this.get()})[${this.parent.get()} + ${this.offset.get()}]"
   }
}
