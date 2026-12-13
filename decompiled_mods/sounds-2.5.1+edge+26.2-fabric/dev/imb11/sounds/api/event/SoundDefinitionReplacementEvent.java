package dev.imb11.sounds.api.event;

import java.util.ArrayList;
import net.minecraft.world.level.block.SoundType;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class SoundDefinitionReplacementEvent {
   private static final ArrayList<SoundDefinitionReplacementEvent.SoundDefinitionReplacementListener> EVENT_LISTENERS = new ArrayList<>();

   public static void registerListener(SoundDefinitionReplacementEvent.SoundDefinitionReplacementListener listener) {
      EVENT_LISTENERS.add(listener);
   }

   public static void unregisterListener(SoundDefinitionReplacementEvent.SoundDefinitionReplacementListener listener) {
      EVENT_LISTENERS.remove(listener);
   }

   @Internal
   public static SoundDefinitionReplacementEvent.Response fire(SoundType event) {
      for (SoundDefinitionReplacementEvent.SoundDefinitionReplacementListener listener : EVENT_LISTENERS) {
         SoundDefinitionReplacementEvent.Response response = listener.onSoundDefinitionReplacement(event);
         if (response.response() != SoundDefinitionReplacementEvent.ResponseType.PASS) {
            return response;
         }
      }

      return SoundDefinitionReplacementEvent.Response.pass();
   }

   public record Response(SoundDefinitionReplacementEvent.ResponseType response, @Nullable SoundType override) {
      public static SoundDefinitionReplacementEvent.Response pass() {
         return new SoundDefinitionReplacementEvent.Response(SoundDefinitionReplacementEvent.ResponseType.PASS, null);
      }

      public static SoundDefinitionReplacementEvent.Response override(SoundType override) {
         return new SoundDefinitionReplacementEvent.Response(SoundDefinitionReplacementEvent.ResponseType.OVERRIDE, override);
      }

      public static SoundDefinitionReplacementEvent.Response cancel() {
         return new SoundDefinitionReplacementEvent.Response(SoundDefinitionReplacementEvent.ResponseType.CANCEL, null);
      }
   }

   public enum ResponseType {
      PASS,
      OVERRIDE,
      CANCEL;
   }

   @FunctionalInterface
   public interface SoundDefinitionReplacementListener {
      SoundDefinitionReplacementEvent.Response onSoundDefinitionReplacement(@Nullable SoundType var1);
   }
}
