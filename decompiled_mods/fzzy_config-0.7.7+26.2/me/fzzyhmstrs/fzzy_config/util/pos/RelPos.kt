package me.fzzyhmstrs.fzzy_config.util.pos

public open class RelPos @JvmOverloads  public constructor(parent: Pos, p: Int = 0) : Pos.ParentPos {
   private final val parent: Pos
   private final var p: Int

   init {
      this.parent = parent
      this.p = p
   }

   public override fun get(): Int {
      return this.parent.get() + this.p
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
      return "Rel(${this.get()})[${this.parent} + ${this.p}]"
   }

   public override fun parent(): Pos {
      return this.parent
   }

   public override fun offset(): Int {
      return this.p
   }

   @JvmOverloads
   open fun RelPos(parent: Pos) {
      this(parent, 0, 2, null)
   }

   public companion object {
      public fun optimized(parent: Pos, p: Int = 0): Pos {
         return if (parent is Pos.SuppliedPos)
            RelPos(parent, p)
            else
            (
               if (parent is Pos.ParentPos)
                  RelPos((parent as Pos.ParentPos).parent(), p + (parent as Pos.ParentPos).offset())
                  else
                  (if (parent is Pos.RootPos) AbsPos(parent.get() + p) else RelPos(parent, p))
            )
         }
   }
}
