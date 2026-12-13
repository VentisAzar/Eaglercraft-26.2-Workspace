package net.fabricmc.fabric.api.advancement.v1;

public enum AdvancementSource {
   VANILLA(true),
   MOD(true),
   DATA_PACK(false),
   REPLACED(false);

   private final boolean builtin;

   AdvancementSource(boolean builtin) {
      this.builtin = builtin;
   }

   public boolean isBuiltin() {
      return this.builtin;
   }
}
