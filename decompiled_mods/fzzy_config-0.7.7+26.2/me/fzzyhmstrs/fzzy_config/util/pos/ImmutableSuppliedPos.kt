package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public open class ImmutableSuppliedPos(parent: Pos, offset: Supplier<Int>) : Pos.SuppliedPos {
   protected final val parent: Pos
   protected final val offset: Supplier<Int>

   init {
      this.parent = parent
      this.offset = offset
   }

   public override fun get(): Int {
      val var10000: Int = this.parent.get()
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
      return "ImmutableSupplied(${this.get()})[${this.parent} + ${this.offset.get()}]"
   }

   public override fun supplier(): Supplier<Int> {
      return this.offset
   }

   public override fun parent(): Pos {
      return this.parent
   }

   public override fun offset(): Int {
      return 0
   }
}
