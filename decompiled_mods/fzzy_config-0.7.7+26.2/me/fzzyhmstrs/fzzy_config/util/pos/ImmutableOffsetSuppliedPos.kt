package me.fzzyhmstrs.fzzy_config.util.pos

import java.util.function.Supplier

public open class ImmutableOffsetSuppliedPos(parent: Pos, p: Int, offset: Supplier<Int>) : Pos.SuppliedPos {
   protected final val parent: Pos
   protected final val p: Int
   protected final val offset: Supplier<Int>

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
   }

   public override fun inc(amount: Int) {
   }

   public override fun dec(amount: Int) {
   }

   public override fun toString(): String {
      return "ImmutableOffset(${this.get()})[${this.parent} + ${this.p} + ${this.offset.get()}]"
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
            ImmutableOffsetSuppliedPos((parent as Pos.SuppliedPos).parent(), (parent as Pos.SuppliedPos).offset() + p, { 
               val var10000: Int = (`$parent` as Pos.SuppliedPos).supplier().get().intValue()
               val var10001: Any = `$offset`.get()
               var10000 + (var10001 as java.lang.Number).intValue()
            })
            else
            (
               if (parent is Pos.ParentPos)
                  ImmutableOffsetSuppliedPos((parent as Pos.ParentPos).parent(), (parent as Pos.ParentPos).offset() + p, offset)
                  else
                  (if (parent is Pos.RootPos) OffsetSuppliedPos(parent.get() + p, offset) else ImmutableOffsetSuppliedPos(parent, p, offset))
            )
         }
   }
}
