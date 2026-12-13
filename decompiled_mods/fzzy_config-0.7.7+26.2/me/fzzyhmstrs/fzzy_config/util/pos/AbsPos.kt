package me.fzzyhmstrs.fzzy_config.util.pos

public class AbsPos(p: Int = 0) : Pos.RootPos {
   private final var p: Int

   init {
      this.p = p
   }

   public override fun get(): Int {
      return this.p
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
      return "Abs[${this.p}]"
   }

   fun AbsPos() {
      this(0, 1, null)
   }
}
