package dev.imb11.mru;

import java.util.function.Function;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

public class RegistryUtils {
   public static Function<Identifier, SoundEvent> getSoundEventRegistry(@Nullable ClientLevel level) {
      return level == null
         ? id -> cc.cassian.mru.util.RegistryUtils.getValue(BuiltInRegistries.SOUND_EVENT, id)
         : location -> (SoundEvent)level.registryAccess().lookupOrThrow(Registries.SOUND_EVENT).getValue(location);
   }

   public static Identifier getId(SoundEvent event) {
      return event.location();
   }
}
