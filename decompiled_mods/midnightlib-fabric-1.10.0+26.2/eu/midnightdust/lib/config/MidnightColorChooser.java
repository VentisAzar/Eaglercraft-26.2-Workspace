package eu.midnightdust.lib.config;

import java.awt.Color;
import java.awt.Rectangle;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MidnightColorChooser extends Screen {
   private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("popup/background");
   private final Screen backgroundScreen;
   private final Consumer<Color> onConfirm;
   private final float[] hsb;
   private Color selectedColor;
   private Rectangle popupBounds;

   public MidnightColorChooser(@NotNull Screen backgroundScreen, Color selectedColor, @Nullable Consumer<Color> onConfirm) {
      super(Component.translatable("midnightconfig.color_chooser.title"));
      this.backgroundScreen = backgroundScreen;
      this.onConfirm = onConfirm;
      this.selectedColor = selectedColor;
      this.height = backgroundScreen.height;
      this.width = backgroundScreen.width;
      this.hsb = Color.RGBtoHSB(selectedColor.getRed(), selectedColor.getGreen(), selectedColor.getBlue(), null);
   }

   public void onClose() {
      this.minecraft.gui.setScreen(this.backgroundScreen);
   }

   public void init() {
      this.popupBounds = new Rectangle(this.width / 2 - 96, this.height / 2 - 48, 192, 96);
      MidnightSliderWidget hue = new MidnightSliderWidget(
         this.popupBounds.x + this.popupBounds.width / 2 - 20,
         this.popupBounds.y,
         120,
         20,
         this.hsb[0],
         d -> this.setFromHSB(d.floatValue(), null, null),
         d -> Component.translatable("midnightconfig.color_chooser.hue", new Object[]{(int)(d * 360.0)})
      );
      this.addRenderableWidget(hue);
      MidnightSliderWidget saturation = new MidnightSliderWidget(
         this.popupBounds.x + this.popupBounds.width / 2 - 20,
         this.popupBounds.y + 25,
         120,
         20,
         this.hsb[1],
         d -> this.setFromHSB(null, d.floatValue(), null),
         d -> Component.translatable("midnightconfig.color_chooser.saturation", new Object[]{(int)(d * 100.0) / 100.0F})
      );
      this.addRenderableWidget(saturation);
      MidnightSliderWidget brightness = new MidnightSliderWidget(
         this.popupBounds.x + this.popupBounds.width / 2 - 20,
         this.popupBounds.y + 50,
         120,
         20,
         this.hsb[2],
         d -> this.setFromHSB(null, null, d.floatValue()),
         d -> Component.translatable("midnightconfig.color_chooser.brightness", new Object[]{(int)(d * 100.0) / 100.0F})
      );
      this.addRenderableWidget(brightness);
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
            .bounds(this.popupBounds.x + this.popupBounds.width / 2 - 104, this.popupBounds.y + this.popupBounds.height - 16, 100, 20)
            .build()
      );
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
         this.onConfirm.accept(this.selectedColor);
         this.onClose();
      }).bounds(this.popupBounds.x + this.popupBounds.width / 2 + 4, this.popupBounds.y + this.popupBounds.height - 16, 100, 20).build());
   }

   private void setFromHSB(@Nullable Float hue, @Nullable Float saturation, @Nullable Float brightness) {
      if (hue != null) {
         this.hsb[0] = hue;
      }

      if (saturation != null) {
         this.hsb[1] = saturation;
      }

      if (brightness != null) {
         this.hsb[2] = brightness;
      }

      this.selectedColor = Color.getHSBColor(this.hsb[0], this.hsb[1], this.hsb[2]);
   }

   public void resize(int width, int height) {
      super.resize(width, height);
      if (this.backgroundScreen != null) {
         this.backgroundScreen.resize(width, height);
      }
   }

   public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      this.backgroundScreen.extractBackground(graphics, mouseX, mouseY, a);
      graphics.nextStratum();
      this.backgroundScreen.extractRenderState(graphics, -1, -1, 1.0F);
      graphics.nextStratum();
      this.extractTransparentBackground(graphics);
      graphics.blitSprite(
         RenderPipelines.GUI_TEXTURED,
         BACKGROUND_SPRITE,
         this.popupBounds.x - 18,
         this.popupBounds.y - 18,
         this.popupBounds.width + 36,
         this.popupBounds.height + 36
      );
   }

   public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractRenderState(graphics, mouseX, mouseY, a);
      int textWidth = this.font.width(this.title) + 10;
      graphics.blitSprite(
         RenderPipelines.GUI_TEXTURED,
         BACKGROUND_SPRITE,
         this.popupBounds.x + this.popupBounds.width / 2 - textWidth / 2,
         this.popupBounds.y - 16,
         textWidth,
         10
      );
      graphics.centeredText(this.font, this.title, this.popupBounds.x + this.popupBounds.width / 2, this.popupBounds.y - 15, -1);
      graphics.fill(this.popupBounds.x, this.popupBounds.y + 4, this.popupBounds.x + 64, this.popupBounds.y + 68, this.selectedColor.getRGB());
   }
}
