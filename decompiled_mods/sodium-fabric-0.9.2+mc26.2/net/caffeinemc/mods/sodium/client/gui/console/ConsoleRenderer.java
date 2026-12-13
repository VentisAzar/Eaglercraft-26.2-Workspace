package net.caffeinemc.mods.sodium.client.gui.console;

import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.util.ColorU8;
import net.caffeinemc.mods.sodium.client.console.Console;
import net.caffeinemc.mods.sodium.client.console.message.Message;
import net.caffeinemc.mods.sodium.client.console.message.MessageLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FontDescription.Resource;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public class ConsoleRenderer {
   private static final int BOX_PADDING_X = 3;
   private static final int BOX_PADDING_Y = 1;
   private static final int BOX_MARGIN = 4;
   private static final int CONSOLE_MESSAGE_WIDTH = 270;
   static final ConsoleRenderer INSTANCE = new ConsoleRenderer();
   private final LinkedList<ConsoleRenderer.ActiveMessage> activeMessages = new LinkedList<>();
   private static final EnumMap<MessageLevel, ConsoleRenderer.ColorPalette> COLORS = new EnumMap<>(MessageLevel.class);

   public void update(Console console, double currentTime) {
      this.purgeMessages(currentTime);
      this.pollMessages(console, currentTime);
   }

   private void purgeMessages(double currentTime) {
      this.activeMessages.removeIf(message -> currentTime > message.timestamp() + message.duration());
   }

   private void pollMessages(Console console, double currentTime) {
      Deque<Message> log = console.getMessageDrain();

      while (!log.isEmpty()) {
         this.activeMessages.add(ConsoleRenderer.ActiveMessage.create(log.poll(), currentTime));
      }
   }

   public void draw(GuiGraphicsExtractor context) {
      double currentTime = GLFW.glfwGetTime();
      Minecraft minecraft = Minecraft.getInstance();
      ArrayList<ConsoleRenderer.MessageRender> renders = new ArrayList<>();
      int x = 4;
      int y = 4;

      for (ConsoleRenderer.ActiveMessage message : this.activeMessages) {
         double opacity = getMessageOpacity(message, currentTime);
         if (!(opacity < 0.025)) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            int messageWidth = 270;
            StringSplitter splitter = minecraft.font.getSplitter();
            splitter.splitLines(
               message.text(), messageWidth - 20, Style.EMPTY, (text, lastLineWrapped) -> lines.add(Language.getInstance().getVisualOrder(text))
            );
            int messageHeight = 9 * lines.size() + 2;
            renders.add(new ConsoleRenderer.MessageRender(x, y, messageWidth, messageHeight, message.level(), lines, opacity));
            y += messageHeight;
         }
      }

      double mouseX = minecraft.mouseHandler.xpos() / minecraft.getWindow().getGuiScale();
      double mouseY = minecraft.mouseHandler.ypos() / minecraft.getWindow().getGuiScale();
      boolean hovered = false;

      for (ConsoleRenderer.MessageRender render : renders) {
         if (mouseX >= render.x && mouseX < render.x + render.width && mouseY >= render.y && mouseY < render.y + render.height) {
            hovered = true;
            break;
         }
      }

      for (ConsoleRenderer.MessageRender render : renders) {
         int xx = render.x();
         int yx = render.y();
         int width = render.width();
         int height = render.height();
         ConsoleRenderer.ColorPalette colors = COLORS.get(render.level());
         double opacity = render.opacity();
         if (hovered) {
            opacity *= 0.4;
         }

         context.fill(xx, yx, xx + width, yx + height, ColorARGB.withAlpha(colors.background(), weightAlpha(opacity)));
         context.fill(xx, yx, xx + 1, yx + height, ColorARGB.withAlpha(colors.foreground(), weightAlpha(opacity)));

         for (FormattedCharSequence line : render.lines()) {
            context.text(minecraft.font, line, xx + 3 + 3, yx + 1, ColorARGB.withAlpha(colors.text(), weightAlpha(opacity)), false);
            yx += 9;
         }
      }
   }

   private static double getMessageOpacity(ConsoleRenderer.ActiveMessage message, double time) {
      double midpoint = message.timestamp() + message.duration() / 2.0;
      if (time > midpoint) {
         return getFadeOutOpacity(message, time);
      } else {
         return time < midpoint ? getFadeInOpacity(message, time) : 1.0;
      }
   }

   private static double getFadeInOpacity(ConsoleRenderer.ActiveMessage message, double time) {
      double animationDuration = 0.25;
      double animationStart = message.timestamp();
      double animationEnd = message.timestamp() + animationDuration;
      return getAnimationProgress(time, animationStart, animationEnd);
   }

   private static double getFadeOutOpacity(ConsoleRenderer.ActiveMessage message, double time) {
      double animationDuration = Math.min(0.5, message.duration() * 0.2);
      double animationStart = message.timestamp() + message.duration() - animationDuration;
      double animationEnd = message.timestamp() + message.duration();
      return 1.0 - getAnimationProgress(time, animationStart, animationEnd);
   }

   private static double getAnimationProgress(double currentTime, double startTime, double endTime) {
      return Mth.clamp(Mth.inverseLerp(currentTime, startTime, endTime), 0.0, 1.0);
   }

   private static int weightAlpha(double scale) {
      return ColorU8.normalizedFloatToByte((float)scale);
   }

   static {
      COLORS.put(MessageLevel.INFO, new ConsoleRenderer.ColorPalette(ColorARGB.pack(255, 255, 255), ColorARGB.pack(15, 15, 15), ColorARGB.pack(15, 15, 15)));
      COLORS.put(MessageLevel.WARN, new ConsoleRenderer.ColorPalette(ColorARGB.pack(224, 187, 0), ColorARGB.pack(25, 21, 0), ColorARGB.pack(180, 150, 0)));
      COLORS.put(MessageLevel.SEVERE, new ConsoleRenderer.ColorPalette(ColorARGB.pack(220, 0, 0), ColorARGB.pack(25, 0, 0), ColorARGB.pack(160, 0, 0)));
   }

   private record ActiveMessage(MessageLevel level, Component text, double duration, double timestamp) {
      private static final Identifier UNIFORM_FONT = Identifier.withDefaultNamespace("uniform");
      private static final FontDescription UNIFORM = new Resource(UNIFORM_FONT);

      public static ConsoleRenderer.ActiveMessage create(Message message, double timestamp) {
         MutableComponent text = (message.translated() ? Component.translatable(message.text()) : Component.literal(message.text()))
            .copy()
            .withStyle(style -> style.withFont(UNIFORM));
         return new ConsoleRenderer.ActiveMessage(message.level(), text, message.duration(), timestamp);
      }
   }

   private record ColorPalette(int text, int background, int foreground) {
   }

   private record MessageRender(int x, int y, int width, int height, MessageLevel level, List<FormattedCharSequence> lines, double opacity) {
   }
}
