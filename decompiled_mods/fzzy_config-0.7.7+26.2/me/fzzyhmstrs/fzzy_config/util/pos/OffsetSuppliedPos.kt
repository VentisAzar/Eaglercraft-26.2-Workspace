package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public open class OffsetSuppliedPos(p: Int, offset: Supplier<Int>) : Pos {
   private final var p: Int
   private final val offset: Supplier<Int>

   init {
      this.p = p
      this.offset = offset
   }

   public override fun get(): Int {
      val var10000: Int = this.p
      val var10001: Any = this.offset.get()
      return var10000 + (var10001 as java.lang.Number).intValue()
   }

   public override fun set(new: Int) {
      this.p = var1
   }

   public override fun inc(amount: Int) {
      this.p += amount
   }

   public override fun dec(amount: Int) {
      this.p -= amount
   }

   public override fun toString(): String {
      return "Offset(${this.get()})[${this.p} + ${this.offset.get()}]"
   }
}
