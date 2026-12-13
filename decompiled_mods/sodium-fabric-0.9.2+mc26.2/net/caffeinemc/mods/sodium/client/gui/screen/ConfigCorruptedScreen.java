package net.caffeinemc.mods.sodium.client.gui.screen;

import java.util.Arrays;
import java.util.Iterator;
import java.util.function.Function;
import java.util.stream.Stream;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.console.Console;
import net.caffeinemc.mods.sodium.client.console.message.MessageLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

public class ConfigCorruptedScreen extends Screen {
   private static final int BUTTON_WIDTH = 140;
   private static final int BUTTON_HEIGHT = 20;
   private static final int SCREEN_PADDING = 32;
   private final @Nullable Screen prevScreen;
   private final Function<Screen, Screen> nextScreen;

   public ConfigCorruptedScreen(@Nullable Screen prevScreen, @Nullable Function<Screen, Screen> nextScreen) {
      super(Component.translatable("sodium.console.corrupt_config.console.title"));
      this.prevScreen = prevScreen;
      this.nextScreen = nextScreen;
   }

   protected void init() {
      super.init();
      int buttonY = this.height - 32 - 20;
      this.addRenderableWidget(Button.builder(Component.translatable("gui.continue"), btn -> {
         Console.instance().logMessage(MessageLevel.INFO, "sodium.console.corrupt_config.console.config_file_was_reset", true, 3.0);
         SodiumClientMod.restoreDefaultOptions();
         Minecraft.getInstance().gui.setScreen(this.nextScreen.apply(this.prevScreen));
      }).bounds(this.width - 32 - 140, buttonY, 140, 20).build());
      this.addRenderableWidget(
         Button.builder(Component.literal("Go back"), btn -> Minecraft.getInstance().gui.setScreen(this.prevScreen)).bounds(32, buttonY, 140, 20).build()
      );
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      graphics.text(this.font, Component.literal("Sodium Renderer"), 32, 32, -1);
      graphics.text(this.font, Component.translatable("sodium.console.corrupt_config.message.title"), 32, 48, -65536);
      Stream<MutableComponent> lines = Arrays.stream(Component.translatable("sodium.console.corrupt_config.message.body").getString().split("\n"))
         .map(Component::literal);
      int i = 0;
      Iterator<MutableComponent> it = lines.iterator();

      while (it.hasNext()) {
         MutableComponent line = it.next();
         i++;
         if (!line.getString().isEmpty()) {
            graphics.text(this.font, line, 32, 68 + i * 12, -1);
         }
      }
   }
}
