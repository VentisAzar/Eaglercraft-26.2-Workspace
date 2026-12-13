package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public open class SuppliedPos(parent: Pos, p: Int, offset: Supplier<Int>) : Pos.SuppliedPos {
   private final val parent: Pos
   private final var p: Int
   private final val offset: Supplier<Int>

   init {
      this.parent = parent
      this.p = p
      this.offset = offset
   }

   public override fun get(): Int {
      val var10000: Int = this.parent.get() + this.p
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
      return "Supplied(${this.get()})[${this.parent} + ${this.p} + ${this.offset.get()}]"
   }

   public override fun supplier(): Supplier<Int> {
      return this.offset
   }

   public override fun parent(): Pos {
      return this.parent
   }

   public override fun offset(): Int {
      return this.p
   }

   public companion object {
      public fun optimized(parent: Pos, p: Int, offset: Supplier<Int>): Pos {
         return if (parent is Pos.SuppliedPos)
            me.fzzyhmstrs.fzzy_config.util.pos.SuppliedPos((parent as Pos.SuppliedPos).parent(), (parent as Pos.SuppliedPos).offset() + p, { 
               val var10000: Int = (`$parent` as Pos.SuppliedPos).supplier().get().intValue()
               val var10001: Any = `$offset`.get()
               var10000 + (var10001 as java.lang.Number).intValue()
            })
            else
            (
               if (parent is Pos.ParentPos)
                  me.fzzyhmstrs.fzzy_config.util.pos.SuppliedPos((parent as Pos.ParentPos).parent(), (parent as Pos.ParentPos).offset() + p, offset)
                  else
                  (
                     if (parent is Pos.RootPos)
                        OffsetSuppliedPos(parent.get() + p, offset)
                        else
                        me.fzzyhmstrs.fzzy_config.util.pos.SuppliedPos(parent, p, offset)
                  )
            )
         }
   }
}
