package net.fabricmc.fabric.api.util;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum EventResult implements StringRepresentable {
   ALLOW("allow"),
   PASS("pass"),
   DENY("deny");

   public static final Codec<EventResult> CODEC = StringRepresentable.fromEnum(EventResult::values);
   private final String name;

   public boolean allowAction() {
      return this != DENY;
   }

   public boolean allowAction(boolean passResult) {
      return switch (this) {
         case ALLOW -> true;
         case PASS -> passResult;
         case DENY -> false;
      };
   }

   public String getSerializedName() {
      return this.name;
   }

   EventResult(String name) {
      this.name = name;
   }
}
