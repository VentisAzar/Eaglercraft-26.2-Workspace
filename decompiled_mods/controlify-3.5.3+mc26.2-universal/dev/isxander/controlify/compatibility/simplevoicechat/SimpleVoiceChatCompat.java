package dev.isxander.controlify.compatibility.simplevoicechat;

import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import dev.isxander.controlify.api.bind.ControlifyBindApi;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.api.event.ControlifyEvents;
import dev.isxander.controlify.compatibility.simplevoicechat.mixins.KeyEventsAccessor;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class SimpleVoiceChatCompat {
   private static InputBindingSupplier pttHoldSupplier;
   private static InputBindingSupplier pttToggleSupplier;
   private static InputBindingSupplier whisperHoldSupplier;
   private static InputBindingSupplier whisperToggleSupplier;
   private static boolean pttDown;
   private static boolean whisperDown;

   public static void init() {
      Component category = Component.translatable("key.categories.voicechat");
      pttHoldSupplier = ControlifyBindApi.get()
         .registerBinding(builder -> builder.id("voicechat", "ptt_hold").category(category).addKeyCorrelation(KeyEvents.KEY_PTT));
      pttToggleSupplier = ControlifyBindApi.get()
         .registerBinding(builder -> builder.id("voicechat", "ptt_toggle").category(category).addKeyCorrelation(KeyEvents.KEY_PTT));
      whisperHoldSupplier = ControlifyBindApi.get()
         .registerBinding(
            builder -> builder.name(
                  Component.translatable("key.whisper").append(CommonComponents.SPACE).append(Component.translatable("controlify.compat.svc.hold"))
               )
               .id("voicechat", "whisper_hold")
               .category(category)
               .addKeyCorrelation(KeyEvents.KEY_WHISPER)
         );
      whisperToggleSupplier = ControlifyBindApi.get()
         .registerBinding(
            builder -> builder.name(
                  Component.translatable("key.whisper").append(CommonComponents.SPACE).append(Component.translatable("controlify.compat.svc.toggle"))
               )
               .id("voicechat", "whisper_toggle")
               .category(category)
               .addKeyCorrelation(KeyEvents.KEY_WHISPER)
         );
      ControlifyBindApi.get().registerBinding(builder -> builder.id("voicechat", "mute_microphone").category(category).keyEmulation(KeyEvents.KEY_MUTE));
      ControlifyEvents.ACTIVE_CONTROLLER_TICKED.register(event -> {
         ControllerEntity controller = event.controller();
         InputBinding pttHold = pttHoldSupplier.on(controller);
         InputBinding pttToggle = pttToggleSupplier.on(controller);
         InputBinding whisperHold = whisperHoldSupplier.on(controller);
         InputBinding whisperToggle = whisperToggleSupplier.on(controller);
         if (pttToggle.justPressed()) {
            pttDown = !pttDown;
            checkConnected();
         }

         if (whisperToggle.justPressed()) {
            whisperDown = !whisperDown;
            checkConnected();
         }

         if (pttHold.justPressed() || whisperHold.justPressed()) {
            checkConnected();
         }

         if (pttHold.digitalNow()) {
            pttDown = true;
         } else if (pttHold.justReleased()) {
            pttDown = false;
         }

         if (whisperHold.digitalNow()) {
            whisperDown = true;
         } else if (whisperHold.justReleased()) {
            whisperDown = false;
         }

         controller.dualSense().ifPresent(ds -> ds.setMuteLight(ClientManager.getPlayerStateManager().isMuted()));
      });
   }

   public static boolean isPTTDown() {
      return pttDown;
   }

   public static boolean isWhisperDown() {
      return whisperDown;
   }

   private static void checkConnected() {
      if (MinecraftUtil.getOverlay() == null && MinecraftUtil.getScreen() == null) {
         ((KeyEventsAccessor)ClientManager.instance().getKeyEvents()).invokeCheckConnected();
      }
   }
}
