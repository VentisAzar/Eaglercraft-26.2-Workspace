package com.finndog.moogs_structures.client;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.Builder;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public final class ConfigButtons {
   public static final int PREVIEW_WIDTH = 55;
   public static final int DISABLE_WIDTH = 62;

   private ConfigButtons() {
   }

   public static Button preview(String url) {
      boolean hasUrl = url != null && !url.isBlank();
      Builder builder = Button.builder(Component.translatable("moogs_structures.config.preview"), b -> {
         if (hasUrl) {
            openLink(url);
         }
      }).bounds(0, 0, 55, 20);
      if (!hasUrl) {
         builder.tooltip(Tooltip.create(Component.translatable("moogs_structures.config.preview.unavailable")));
      }

      Button button = builder.build();
      button.active = hasUrl;
      return button;
   }

   public static Button disable(boolean initialDisabled, Consumer<Boolean> onChange) {
      boolean[] state = new boolean[]{initialDisabled};
      return Button.builder(label(state[0]), b -> {
         state[0] = !state[0];
         onChange.accept(state[0]);
         b.setMessage(label(state[0]));
      }).bounds(0, 0, 62, 20).build();
   }

   private static Component label(boolean disabled) {
      return disabled
         ? Component.translatable("moogs_structures.config.disabled").withStyle(ChatFormatting.RED)
         : Component.translatable("moogs_structures.config.enabled").withStyle(ChatFormatting.GREEN);
   }

   public static void openLink(String url) {
      Minecraft mc = Minecraft.getInstance();
      Screen previous = mc.gui.screen();
      mc.setScreenAndShow(new ConfirmLinkScreen(open -> {
         if (open) {
            Util.getPlatform().openUri(url);
         }

         mc.setScreenAndShow(previous);
      }, url, true));
   }
}
