package dev.isxander.controlify.sound;

import dev.isxander.controlify.utils.CUtil;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ControlifyClientSounds {
   public static final Supplier<SoundEvent> SCREEN_FOCUS_CHANGE = register("controlify.ui.focus");

   private static Supplier<SoundEvent> register(String id) {
      Identifier location = CUtil.rl(id);
      SoundEvent sound = SoundEvent.createVariableRangeEvent(location);
      return () -> sound;
   }

   public static void init() {
   }
}
