package me.fzzyhmstrs.fzzy_config.util.pos

public class ImmutablePos(p: Int = 0) : Pos.RootPos {
   private final val p: Int

   init {
      this.p = p
   }

   public override fun get(): Int {
      return this.p
   }

   public override fun set(new: Int) {
   }

   public override fun inc(amount: Int) {
   }

   public override fun dec(amount: Int) {
   }

   public override fun toString(): String {
      return "Immutable[${this.p}]"
   }

   fun ImmutablePos() {
      this(0, 1, null)
   }
}
